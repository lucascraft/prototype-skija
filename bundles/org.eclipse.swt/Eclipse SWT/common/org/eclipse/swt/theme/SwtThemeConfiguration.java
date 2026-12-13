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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.ColorProvider;

/**
 * Vendor-agnostic runtime IDE theme configuration for Skija-backed SWT, JFace,
 * and Eclipse Workbench.
 * <p>
 * Provides semantic color tokens and {@link IdeWidgetStyle} geometry presets for
 * all Skija custom-drawn widget renderers, overrides
 * {@link org.eclipse.swt.widgets.Display#getSystemColor(int)} constants when active,
 * and exposes JFace / Eclipse Workbench / Text Editor tokens so all three UI layers
 * stay synchronized at runtime without restarting.
 * </p>
 */
public final class SwtThemeConfiguration implements ColorProvider {

	public static final String E4_THEME_PREFIX = "org.eclipse.swt.skija.themes."; //$NON-NLS-1$

	// Core & Widget Semantic Tokens
	public static final String TOKEN_BACKGROUND = "background"; //$NON-NLS-1$
	public static final String TOKEN_FOREGROUND = "foreground"; //$NON-NLS-1$
	public static final String TOKEN_DISABLED = "disabled"; //$NON-NLS-1$
	public static final String TOKEN_DISABLED_FOREGROUND = "disabled"; //$NON-NLS-1$

	// Button, Input & Selection Widget Tokens
	public static final String TOKEN_BUTTON_BACKGROUND = "button.background"; //$NON-NLS-1$
	public static final String TOKEN_BUTTON_HOVER_BACKGROUND = "button.background.hover"; //$NON-NLS-1$
	public static final String TOKEN_BUTTON_BORDER = "button.outline"; //$NON-NLS-1$
	public static final String TOKEN_INPUT_BACKGROUND = "text.background"; //$NON-NLS-1$
	public static final String TOKEN_INPUT_FOREGROUND = "text.foreground"; //$NON-NLS-1$
	public static final String TOKEN_INPUT_BORDER = "text.border"; //$NON-NLS-1$
	public static final String TOKEN_INPUT_FOCUS_BORDER = "ide.accent"; //$NON-NLS-1$
	public static final String TOKEN_SELECTION_BACKGROUND = "text.selection.background"; //$NON-NLS-1$
	public static final String TOKEN_SELECTION_FOREGROUND = "text.selection.foreground"; //$NON-NLS-1$
	public static final String TOKEN_LIST_HOVER_BACKGROUND = "table.hover.background"; //$NON-NLS-1$

	// IDE Structural & Chrome Tokens
	public static final String TOKEN_SHELL_BACKGROUND = "ide.shell.background"; //$NON-NLS-1$
	public static final String TOKEN_SHELL_FOREGROUND = "ide.shell.foreground"; //$NON-NLS-1$
	public static final String TOKEN_VIEW_BACKGROUND = "ide.view.background"; //$NON-NLS-1$
	public static final String TOKEN_VIEW_FOREGROUND = "ide.view.foreground"; //$NON-NLS-1$
	public static final String TOKEN_VIEW_HEADER_BACKGROUND = "ide.view.header.background"; //$NON-NLS-1$
	public static final String TOKEN_VIEW_HEADER_FOREGROUND = "ide.view.header.foreground"; //$NON-NLS-1$
	public static final String TOKEN_VIEW_HEADER_ACTIVE_BACKGROUND = "ide.view.header.active.background"; //$NON-NLS-1$
	public static final String TOKEN_VIEW_HEADER_ACTIVE_FOREGROUND = "ide.view.header.active.foreground"; //$NON-NLS-1$
	public static final String TOKEN_BORDER = "ide.border"; //$NON-NLS-1$
	public static final String TOKEN_ACCENT = "ide.accent"; //$NON-NLS-1$
	public static final String TOKEN_ACCENT_HOVER = "ide.accent.hover"; //$NON-NLS-1$
	public static final String TOKEN_ACCENT_PRESSED = "ide.accent.pressed"; //$NON-NLS-1$
	public static final String TOKEN_ACCENT_FOREGROUND = "ide.accent.foreground"; //$NON-NLS-1$
	public static final String TOKEN_STATUSBAR_BACKGROUND = "ide.statusbar.background"; //$NON-NLS-1$
	public static final String TOKEN_STATUSBAR_FOREGROUND = "ide.statusbar.foreground"; //$NON-NLS-1$

