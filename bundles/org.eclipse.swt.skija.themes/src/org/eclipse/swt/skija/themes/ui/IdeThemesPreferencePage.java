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
package org.eclipse.swt.skija.themes.ui;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.preference.PreferencePage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.skija.themes.IdeThemeManager;
import org.eclipse.swt.theme.IdeThemes;
import org.eclipse.swt.theme.IdeWidgetStyle;
import org.eclipse.swt.theme.SwtThemeConfiguration;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPreferencePage;

/**
 * Interactive preference page under
 * {@code General -> Appearance -> IDE Themes & Styles (Skija)}.
 * <p>
 * Allows live zero-restart switching across all 28 built-in vendor-agnostic IDE
 * themes and 7 Skija widget visual styles, importing/exporting custom
 * {@code .idetheme.properties} files, and toggling Skija custom widget rendering.
 * </p>
 */
public class IdeThemesPreferencePage extends PreferencePage implements IWorkbenchPreferencePage {

	public static final String PAGE_ID = "org.eclipse.swt.skija.themes.preferencePage"; //$NON-NLS-1$
	private static final String ALL_CATEGORIES = "All Categories"; //$NON-NLS-1$

	private final List<SwtThemeConfiguration> filteredThemes = new ArrayList<>();
	private final List<String> categories = new ArrayList<>();
	private Combo categoryCombo;
	private Combo themeCombo;
	private Combo styleCombo;
	private Label descriptionLabel;
	private Canvas previewCanvas;
	private Button skijaCheckbox;

	public IdeThemesPreferencePage() {
		setDescription("Configure vendor-agnostic runtime IDE color themes and Skija widget visual styles for SWT, JFace, and Eclipse Workbench (applies live without restart)."); //$NON-NLS-1$
	}

	@Override
	public void init(IWorkbench workbench) {
		// Managed via IdeThemeManager
	}

	@Override
	protected Control createContents(Composite parent) {
		Composite root = new Composite(parent, SWT.NONE);
		root.setLayout(new GridLayout(2, false));
		root.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

		Label catLabel = new Label(root, SWT.NONE);
		catLabel.setText("Theme category:"); //$NON-NLS-1$

		categoryCombo = new Combo(root, SWT.DROP_DOWN | SWT.READ_ONLY);
		categoryCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		Label comboLabel = new Label(root, SWT.NONE);
		comboLabel.setText("IDE color theme:"); //$NON-NLS-1$

		themeCombo = new Combo(root, SWT.DROP_DOWN | SWT.READ_ONLY);
		themeCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

		Label styleLabel = new Label(root, SWT.NONE);
		styleLabel.setText("Widget visual style:"); //$NON-NLS-1$

		styleCombo = new Combo(root, SWT.DROP_DOWN | SWT.READ_ONLY);
		styleCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		IdeWidgetStyle[] styles = IdeWidgetStyle.values();
		String[] styleLabels = new String[styles.length];
		int activeStyleIdx = 0;
		IdeWidgetStyle currentStyle = IdeThemeManager.getInstance().getWidgetStyleOverride();
		for (int i = 0; i < styles.length; i++) {
			styleLabels[i] = styles[i].getLabel() + " — " + styles[i].getDescription(); //$NON-NLS-1$
			if (styles[i] == currentStyle) {
				activeStyleIdx = i;
			}
		}
		styleCombo.setItems(styleLabels);
		styleCombo.select(activeStyleIdx);

		descriptionLabel = new Label(root, SWT.WRAP);
		GridData descGd = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
		descGd.widthHint = 440;
		descriptionLabel.setLayoutData(descGd);

		skijaCheckbox = new Button(root, SWT.CHECK);
		skijaCheckbox.setText("Enable Skija custom-drawn SWT widgets (SWT.USE_SKIJA)"); //$NON-NLS-1$
		skijaCheckbox.setSelection(IdeThemeManager.getInstance().isSkijaEnabled());
		skijaCheckbox.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

		Group previewGroup = new Group(root, SWT.NONE);
		previewGroup.setText("IDE Workbench, Widget Style & Editor Live Preview"); //$NON-NLS-1$
		previewGroup.setLayout(new GridLayout(1, false));
		GridData previewGroupGd = new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1);
		previewGroupGd.minimumHeight = 205;
		previewGroup.setLayoutData(previewGroupGd);

