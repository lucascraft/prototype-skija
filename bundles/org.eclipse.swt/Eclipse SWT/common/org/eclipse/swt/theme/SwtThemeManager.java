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
package org.eclipse.swt.theme;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.Widget;

/**
 * Vendor-agnostic runtime IDE theme &amp; widget style registry and synchronization
 * coordinator for Skija-backed SWT.
 * <p>
 * Manages registered {@link SwtThemeConfiguration}s (including all 28 built-in IDE
 * themes and any custom runtime-loaded themes) plus runtime-switchable
 * {@link IdeWidgetStyle} presets, applying them dynamically to live {@link Display}s
 * and open {@link Shell} hierarchies without restarting the application.
 * </p>
 */
public final class SwtThemeManager {

	public static final String SYSPROP_SWT_THEME = "swt.theme"; //$NON-NLS-1$
	public static final String SYSPROP_IDE_THEME = "eclipse.ide.theme"; //$NON-NLS-1$
	public static final String SYSPROP_WIDGET_STYLE = "swt.widget.style"; //$NON-NLS-1$
	public static final String SYSPROP_USER_CONFIG_PATH = "swt.theme.user.config"; //$NON-NLS-1$
	public static final String SYSPROP_IGNORE_USER_CONFIG = "swt.theme.ignore.user.config"; //$NON-NLS-1$

	private static final String USER_PROP_THEME_ID = "activeIdeThemeId"; //$NON-NLS-1$
	private static final String USER_PROP_WIDGET_STYLE_ID = "activeIdeWidgetStyleId"; //$NON-NLS-1$
	private static final String USER_PROP_USE_SKIJA = "useSkijaRenderer"; //$NON-NLS-1$
	private static final String USER_PROP_CUSTOM_THEME_FILE = "customThemeFile"; //$NON-NLS-1$

	private static final Map<String, SwtThemeConfiguration> REGISTRY_BY_ID = Collections
			.synchronizedMap(new LinkedHashMap<>());
	private static final Map<String, SwtThemeConfiguration> REGISTRY_BY_E4_ID = Collections
			.synchronizedMap(new LinkedHashMap<>());
	private static final List<SwtThemeChangeListener> LISTENERS = new CopyOnWriteArrayList<>();

	private static volatile IdeWidgetStyle widgetStyleOverride = IdeWidgetStyle.THEME_DEFAULT;

	static {
		for (SwtThemeConfiguration theme : IdeThemes.getAllThemes()) {
			registerTheme(theme);
		}
		// Standard Eclipse e4 dark / light fallback mappings
		REGISTRY_BY_E4_ID.put("org.eclipse.e4.ui.css.theme.e4_dark", IdeThemes.IDE_DARK); //$NON-NLS-1$
		REGISTRY_BY_E4_ID.put("org.eclipse.e4.ui.css.theme.e4_default", IdeThemes.IDE_LIGHT); //$NON-NLS-1$

		Properties userProps = loadUserStartupProperties();
		String savedCustomFile = userProps.getProperty(USER_PROP_CUSTOM_THEME_FILE);
		if (savedCustomFile != null && !savedCustomFile.isBlank()) {
			try {
				Path p = Path.of(savedCustomFile.trim());
				if (Files.isRegularFile(p)) {
					loadAndRegisterTheme(p);
				}
			} catch (Exception ignored) {
			}
		}

		String configuredStyle = System.getProperty(SYSPROP_WIDGET_STYLE);
		if (configuredStyle != null && !configuredStyle.isBlank()) {
			widgetStyleOverride = IdeWidgetStyle.fromId(configuredStyle);
		} else {
			String savedStyle = userProps.getProperty(USER_PROP_WIDGET_STYLE_ID);
			if (savedStyle != null && !savedStyle.isBlank()) {
				widgetStyleOverride = IdeWidgetStyle.fromId(savedStyle);
			}
		}

		String savedUseSkija = userProps.getProperty(USER_PROP_USE_SKIJA);
		if (savedUseSkija != null && !savedUseSkija.isBlank() && System.getProperty("swt.skija") == null) { //$NON-NLS-1$
			SWT.USE_SKIJA = Boolean.parseBoolean(savedUseSkija.trim());
		}

		String customThemeFile = System.getProperty("swt.theme.file"); //$NON-NLS-1$
		if (customThemeFile != null && !customThemeFile.isBlank()) {
			try {
				loadAndRegisterTheme(Path.of(customThemeFile));
			} catch (IOException e) {
				// ignore invalid external path at bootstrap
			}
		}
	}

	private SwtThemeManager() {
	}

