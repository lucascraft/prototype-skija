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
package org.eclipse.swt.skija.themes;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.eclipse.core.runtime.preferences.IEclipsePreferences;
import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.e4.ui.css.swt.theme.ITheme;
import org.eclipse.e4.ui.css.swt.theme.IThemeEngine;
import org.eclipse.e4.ui.css.swt.theme.IThemeManager;
import org.eclipse.jface.preference.JFacePreferences;
import org.eclipse.jface.resource.ColorRegistry;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.theme.IdeThemes;
import org.eclipse.swt.theme.IdeWidgetStyle;
import org.eclipse.swt.theme.SwtThemeConfiguration;
import org.eclipse.swt.theme.SwtThemeManager;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.PlatformUI;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.osgi.service.prefs.BackingStoreException;

/**
 * Vendor-agnostic Unified Runtime IDE Theme &amp; Widget Style Synchronizer across
 * all three Eclipse UI layers:
 * <ol>
 *   <li><b>SWT Skija Layer</b> ({@link SwtThemeManager}, {@link IdeWidgetStyle},
 *       {@code ColorProvider}, {@code Display.getSystemColor}, native dark/light
 *       window chrome)</li>
 *   <li><b>JFace Layer</b> ({@link JFaceResources#getColorRegistry()},
 *       {@link JFacePreferences} semantic tokens, popups, content assist)</li>
 *   <li><b>Eclipse Workbench &amp; Editors Layer</b> ({@link IThemeEngine} e4 CSS,
 *       {@code IWorkbench.getThemeManager()}, {@code org.eclipse.ui.editors} &amp;
 *       {@code org.eclipse.debug.ui} live preferences)</li>
 * </ol>
 * Compatible with Eclipse 4.35 through Eclipse 4.40, 4.41, 4.42+.
 */
public final class IdeThemeManager {

	public static final String PREF_ACTIVE_THEME_ID = "activeIdeThemeId"; //$NON-NLS-1$
	public static final String PREF_ACTIVE_WIDGET_STYLE_ID = "activeIdeWidgetStyleId"; //$NON-NLS-1$
	public static final String PREF_USE_SKIJA = "useSkijaRenderer"; //$NON-NLS-1$

	private static final IdeThemeManager INSTANCE = new IdeThemeManager();

	private volatile boolean applyingTheme = false;
	private volatile boolean startupCompleted = false;

	private IdeThemeManager() {
	}

	public static IdeThemeManager getInstance() {
		return INSTANCE;
	}

	public Collection<SwtThemeConfiguration> getAvailableThemes() {
		return SwtThemeManager.getRegisteredThemes();
	}

	public Map<String, List<SwtThemeConfiguration>> getAvailableThemesByCategory() {
		return SwtThemeManager.getRegisteredThemesByCategory();
	}

	public IdeWidgetStyle getWidgetStyleOverride() {
		return SwtThemeManager.getWidgetStyleOverride();
	}

	public void setWidgetStyleOverride(IdeWidgetStyle style, boolean persist) {
		IdeWidgetStyle target = style != null ? style : IdeWidgetStyle.THEME_DEFAULT;
		SwtThemeManager.setWidgetStyleOverride(getDisplay(), target);
		if (persist) {
			IEclipsePreferences prefs = getPreferencesOrNull();
			if (prefs != null) {
				prefs.put(PREF_ACTIVE_WIDGET_STYLE_ID, target.getId());
				flushQuietly(prefs);
			}
			SwtThemeManager.saveUserStartupPreferences(null, target.getId(), null, null);
		}
	}

	public SwtThemeConfiguration getActiveTheme() {
		Display display = getDisplay();
		if (display != null) {
			SwtThemeConfiguration active = SwtThemeManager.getActiveTheme(display);
			if (active != null) {
				return active;
			}
		}
		IThemeEngine engine = getThemeEngine(display);
		if (engine != null && engine.getActiveTheme() != null) {
			SwtThemeConfiguration resolved = SwtThemeManager.getTheme(engine.getActiveTheme().getId());
			if (resolved != null) {
				return resolved;
			}
		}
		IEclipsePreferences prefs = getPreferencesOrNull();
		String prefId = prefs != null ? prefs.get(PREF_ACTIVE_THEME_ID, IdeThemes.ID_IDE_DARK) : IdeThemes.ID_IDE_DARK;
		SwtThemeConfiguration resolved = SwtThemeManager.getTheme(prefId);
		return resolved != null ? resolved : IdeThemes.IDE_DARK;
	}