		previewCanvas = new Canvas(previewGroup, SWT.DOUBLE_BUFFERED);
		GridData canvasGd = new GridData(SWT.FILL, SWT.FILL, true, true);
		canvasGd.minimumHeight = 180;
		previewCanvas.setLayoutData(canvasGd);
		previewCanvas.addPaintListener(e -> paintPreview(e.gc, previewCanvas.getClientArea()));

		Composite ioBar = new Composite(root, SWT.NONE);
		GridLayout ioLayout = new GridLayout(3, false);
		ioLayout.marginWidth = 0;
		ioBar.setLayout(ioLayout);
		ioBar.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

		Button applyLiveBtn = new Button(ioBar, SWT.PUSH);
		applyLiveBtn.setText("Preview Live Now"); //$NON-NLS-1$
		applyLiveBtn.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> applySelected(false)));

		Button importBtn = new Button(ioBar, SWT.PUSH);
		importBtn.setText("Import Theme (.properties)..."); //$NON-NLS-1$
		importBtn.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> importThemeFile()));

		Button exportBtn = new Button(ioBar, SWT.PUSH);
		exportBtn.setText("Export Theme..."); //$NON-NLS-1$
		exportBtn.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> exportThemeFile()));

		populateCategories();
		reloadThemesList(IdeThemeManager.getInstance().getActiveTheme());

		categoryCombo.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> reloadThemesList(getSelectedTheme())));
		themeCombo.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> updateDescriptionAndPreview()));
		styleCombo.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> updateDescriptionAndPreview()));

		return root;
	}

	private void populateCategories() {
		categories.clear();
		categories.add(ALL_CATEGORIES);
		Set<String> seen = new LinkedHashSet<>();
		for (SwtThemeConfiguration t : IdeThemeManager.getInstance().getAvailableThemes()) {
			if (t.getCategory() != null && !t.getCategory().isBlank()) {
				seen.add(t.getCategory());
			}
		}
		categories.addAll(seen);
		categoryCombo.setItems(categories.toArray(String[]::new));
		categoryCombo.select(0);
	}

	private void reloadThemesList(SwtThemeConfiguration selected) {
		String chosenCat = categoryCombo.getSelectionIndex() >= 0
				? categories.get(categoryCombo.getSelectionIndex())
				: ALL_CATEGORIES;
		filteredThemes.clear();
		for (SwtThemeConfiguration t : IdeThemeManager.getInstance().getAvailableThemes()) {
			if (ALL_CATEGORIES.equals(chosenCat) || chosenCat.equals(t.getCategory())) {
				filteredThemes.add(t);
			}
		}
		String[] labels = filteredThemes.stream()
				.map(t -> t.getName() + "  (" + t.getCategory() + ")") //$NON-NLS-1$ //$NON-NLS-2$
				.toArray(String[]::new);
		themeCombo.setItems(labels);
		int idx = 0;
		if (selected != null) {
			for (int i = 0; i < filteredThemes.size(); i++) {
				if (filteredThemes.get(i).getId().equals(selected.getId())) {
					idx = i;
					break;
				}
			}
		}
		if (!filteredThemes.isEmpty()) {
			themeCombo.select(idx);
		}
		updateDescriptionAndPreview();
	}

	private SwtThemeConfiguration getSelectedTheme() {
		int idx = themeCombo.getSelectionIndex();
		if (idx >= 0 && idx < filteredThemes.size()) {
			return filteredThemes.get(idx);
		}
		return IdeThemes.IDE_DARK;
	}

	private IdeWidgetStyle getSelectedWidgetStyle() {
		int idx = styleCombo.getSelectionIndex();
		IdeWidgetStyle[] values = IdeWidgetStyle.values();
		if (idx >= 0 && idx < values.length) {
			return values[idx];
		}
		return IdeWidgetStyle.THEME_DEFAULT;
	}

	private IdeWidgetStyle resolvePreviewStyle(SwtThemeConfiguration theme) {
		IdeWidgetStyle chosen = getSelectedWidgetStyle();
		return chosen != IdeWidgetStyle.THEME_DEFAULT ? chosen : theme.getWidgetStyle();
	}

	private void updateDescriptionAndPreview() {
		SwtThemeConfiguration sel = getSelectedTheme();
		IdeWidgetStyle effStyle = resolvePreviewStyle(sel);
		descriptionLabel.setText(sel.getDescription() + "  [ID: " + sel.getId() //$NON-NLS-1$
				+ " | Style: " + effStyle.getLabel() + "]"); //$NON-NLS-1$ //$NON-NLS-2$
		previewCanvas.redraw();
	}

	private void paintPreview(GC gc, Rectangle area) {
		if (area.width <= 10 || area.height <= 10) {
			return;
		}
		SwtThemeConfiguration t = getSelectedTheme();
		IdeWidgetStyle s = resolvePreviewStyle(t);
		gc.setAntialias(SWT.ON);

		// 1. Outer IDE Shell Frame
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_SHELL_BACKGROUND));
		gc.fillRectangle(area);

		int statusH = 22;
		int tabBarH = 26;
		int leftPaneW = Math.max(115, area.width / 3);

		// 2. Active & Inactive Tab Strip
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_TAB_INACTIVE_BACKGROUND));
		gc.fillRectangle(8, 8, area.width - 16, tabBarH);

		int activeTabX = 8 + leftPaneW + 6;
		int activeTabW = Math.min(160, area.width - activeTabX - 16);
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND));
		gc.fillRectangle(activeTabX, 8, activeTabW, tabBarH);
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_ACCENT));
		int barH = Math.max(2, s.getTabAccentHeight());
		int barY = s.isTabAccentOnBottom() ? (8 + tabBarH - barH) : 8;
		gc.fillRectangle(activeTabX, barY, activeTabW, barH);
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_FOREGROUND));
		gc.drawText("SimulatorEngine.java", activeTabX + 10, 13, true); //$NON-NLS-1$

		// 3. Left Tool Window (Explorer + Styled Selection Pill)
		int bodyY = 8 + tabBarH;
		int bodyH = Math.max(50, area.height - bodyY - statusH - 8);
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_VIEW_HEADER_ACTIVE_BACKGROUND));
		gc.fillRectangle(8, 8, leftPaneW, tabBarH);
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_VIEW_HEADER_ACTIVE_FOREGROUND));
		gc.drawText("Model Explorer", 16, 13, true); //$NON-NLS-1$

		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_VIEW_BACKGROUND));
		gc.fillRectangle(8, bodyY, leftPaneW, bodyH);

		int selArc = s.getSelectionRadius() * 2;
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_TABLE_SELECTION_BACKGROUND));
		if (selArc > 0) {
			gc.fillRoundRectangle(11, bodyY + 8, leftPaneW - 6, 20, selArc, selArc);
		} else {
			gc.fillRectangle(11, bodyY + 8, leftPaneW - 6, 20);
		}
		if (s.hasSelectionLeftStripe()) {
			gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_ACCENT));
			gc.fillRectangle(11, bodyY + 9, 3, 18);
		}
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND));
		gc.drawText("v AvionicsModel.uml", 18, bodyY + 10, true); //$NON-NLS-1$
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_VIEW_FOREGROUND));
		gc.drawText("  > FlightControl", 18, bodyY + 32, true); //$NON-NLS-1$

		// Preview Button inside Explorer pane showing active button style
		int btnY = bodyY + Math.min(58, Math.max(36, bodyH - 28));
		int btnW = Math.min(leftPaneW - 16, 98);
		int btnH = 22;
		int btnArc = s.isPillButtons() ? btnH : s.getButtonRadius() * 2;
		gc.setBackground(t.getColor("button.background")); //$NON-NLS-1$
		if (btnArc > 0) {
			gc.fillRoundRectangle(14, btnY, btnW, btnH, btnArc, btnArc);
		} else {
			gc.fillRectangle(14, btnY, btnW, btnH);
		}
		int prevLw = gc.getLineWidth();
		gc.setLineWidth(s.getBorderWidth());
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_ACCENT));
		if (btnArc > 0) {
			gc.drawRoundRectangle(14, btnY, btnW - 1, btnH - 1, btnArc, btnArc);
		} else {
			gc.drawRectangle(14, btnY, btnW - 1, btnH - 1);
		}
		gc.setLineWidth(prevLw);
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_VIEW_FOREGROUND));
		gc.drawText("Run Build", 24, btnY + 3, true); //$NON-NLS-1$

		// 4. Editor Surface
		int editorX = 8 + leftPaneW + 6;
		int editorW = Math.max(40, area.width - editorX - 8);
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_EDITOR_BACKGROUND));
		gc.fillRectangle(editorX, bodyY, editorW, bodyH);

		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_EDITOR_CURRENT_LINE));
		gc.fillRectangle(editorX + 2, bodyY + 28, editorW - 4, 20);

		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_EDITOR_LINE_NUMBER));
		gc.drawText("01", editorX + 8, bodyY + 8, true); //$NON-NLS-1$
		gc.drawText("02", editorX + 8, bodyY + 30, true); //$NON-NLS-1$
		gc.drawText("03", editorX + 8, bodyY + 52, true); //$NON-NLS-1$

		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_ACCENT));
		gc.drawText("public class", editorX + 34, bodyY + 8, true); //$NON-NLS-1$
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_EDITOR_FOREGROUND));
		gc.drawText("SimulatorEngine {", editorX + 115, bodyY + 8, true); //$NON-NLS-1$

		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_EDITOR_SELECTION_BACKGROUND));
		gc.fillRectangle(editorX + 46, bodyY + 30, Math.min(160, Math.max(20, editorW - 56)), 17);
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_EDITOR_SELECTION_FOREGROUND));
		gc.drawText("IdeThemeManager.apply()", editorX + 50, bodyY + 30, true); //$NON-NLS-1$

		// 5. Borders
		Color border = t.getColor(SwtThemeConfiguration.TOKEN_BORDER);
		gc.setForeground(border);
		gc.drawRectangle(8, 8, leftPaneW, tabBarH + bodyH);
		gc.drawRectangle(editorX, bodyY, editorW - 1, bodyH);

		// 6. Status Bar
		int statusY = area.height - statusH - 4;
		gc.setBackground(t.getColor(SwtThemeConfiguration.TOKEN_STATUSBAR_BACKGROUND));
		gc.fillRectangle(8, statusY, area.width - 16, statusH);
		gc.setForeground(t.getColor(SwtThemeConfiguration.TOKEN_STATUSBAR_FOREGROUND));
		gc.drawText("Ready  |  Skija Active  |  " + t.getName() + "  |  " + s.getLabel(), 16, statusY + 3, true); //$NON-NLS-1$ //$NON-NLS-2$
	}

	private void importThemeFile() {
		FileDialog dlg = new FileDialog(getShell(), SWT.OPEN);
		dlg.setText("Import IDE Theme (.properties)"); //$NON-NLS-1$
		dlg.setFilterExtensions(new String[] { "*.properties", "*.*" }); //$NON-NLS-1$ //$NON-NLS-2$
		String chosen = dlg.open();
		if (chosen == null) {
			return;
		}
		try {
			SwtThemeConfiguration imported = IdeThemeManager.getInstance()
					.importCustomTheme(Path.of(chosen), true);
			populateCategories();
			reloadThemesList(imported);
		} catch (IOException ex) {
			MessageDialog.openError(getShell(), "Import Failed", ex.getMessage()); //$NON-NLS-1$
		}
	}

	private void exportThemeFile() {
		SwtThemeConfiguration sel = getSelectedTheme();
		FileDialog dlg = new FileDialog(getShell(), SWT.SAVE);
		dlg.setText("Export IDE Theme (.properties)"); //$NON-NLS-1$
		dlg.setFileName(sel.getId() + ".idetheme.properties"); //$NON-NLS-1$
		dlg.setFilterExtensions(new String[] { "*.properties" }); //$NON-NLS-1$
		String chosen = dlg.open();
		if (chosen == null) {
			return;
		}
		try {
			IdeThemeManager.getInstance().exportTheme(sel, Path.of(chosen));
		} catch (IOException ex) {
			MessageDialog.openError(getShell(), "Export Failed", ex.getMessage()); //$NON-NLS-1$
		}
	}

	private void applySelected(boolean persist) {
		IdeThemeManager mgr = IdeThemeManager.getInstance();
		mgr.setSkijaEnabled(skijaCheckbox.getSelection(), persist);
		mgr.setWidgetStyleOverride(getSelectedWidgetStyle(), persist);
		mgr.applyTheme(getSelectedTheme(), persist);
	}

	@Override
	protected void performApply() {
		applySelected(true);
	}

	@Override
	public boolean performOk() {
		applySelected(true);
		return true;
	}

	@Override
	protected void performDefaults() {
		skijaCheckbox.setSelection(true);
		categoryCombo.select(0);
		styleCombo.select(0);
		reloadThemesList(IdeThemes.IDE_DARK);
		super.performDefaults();
	}
}