	public static void registerTheme(SwtThemeConfiguration theme) {
		if (theme == null) {
			SWT.error(SWT.ERROR_NULL_ARGUMENT);
		}
		REGISTRY_BY_ID.put(theme.getId(), theme);
		REGISTRY_BY_E4_ID.put(theme.getE4ThemeId(), theme);
	}

	public static SwtThemeConfiguration loadAndRegisterTheme(InputStream in) throws IOException {
		SwtThemeConfiguration theme = SwtThemeConfiguration.load(in);
		registerTheme(theme);
		return theme;
	}

	public static SwtThemeConfiguration loadAndRegisterTheme(Path path) throws IOException {
		try (InputStream in = Files.newInputStream(path)) {
			return loadAndRegisterTheme(in);
		}
	}

	public static Collection<SwtThemeConfiguration> getRegisteredThemes() {
		synchronized (REGISTRY_BY_ID) {
			return Collections.unmodifiableList(new ArrayList<>(REGISTRY_BY_ID.values()));
		}
	}

	public static Map<String, List<SwtThemeConfiguration>> getRegisteredThemesByCategory() {
		Map<String, List<SwtThemeConfiguration>> grouped = new LinkedHashMap<>();
		for (SwtThemeConfiguration theme : getRegisteredThemes()) {
			String cat = (theme.getCategory() != null && !theme.getCategory().isBlank())
					? theme.getCategory()
					: "General IDE Themes"; //$NON-NLS-1$
			grouped.computeIfAbsent(cat, k -> new ArrayList<>()).add(theme);
		}
		return grouped;
	}

	public static SwtThemeConfiguration getTheme(String idOrE4Id) {
		if (idOrE4Id == null || idOrE4Id.isBlank()) {
			return null;
		}
		String key = idOrE4Id.trim();
		SwtThemeConfiguration found = REGISTRY_BY_ID.get(key);
		if (found != null) {
			return found;
		}
		found = REGISTRY_BY_E4_ID.get(key);
		if (found != null) {
			return found;
		}
		if (key.startsWith(SwtThemeConfiguration.E4_THEME_PREFIX)) {
			String shortId = key.substring(SwtThemeConfiguration.E4_THEME_PREFIX.length());
			return REGISTRY_BY_ID.get(shortId);
		}
		return null;
	}

	public static IdeWidgetStyle getWidgetStyleOverride() {
		return widgetStyleOverride;
	}

	/**
	 * Applies an {@link IdeWidgetStyle} override live at runtime across all open
	 * shells and Skija custom-drawn controls without restarting.
	 */
	public static void setWidgetStyleOverride(Display display, IdeWidgetStyle style) {
		widgetStyleOverride = style != null ? style : IdeWidgetStyle.THEME_DEFAULT;
		if (display != null && !display.isDisposed()) {
			Runnable repaint = () -> {
				if (display.isDisposed()) {
					return;
				}
				SwtThemeConfiguration active = display.getActiveTheme();
				for (Shell shell : display.getShells()) {
					if (shell != null && !shell.isDisposed()) {
						if (active != null) {
							refreshControlTree(shell, active, active);
						}
						shell.layout(true, true);
						shell.redraw();
					}
				}
				display.fireSettingsChanged();
				if (active != null) {
					for (SwtThemeChangeListener listener : LISTENERS) {
						try {
							listener.themeChanged(active, active);
						} catch (RuntimeException ex) {
							ex.printStackTrace();
						}
					}
				}
			};
			if (Thread.currentThread() == display.getThread()) {
				repaint.run();
			} else {
				display.syncExec(repaint);
			}
		}
	}

	public static Path getGlobalUserConfigPath() {
		String customPath = System.getProperty(SYSPROP_USER_CONFIG_PATH);
		if (customPath != null && !customPath.isBlank()) {
			return Path.of(customPath.trim());
		}
		String userHome = System.getProperty("user.home"); //$NON-NLS-1$
		if (userHome == null || userHome.isBlank()) {
			return null;
		}
		return Path.of(userHome, ".eclipse", "org.eclipse.swt.skija.themes.properties"); //$NON-NLS-1$ //$NON-NLS-2$
	}

	private static Properties loadUserStartupProperties() {
		Properties props = new Properties();
		if (Boolean.getBoolean(SYSPROP_IGNORE_USER_CONFIG)) {
			return props;
		}
		try {
			Path configPath = getGlobalUserConfigPath();
			if (configPath != null && Files.isRegularFile(configPath)) {
				try (InputStream in = Files.newInputStream(configPath)) {
					props.load(in);
				}
			}
		} catch (Exception ignored) {
		}
		return props;
	}

	public static String getSavedUserThemeId() {
		String val = loadUserStartupProperties().getProperty(USER_PROP_THEME_ID);
		return (val != null && !val.isBlank()) ? val.trim() : null;
	}