	public boolean isSkijaEnabled() {
		return SWT.USE_SKIJA;
	}

	public void setSkijaEnabled(boolean enabled, boolean persist) {
		SWT.USE_SKIJA = enabled;
		if (persist) {
			IEclipsePreferences prefs = getPreferencesOrNull();
			if (prefs != null) {
				prefs.putBoolean(PREF_USE_SKIJA, enabled);
				flushQuietly(prefs);
			}
			SwtThemeManager.saveUserStartupPreferences(null, null, Boolean.valueOf(enabled), null);
		}
		Display display = getDisplay();
		if (display != null && !display.isDisposed()) {
			display.asyncExec(() -> {
				if (display.isDisposed()) {
					return;
				}
				for (Shell shell : display.getShells()) {
					if (shell != null && !shell.isDisposed()) {
						shell.layout(true, true);
						shell.redraw();
					}
				}
			});
		}
	}

	/**
	 * Applies an IDE (or custom) theme live at runtime across SWT Skija, JFace,
	 * and Eclipse Workbench without restarting.
	 */
	public boolean applyTheme(String themeIdOrE4Id, boolean persist) {
		SwtThemeConfiguration theme = SwtThemeManager.getTheme(themeIdOrE4Id);
		if (theme == null) {
			return false;
		}
		applyTheme(theme, persist);
		return true;
	}

	public void applyTheme(SwtThemeConfiguration theme, boolean persist) {
		if (theme == null) {
			return;
		}
		Display display = getDisplay();
		if (display == null || display.isDisposed()) {
			return;
		}
		Runnable task = () -> doApplyThemeOnUIThread(display, theme, persist, true);
		if (Thread.currentThread() == display.getThread()) {
			task.run();
		} else {
			display.syncExec(task);
		}
	}

	/**
	 * Callback invoked when Eclipse's built-in {@code General -> Appearance}
	 * preference page or {@link IThemeEngine} switches themes directly.
	 */
	public void onE4ThemeChanged(String e4ThemeId) {
		if (applyingTheme || e4ThemeId == null) {
			return;
		}
		if (!startupCompleted && !e4ThemeId.startsWith(SwtThemeConfiguration.E4_THEME_PREFIX)) {
			// Ignore transient e4_default bootstrap fallback before IDE startup theme finishes applying
			return;
		}
		SwtThemeConfiguration mapped = SwtThemeManager.getTheme(e4ThemeId);
		if (mapped == null) {
			return;
		}
		Display display = getDisplay();
		if (display == null || display.isDisposed()) {
			return;
		}
		Runnable syncTask = () -> doApplyThemeOnUIThread(display, mapped, true, false);
		if (Thread.currentThread() == display.getThread()) {
			syncTask.run();
		} else {
			display.asyncExec(syncTask);
		}
	}

