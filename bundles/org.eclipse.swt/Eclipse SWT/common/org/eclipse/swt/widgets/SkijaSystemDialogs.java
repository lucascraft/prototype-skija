/*******************************************************************************
 * Copyright (c) 2026 Eclipse SWT Skija Initiative & Contributors.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.widgets;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Drawing;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.theme.SwtThemeConfiguration;

/**
 * Pure Skija theme-aware implementations of {@link DirectoryDialog},
 * {@link FileDialog}, and {@link FontDialog} replacing unthemed native OS
 * panels whenever {@link SWT#USE_SKIJA} is active (unless
 * {@code -Dswt.native.dialogs=true} is set).
 */
final class SkijaSystemDialogs {

	private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm") //$NON-NLS-1$
			.withZone(ZoneId.systemDefault());

	private SkijaSystemDialogs() {
	}

	static final class FileDialogResult {
		final String fullPath;
		final String filterPath;
		final String fileName;
		final String[] fileNames;
		final int filterIndex;

		FileDialogResult(String fullPath, String filterPath, String fileName, String[] fileNames, int filterIndex) {
			this.fullPath = fullPath;
			this.filterPath = filterPath;
			this.fileName = fileName;
			this.fileNames = fileNames;
			this.filterIndex = filterIndex;
		}
	}

	static final class FontDialogResult {
		final FontData fontData;
		final RGB rgb;

		FontDialogResult(FontData fontData, RGB rgb) {
			this.fontData = fontData;
			this.rgb = rgb;
		}
	}

	// =========================================================================
	// 1. Skija Theme-Aware DirectoryDialog
	// =========================================================================

	static String openDirectoryDialog(Shell parent, int style, String title, String message, String initialFilterPath) {
		Display display = parent != null ? parent.getDisplay() : Display.getCurrent();
		if (display == null) {
			display = Display.getDefault();
		}
		int shellStyle = SWT.DIALOG_TRIM | SWT.RESIZE | SWT.APPLICATION_MODAL;
		Shell dialog = parent != null ? new Shell(parent, shellStyle) : new Shell(display, shellStyle);
		dialog.setText((title != null && !title.isEmpty()) ? title : "Select Folder"); //$NON-NLS-1$
		applyDialogThemeSurface(dialog);

		GridLayout rootLayout = new GridLayout(1, false);
		rootLayout.marginWidth = 14;
		rootLayout.marginHeight = 12;
		rootLayout.verticalSpacing = 10;
		dialog.setLayout(rootLayout);

		if (message != null && !message.isEmpty()) {
			Label msgLabel = new Label(dialog, SWT.WRAP);
			msgLabel.setText(message);
			GridData msgGd = new GridData(SWT.FILL, SWT.CENTER, true, false);
			msgGd.widthHint = 600;
			msgLabel.setLayoutData(msgGd);
		}

		// Top path bar
		Composite navBar = new Composite(dialog, SWT.NONE);
		navBar.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		GridLayout navLayout = new GridLayout(4, false);
		navLayout.marginWidth = 0;
		navLayout.marginHeight = 0;
		navLayout.horizontalSpacing = 6;
		navBar.setLayout(navLayout);

		Button upBtn = new Button(navBar, SWT.PUSH);
		upBtn.setText("Up"); //$NON-NLS-1$

		Text pathText = new Text(navBar, SWT.SINGLE | SWT.BORDER);
		pathText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		Button goBtn = new Button(navBar, SWT.PUSH);
		goBtn.setText("Go"); //$NON-NLS-1$

		Button newFolderBtn = new Button(navBar, SWT.PUSH);
		newFolderBtn.setText("New Folder..."); //$NON-NLS-1$

		// Split area: Quick Places List + Subdirectories Table
		Composite body = new Composite(dialog, SWT.NONE);
		body.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		GridLayout bodyLayout = new GridLayout(2, false);
		bodyLayout.marginWidth = 0;
		bodyLayout.marginHeight = 0;
		bodyLayout.horizontalSpacing = 10;
		body.setLayout(bodyLayout);

		Map<String, Path> quickPlaces = buildQuickPlaces();
		List placesList = new List(body, SWT.SINGLE | SWT.BORDER | SWT.V_SCROLL);
		GridData placesGd = new GridData(SWT.FILL, SWT.FILL, false, true);
		placesGd.widthHint = 155;
		placesList.setLayoutData(placesGd);
		java.util.List<Path> placePaths = new ArrayList<>();
		for (Map.Entry<String, Path> entry : quickPlaces.entrySet()) {
			placesList.add(entry.getKey());
			placePaths.add(entry.getValue());
		}

		Table dirTable = new Table(body, SWT.SINGLE | SWT.BORDER | SWT.FULL_SELECTION | SWT.V_SCROLL | SWT.H_SCROLL);
		dirTable.setHeaderVisible(true);
		dirTable.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		TableColumn nameCol = new TableColumn(dirTable, SWT.LEFT);
		nameCol.setText("Folder Name"); //$NON-NLS-1$
		nameCol.setWidth(330);
		TableColumn modCol = new TableColumn(dirTable, SWT.LEFT);
		modCol.setText("Modified"); //$NON-NLS-1$
		modCol.setWidth(145);

		// Footer: Show hidden checkbox + Cancel / Select Folder buttons
		Composite footer = new Composite(dialog, SWT.NONE);
		footer.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		GridLayout footerLayout = new GridLayout(3, false);
		footerLayout.marginWidth = 0;
		footerLayout.marginHeight = 0;
		footerLayout.horizontalSpacing = 8;
		footer.setLayout(footerLayout);

		Button hiddenCheck = new Button(footer, SWT.CHECK);
		hiddenCheck.setText("Show hidden folders"); //$NON-NLS-1$
		hiddenCheck.setLayoutData(new GridData(SWT.LEFT, SWT.CENTER, true, false));

		Button cancelBtn = new Button(footer, SWT.PUSH);
		cancelBtn.setText("Cancel"); //$NON-NLS-1$
		GridData cancelGd = new GridData(SWT.RIGHT, SWT.CENTER, false, false);
		cancelGd.widthHint = 96;
		cancelBtn.setLayoutData(cancelGd);

		Button selectBtn = new Button(footer, SWT.PUSH);
		selectBtn.setText("Select Folder"); //$NON-NLS-1$
		GridData selectGd = new GridData(SWT.RIGHT, SWT.CENTER, false, false);
		selectGd.widthHint = 124;
		selectBtn.setLayoutData(selectGd);
		dialog.setDefaultButton(selectBtn);

		final Path[] currentDir = { resolveStartDirectory(initialFilterPath) };
		final java.util.List<Path> listedDirs = new ArrayList<>();
		final String[] selectedResult = { null };

		Runnable refreshDir = () -> {
			Path dir = currentDir[0];
			pathText.setText(dir.toAbsolutePath().toString());
			pathText.setSelection(pathText.getText().length());
			upBtn.setEnabled(dir.getParent() != null);

			dirTable.removeAll();
			listedDirs.clear();
			boolean showHidden = hiddenCheck.getSelection();

			java.util.List<Path> children = new ArrayList<>();
			try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
				for (Path entry : stream) {
					if (Files.isDirectory(entry)) {
						String fn = entry.getFileName() != null ? entry.getFileName().toString() : ""; //$NON-NLS-1$
						if (showHidden || !fn.startsWith(".")) { //$NON-NLS-1$
							children.add(entry);
						}
					}
				}
			} catch (IOException | SecurityException ignored) {
			}
			children.sort(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()));