	public static String getSavedUserWidgetStyleId() {
		String val = loadUserStartupProperties().getProperty(USER_PROP_WIDGET_STYLE_ID);
		return (val != null && !val.isBlank()) ? val.trim() : null;
	}

	public static void saveUserStartupPreferences(String themeId, String widgetStyleId, Boolean useSkija,
			Path customThemeFile) {
		if (Boolean.getBoolean(SYSPROP_IGNORE_USER_CONFIG)) {
			return;
		}
		try {
			Path configPath = getGlobalUserConfigPath();
			if (configPath == null) {
				return;
			}
			Properties props = loadUserStartupProperties();
			if (themeId != null && !themeId.isBlank()) {
				props.setProperty(USER_PROP_THEME_ID, themeId.trim());
			}
			if (widgetStyleId != null && !widgetStyleId.isBlank()) {
				props.setProperty(USER_PROP_WIDGET_STYLE_ID, widgetStyleId.trim());
			}
			if (useSkija != null) {
				props.setProperty(USER_PROP_USE_SKIJA, Boolean.toString(useSkija.booleanValue()));
			}
			if (customThemeFile != null) {
				props.setProperty(USER_PROP_CUSTOM_THEME_FILE, customThemeFile.toAbsolutePath().toString());
			}
			Path parent = configPath.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			try (OutputStream out = Files.newOutputStream(configPath)) {
				props.store(out, "Global IDE Startup Theme & Widget Style Preferences for Skija SWT"); //$NON-NLS-1$
			}
		} catch (Exception ignored) {
		}
	}

	/**
	 * Resolves the startup theme at {@link Display} creation (including pre-workspace
	 * dialogs such as {@code ChooseWorkspaceDialog}).
	 * <p>
	 * Priority:
	 * <ol>
	 *   <li>Explicit {@code -Declipse.ide.theme} override</li>
	 *   <li>User-saved global theme preference ({@code ~/.eclipse/org.eclipse.swt.skija.themes.properties})
	 *       when {@code -Dswt.theme} or user config is active</li>
	 *   <li>Product default {@code -Dswt.theme}</li>
	 * </ol>
	 * Returns {@code null} when neither system properties nor saved user startup config exist.
	 * </p>
	 */
	public static SwtThemeConfiguration resolveConfiguredStartupTheme() {
		String explicitIdeOverride = System.getProperty(SYSPROP_IDE_THEME);
		if (explicitIdeOverride != null && !explicitIdeOverride.isBlank()) {
			SwtThemeConfiguration resolved = getTheme(explicitIdeOverride);
			return resolved != null ? resolved : IdeThemes.IDE_DARK;
		}

		String savedUserTheme = getSavedUserThemeId();
		if (savedUserTheme != null) {
			SwtThemeConfiguration resolved = getTheme(savedUserTheme);
			if (resolved != null) {
				return resolved;
			}
		}

		String configured = System.getProperty(SYSPROP_SWT_THEME);
		if (configured == null || configured.isBlank()) {
			return null;
		}
		SwtThemeConfiguration resolved = getTheme(configured);
		return resolved != null ? resolved : IdeThemes.IDE_DARK;
	}