	private SwtThemeConfiguration resolveDesiredStartupTheme(IEclipsePreferences prefs, Display display) {
		// 1. Explicit -Declipse.ide.theme CLI override
		String explicitCli = System.getProperty(SwtThemeManager.SYSPROP_IDE_THEME);
		if (explicitCli != null && !explicitCli.isBlank()) {
			SwtThemeConfiguration resolved = SwtThemeManager.getTheme(explicitCli);
			if (resolved != null) {
				return resolved;
			}
		}

		// 2. Workspace-persisted IDE theme preference
		if (prefs != null) {
			String savedWorkspace = prefs.get(PREF_ACTIVE_THEME_ID, null);
			if (savedWorkspace != null && !savedWorkspace.isBlank()) {
				SwtThemeConfiguration resolved = SwtThemeManager.getTheme(savedWorkspace);
				if (resolved != null) {
					return resolved;
				}
			}
		}

		// 3. Global user-home persisted IDE theme preference (~/.eclipse/org.eclipse.swt.skija.themes.properties)
		String savedUserGlobal = SwtThemeManager.getSavedUserThemeId();
		if (savedUserGlobal != null) {
			SwtThemeConfiguration resolved = SwtThemeManager.getTheme(savedUserGlobal);
			if (resolved != null) {
				return resolved;
			}
		}

		// 4. Active e4 CSS theme if already pointing to an IDE theme
		IThemeEngine engine = getThemeEngine(display);
		String currentE4Id = (engine != null && engine.getActiveTheme() != null)
				? engine.getActiveTheme().getId()
				: null;
		if (currentE4Id != null && currentE4Id.startsWith(SwtThemeConfiguration.E4_THEME_PREFIX)) {
			SwtThemeConfiguration resolved = SwtThemeManager.getTheme(currentE4Id);
			if (resolved != null) {
				return resolved;
			}
		}

		// 5. Product .ini default (-Dswt.theme)
		String productDefault = System.getProperty(SwtThemeManager.SYSPROP_SWT_THEME);
		if (productDefault != null && !productDefault.isBlank()) {
			SwtThemeConfiguration resolved = SwtThemeManager.getTheme(productDefault);
			if (resolved != null) {
				return resolved;
			}
		}

		// 6. Default IDE Dark
		return IdeThemes.IDE_DARK;
	}

	private IdeWidgetStyle resolveDesiredStartupWidgetStyle(IEclipsePreferences prefs) {
		String sysStyle = System.getProperty(SwtThemeManager.SYSPROP_WIDGET_STYLE);
		if (sysStyle != null && !sysStyle.isBlank()) {
			return IdeWidgetStyle.fromId(sysStyle);
		}
		if (prefs != null) {
			String wsStyle = prefs.get(PREF_ACTIVE_WIDGET_STYLE_ID, null);
			if (wsStyle != null && !wsStyle.isBlank()) {
				return IdeWidgetStyle.fromId(wsStyle);
			}
		}
		String globalStyle = SwtThemeManager.getSavedUserWidgetStyleId();
		if (globalStyle != null && !globalStyle.isBlank()) {
			return IdeWidgetStyle.fromId(globalStyle);
		}
		return IdeWidgetStyle.THEME_DEFAULT;
	}

	/**
	 * Pre-window hook invoked by {@link IdeThemeEarlyProcessor} before e4 creates
	 * any Workbench {@link Shell} or initializes {@link IThemeEngine}, ensuring the
	 * workspace e4 {@code themeid}, SWT {@link Display}, and JFace {@link ColorRegistry}
	 * are already set to the target IDE theme from frame 0.
	 */
	public void preInitializeBeforeWorkbenchWindow() {
		IEclipsePreferences prefs = getPreferencesOrNull();
		if (prefs != null) {
			SWT.USE_SKIJA = prefs.getBoolean(PREF_USE_SKIJA, SWT.USE_SKIJA);
		}
		IdeWidgetStyle targetStyle = resolveDesiredStartupWidgetStyle(prefs);
		SwtThemeManager.setWidgetStyleOverride(null, targetStyle);

		Display display = Display.getCurrent();
		SwtThemeConfiguration targetTheme = resolveDesiredStartupTheme(prefs, display);

		// Pre-seed e4 CSS ThemeEngine preference so ThemeEngine boots directly into css/ide_*.css
		try {
			IEclipsePreferences e4ThemePrefs = InstanceScope.INSTANCE.getNode("org.eclipse.e4.ui.css.swt.theme"); //$NON-NLS-1$
			if (e4ThemePrefs != null) {
				String existingE4 = e4ThemePrefs.get("themeid", null); //$NON-NLS-1$
				if (existingE4 == null || !targetTheme.getE4ThemeId().equals(existingE4)) {
					e4ThemePrefs.put("themeid", targetTheme.getE4ThemeId()); //$NON-NLS-1$
					flushQuietly(e4ThemePrefs);
				}
			}
		} catch (Throwable ignored) {
		}

		SwtThemeManager.saveUserStartupPreferences(targetTheme.getId(), targetStyle.getId(),
				Boolean.valueOf(SWT.USE_SKIJA), null);

		if (display != null && !display.isDisposed()) {
			SwtThemeManager.applyTheme(display, targetTheme);
			applyToJFaceColorRegistry(targetTheme);
		}
	}

