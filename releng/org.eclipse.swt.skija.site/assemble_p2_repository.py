#!/usr/bin/env python3
"""
Assembles the Equinox p2 Update Site (content.jar, content.xml.xz, artifacts.jar,
artifacts.xml.xz, p2.index, plugins/, features/) from Tycho's generated p2content.xml,
p2artifacts.xml, and packaged bundle/feature JARs across the reactor.
"""

import glob
import lzma
import os
import shutil
import time
import xml.etree.ElementTree as ET
import zipfile

SITE_DIR = os.path.dirname(os.path.abspath(__file__))
ROOT_DIR = os.path.abspath(os.path.join(SITE_DIR, "..", ".."))
REPO_DIR = os.path.join(SITE_DIR, "target", "repository")

MODULES = [
    ("bundles/org.eclipse.swt", "plugin"),
    ("binaries/org.eclipse.swt.cocoa.macosx.aarch64", "plugin"),
    ("binaries/org.eclipse.swt.cocoa.macosx.x86_64", "plugin"),
    ("binaries/org.eclipse.swt.gtk.linux.x86_64", "plugin"),
    ("binaries/org.eclipse.swt.gtk.linux.aarch64", "plugin"),
    ("binaries/org.eclipse.swt.win32.win32.x86_64", "plugin"),
    ("binaries/org.eclipse.swt.win32.win32.aarch64", "plugin"),
    ("bundles/org.eclipse.swt.skija.themes", "plugin"),
    ("features/org.eclipse.swt.skija.patch.feature", "feature"),
    ("features/org.eclipse.swt.skija.themes.feature", "feature"),
]