	/**
	 * Skins newly created controls automatically when an active theme is set on {@link Display}.
	 */
	public static void skinWidgetOnCreation(Widget widget) {
		if (!(widget instanceof Control control) || control.isDisposed()) {
			return;
		}
		Display display = control.getDisplay();
		if (display == null || display.isDisposed()) {
			return;
		}
		SwtThemeConfiguration theme = display.getActiveTheme();
		if (theme == null) {
			return;
		}
		if (control instanceof Shell shell) {
			try {
				shell.setDarkThemePreferred(theme.isDark());
			} catch (Throwable ignored) {
			}
		} else if (control instanceof CTabFolder tabFolder) {
			tabFolder.setSelectionBackground(
					new Color[] {
							theme.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND),
							theme.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND)
					},
					new int[] { 100 }, true);
			tabFolder.setSelectionForeground(theme.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_FOREGROUND));
			tabFolder.setBackground(theme.getColor(SwtThemeConfiguration.TOKEN_TAB_HEADER_BACKGROUND));
			tabFolder.setForeground(theme.getColor(SwtThemeConfiguration.TOKEN_TAB_INACTIVE_FOREGROUND));
		} else if (control instanceof Table table) {
			table.setBackground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_BACKGROUND));
			table.setForeground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			table.setHeaderBackground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_BACKGROUND));
			table.setHeaderForeground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_FOREGROUND));
		} else if (control instanceof Tree tree) {
			tree.setBackground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_BACKGROUND));
			tree.setForeground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			tree.setHeaderBackground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_BACKGROUND));
			tree.setHeaderForeground(theme.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_FOREGROUND));
		}
	}

	public static void addThemeChangeListener(SwtThemeChangeListener listener) {
		if (listener != null) {
			LISTENERS.add(listener);
		}
	}

	public static void removeThemeChangeListener(SwtThemeChangeListener listener) {
		if (listener != null) {
			LISTENERS.remove(listener);
		}
	}

	public static SwtThemeConfiguration getActiveTheme(Display display) {
		if (display == null || display.isDisposed()) {
			return null;
		}
		return display.getActiveTheme();
	}

	public static boolean applyTheme(Display display, String themeIdOrE4Id) {
		SwtThemeConfiguration theme = getTheme(themeIdOrE4Id);
		if (theme == null) {
			return false;
		}
		applyTheme(display, theme);
		return true;
	}

	public static void applyTheme(Display display, SwtThemeConfiguration theme) {
		if (display == null) {
			SWT.error(SWT.ERROR_NULL_ARGUMENT);
		}
		if (theme == null) {
			SWT.error(SWT.ERROR_NULL_ARGUMENT);
		}
		if (display.isDisposed()) {
			return;
		}
		if (Thread.currentThread() != display.getThread()) {
			display.syncExec(() -> applyThemeOnUIThread(display, theme));
		} else {
			applyThemeOnUIThread(display, theme);
		}
	}

	private static void applyThemeOnUIThread(Display display, SwtThemeConfiguration theme) {
		if (display.isDisposed()) {
			return;
		}
		SwtThemeConfiguration previous = display.getActiveTheme();
		display.setActiveThemeInternal(theme);

		try {
			display.setDarkThemePreferred(theme.isDark());
		} catch (Throwable ignored) {
			// Headless or unsupported OS version
		}

		Shell[] shells = display.getShells();
		for (Shell shell : shells) {
			if (shell != null && !shell.isDisposed()) {
				try {
					shell.setDarkThemePreferred(theme.isDark());
				} catch (Throwable ignored) {
				}
				refreshControlTree(shell, previous, theme);
				shell.layout(true, true);
				shell.redraw();
			}
		}

		// Notify standard SWT.Settings listeners (used by JFace & Eclipse Workbench)
		display.fireSettingsChanged();

		for (SwtThemeChangeListener listener : LISTENERS) {
			try {
				listener.themeChanged(previous, theme);
			} catch (RuntimeException ex) {
				ex.printStackTrace();
			}
		}
	}

	private static void refreshControlTree(Control control, SwtThemeConfiguration previous,
			SwtThemeConfiguration next) {
		if (control == null || control.isDisposed()) {
			return;
		}
		if (control instanceof CTabFolder tabFolder) {
			tabFolder.setSelectionBackground(
					new Color[] {
							next.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND),
							next.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND)
					},
					new int[] { 100 }, true);
			tabFolder.setSelectionForeground(next.getColor(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_FOREGROUND));
			tabFolder.setBackground(next.getColor(SwtThemeConfiguration.TOKEN_TAB_HEADER_BACKGROUND));
			tabFolder.setForeground(next.getColor(SwtThemeConfiguration.TOKEN_TAB_INACTIVE_FOREGROUND));
		} else if (control instanceof Table table) {
			table.setBackground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_BACKGROUND));
			table.setForeground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			table.setHeaderBackground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_BACKGROUND));
			table.setHeaderForeground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_FOREGROUND));
		} else if (control instanceof Tree tree) {
			tree.setBackground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_BACKGROUND));
			tree.setForeground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			tree.setHeaderBackground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_BACKGROUND));
			tree.setHeaderForeground(next.getColor(SwtThemeConfiguration.TOKEN_TABLE_HEADER_FOREGROUND));
		} else if (control instanceof Shell shell) {
			if (previous == null || previous.ownsColor(shell.getBackground())) {
				shell.setBackground(next.getColor(SwtThemeConfiguration.TOKEN_SHELL_BACKGROUND));
			}
			if (previous == null || previous.ownsColor(shell.getForeground())) {
				shell.setForeground(next.getColor(SwtThemeConfiguration.TOKEN_SHELL_FOREGROUND));
			}
		} else if (previous != null) {
			if (previous.ownsColor(control.getBackground())) {
				control.setBackground(next.getColor(SwtThemeConfiguration.TOKEN_VIEW_BACKGROUND));
			}
			if (previous.ownsColor(control.getForeground())) {
				control.setForeground(next.getColor(SwtThemeConfiguration.TOKEN_VIEW_FOREGROUND));
			}
		}

		if (control instanceof Composite composite) {
			for (Control child : composite.getChildren()) {
				refreshControlTree(child, previous, next);
			}
		}
		control.redraw();
	}
}