	/**
	 * Initializes and verifies full runtime theme and widget style synchronization
	 * during Workbench startup ({@code earlyStartup} and {@code APP_STARTUP_COMPLETE}).
	 */
	public void initializeOnStartup() {
		Display display = getDisplay();
		if (display == null || display.isDisposed()) {
			return;
		}
		IEclipsePreferences prefs = getPreferencesOrNull();
		if (prefs != null) {
			SWT.USE_SKIJA = prefs.getBoolean(PREF_USE_SKIJA, SWT.USE_SKIJA);
		}
		IdeWidgetStyle targetStyle = resolveDesiredStartupWidgetStyle(prefs);
		SwtThemeManager.setWidgetStyleOverride(null, targetStyle);

		final SwtThemeConfiguration startupTheme = resolveDesiredStartupTheme(prefs, display);
		Runnable applyTask = () -> {
			if (display.isDisposed()) {
				return;
			}
			IThemeEngine engine = getThemeEngine(display);
			String currentE4Id = (engine != null && engine.getActiveTheme() != null)
					? engine.getActiveTheme().getId()
					: null;
			boolean needSwitchE4 = currentE4Id == null || !startupTheme.getE4ThemeId().equals(currentE4Id);
			doApplyThemeOnUIThread(display, startupTheme, true, needSwitchE4);
			startupCompleted = true;
		};
		if (Thread.currentThread() == display.getThread()) {
			applyTask.run();
		} else {
			display.syncExec(applyTask);
		}
	}

	public SwtThemeConfiguration importCustomTheme(Path path, boolean applyNow) throws IOException {
		SwtThemeConfiguration loaded = SwtThemeManager.loadAndRegisterTheme(path);
		if (applyNow) {
			SwtThemeManager.saveUserStartupPreferences(loaded.getId(), null, null, path);
			applyTheme(loaded, true);
		}
		return loaded;
	}

	public void exportTheme(SwtThemeConfiguration theme, Path path) throws IOException {
		try (OutputStream out = Files.newOutputStream(path)) {
			theme.save(out, "IDE Theme Configuration for Eclipse SWT on Skija"); //$NON-NLS-1$
		}
	}

	private void doApplyThemeOnUIThread(Display display, SwtThemeConfiguration theme, boolean persist,
			boolean updateE4Engine) {
		if (applyingTheme || display.isDisposed()) {
			return;
		}
		applyingTheme = true;
		try {
			// 1. Apply to SWT Skija widgets, ColorProvider, Display.getSystemColor & native window titlebars
			SwtThemeManager.applyTheme(display, theme);

			// 2. Apply to JFace ColorRegistry
			applyToJFaceColorRegistry(theme);

			// 3. Apply to Eclipse Workbench ColorRegistry & Live Text Editor / Console Preferences
			applyToWorkbenchAndEditors(theme, persist);

			// 4. Apply to Eclipse e4 CSS ThemeEngine (if not already triggered by it)
			if (updateE4Engine) {
				IThemeEngine engine = getThemeEngine(display);
				if (engine != null) {
					ITheme registeredE4 = findE4Theme(engine, theme.getE4ThemeId());
					if (registeredE4 != null) {
						engine.setTheme(registeredE4, persist);
					} else {
						String fallbackId = theme.isDark()
								? "org.eclipse.e4.ui.css.theme.e4_dark" //$NON-NLS-1$
								: "org.eclipse.e4.ui.css.theme.e4_default"; //$NON-NLS-1$
						ITheme fallbackE4 = findE4Theme(engine, fallbackId);
						if (fallbackE4 != null) {
							engine.setTheme(fallbackE4, persist);
						}
					}
				}
			}

			if (persist) {
				IEclipsePreferences prefs = getPreferencesOrNull();
				if (prefs != null) {
					prefs.put(PREF_ACTIVE_THEME_ID, theme.getId());
					flushQuietly(prefs);
				}
				SwtThemeManager.saveUserStartupPreferences(theme.getId(),
						SwtThemeManager.getWidgetStyleOverride().getId(), Boolean.valueOf(SWT.USE_SKIJA), null);
			}
		} finally {
			applyingTheme = false;
		}
	}