	// Editor & Syntax Surface Tokens
	public static final String TOKEN_EDITOR_BACKGROUND = "ide.editor.background"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_FOREGROUND = "ide.editor.foreground"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_CURRENT_LINE = "ide.editor.currentLine"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_LINE_NUMBER = "ide.editor.lineNumber"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_SELECTION_BACKGROUND = "ide.editor.selection.background"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_SELECTION_FOREGROUND = "ide.editor.selection.foreground"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_OCCURRENCE = "ide.editor.occurrence"; //$NON-NLS-1$
	public static final String TOKEN_EDITOR_SEARCH_MATCH = "ide.editor.searchMatch"; //$NON-NLS-1$

	// TabFolder & CTabFolder Tokens
	public static final String TOKEN_TAB_HEADER_BACKGROUND = "ide.tab.header.background"; //$NON-NLS-1$
	public static final String TOKEN_TAB_ACTIVE_BACKGROUND = "ide.tab.active.background"; //$NON-NLS-1$
	public static final String TOKEN_TAB_ACTIVE_FOREGROUND = "ide.tab.active.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TAB_ACTIVE_ACCENT = "ide.tab.active.accent"; //$NON-NLS-1$
	public static final String TOKEN_TAB_INACTIVE_BACKGROUND = "ide.tab.inactive.background"; //$NON-NLS-1$
	public static final String TOKEN_TAB_INACTIVE_FOREGROUND = "ide.tab.inactive.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TAB_HOVER_BACKGROUND = "ide.tab.hover.background"; //$NON-NLS-1$
	public static final String TOKEN_TAB_HOVER_FOREGROUND = "ide.tab.hover.foreground"; //$NON-NLS-1$

	// Table & Tree Tokens
	public static final String TOKEN_TABLE_BACKGROUND = "table.background"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_FOREGROUND = "table.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_HEADER_BACKGROUND = "table.header.background"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_HEADER_FOREGROUND = "table.header.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_HEADER_BORDER = "table.header.border"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_SELECTION_BACKGROUND = "table.selection.background"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_SELECTION_FOREGROUND = "table.selection.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_SELECTION_UNFOCUSED_BACKGROUND = "table.selection.unfocused.background"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_HOVER_BACKGROUND = "table.hover.background"; //$NON-NLS-1$
	public static final String TOKEN_TABLE_GRIDLINE = "table.gridline"; //$NON-NLS-1$
	public static final String TOKEN_TREE_ARROW = "tree.arrow.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TREE_ARROW_HOVER = "tree.arrow.hover.foreground"; //$NON-NLS-1$

	// ProgressBar & Tooltip Tokens
	public static final String TOKEN_PROGRESS_TRACK_BACKGROUND = "progress.track.background"; //$NON-NLS-1$
	public static final String TOKEN_PROGRESS_TRACK_BORDER = "progress.track.border"; //$NON-NLS-1$
	public static final String TOKEN_PROGRESS_BAR_NORMAL = "progress.bar.normal"; //$NON-NLS-1$
	public static final String TOKEN_PROGRESS_BAR_PAUSED = "progress.bar.paused"; //$NON-NLS-1$
	public static final String TOKEN_PROGRESS_BAR_ERROR = "progress.bar.error"; //$NON-NLS-1$
	public static final String TOKEN_TOOLTIP_BACKGROUND = "tooltip.background"; //$NON-NLS-1$
	public static final String TOKEN_TOOLTIP_FOREGROUND = "tooltip.foreground"; //$NON-NLS-1$
	public static final String TOKEN_TOOLTIP_BORDER = "tooltip.border"; //$NON-NLS-1$

	// JFace Semantic Tokens
	public static final String TOKEN_JFACE_ERROR = "jface.error"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_WARNING = "jface.warning"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_INFO = "jface.info"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_HYPERLINK = "jface.hyperlink"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_ACTIVE_HYPERLINK = "jface.activeHyperlink"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_QUALIFIER = "jface.qualifier"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_DECORATIONS = "jface.decorations"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_COUNTER = "jface.counter"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_CONTENT_ASSIST_BACKGROUND = "jface.contentAssist.background"; //$NON-NLS-1$
	public static final String TOKEN_JFACE_CONTENT_ASSIST_FOREGROUND = "jface.contentAssist.foreground"; //$NON-NLS-1$