			for (Path child : children) {
				TableItem item = new TableItem(dirTable, SWT.NONE);
				item.setText(0, "[Folder]  " + child.getFileName().toString()); //$NON-NLS-1$
				item.setText(1, formatModified(child));
				listedDirs.add(child);
			}
		};

		upBtn.addListener(SWT.Selection, e -> {
			Path p = currentDir[0].getParent();
			if (p != null && Files.isDirectory(p)) {
				currentDir[0] = p;
				refreshDir.run();
			}
		});

		Listener navigateTypedPath = e -> {
			String raw = pathText.getText().trim();
			if (!raw.isEmpty()) {
				Path candidate = expandHome(raw);
				if (Files.isDirectory(candidate)) {
					currentDir[0] = candidate.toAbsolutePath().normalize();
					refreshDir.run();
				}
			}
		};
		goBtn.addListener(SWT.Selection, navigateTypedPath);
		pathText.addListener(SWT.DefaultSelection, navigateTypedPath);

		placesList.addListener(SWT.Selection, e -> {
			int idx = placesList.getSelectionIndex();
			if (idx >= 0 && idx < placePaths.size()) {
				Path target = placePaths.get(idx);
				if (Files.isDirectory(target)) {
					currentDir[0] = target;
					refreshDir.run();
				}
			}
		});

		dirTable.addListener(SWT.DefaultSelection, e -> {
			int idx = dirTable.getSelectionIndex();
			if (idx >= 0 && idx < listedDirs.size()) {
				currentDir[0] = listedDirs.get(idx);
				refreshDir.run();
			}
		});

		hiddenCheck.addListener(SWT.Selection, e -> refreshDir.run());

		newFolderBtn.addListener(SWT.Selection, e -> {
			String folderName = promptForFolderName(dialog);
			if (folderName != null && !folderName.isBlank()) {
				try {
					Path created = Files.createDirectories(currentDir[0].resolve(folderName.trim()));
					currentDir[0] = created;
					refreshDir.run();
				} catch (Exception ex) {
					MessageBox err = new MessageBox(dialog, SWT.ICON_ERROR | SWT.OK);
					err.setText("Create Folder Failed"); //$NON-NLS-1$
					err.setMessage(ex.getMessage() != null ? ex.getMessage() : "Unable to create directory."); //$NON-NLS-1$
					err.open();
				}
			}
		});

		cancelBtn.addListener(SWT.Selection, e -> dialog.close());

		selectBtn.addListener(SWT.Selection, e -> {
			int selIdx = dirTable.getSelectionIndex();
			String typed = pathText.getText().trim();
			Path chosen = currentDir[0];
			if (!typed.isEmpty()) {
				Path typedPath = expandHome(typed);
				if (!typedPath.equals(currentDir[0]) && (Files.isDirectory(typedPath) || !Files.exists(typedPath))) {
					chosen = typedPath.toAbsolutePath().normalize();
				} else if (selIdx >= 0 && selIdx < listedDirs.size()) {
					chosen = listedDirs.get(selIdx);
				}
			} else if (selIdx >= 0 && selIdx < listedDirs.size()) {
				chosen = listedDirs.get(selIdx);
			}
			selectedResult[0] = chosen.toAbsolutePath().toString();
			dialog.close();
		});

		refreshDir.run();
		dialog.setSize(690, 470);
		centerShell(dialog, parent);
		dialog.open();

		while (!dialog.isDisposed()) {
			if (!display.readAndDispatch()) {
				display.sleep();
			}
		}
		return selectedResult[0];
	}

	// =========================================================================
	// 2. Skija Theme-Aware FileDialog
	// =========================================================================

	static FileDialogResult openFileDialog(Shell parent, int style, String title, String initialFilterPath,
			String initialFileName, String[] filterNames, String[] filterExtensions, int initialFilterIndex,
			boolean confirmOverwrite) {
		Display display = parent != null ? parent.getDisplay() : Display.getCurrent();
		if (display == null) {
			display = Display.getDefault();
		}
		boolean isSave = (style & SWT.SAVE) != 0;
		boolean isMulti = !isSave && (style & SWT.MULTI) != 0;

		int shellStyle = SWT.DIALOG_TRIM | SWT.RESIZE | SWT.APPLICATION_MODAL;
		Shell dialog = parent != null ? new Shell(parent, shellStyle) : new Shell(display, shellStyle);
		String defaultTitle = isSave ? "Save File" : (isMulti ? "Open Files" : "Open File"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		dialog.setText((title != null && !title.isEmpty()) ? title : defaultTitle);
		applyDialogThemeSurface(dialog);

		GridLayout rootLayout = new GridLayout(1, false);
		rootLayout.marginWidth = 14;
		rootLayout.marginHeight = 12;
		rootLayout.verticalSpacing = 10;
		dialog.setLayout(rootLayout);

		// Top navigation bar
		Composite navBar = new Composite(dialog, SWT.NONE);
		navBar.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		GridLayout navLayout = new GridLayout(isSave ? 4 : 3, false);
		navLayout.marginWidth = 0;
		navLayout.marginHeight = 0;
		navLayout.horizontalSpacing = 6;
		navBar.setLayout(navLayout);

		Button upBtn = new Button(navBar, SWT.PUSH);
		upBtn.setText("Up"); //$NON-NLS-1$

		Text dirText = new Text(navBar, SWT.SINGLE | SWT.BORDER);
		dirText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		Button goBtn = new Button(navBar, SWT.PUSH);
		goBtn.setText("Go"); //$NON-NLS-1$

		Button newFolderBtn = null;
		if (isSave) {
			newFolderBtn = new Button(navBar, SWT.PUSH);
			newFolderBtn.setText("New Folder..."); //$NON-NLS-1$
		}

		// Middle split: Quick Places + File/Folder Table
		Composite body = new Composite(dialog, SWT.NONE);
		body.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		GridLayout bodyLayout = new GridLayout(2, false);
		bodyLayout.marginWidth = 0;
		bodyLayout.marginHeight = 0;
		bodyLayout.horizontalSpacing = 10;
		body.setLayout(bodyLayout);

		Map<String, Path> quickPlaces = buildQuickPlaces();
		List placesList = new List(body, SWT.SINGLE | SWT.BORDER | SWT.V_SCROLL);
		GridData placesGd = new GridData(SWT.FILL, SWT.FILL, false, true);
		placesGd.widthHint = 155;
		placesList.setLayoutData(placesGd);
		java.util.List<Path> placePaths = new ArrayList<>();
		for (Map.Entry<String, Path> entry : quickPlaces.entrySet()) {
			placesList.add(entry.getKey());
			placePaths.add(entry.getValue());
		}

		int tableStyle = (isMulti ? SWT.MULTI : SWT.SINGLE) | SWT.BORDER | SWT.FULL_SELECTION | SWT.V_SCROLL | SWT.H_SCROLL;
		Table fileTable = new Table(body, tableStyle);
		fileTable.setHeaderVisible(true);
		fileTable.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

		TableColumn colName = new TableColumn(fileTable, SWT.LEFT);
		colName.setText("Name"); //$NON-NLS-1$
		colName.setWidth(290);
		TableColumn colKind = new TableColumn(fileTable, SWT.LEFT);
		colKind.setText("Kind"); //$NON-NLS-1$
		colKind.setWidth(85);
		TableColumn colSize = new TableColumn(fileTable, SWT.RIGHT);
		colSize.setText("Size"); //$NON-NLS-1$
		colSize.setWidth(85);
		TableColumn colMod = new TableColumn(fileTable, SWT.LEFT);
		colMod.setText("Modified"); //$NON-NLS-1$
		colMod.setWidth(130);

		// File name + Filter form
		Composite form = new Composite(dialog, SWT.NONE);
		form.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		GridLayout formLayout = new GridLayout(2, false);
		formLayout.marginWidth = 0;
		formLayout.marginHeight = 0;
		formLayout.horizontalSpacing = 8;
		formLayout.verticalSpacing = 6;
		form.setLayout(formLayout);

		Label nameLabel = new Label(form, SWT.NONE);
		nameLabel.setText("File name:"); //$NON-NLS-1$
		Text fileNameText = new Text(form, SWT.SINGLE | SWT.BORDER);
		fileNameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		if (initialFileName != null) {
			fileNameText.setText(initialFileName);
		}

		Label filterLabel = new Label(form, SWT.NONE);
		filterLabel.setText("File type:"); //$NON-NLS-1$
		Combo filterCombo = new Combo(form, SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		filterCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		String[] effectiveExts = (filterExtensions != null && filterExtensions.length > 0)
				? filterExtensions
				: new String[] { "*.*" }; //$NON-NLS-1$
		for (int i = 0; i < effectiveExts.length; i++) {
			String label = (filterNames != null && i < filterNames.length && filterNames[i] != null)
					? filterNames[i]
					: effectiveExts[i];
			filterCombo.add(label);
		}
		int activeFilterIdx = (initialFilterIndex >= 0 && initialFilterIndex < effectiveExts.length)
				? initialFilterIndex
				: 0;
		filterCombo.select(activeFilterIdx);

		// Bottom action bar
		Composite footer = new Composite(dialog, SWT.NONE);
		footer.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		GridLayout footerLayout = new GridLayout(3, false);
		footerLayout.marginWidth = 0;
		footerLayout.marginHeight = 0;
		footerLayout.horizontalSpacing = 8;
		footer.setLayout(footerLayout);

		Button hiddenCheck = new Button(footer, SWT.CHECK);
		hiddenCheck.setText("Show hidden files"); //$NON-NLS-1$
		hiddenCheck.setLayoutData(new GridData(SWT.LEFT, SWT.CENTER, true, false));

		Button cancelBtn = new Button(footer, SWT.PUSH);
		cancelBtn.setText("Cancel"); //$NON-NLS-1$
		GridData cancelGd = new GridData(SWT.RIGHT, SWT.CENTER, false, false);
		cancelGd.widthHint = 96;
		cancelBtn.setLayoutData(cancelGd);

		Button okBtn = new Button(footer, SWT.PUSH);
		okBtn.setText(isSave ? "Save" : "Open"); //$NON-NLS-1$ //$NON-NLS-2$
		GridData okGd = new GridData(SWT.RIGHT, SWT.CENTER, false, false);
		okGd.widthHint = 108;
		okBtn.setLayoutData(okGd);
		dialog.setDefaultButton(okBtn);

		final Path[] currentDir = { resolveStartDirectory(initialFilterPath) };
		final java.util.List<Path> listedEntries = new ArrayList<>();
		final FileDialogResult[] dialogResult = { null };

		Runnable refreshListing = () -> {
			Path dir = currentDir[0];
			dirText.setText(dir.toAbsolutePath().toString());
			dirText.setSelection(dirText.getText().length());
			upBtn.setEnabled(dir.getParent() != null);

			fileTable.removeAll();
			listedEntries.clear();
			boolean showHidden = hiddenCheck.getSelection();
			int fIdx = Math.max(0, filterCombo.getSelectionIndex());
			String patternSpec = effectiveExts[Math.min(fIdx, effectiveExts.length - 1)];

			java.util.List<Path> dirs = new ArrayList<>();
			java.util.List<Path> files = new ArrayList<>();
			try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
				for (Path entry : stream) {
					String fn = entry.getFileName() != null ? entry.getFileName().toString() : ""; //$NON-NLS-1$
					if (!showHidden && fn.startsWith(".")) { //$NON-NLS-1$
						continue;
					}
					if (Files.isDirectory(entry)) {
						dirs.add(entry);
					} else if (matchesExtensionFilter(fn, patternSpec)) {
						files.add(entry);
					}
				}
			} catch (IOException | SecurityException ignored) {
			}

			Comparator<Path> byName = Comparator.comparing(p -> p.getFileName().toString().toLowerCase());
			dirs.sort(byName);
			files.sort(byName);

			for (Path d : dirs) {
				TableItem item = new TableItem(fileTable, SWT.NONE);
				item.setText(0, "[Folder]  " + d.getFileName().toString()); //$NON-NLS-1$
				item.setText(1, "Folder"); //$NON-NLS-1$
				item.setText(2, "--"); //$NON-NLS-1$
				item.setText(3, formatModified(d));
				listedEntries.add(d);
			}
			for (Path f : files) {
				TableItem item = new TableItem(fileTable, SWT.NONE);
				String fn = f.getFileName().toString();
				item.setText(0, fn);
				item.setText(1, extractKind(fn));
				item.setText(2, formatSize(f));
				item.setText(3, formatModified(f));
				listedEntries.add(f);
			}
		};

		Runnable confirmSelection = () -> {
			int fIdx = Math.max(0, filterCombo.getSelectionIndex());
			int[] selIndices = fileTable.getSelectionIndices();
			if (!isSave && selIndices.length == 1 && selIndices[0] < listedEntries.size()
					&& Files.isDirectory(listedEntries.get(selIndices[0]))) {
				currentDir[0] = listedEntries.get(selIndices[0]);
				refreshListing.run();
				return;
			}

			java.util.List<Path> chosenFiles = new ArrayList<>();
			if (isMulti && selIndices.length > 1) {
				for (int idx : selIndices) {
					if (idx >= 0 && idx < listedEntries.size() && !Files.isDirectory(listedEntries.get(idx))) {
						chosenFiles.add(listedEntries.get(idx));
					}
				}
			}
			if (chosenFiles.isEmpty()) {
				String typed = fileNameText.getText().trim();
				if (typed.isEmpty() && selIndices.length > 0 && selIndices[0] < listedEntries.size()) {
					Path p = listedEntries.get(selIndices[0]);
					if (Files.isDirectory(p)) {
						currentDir[0] = p;
						refreshListing.run();
						return;
					}
					chosenFiles.add(p);
				} else if (!typed.isEmpty()) {
					Path candidate = expandHome(typed);
					if (!candidate.isAbsolute()) {
						candidate = currentDir[0].resolve(typed);
					}
					if (Files.isDirectory(candidate)) {
						currentDir[0] = candidate.toAbsolutePath().normalize();
						fileNameText.setText(""); //$NON-NLS-1$
						refreshListing.run();
						return;
					}
					if (isSave) {
						candidate = appendDefaultExtensionIfMissing(candidate,
								effectiveExts[Math.min(fIdx, effectiveExts.length - 1)]);
					} else if (!Files.exists(candidate)) {
						MessageBox warn = new MessageBox(dialog, SWT.ICON_WARNING | SWT.OK);
						warn.setText("File Not Found"); //$NON-NLS-1$
						warn.setMessage("The selected file does not exist:\n" + candidate); //$NON-NLS-1$
						warn.open();
						return;
					}
					chosenFiles.add(candidate.toAbsolutePath().normalize());
				}
			}
			if (chosenFiles.isEmpty()) {
				return;
			}

			Path first = chosenFiles.get(0);
			if (isSave && confirmOverwrite && Files.exists(first)) {
				MessageBox mb = new MessageBox(dialog, SWT.ICON_QUESTION | SWT.YES | SWT.NO);
				mb.setText("Confirm Overwrite"); //$NON-NLS-1$
				mb.setMessage("\"" + first.getFileName() + "\" already exists. Do you want to replace it?"); //$NON-NLS-1$ //$NON-NLS-2$
				if (mb.open() != SWT.YES) {
					return;
				}
			}

			String[] names = new String[chosenFiles.size()];
			for (int i = 0; i < chosenFiles.size(); i++) {
				names[i] = chosenFiles.get(i).getFileName().toString();
			}
			Path parentDir = first.getParent() != null ? first.getParent() : currentDir[0];
			dialogResult[0] = new FileDialogResult(
					first.toAbsolutePath().toString(),
					parentDir.toAbsolutePath().toString(),
					names[0],
					names,
					(filterExtensions != null && filterExtensions.length > 0) ? fIdx : initialFilterIndex);
			dialog.close();
		};

		upBtn.addListener(SWT.Selection, e -> {
			Path p = currentDir[0].getParent();
			if (p != null && Files.isDirectory(p)) {
				currentDir[0] = p;
				refreshListing.run();
			}
		});

		Listener goDirListener = e -> {
			String raw = dirText.getText().trim();
			if (!raw.isEmpty()) {
				Path p = expandHome(raw);
				if (Files.isDirectory(p)) {
					currentDir[0] = p.toAbsolutePath().normalize();
					refreshListing.run();
				}
			}
		};
		goBtn.addListener(SWT.Selection, goDirListener);
		dirText.addListener(SWT.DefaultSelection, goDirListener);

		if (newFolderBtn != null) {
			newFolderBtn.addListener(SWT.Selection, e -> {
				String folderName = promptForFolderName(dialog);
				if (folderName != null && !folderName.isBlank()) {
					try {
						currentDir[0] = Files.createDirectories(currentDir[0].resolve(folderName.trim()));
						refreshListing.run();
					} catch (Exception ignored) {
					}
				}
			});
		}

		placesList.addListener(SWT.Selection, e -> {
			int idx = placesList.getSelectionIndex();
			if (idx >= 0 && idx < placePaths.size() && Files.isDirectory(placePaths.get(idx))) {
				currentDir[0] = placePaths.get(idx);
				refreshListing.run();
			}
		});

		fileTable.addListener(SWT.Selection, e -> {
			int[] indices = fileTable.getSelectionIndices();
			if (indices.length == 1 && indices[0] < listedEntries.size()) {
				Path p = listedEntries.get(indices[0]);
				if (!Files.isDirectory(p)) {
					fileNameText.setText(p.getFileName().toString());
				}
			} else if (indices.length > 1) {
				StringBuilder sb = new StringBuilder();
				for (int idx : indices) {
					if (idx < listedEntries.size() && !Files.isDirectory(listedEntries.get(idx))) {
						if (sb.length() > 0) {
							sb.append(", "); //$NON-NLS-1$
						}
						sb.append(listedEntries.get(idx).getFileName());
					}
				}
				fileNameText.setText(sb.toString());
			}
		});

		fileTable.addListener(SWT.DefaultSelection, e -> {
			int idx = fileTable.getSelectionIndex();
			if (idx >= 0 && idx < listedEntries.size()) {
				Path p = listedEntries.get(idx);
				if (Files.isDirectory(p)) {
					currentDir[0] = p;
					refreshListing.run();
				} else {
					fileNameText.setText(p.getFileName().toString());
					confirmSelection.run();
				}
			}
		});

		filterCombo.addListener(SWT.Selection, e -> refreshListing.run());
		hiddenCheck.addListener(SWT.Selection, e -> refreshListing.run());
		cancelBtn.addListener(SWT.Selection, e -> dialog.close());
		okBtn.addListener(SWT.Selection, e -> confirmSelection.run());
		fileNameText.addListener(SWT.DefaultSelection, e -> confirmSelection.run());

		refreshListing.run();
		dialog.setSize(770, 520);
		centerShell(dialog, parent);
		dialog.open();

		while (!dialog.isDisposed()) {
			if (!display.readAndDispatch()) {
				display.sleep();
			}
		}
		return dialogResult[0];
	}

	// =========================================================================
	// 3. Skija Theme-Aware FontDialog
	// =========================================================================

	static FontDialogResult openFontDialog(Shell parent, String title, FontData initialFontData, RGB initialRgb,
			boolean effectsVisible) {
		Display display = parent != null ? parent.getDisplay() : Display.getCurrent();
		if (display == null) {
			display = Display.getDefault();
		}
		int shellStyle = SWT.DIALOG_TRIM | SWT.RESIZE | SWT.APPLICATION_MODAL;
		Shell dialog = parent != null ? new Shell(parent, shellStyle) : new Shell(display, shellStyle);
		dialog.setText((title != null && !title.isEmpty()) ? title : "Select Font"); //$NON-NLS-1$
		applyDialogThemeSurface(dialog);

		GridLayout rootLayout = new GridLayout(1, false);
		rootLayout.marginWidth = 14;
		rootLayout.marginHeight = 12;
		rootLayout.verticalSpacing = 10;
		dialog.setLayout(rootLayout);

		FontData seed = initialFontData != null ? initialFontData : display.getSystemFont().getFontData()[0];
		final String[] selectedFamily = { seed.getName() };
		final int[] selectedStyle = { seed.getStyle() };
		final int[] selectedHeight = { Math.max(6, seed.getHeight()) };
		final RGB[] selectedRgb = { initialRgb };
		final Font[] previewFontHolder = { null };
		final FontDialogResult[] resultHolder = { null };

		// Search filter
		Text searchText = new Text(dialog, SWT.SINGLE | SWT.BORDER);
		searchText.setMessage("Filter font families..."); //$NON-NLS-1$
		searchText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		// 3-column selector grid: Family | Style | Size
		Composite columns = new Composite(dialog, SWT.NONE);
		columns.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		GridLayout colLayout = new GridLayout(3, false);
		colLayout.marginWidth = 0;
		colLayout.marginHeight = 0;
		colLayout.horizontalSpacing = 10;
		columns.setLayout(colLayout);

		new Label(columns, SWT.NONE).setText("Family:"); //$NON-NLS-1$
		new Label(columns, SWT.NONE).setText("Style:"); //$NON-NLS-1$
		new Label(columns, SWT.NONE).setText("Size:"); //$NON-NLS-1$

		List familyList = new List(columns, SWT.SINGLE | SWT.BORDER | SWT.V_SCROLL);
		GridData famGd = new GridData(SWT.FILL, SWT.FILL, true, true);
		famGd.widthHint = 260;
		famGd.heightHint = 170;
		familyList.setLayoutData(famGd);

		List styleList = new List(columns, SWT.SINGLE | SWT.BORDER);
		GridData styleGd = new GridData(SWT.FILL, SWT.FILL, false, true);
		styleGd.widthHint = 120;
		styleList.setLayoutData(styleGd);
		styleList.setItems("Regular", "Bold", "Italic", "Bold Italic"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$

		int[] presetSizes = { 8, 9, 10, 11, 12, 13, 14, 15, 16, 18, 20, 22, 24, 28, 32, 36, 48, 64 };
		List sizeList = new List(columns, SWT.SINGLE | SWT.BORDER | SWT.V_SCROLL);
		GridData sizeGd = new GridData(SWT.FILL, SWT.FILL, false, true);
		sizeGd.widthHint = 80;
		sizeList.setLayoutData(sizeGd);
		for (int sz : presetSizes) {
			sizeList.add(Integer.toString(sz));
		}

		// Live Skija preview box
		Canvas previewCanvas = new Canvas(dialog, SWT.BORDER | SWT.DOUBLE_BUFFERED);
		GridData prevGd = new GridData(SWT.FILL, SWT.CENTER, true, false);
		prevGd.heightHint = 76;
		previewCanvas.setLayoutData(prevGd);

		final Display dispRef = display;
		Runnable updatePreviewFont = () -> {
			if (previewFontHolder[0] != null && !previewFontHolder[0].isDisposed()) {
				previewFontHolder[0].dispose();
			}
			previewFontHolder[0] = new Font(dispRef,
					new FontData(selectedFamily[0], selectedHeight[0], selectedStyle[0]));
			if (!previewCanvas.isDisposed()) {
				previewCanvas.redraw();
			}
		};

		previewCanvas.addListener(SWT.Paint, e -> Drawing.drawWithGC(previewCanvas, e.gc, gc -> {
			Point sz = previewCanvas.getSize();
			SwtThemeConfiguration theme = dispRef.getActiveTheme();
			Color bg = theme != null
					? theme.getColor(SwtThemeConfiguration.TOKEN_EDITOR_BACKGROUND)
					: dispRef.getSystemColor(SWT.COLOR_LIST_BACKGROUND);
			Color fg = selectedRgb[0] != null
					? new Color(dispRef, selectedRgb[0])
					: (theme != null
							? theme.getColor(SwtThemeConfiguration.TOKEN_EDITOR_FOREGROUND)
							: dispRef.getSystemColor(SWT.COLOR_LIST_FOREGROUND));
			gc.setBackground(bg);
			gc.fillRectangle(0, 0, sz.x, sz.y);
			if (previewFontHolder[0] != null && !previewFontHolder[0].isDisposed()) {
				gc.setFont(previewFontHolder[0]);
			}
			gc.setForeground(fg);
			String sample = "AaBbYyZz 0123456789 — " + selectedFamily[0] + " (" + selectedHeight[0] + "pt)"; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			int th = gc.getFontMetrics().getHeight();
			gc.drawText(sample, 12, Math.max(4, (sz.y - th) / 2), true);
		}));

		// Deduplicated sorted system font families
		Set<String> allFamilies = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		for (FontData fd : display.getFontList(null, true)) {
			if (fd.getName() != null && !fd.getName().isBlank() && !fd.getName().startsWith(".")) { //$NON-NLS-1$
				allFamilies.add(fd.getName());
			}
		}
		if (selectedFamily[0] != null && !selectedFamily[0].isBlank()) {
			allFamilies.add(selectedFamily[0]);
		}

		Runnable populateFamilies = () -> {
			String filter = searchText.getText().trim().toLowerCase();
			familyList.removeAll();
			int matchIdx = -1;
			int i = 0;
			for (String fam : allFamilies) {
				if (filter.isEmpty() || fam.toLowerCase().contains(filter)) {
					familyList.add(fam);
					if (fam.equalsIgnoreCase(selectedFamily[0])) {
						matchIdx = i;
					}
					i++;
				}
			}
			if (matchIdx >= 0) {
				familyList.setSelection(matchIdx);
				familyList.showSelection();
			}
		};

		int initialStyleIdx = switch (selectedStyle[0] & (SWT.BOLD | SWT.ITALIC)) {
		case SWT.BOLD -> 1;
		case SWT.ITALIC -> 2;
		case SWT.BOLD | SWT.ITALIC -> 3;
		default -> 0;
		};
		styleList.setSelection(initialStyleIdx);

		for (int i = 0; i < presetSizes.length; i++) {
			if (presetSizes[i] >= selectedHeight[0]) {
				sizeList.setSelection(i);
				break;
			}
		}

		searchText.addListener(SWT.Modify, e -> populateFamilies.run());
		familyList.addListener(SWT.Selection, e -> {
			int idx = familyList.getSelectionIndex();
			if (idx >= 0) {
				selectedFamily[0] = familyList.getItem(idx);
				updatePreviewFont.run();
			}
		});
		styleList.addListener(SWT.Selection, e -> {
			selectedStyle[0] = switch (styleList.getSelectionIndex()) {
			case 1 -> SWT.BOLD;
			case 2 -> SWT.ITALIC;
			case 3 -> SWT.BOLD | SWT.ITALIC;
			default -> SWT.NORMAL;
			};
			updatePreviewFont.run();
		});
		sizeList.addListener(SWT.Selection, e -> {
			int idx = sizeList.getSelectionIndex();
			if (idx >= 0 && idx < presetSizes.length) {
				selectedHeight[0] = presetSizes[idx];
				updatePreviewFont.run();
			}
		});

		// Footer with optional Color button + Cancel / OK
		Composite footer = new Composite(dialog, SWT.NONE);
		footer.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		GridLayout footerLayout = new GridLayout(effectsVisible ? 3 : 2, false);
		footerLayout.marginWidth = 0;
		footerLayout.marginHeight = 0;
		footerLayout.horizontalSpacing = 8;
		footer.setLayout(footerLayout);

		if (effectsVisible) {
			Button colorBtn = new Button(footer, SWT.PUSH);
			colorBtn.setText("Text Color..."); //$NON-NLS-1$
			colorBtn.setLayoutData(new GridData(SWT.LEFT, SWT.CENTER, true, false));
			colorBtn.addListener(SWT.Selection, e -> {
				ColorDialog cd = new ColorDialog(dialog);
				if (selectedRgb[0] != null) {
					cd.setRGB(selectedRgb[0]);
				}
				RGB picked = cd.open();
				if (picked != null) {
					selectedRgb[0] = picked;
					previewCanvas.redraw();
				}
			});
		}

		Button cancelBtn = new Button(footer, SWT.PUSH);
		cancelBtn.setText("Cancel"); //$NON-NLS-1$
		GridData cancelGd = new GridData(SWT.RIGHT, SWT.CENTER, !effectsVisible, false);
		cancelGd.widthHint = 96;
		cancelBtn.setLayoutData(cancelGd);

		Button okBtn = new Button(footer, SWT.PUSH);
		okBtn.setText("Select Font"); //$NON-NLS-1$
		GridData okGd = new GridData(SWT.RIGHT, SWT.CENTER, false, false);
		okGd.widthHint = 114;
		okBtn.setLayoutData(okGd);
		dialog.setDefaultButton(okBtn);

		cancelBtn.addListener(SWT.Selection, e -> dialog.close());
		okBtn.addListener(SWT.Selection, e -> {
			resultHolder[0] = new FontDialogResult(
					new FontData(selectedFamily[0], selectedHeight[0], selectedStyle[0]),
					selectedRgb[0]);
			dialog.close();
		});
		dialog.addListener(SWT.Dispose, e -> {
			if (previewFontHolder[0] != null && !previewFontHolder[0].isDisposed()) {
				previewFontHolder[0].dispose();
			}
		});

		populateFamilies.run();
		updatePreviewFont.run();
		dialog.setSize(620, 460);
		centerShell(dialog, parent);
		dialog.open();

		while (!dialog.isDisposed()) {
			if (!display.readAndDispatch()) {
				display.sleep();
			}
		}
		return resultHolder[0];
	}

	// =========================================================================
	// Shared Helpers
	// =========================================================================

	private static void applyDialogThemeSurface(Shell shell) {
		SwtThemeConfiguration theme = shell.getDisplay().getActiveTheme();
		if (theme != null) {
			shell.setBackground(theme.getColor(SwtThemeConfiguration.TOKEN_VIEW_BACKGROUND));
			shell.setForeground(theme.getColor(SwtThemeConfiguration.TOKEN_VIEW_FOREGROUND));
		}
	}

	private static void centerShell(Shell dialog, Shell parent) {
		Rectangle bounds = (parent != null && !parent.isDisposed() && parent.isVisible())
				? parent.getBounds()
				: dialog.getMonitor().getClientArea();
		Point size = dialog.getSize();
		int x = Math.max(bounds.x, bounds.x + (bounds.width - size.x) / 2);
		int y = Math.max(bounds.y, bounds.y + (bounds.height - size.y) / 2);
		dialog.setLocation(x, y);
	}

	private static Path resolveStartDirectory(String filterPath) {
		if (filterPath != null && !filterPath.isBlank()) {
			Path candidate = expandHome(filterPath.trim());
			if (Files.isDirectory(candidate)) {
				return candidate.toAbsolutePath().normalize();
			}
			if (candidate.getParent() != null && Files.isDirectory(candidate.getParent())) {
				return candidate.getParent().toAbsolutePath().normalize();
			}
		}
		String home = System.getProperty("user.home"); //$NON-NLS-1$
		if (home != null && !home.isBlank()) {
			Path hp = Path.of(home);
			if (Files.isDirectory(hp)) {
				return hp.toAbsolutePath().normalize();
			}
		}
		return Path.of(".").toAbsolutePath().normalize(); //$NON-NLS-1$
	}

	private static Path expandHome(String rawPath) {
		if (rawPath.startsWith("~")) { //$NON-NLS-1$
			String home = System.getProperty("user.home", ""); //$NON-NLS-1$ //$NON-NLS-2$
			if (rawPath.equals("~")) { //$NON-NLS-1$
				return Path.of(home);
			}
			if (rawPath.startsWith("~/") || rawPath.startsWith("~\\")) { //$NON-NLS-1$ //$NON-NLS-2$
				return Path.of(home, rawPath.substring(2));
			}
		}
		return Path.of(rawPath);
	}

	private static Map<String, Path> buildQuickPlaces() {
		Map<String, Path> places = new LinkedHashMap<>();
		String homeStr = System.getProperty("user.home"); //$NON-NLS-1$
		if (homeStr != null && !homeStr.isBlank()) {
			Path home = Path.of(homeStr);
			if (Files.isDirectory(home)) {
				places.put("Home", home); //$NON-NLS-1$
				for (String sub : new String[] { "Desktop", "Documents", "Downloads", "workspace" }) { //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
					Path p = home.resolve(sub);
					if (Files.isDirectory(p)) {
						places.put(Character.toUpperCase(sub.charAt(0)) + sub.substring(1), p);
					}
				}
			}
		}
		Path root = Path.of("/"); //$NON-NLS-1$
		if (Files.isDirectory(root)) {
			places.put("Computer (/)", root); //$NON-NLS-1$
		}
		return places;
	}

	private static String promptForFolderName(Shell owner) {
		Shell prompt = new Shell(owner, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL);
		prompt.setText("New Folder"); //$NON-NLS-1$
		applyDialogThemeSurface(prompt);
		GridLayout gl = new GridLayout(2, false);
		gl.marginWidth = 14;
		gl.marginHeight = 12;
		gl.verticalSpacing = 10;
		prompt.setLayout(gl);

		Label lbl = new Label(prompt, SWT.NONE);
		lbl.setText("Folder name:"); //$NON-NLS-1$
		lbl.setLayoutData(new GridData(SWT.LEFT, SWT.CENTER, false, false, 2, 1));

		Text input = new Text(prompt, SWT.SINGLE | SWT.BORDER);
		input.setText("NewFolder"); //$NON-NLS-1$
		input.selectAll();
		GridData inputGd = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
		inputGd.widthHint = 280;
		input.setLayoutData(inputGd);

		Button cancel = new Button(prompt, SWT.PUSH);
		cancel.setText("Cancel"); //$NON-NLS-1$
		cancel.setLayoutData(new GridData(SWT.RIGHT, SWT.CENTER, true, false));

		Button create = new Button(prompt, SWT.PUSH);
		create.setText("Create"); //$NON-NLS-1$
		create.setLayoutData(new GridData(SWT.RIGHT, SWT.CENTER, false, false));
		prompt.setDefaultButton(create);

		final String[] name = { null };
		cancel.addListener(SWT.Selection, e -> prompt.close());
		create.addListener(SWT.Selection, e -> {
			name[0] = input.getText().trim();
			prompt.close();
		});

		prompt.pack();
		centerShell(prompt, owner);
		prompt.open();
		Display d = prompt.getDisplay();
		while (!prompt.isDisposed()) {
			if (!d.readAndDispatch()) {
				d.sleep();
			}
		}
		return name[0];
	}

	private static boolean matchesExtensionFilter(String fileName, String patternSpec) {
		if (patternSpec == null || patternSpec.isBlank() || "*".equals(patternSpec) || "*.*".equals(patternSpec)) { //$NON-NLS-1$ //$NON-NLS-2$
			return true;
		}
		String lower = fileName.toLowerCase();
		for (String rawToken : patternSpec.split(";")) { //$NON-NLS-1$
			String tok = rawToken.trim().toLowerCase();
			if (tok.isEmpty() || "*".equals(tok) || "*.*".equals(tok)) { //$NON-NLS-1$ //$NON-NLS-2$
				return true;
			}
			if (tok.startsWith("*.")) { //$NON-NLS-1$
				if (lower.endsWith(tok.substring(1))) {
					return true;
				}
			} else if (lower.endsWith(tok)) {
				return true;
			}
		}
		return false;
	}

	private static Path appendDefaultExtensionIfMissing(Path path, String patternSpec) {
		String fn = path.getFileName() != null ? path.getFileName().toString() : ""; //$NON-NLS-1$
		if (fn.contains(".") || patternSpec == null) { //$NON-NLS-1$
			return path;
		}
		for (String rawToken : patternSpec.split(";")) { //$NON-NLS-1$
			String tok = rawToken.trim();
			if (tok.startsWith("*.") && !tok.equals("*.*") && !tok.contains("*".substring(0, 0) + "?")) { //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				String ext = tok.substring(1);
				if (!ext.contains("*")) { //$NON-NLS-1$
					return path.resolveSibling(fn + ext);
				}
			}
		}
		return path;
	}

	private static String extractKind(String fileName) {
		int dot = fileName.lastIndexOf('.');
		if (dot > 0 && dot < fileName.length() - 1) {
			return fileName.substring(dot + 1).toUpperCase() + " File"; //$NON-NLS-1$
		}
		return "File"; //$NON-NLS-1$
	}

	private static String formatSize(Path file) {
		try {
			long bytes = Files.size(file);
			if (bytes < 1024) {
				return bytes + " B"; //$NON-NLS-1$
			}
			if (bytes < 1024 * 1024) {
				return (bytes / 1024) + " KB"; //$NON-NLS-1$
			}
			return String.format("%.1f MB", bytes / (1024.0 * 1024.0)); //$NON-NLS-1$
		} catch (IOException e) {
			return "--"; //$NON-NLS-1$
		}
	}

	private static String formatModified(Path path) {
		try {
			FileTime ft = Files.getLastModifiedTime(path);
			return DATE_FMT.format(ft.toInstant());
		} catch (IOException e) {
			return ""; //$NON-NLS-1$
		}
	}
}