	private void applyToJFaceColorRegistry(SwtThemeConfiguration theme) {
		ColorRegistry jfaceRegistry = JFaceResources.getColorRegistry();
		if (jfaceRegistry == null) {
			return;
		}
		jfaceRegistry.put(JFacePreferences.ERROR_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_ERROR));
		jfaceRegistry.put(JFacePreferences.HYPERLINK_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_HYPERLINK));
		jfaceRegistry.put(JFacePreferences.ACTIVE_HYPERLINK_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_ACTIVE_HYPERLINK));
		jfaceRegistry.put(JFacePreferences.QUALIFIER_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_QUALIFIER));
		jfaceRegistry.put(JFacePreferences.DECORATIONS_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_DECORATIONS));
		jfaceRegistry.put(JFacePreferences.COUNTER_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_COUNTER));
		jfaceRegistry.put(JFacePreferences.CONTENT_ASSIST_BACKGROUND_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_CONTENT_ASSIST_BACKGROUND));
		jfaceRegistry.put(JFacePreferences.CONTENT_ASSIST_FOREGROUND_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_CONTENT_ASSIST_FOREGROUND));
		jfaceRegistry.put(JFacePreferences.INFORMATION_BACKGROUND_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_TOOLTIP_BACKGROUND));
		jfaceRegistry.put(JFacePreferences.INFORMATION_FOREGROUND_COLOR,
				theme.getRGB(SwtThemeConfiguration.TOKEN_TOOLTIP_FOREGROUND));
	}

	private void applyToWorkbenchAndEditors(SwtThemeConfiguration theme, boolean persist) {
		try {
			if (PlatformUI.isWorkbenchRunning()) {
				IWorkbench workbench = PlatformUI.getWorkbench();
				ColorRegistry wbColors = workbench.getThemeManager().getCurrentTheme().getColorRegistry();
				wbColors.put("org.eclipse.ui.workbench.DARK_BACKGROUND", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_VIEW_BACKGROUND));
				wbColors.put("org.eclipse.ui.workbench.DARK_FOREGROUND", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_VIEW_FOREGROUND));
				wbColors.put("org.eclipse.ui.workbench.ACTIVE_TAB_BG_START", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND));
				wbColors.put("org.eclipse.ui.workbench.ACTIVE_TAB_BG_END", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_BACKGROUND));
				wbColors.put("org.eclipse.ui.workbench.ACTIVE_TAB_SELECTED_TEXT_COLOR", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_TAB_ACTIVE_FOREGROUND));
				wbColors.put("org.eclipse.ui.workbench.ACTIVE_TAB_UNSELECTED_TEXT_COLOR", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_TAB_INACTIVE_FOREGROUND));
				wbColors.put("org.eclipse.ui.workbench.INACTIVE_TAB_BG_START", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_TAB_INACTIVE_BACKGROUND));
				wbColors.put("org.eclipse.ui.workbench.INACTIVE_TAB_BG_END", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_TAB_INACTIVE_BACKGROUND));
				wbColors.put("org.eclipse.ui.workbench.LINK_COLOR", //$NON-NLS-1$
						theme.getRGB(SwtThemeConfiguration.TOKEN_JFACE_HYPERLINK));
			}
		} catch (Throwable ignored) {
		}

		// Live update Eclipse Text Editors & Console when Equinox Preferences is active
		try {
			IEclipsePreferences editorPrefs = InstanceScope.INSTANCE.getNode("org.eclipse.ui.editors"); //$NON-NLS-1$
			if (editorPrefs != null) {
				editorPrefs.putBoolean("AbstractTextEditor.Color.Background.SystemDefault", false); //$NON-NLS-1$
				editorPrefs.putBoolean("AbstractTextEditor.Color.Foreground.SystemDefault", false); //$NON-NLS-1$
				editorPrefs.putBoolean("AbstractTextEditor.Color.SelectionBackground.SystemDefault", false); //$NON-NLS-1$
				editorPrefs.putBoolean("AbstractTextEditor.Color.SelectionForeground.SystemDefault", false); //$NON-NLS-1$
				editorPrefs.put("AbstractTextEditor.Color.Background", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_BACKGROUND));
				editorPrefs.put("AbstractTextEditor.Color.Foreground", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_FOREGROUND));
				editorPrefs.put("AbstractTextEditor.Color.SelectionBackground", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_SELECTION_BACKGROUND));
				editorPrefs.put("AbstractTextEditor.Color.SelectionForeground", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_SELECTION_FOREGROUND));
				editorPrefs.put("currentLineColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_CURRENT_LINE));
				editorPrefs.put("lineNumberColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_LINE_NUMBER));
				editorPrefs.putBoolean("hyperlinkColor.SystemDefault", false); //$NON-NLS-1$
				editorPrefs.put("hyperlinkColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_JFACE_HYPERLINK));
				editorPrefs.put("occurrenceIndicationColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_OCCURRENCE));
				editorPrefs.put("searchResultIndicationColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_SEARCH_MATCH));
				editorPrefs.put("printMarginColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_BORDER));
				if (persist) {
					flushQuietly(editorPrefs);
				}
			}

			IEclipsePreferences consolePrefs = InstanceScope.INSTANCE.getNode("org.eclipse.debug.ui"); //$NON-NLS-1$
			if (consolePrefs != null) {
				consolePrefs.put("org.eclipse.debug.ui.consoleBackground", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_BACKGROUND));
				consolePrefs.put("org.eclipse.debug.ui.outColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_EDITOR_FOREGROUND));
				consolePrefs.put("org.eclipse.debug.ui.errorColor", //$NON-NLS-1$
						theme.getCommaSeparatedRGB(SwtThemeConfiguration.TOKEN_JFACE_ERROR));
				if (persist) {
					flushQuietly(consolePrefs);
				}
			}
		} catch (Throwable ignored) {
		}
	}

	private static ITheme findE4Theme(IThemeEngine engine, String themeId) {
		for (ITheme candidate : engine.getThemes()) {
			if (themeId.equals(candidate.getId())) {
				return candidate;
			}
		}
		return null;
	}

	private static IThemeEngine getThemeEngine(Display display) {
		if (display == null || display.isDisposed()) {
			return null;
		}
		Object dataEngine = display.getData("org.eclipse.e4.ui.css.swt.theme"); //$NON-NLS-1$
		if (dataEngine instanceof IThemeEngine engine) {
			return engine;
		}
		try {
			BundleContext ctx = FrameworkUtil.getBundle(IdeThemeManager.class).getBundleContext();
			if (ctx != null) {
				ServiceReference<IThemeManager> ref = ctx.getServiceReference(IThemeManager.class);
				if (ref != null) {
					IThemeManager mgr = ctx.getService(ref);
					if (mgr != null) {
						return mgr.getEngineForDisplay(display);
					}
				}
			}
		} catch (Throwable ignored) {
		}
		return null;
	}

	private static Display getDisplay() {
		try {
			if (PlatformUI.isWorkbenchRunning()) {
				return PlatformUI.getWorkbench().getDisplay();
			}
		} catch (Throwable ignored) {
		}
		Display current = Display.getCurrent();
		return current != null ? current : Display.getDefault();
	}

	private static IEclipsePreferences getPreferencesOrNull() {
		try {
			return InstanceScope.INSTANCE.getNode(Activator.PLUGIN_ID);
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static void flushQuietly(IEclipsePreferences prefs) {
		try {
			prefs.flush();
		} catch (BackingStoreException ignored) {
		}
	}
}