	private final String id;
	private final String e4ThemeId;
	private final String name;
	private final String category;
	private final String description;
	private final boolean dark;
	private final boolean highContrast;
	private final boolean systemColorsEnabled;
	private final IdeWidgetStyle widgetStyle;
	private final int cornerRadius;
	private final int tabAccentHeight;
	private final Map<String, RGB> rgbTokens;
	private final Map<String, Color> colorCache = new ConcurrentHashMap<>();

	private SwtThemeConfiguration(Builder builder) {
		this.id = builder.id;
		this.e4ThemeId = builder.e4ThemeId != null ? builder.e4ThemeId : E4_THEME_PREFIX + builder.id;
		this.name = builder.name;
		this.category = builder.category;
		this.description = builder.description;
		this.dark = builder.dark;
		this.highContrast = builder.highContrast;
		this.systemColorsEnabled = builder.systemColorsEnabled;
		this.widgetStyle = builder.widgetStyle != null && builder.widgetStyle != IdeWidgetStyle.THEME_DEFAULT
				? builder.widgetStyle
				: (builder.highContrast ? IdeWidgetStyle.HIGH_CONTRAST_OUTLINE : IdeWidgetStyle.FLUENT_SUBTLE);
		this.cornerRadius = builder.cornerRadius >= 0 ? builder.cornerRadius : this.widgetStyle.getButtonRadius();
		this.tabAccentHeight = builder.tabAccentHeight >= 0 ? builder.tabAccentHeight : this.widgetStyle.getTabAccentHeight();
		this.rgbTokens = Collections.unmodifiableMap(new LinkedHashMap<>(builder.tokens));
	}

	public String getId() {
		return id;
	}

	public String getE4ThemeId() {
		return e4ThemeId;
	}

	public String getName() {
		return name;
	}

	public String getCategory() {
		return category;
	}

	public String getDescription() {
		return description;
	}

	public boolean isDark() {
		return dark;
	}

	public boolean isHighContrast() {
		return highContrast;
	}

	public boolean isSystemColorsEnabled() {
		return systemColorsEnabled;
	}

	public IdeWidgetStyle getWidgetStyle() {
		return widgetStyle;
	}

	public IdeWidgetStyle getEffectiveWidgetStyle() {
		IdeWidgetStyle override = SwtThemeManager.getWidgetStyleOverride();
		return (override != null && override != IdeWidgetStyle.THEME_DEFAULT) ? override : widgetStyle;
	}

	public int getCornerRadius() {
		IdeWidgetStyle override = SwtThemeManager.getWidgetStyleOverride();
		if (override != null && override != IdeWidgetStyle.THEME_DEFAULT) {
			return override.getButtonRadius();
		}
		return cornerRadius;
	}

	public int getEffectiveButtonArc(int height) {
		IdeWidgetStyle eff = getEffectiveWidgetStyle();
		if (eff.isPillButtons()) {
			return Math.max(4, height);
		}
		IdeWidgetStyle override = SwtThemeManager.getWidgetStyleOverride();
		int r = (override != null && override != IdeWidgetStyle.THEME_DEFAULT) ? override.getButtonRadius() : cornerRadius;
		return r * 2;
	}

	public int resolveButtonRadius(int height) {
		return getEffectiveButtonArc(height) / 2;
	}

	public int resolveInputRadius(int height) {
		IdeWidgetStyle eff = getEffectiveWidgetStyle();
		if (eff.isPillButtons()) {
			return Math.min(8, Math.max(4, height / 3));
		}
		return getCornerRadius();
	}

	public int getEffectiveCheckboxArc() {
		return getEffectiveWidgetStyle().getCheckboxRadius() * 2;
	}

	public int getEffectiveSelectionArc() {
		return getEffectiveWidgetStyle().getSelectionRadius() * 2;
	}

	public int getEffectiveProgressArc(int height) {
		IdeWidgetStyle eff = getEffectiveWidgetStyle();
		if (eff.isPillButtons()) {
			return Math.max(4, height);
		}
		return eff.getProgressRadius() * 2;
	}

	public int getEffectiveBorderWidth() {
		return getEffectiveWidgetStyle().getBorderWidth();
	}

	public int getTabAccentHeight() {
		IdeWidgetStyle override = SwtThemeManager.getWidgetStyleOverride();
		if (override != null && override != IdeWidgetStyle.THEME_DEFAULT) {
			return override.getTabAccentHeight();
		}
		return tabAccentHeight;
	}