def main() -> None:
    if os.path.exists(REPO_DIR):
        shutil.rmtree(REPO_DIR)
    plugins_dir = os.path.join(REPO_DIR, "plugins")
    features_dir = os.path.join(REPO_DIR, "features")
    os.makedirs(plugins_dir, exist_ok=True)
    os.makedirs(features_dir, exist_ok=True)

    units = []
    artifacts = []
    feature_versions = {}

    for rel_path, kind in MODULES:
        target_dir = os.path.join(ROOT_DIR, rel_path, "target")
        p2content_path = os.path.join(target_dir, "p2content.xml")
        p2artifacts_path = os.path.join(target_dir, "p2artifacts.xml")
        if not os.path.isfile(p2content_path) or not os.path.isfile(p2artifacts_path):
            raise FileNotFoundError(f"Missing p2 metadata in {target_dir}")

        c_root = ET.parse(p2content_path).getroot()
        for unit in c_root.findall("unit"):
            units.append(unit)
            uid = unit.attrib["id"]
            if uid.endswith(".feature.group"):
                feature_versions[uid] = unit.attrib["version"]

        a_root = ET.parse(p2artifacts_path).getroot()
        for art in a_root.findall("artifact"):
            classifier = art.attrib["classifier"]
            art_id = art.attrib["id"]
            art_ver = art.attrib["version"]
            # Filter out classifier=binary or sources if not packaged
            jar_candidates = [
                p for p in glob.glob(os.path.join(target_dir, f"{art_id}-*.jar"))
                if not p.endswith("-sources.jar")
            ]
            if not jar_candidates:
                raise FileNotFoundError(f"Missing packaged JAR for {art_id} in {target_dir}")
            src_jar = jar_candidates[0]
            if classifier == "osgi.bundle":
                dst_jar = os.path.join(plugins_dir, f"{art_id}_{art_ver}.jar")
            elif classifier == "org.eclipse.update.feature":
                dst_jar = os.path.join(features_dir, f"{art_id}_{art_ver}.jar")
            else:
                continue
            shutil.copy2(src_jar, dst_jar)
            artifacts.append(art)

    # Create Category IU for Eclipse "Install New Software..." dialog
    ts_ms = str(int(time.time() * 1000))
    cat_id = "org.eclipse.swt.skija.category"
    cat_ver = "1.0.0"
    cat_unit = ET.Element("unit", {"id": cat_id, "version": cat_ver})
    props = ET.SubElement(cat_unit, "properties", {"size": "3"})
    ET.SubElement(props, "property", {
        "name": "org.eclipse.equinox.p2.name",
        "value": "Eclipse SWT on Skija & IDE Runtime Themes (Eclipse 4.35 - 4.40+)",
    })
    ET.SubElement(props, "property", {
        "name": "org.eclipse.equinox.p2.description",
        "value": "Skija-accelerated custom-drawn Eclipse SWT 3.136.100 feature patch (macOS ARM64/x86_64, Linux GTK ARM64/x86_64, Windows Win32 ARM64/x86_64) and 28 runtime-switchable IDE themes & 7 widget visual styles for SWT, JFace, and Eclipse Workbench.",
    })
    ET.SubElement(props, "property", {
        "name": "org.eclipse.equinox.p2.type.category",
        "value": "true",
    })
    provides = ET.SubElement(cat_unit, "provides", {"size": "1"})
    ET.SubElement(provides, "provided", {
        "namespace": "org.eclipse.equinox.p2.iu",
        "name": cat_id,
        "version": cat_ver,
    })
    reqs = ET.SubElement(cat_unit, "requires", {"size": str(len(feature_versions))})
    for fgroup, fver in sorted(feature_versions.items()):
        ET.SubElement(reqs, "required", {
            "namespace": "org.eclipse.equinox.p2.iu",
            "name": fgroup,
            "range": f"[{fver},{fver}]",
        })
    ET.SubElement(cat_unit, "touchpoint", {"id": "null", "version": "0.0.0"})
    units.append(cat_unit)

    repo_name = "Eclipse SWT on Skija & IDE Runtime Themes p2 Update Site"

    # Build content.xml
    content_repo = ET.Element("repository", {
        "name": repo_name,
        "type": "org.eclipse.equinox.internal.p2.metadata.repository.LocalMetadataRepository",
        "version": "1",
    })
    c_props = ET.SubElement(content_repo, "properties", {"size": "2"})
    ET.SubElement(c_props, "property", {"name": "p2.timestamp", "value": ts_ms})
    ET.SubElement(c_props, "property", {"name": "p2.compressed", "value": "true"})
    c_units = ET.SubElement(content_repo, "units", {"size": str(len(units))})
    for u in units:
        c_units.append(u)
    ET.indent(content_repo, space="  ")
    content_xml = (
        "<?xml version='1.0' encoding='UTF-8'?>\n"
        "<?metadataRepository version='1.2.0'?>\n"
        + ET.tostring(content_repo, encoding="unicode")
        + "\n"
    ).encode("utf-8")

    # Build artifacts.xml
    art_repo = ET.Element("repository", {
        "name": repo_name,
        "type": "org.eclipse.equinox.p2.artifact.repository.simpleRepository",
        "version": "1",
    })
    a_props = ET.SubElement(art_repo, "properties", {"size": "2"})
    ET.SubElement(a_props, "property", {"name": "p2.timestamp", "value": ts_ms})
    ET.SubElement(a_props, "property", {"name": "p2.compressed", "value": "true"})
    mappings = ET.SubElement(art_repo, "mappings", {"size": "3"})
    ET.SubElement(mappings, "rule", {
        "filter": "(& (classifier=osgi.bundle))",
        "output": "${repoUrl}/plugins/${id}_${version}.jar",
    })
    ET.SubElement(mappings, "rule", {
        "filter": "(& (classifier=binary))",
        "output": "${repoUrl}/binary/${id}_${version}",
    })
    ET.SubElement(mappings, "rule", {
        "filter": "(& (classifier=org.eclipse.update.feature))",
        "output": "${repoUrl}/features/${id}_${version}.jar",
    })
    a_arts = ET.SubElement(art_repo, "artifacts", {"size": str(len(artifacts))})
    for a in artifacts:
        a_arts.append(a)
    ET.indent(art_repo, space="  ")
    artifacts_xml = (
        "<?xml version='1.0' encoding='UTF-8'?>\n"
        "<?artifactRepository version='1.1.0'?>\n"
        + ET.tostring(art_repo, encoding="unicode")
        + "\n"
    ).encode("utf-8")

    with zipfile.ZipFile(os.path.join(REPO_DIR, "content.jar"), "w", zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("content.xml", content_xml)
    with lzma.open(os.path.join(REPO_DIR, "content.xml.xz"), "wb") as xzf:
        xzf.write(content_xml)

    with zipfile.ZipFile(os.path.join(REPO_DIR, "artifacts.jar"), "w", zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("artifacts.xml", artifacts_xml)
    with lzma.open(os.path.join(REPO_DIR, "artifacts.xml.xz"), "wb") as xzf:
        xzf.write(artifacts_xml)

    p2_index = (
        "artifact.repository.factory.order=artifacts.xml.xz,artifacts.xml,\\!\n"
        "metadata.repository.factory.order=content.xml.xz,content.xml,\\!\n"
        "version=1\n"
    )
    with open(os.path.join(REPO_DIR, "p2.index"), "w", encoding="utf-8") as f:
        f.write(p2_index)

    print(f"Assembled p2 repository at {REPO_DIR}: {len(units)} IUs, {len(artifacts)} artifacts")


if __name__ == "__main__":
    main()