	public boolean isEffectiveTabAccentOnBottom() {
		return getEffectiveWidgetStyle().isTabAccentOnBottom();
	}

	public boolean hasSelectionLeftStripe() {
		return getEffectiveWidgetStyle().hasSelectionLeftStripe();
	}

	public Map<String, RGB> getTokens() {
		return rgbTokens;
	}

	public RGB getRGB(String key) {
		if (key == null) {
			SWT.error(SWT.ERROR_NULL_ARGUMENT);
		}
		RGB rgb = rgbTokens.get(key);
		if (rgb != null) {
			return rgb;
		}
		if (key.endsWith(".background")) { //$NON-NLS-1$
			rgb = rgbTokens.get(TOKEN_BACKGROUND);
		} else {
			rgb = rgbTokens.get(TOKEN_FOREGROUND);
		}
		return rgb != null ? rgb : (dark ? new RGB(37, 37, 38) : new RGB(245, 245, 245));
	}

	public String getHex(String key) {
		return toHex(getRGB(key));
	}

	public String getCommaSeparatedRGB(String key) {
		RGB rgb = getRGB(key);
		return rgb.red + "," + rgb.green + "," + rgb.blue; //$NON-NLS-1$ //$NON-NLS-2$
	}

	@Override
	public Color getColor(String key) {
		if (key == null) {
			SWT.error(SWT.ERROR_NULL_ARGUMENT);
		}
		return colorCache.computeIfAbsent(key, k -> new Color(getRGB(k)));
	}

	/**
	 * Maps standard {@code SWT.COLOR_*} widget constants to semantic IDE theme colors
	 * so SWT, JFace, GEF/Draw2D/Sirius, and Workbench code automatically adopts the
	 * active IDE palette at runtime.
	 */
	public Color getSystemColor(int swtColorId) {
		if (!systemColorsEnabled) {
			return null;
		}
		return switch (swtColorId) {
			case SWT.COLOR_WIDGET_BACKGROUND -> getColor(TOKEN_VIEW_BACKGROUND);
			case SWT.COLOR_WIDGET_FOREGROUND -> getColor(TOKEN_FOREGROUND);
			case SWT.COLOR_WIDGET_DISABLED_FOREGROUND -> getColor(TOKEN_DISABLED);
			case SWT.COLOR_TEXT_DISABLED_BACKGROUND -> getColor("text.background.readonly"); //$NON-NLS-1$
			case SWT.COLOR_WIDGET_BORDER -> getColor(TOKEN_BORDER);
			case SWT.COLOR_WIDGET_NORMAL_SHADOW -> getColor(TOKEN_BORDER);
			case SWT.COLOR_WIDGET_DARK_SHADOW -> getColor("group.shadowOut1"); //$NON-NLS-1$
			case SWT.COLOR_WIDGET_LIGHT_SHADOW -> getColor(TOKEN_SHELL_BACKGROUND);
			case SWT.COLOR_WIDGET_HIGHLIGHT_SHADOW -> getColor("coolBar.shadow.highlight"); //$NON-NLS-1$
			case SWT.COLOR_LIST_BACKGROUND -> getColor(TOKEN_TABLE_BACKGROUND);
			case SWT.COLOR_LIST_FOREGROUND -> getColor(TOKEN_TABLE_FOREGROUND);
			case SWT.COLOR_LIST_SELECTION -> getColor(TOKEN_TABLE_SELECTION_BACKGROUND);
			case SWT.COLOR_LIST_SELECTION_TEXT -> getColor(TOKEN_TABLE_SELECTION_FOREGROUND);
			case SWT.COLOR_TITLE_BACKGROUND -> getColor(TOKEN_VIEW_HEADER_ACTIVE_BACKGROUND);
			case SWT.COLOR_TITLE_BACKGROUND_GRADIENT -> getColor(TOKEN_VIEW_HEADER_ACTIVE_BACKGROUND);
			case SWT.COLOR_TITLE_FOREGROUND -> getColor(TOKEN_VIEW_HEADER_ACTIVE_FOREGROUND);
			case SWT.COLOR_TITLE_INACTIVE_BACKGROUND -> getColor(TOKEN_VIEW_HEADER_BACKGROUND);
			case SWT.COLOR_TITLE_INACTIVE_BACKGROUND_GRADIENT -> getColor(TOKEN_VIEW_HEADER_BACKGROUND);
			case SWT.COLOR_TITLE_INACTIVE_FOREGROUND -> getColor(TOKEN_VIEW_HEADER_FOREGROUND);
			case SWT.COLOR_INFO_BACKGROUND -> getColor(TOKEN_TOOLTIP_BACKGROUND);
			case SWT.COLOR_INFO_FOREGROUND -> getColor(TOKEN_TOOLTIP_FOREGROUND);
			case SWT.COLOR_LINK_FOREGROUND -> getColor("link.link"); //$NON-NLS-1$
			default -> null;
		};
	}

	public boolean ownsColor(Color color) {
		if (color == null) {
			return false;
		}
		RGB target = color.getRGB();
		return target.equals(rgbTokens.get(TOKEN_BACKGROUND))
				|| target.equals(rgbTokens.get(TOKEN_VIEW_BACKGROUND))
				|| target.equals(rgbTokens.get(TOKEN_SHELL_BACKGROUND))
				|| target.equals(rgbTokens.get(TOKEN_FOREGROUND))
				|| target.equals(rgbTokens.get("button.background")) //$NON-NLS-1$
				|| target.equals(rgbTokens.get("text.background")) //$NON-NLS-1$
				|| target.equals(rgbTokens.get(TOKEN_TABLE_BACKGROUND));
	}

	public Properties toProperties() {
		Properties props = new Properties();
		props.setProperty("theme.id", id); //$NON-NLS-1$
		props.setProperty("theme.e4Id", e4ThemeId); //$NON-NLS-1$
		props.setProperty("theme.name", name); //$NON-NLS-1$
		props.setProperty("theme.category", category != null ? category : ""); //$NON-NLS-1$ //$NON-NLS-2$
		props.setProperty("theme.description", description != null ? description : ""); //$NON-NLS-1$ //$NON-NLS-2$
		props.setProperty("theme.dark", Boolean.toString(dark)); //$NON-NLS-1$
		props.setProperty("theme.highContrast", Boolean.toString(highContrast)); //$NON-NLS-1$
		props.setProperty("theme.widgetStyle", widgetStyle.getId()); //$NON-NLS-1$
		props.setProperty("theme.cornerRadius", Integer.toString(cornerRadius)); //$NON-NLS-1$
		props.setProperty("theme.tabAccentHeight", Integer.toString(tabAccentHeight)); //$NON-NLS-1$
		for (Map.Entry<String, RGB> entry : rgbTokens.entrySet()) {
			props.setProperty("color." + entry.getKey(), toHex(entry.getValue())); //$NON-NLS-1$
		}
		return props;
	}

	public void save(OutputStream out, String comments) throws IOException {
		toProperties().store(out, comments);
	}

	public static SwtThemeConfiguration load(InputStream in) throws IOException {
		Properties props = new Properties();
		props.load(in);
		return fromProperties(props);
	}

	public static SwtThemeConfiguration fromProperties(Properties props) {
		String id = props.getProperty("theme.id", "custom_ide_theme").trim(); //$NON-NLS-1$ //$NON-NLS-2$
		boolean dark = Boolean.parseBoolean(props.getProperty("theme.dark", "true")); //$NON-NLS-1$ //$NON-NLS-2$
		SwtThemeConfiguration base = dark ? IdeThemes.IDE_DARK : IdeThemes.IDE_LIGHT;
		IdeWidgetStyle style = IdeWidgetStyle.fromId(props.getProperty("theme.widgetStyle", base.getWidgetStyle().getId())); //$NON-NLS-1$
		Builder builder = base.toBuilder(id, props.getProperty("theme.name", id).trim()) //$NON-NLS-1$
				.e4ThemeId(props.getProperty("theme.e4Id", E4_THEME_PREFIX + id).trim()) //$NON-NLS-1$
				.category(props.getProperty("theme.category", "Custom IDE Themes")) //$NON-NLS-1$ //$NON-NLS-2$
				.description(props.getProperty("theme.description", "")) //$NON-NLS-1$ //$NON-NLS-2$
				.dark(dark)
				.highContrast(Boolean.parseBoolean(props.getProperty("theme.highContrast", "false"))) //$NON-NLS-1$ //$NON-NLS-2$
				.widgetStyle(style)
				.cornerRadius(Integer.parseInt(props.getProperty("theme.cornerRadius", Integer.toString(style.getButtonRadius())))) //$NON-NLS-1$
				.tabAccentHeight(Integer.parseInt(props.getProperty("theme.tabAccentHeight", Integer.toString(style.getTabAccentHeight())))); //$NON-NLS-1$
		for (String propName : props.stringPropertyNames()) {
			if (propName.startsWith("color.")) { //$NON-NLS-1$
				String tokenKey = propName.substring("color.".length()); //$NON-NLS-1$
				builder.color(tokenKey, parseHex(props.getProperty(propName)));
			}
		}
		return builder.build();
	}

	public Builder toBuilder(String newId, String newName) {
		Builder b = new Builder(newId, newName)
				.category(category)
				.description(description)
				.dark(dark)
				.highContrast(highContrast)
				.systemColorsEnabled(systemColorsEnabled)
				.widgetStyle(widgetStyle)
				.cornerRadius(cornerRadius)
				.tabAccentHeight(tabAccentHeight);
		b.tokens.putAll(this.rgbTokens);
		return b;
	}

	public static RGB parseHex(String hex) {
		if (hex == null) {
			SWT.error(SWT.ERROR_NULL_ARGUMENT);
		}
		String clean = hex.trim();
		if (clean.startsWith("#")) { //$NON-NLS-1$
			clean = clean.substring(1);
		}
		if (clean.length() == 3) {
			clean = "" + clean.charAt(0) + clean.charAt(0) //$NON-NLS-1$
					+ clean.charAt(1) + clean.charAt(1)
					+ clean.charAt(2) + clean.charAt(2);
		}
		if (clean.length() != 6) {
			SWT.error(SWT.ERROR_INVALID_ARGUMENT);
		}
		int value = Integer.parseInt(clean, 16);
		return new RGB((value >> 16) & 0xFF, (value >> 8) & 0xFF, value & 0xFF);
	}

	public static String toHex(RGB rgb) {
		return String.format("#%02X%02X%02X", rgb.red, rgb.green, rgb.blue); //$NON-NLS-1$
	}

	public static Builder builder(String id, String name) {
		return new Builder(id, name);
	}

	public static final class Builder {
		private final String id;
		private String e4ThemeId;
		private final String name;
		private String category = "Core Modern & Classic"; //$NON-NLS-1$
		private String description = ""; //$NON-NLS-1$
		private boolean dark;
		private boolean highContrast;
		private boolean systemColorsEnabled = true;
		private IdeWidgetStyle widgetStyle = IdeWidgetStyle.FLUENT_SUBTLE;
		private int cornerRadius = -1;
		private int tabAccentHeight = -1;
		private final Map<String, RGB> tokens = new LinkedHashMap<>();

		public Builder(String id, String name) {
			if (id == null || name == null) {
				SWT.error(SWT.ERROR_NULL_ARGUMENT);
			}
			this.id = id;
			this.name = name;
		}

		public Builder e4ThemeId(String e4ThemeId) {
			this.e4ThemeId = e4ThemeId;
			return this;
		}

		public Builder category(String category) {
			this.category = category != null ? category : ""; //$NON-NLS-1$
			return this;
		}

		public Builder description(String description) {
			this.description = description;
			return this;
		}

		public Builder dark(boolean dark) {
			this.dark = dark;
			return this;
		}

		public Builder highContrast(boolean highContrast) {
			this.highContrast = highContrast;
			return this;
		}

		public Builder systemColorsEnabled(boolean enabled) {
			this.systemColorsEnabled = enabled;
			return this;
		}

		public Builder widgetStyle(IdeWidgetStyle widgetStyle) {
			this.widgetStyle = widgetStyle != null ? widgetStyle : IdeWidgetStyle.FLUENT_SUBTLE;
			return this;
		}

		public Builder cornerRadius(int cornerRadius) {
			this.cornerRadius = Math.max(0, cornerRadius);
			return this;
		}

		public Builder tabAccentHeight(int tabAccentHeight) {
			this.tabAccentHeight = Math.max(0, tabAccentHeight);
			return this;
		}

		public Builder color(String key, String hex) {
			tokens.put(key, parseHex(hex));
			return this;
		}

		public Builder color(String key, RGB rgb) {
			tokens.put(key, rgb);
			return this;
		}

		public SwtThemeConfiguration build() {
			return new SwtThemeConfiguration(this);
		}
	}
}
