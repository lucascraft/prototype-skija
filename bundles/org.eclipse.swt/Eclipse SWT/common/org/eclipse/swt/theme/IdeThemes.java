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

import static org.eclipse.swt.theme.SwtThemeConfiguration.*;

import java.util.List;

import org.eclipse.swt.graphics.RGB;

/**
 * Built-in catalog of 28 vendor-agnostic IDE color themes for Skija-backed SWT,
 * JFace, and Eclipse Workbench.
 * <p>
 * Organized into four categories:
 * <ul>
 *   <li><b>Core Modern &amp; Classic</b> (Dark, Dark Modern, Light, Light Modern,
 *       Classic Blue, Blue Extra Contrast, Quiet Light)</li>
 *   <li><b>High Contrast &amp; Accessibility</b> (High Contrast Dark, High Contrast Light,
 *       High Contrast Amber)</li>
 *   <li><b>Developer &amp; Syntax Classics</b> (One Dark, Dracula, Monokai, Nord,
 *       Solarized Dark, Solarized Light, Tokyo Night, Mocha Pastel, Warm Retro Dark,
 *       Slate Midnight)</li>
 *   <li><b>Atmospheric &amp; Tinted</b> (Deep Abyss, Tomorrow Blue, Cool Breeze,
 *       Sunny Day, Velvet Plum, Crimson Ember, Emerald Forest, Rose Dawn)</li>
 * </ul>
 * </p>
 */
public final class IdeThemes {

	public static final String CAT_CORE = "Core Modern & Classic"; //$NON-NLS-1$
	public static final String CAT_HIGH_CONTRAST = "High Contrast & Accessibility"; //$NON-NLS-1$
	public static final String CAT_DEVELOPER = "Developer & Syntax Classics"; //$NON-NLS-1$
	public static final String CAT_ATMOSPHERIC = "Atmospheric & Tinted"; //$NON-NLS-1$

	// 1. Core Modern & Classic IDs
	public static final String ID_IDE_DARK = "ide_dark"; //$NON-NLS-1$
	public static final String ID_IDE_DARK_MODERN = "ide_dark_modern"; //$NON-NLS-1$
	public static final String ID_IDE_LIGHT = "ide_light"; //$NON-NLS-1$
	public static final String ID_IDE_LIGHT_MODERN = "ide_light_modern"; //$NON-NLS-1$
	public static final String ID_IDE_BLUE = "ide_blue"; //$NON-NLS-1$
	public static final String ID_IDE_BLUE_EXTRA_CONTRAST = "ide_blue_extra_contrast"; //$NON-NLS-1$
	public static final String ID_IDE_QUIET_LIGHT = "ide_quiet_light"; //$NON-NLS-1$

	// 2. High Contrast & Accessibility IDs
	public static final String ID_IDE_HIGH_CONTRAST = "ide_high_contrast"; //$NON-NLS-1$
	public static final String ID_IDE_HIGH_CONTRAST_LIGHT = "ide_high_contrast_light"; //$NON-NLS-1$
	public static final String ID_IDE_HIGH_CONTRAST_AMBER = "ide_high_contrast_amber"; //$NON-NLS-1$

	// 3. Developer & Syntax Classics IDs
	public static final String ID_IDE_ONE_DARK = "ide_one_dark"; //$NON-NLS-1$
	public static final String ID_IDE_DRACULA = "ide_dracula"; //$NON-NLS-1$
	public static final String ID_IDE_MONOKAI = "ide_monokai"; //$NON-NLS-1$
	public static final String ID_IDE_NORD = "ide_nord"; //$NON-NLS-1$
	public static final String ID_IDE_SOLARIZED_DARK = "ide_solarized_dark"; //$NON-NLS-1$
	public static final String ID_IDE_SOLARIZED_LIGHT = "ide_solarized_light"; //$NON-NLS-1$
	public static final String ID_IDE_TOKYO_NIGHT = "ide_tokyo_night"; //$NON-NLS-1$
	public static final String ID_IDE_MOCHA_PASTEL = "ide_mocha_pastel"; //$NON-NLS-1$
	public static final String ID_IDE_GRUVBOX_DARK = "ide_gruvbox_dark"; //$NON-NLS-1$
	public static final String ID_IDE_SLATE_MIDNIGHT = "ide_slate_midnight"; //$NON-NLS-1$

	// 4. Atmospheric & Tinted IDs
	public static final String ID_IDE_ABYSS = "ide_abyss"; //$NON-NLS-1$
	public static final String ID_IDE_TOMORROW_BLUE = "ide_tomorrow_blue"; //$NON-NLS-1$
	public static final String ID_IDE_COOL_BREEZE = "ide_cool_breeze"; //$NON-NLS-1$
	public static final String ID_IDE_SUNNY_DAY = "ide_sunny_day"; //$NON-NLS-1$
	public static final String ID_IDE_VELVET_PLUM = "ide_velvet_plum"; //$NON-NLS-1$
	public static final String ID_IDE_CRIMSON_EMBER = "ide_crimson_ember"; //$NON-NLS-1$
	public static final String ID_IDE_EMERALD_FOREST = "ide_emerald_forest"; //$NON-NLS-1$
	public static final String ID_IDE_ROSE_DAWN = "ide_rose_dawn"; //$NON-NLS-1$

	// =========================================================================
	// CATEGORY 1: CORE MODERN & CLASSIC IDE THEMES (7)
	// =========================================================================

	/** 1. IDE Dark */
	public static final SwtThemeConfiguration IDE_DARK = createPalette(
			ID_IDE_DARK, "IDE Dark", CAT_CORE,
			"Classic charcoal IDE dark workbench (#2D2D30 / #252526 / #1E1E1E) with #007ACC blue accent.",
			true, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#2D2D30", "#F1F1F1", "#252526", "#CCCCCC", "#2D2D30", "#D0D0D0", "#007ACC", "#FFFFFF",
			"#1E1E1E", "#DCDCDC", "#282828", "#2B91AF", "#264F78", "#FFFFFF",
			"#333337", "#3F3F46", "#3E3E42", "#4E4E52",
			"#007ACC", "#1C97EA", "#005A9E", "#FFFFFF",
			"#007ACC", "#FFFFFF",
			"#1E1E1E", "#FFFFFF", "#007ACC", "#2D2D30", "#969696", "#38383D",
			"#3E3E40", "#094771", "#37373D", "#6D6D6D", "#3794FF"
	);

	/** 2. IDE Dark Modern */
	public static final SwtThemeConfiguration IDE_DARK_MODERN = createPalette(
			ID_IDE_DARK_MODERN, "IDE Dark Modern", CAT_CORE,
			"Contemporary neutral dark IDE (#181818 chrome / #1F1F1F editor) with crisp #0078D4 accent and rounded geometry.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#181818", "#CCCCCC", "#181818", "#CCCCCC", "#1F1F1F", "#CCCCCC", "#0078D4", "#FFFFFF",
			"#1F1F1F", "#CCCCCC", "#282828", "#6E7681", "#264F78", "#FFFFFF",
			"#2A2A2A", "#2B2B2B", "#313131", "#3C3C3C",
			"#0078D4", "#026EC1", "#005FB8", "#FFFFFF",
			"#181818", "#CCCCCC",
			"#1F1F1F", "#FFFFFF", "#0078D4", "#181818", "#9D9D9D", "#2B2B2B",
			"#2A2D2E", "#04395E", "#37373D", "#6E6E6E", "#4DAafc"
	);

	/** 3. IDE Light */
	public static final SwtThemeConfiguration IDE_LIGHT = createPalette(
			ID_IDE_LIGHT, "IDE Light", CAT_CORE,
			"Clean silver-grey IDE light frame (#EEEEF2 / #F5F5F5) with pure white editors and #007ACC accent.",
			false, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#EEEEF2", "#1E1E1E", "#F5F5F5", "#1E1E1E", "#EEEEF2", "#444444", "#007ACC", "#FFFFFF",
			"#FFFFFF", "#1E1E1E", "#EAEAF2", "#2B91AF", "#ADD6FF", "#000000",
			"#FFFFFF", "#CCCEDB", "#ECECF0", "#C9DEF5",
			"#007ACC", "#1C97EA", "#005A9E", "#FFFFFF",
			"#007ACC", "#FFFFFF",
			"#FFFFFF", "#1E1E1E", "#007ACC", "#EEEEF2", "#555555", "#C9DEF5",
			"#E8EFF7", "#0078D7", "#CCCEDB", "#A2A4A5", "#0066CC"
	);

	/** 4. IDE Light Modern */
	public static final SwtThemeConfiguration IDE_LIGHT_MODERN = createPalette(
			ID_IDE_LIGHT_MODERN, "IDE Light Modern", CAT_CORE,
			"Contemporary bright IDE (#F8F8F8 chrome / #FFFFFF editor) with #005FB8 accent and smooth rounded controls.",
			false, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#F8F8F8", "#3B3B3B", "#F8F8F8", "#3B3B3B", "#F3F3F3", "#3B3B3B", "#005FB8", "#FFFFFF",
			"#FFFFFF", "#3B3B3B", "#F5F7FA", "#6E7681", "#ADD6FF", "#000000",
			"#FFFFFF", "#E5E5E5", "#EFEFEF", "#E2ECF7",
			"#005FB8", "#0258A8", "#004C94", "#FFFFFF",
			"#F8F8F8", "#3B3B3B",
			"#FFFFFF", "#3B3B3B", "#005FB8", "#F8F8F8", "#868686", "#ECECEC",
			"#F2F2F2", "#E8F0FE", "#E4E6F1", "#A0A0A0", "#005FB8"
	);

	/** 5. IDE Classic Blue */
	public static final SwtThemeConfiguration IDE_BLUE = createPalette(
			ID_IDE_BLUE, "IDE Classic Blue", CAT_CORE,
			"Classic steel-navy IDE frame (#293955 / #D6DBE9) with warm gold active tab accent and crisp white editor.",
			false, false, IdeWidgetStyle.FLAT_SQUARE,
			"#D6DBE9", "#1E1E1E", "#EEEEF2", "#1E1E1E", "#4D6082", "#FFFFFF", "#FFF29D", "#1E1E1E",
			"#FFFFFF", "#1E1E1E", "#EEF3FA", "#2B91AF", "#99C9EF", "#000000",
			"#FFFFFF", "#8E9BBC", "#E7EBF5", "#FDF4BF",
			"#293955", "#364E6F", "#1B293E", "#FFFFFF",
			"#293955", "#FFFFFF",
			"#FFF29D", "#1B293E", "#E5C365", "#364E6F", "#FFFFFF", "#5B7199",
			"#E2E8F3", "#3399FF", "#CFD6E5", "#8A919E", "#00539C"
	);

	/** 6. IDE Classic Blue (Extra Contrast) */
	public static final SwtThemeConfiguration IDE_BLUE_EXTRA_CONTRAST = createPalette(
			ID_IDE_BLUE_EXTRA_CONTRAST, "IDE Classic Blue (Extra Contrast)", CAT_CORE,
			"High-legibility navy IDE (#1B293E) with sharpened borders and pure black-on-white contrast.",
			false, false, IdeWidgetStyle.FLAT_SQUARE,
			"#C4CCE0", "#000000", "#FFFFFF", "#000000", "#293955", "#FFFFFF", "#FFE875", "#000000",
			"#FFFFFF", "#000000", "#E6EEF8", "#005A9E", "#75B8F0", "#000000",
			"#FFFFFF", "#5B7199", "#DCE3F2", "#FCEB92",
			"#005A9E", "#007ACC", "#003E6B", "#FFFFFF",
			"#1B293E", "#FFFFFF",
			"#FFE875", "#000000", "#005A9E", "#1B293E", "#FFFFFF", "#364E6F",
			"#DCE6F5", "#005A9E", "#B8C4DC", "#6E7785", "#004578"
	);

	/** 7. IDE Quiet Light */
	public static final SwtThemeConfiguration IDE_QUIET_LIGHT = createPalette(
			ID_IDE_QUIET_LIGHT, "IDE Quiet Light", CAT_CORE,
			"Low-glare paper-toned light IDE (#F5F5F5 editor / #EDE8EF sidebar) with soft #7A3E9D amethyst accents.",
			false, false, IdeWidgetStyle.SOFT_PILL,
			"#EDE8EF", "#333333", "#F2EEF4", "#333333", "#E4DCE8", "#4A3F55", "#7A3E9D", "#FFFFFF",
			"#F5F5F5", "#333333", "#E4F6D4", "#9D79B8", "#C9D0D9", "#000000",
			"#FFFFFF", "#D4C9DC", "#EAE3EE", "#DFD3E8",
			"#7A3E9D", "#9153B5", "#5F2D7D", "#FFFFFF",
			"#705697", "#FFFFFF",
			"#F5F5F5", "#333333", "#7A3E9D", "#E6DFEA", "#70667A", "#DDD3E3",
			"#E9E2EE", "#7A3E9D", "#D8CFE0", "#9E95A6", "#6B338C"
	);

	// =========================================================================
	// CATEGORY 2: HIGH CONTRAST & ACCESSIBILITY IDE THEMES (3)
	// =========================================================================

	/** 8. IDE High Contrast Dark */
	public static final SwtThemeConfiguration IDE_HIGH_CONTRAST = createPalette(
			ID_IDE_HIGH_CONTRAST, "IDE High Contrast Dark", CAT_HIGH_CONTRAST,
			"WCAG AAA High Contrast Dark (#000000 canvas, #FFFFFF 2px borders, #1AEBFF cyan & #FFFF00 focus highlights).",
			true, true, IdeWidgetStyle.HIGH_CONTRAST_OUTLINE,
			"#000000", "#FFFFFF", "#000000", "#FFFFFF", "#000000", "#FFFFFF", "#1AEBFF", "#000000",
			"#000000", "#FFFFFF", "#141414", "#1AEBFF", "#1AEBFF", "#000000",
			"#000000", "#FFFFFF", "#000000", "#1A3B47",
			"#1AEBFF", "#FFFF00", "#00B7C3", "#000000",
			"#000000", "#FFFF00",
			"#000000", "#FFFF00", "#FFFF00", "#000000", "#FFFFFF", "#1A3B47",
			"#14303A", "#1AEBFF", "#333333", "#3FF23F", "#3FF23F"
	);

	/** 9. IDE High Contrast Light */
	public static final SwtThemeConfiguration IDE_HIGH_CONTRAST_LIGHT = createPalette(
			ID_IDE_HIGH_CONTRAST_LIGHT, "IDE High Contrast Light", CAT_HIGH_CONTRAST,
			"WCAG AAA High Contrast Light (#FFFFFF canvas, #000000 2px ink borders, #0F4A85 deep navy highlights).",
			false, true, IdeWidgetStyle.HIGH_CONTRAST_OUTLINE,
			"#FFFFFF", "#000000", "#FFFFFF", "#000000", "#FFFFFF", "#000000", "#0F4A85", "#FFFFFF",
			"#FFFFFF", "#000000", "#F0F4F8", "#0F4A85", "#0F4A85", "#FFFFFF",
			"#FFFFFF", "#000000", "#FFFFFF", "#D6E6F5",
			"#0F4A85", "#005FB8", "#093159", "#FFFFFF",
			"#0F4A85", "#FFFFFF",
			"#FFFFFF", "#000000", "#0F4A85", "#F2F2F2", "#000000", "#D6E6F5",
			"#E6F0FA", "#0F4A85", "#CCCCCC", "#666666", "#003B73"
	);

	/** 10. IDE High Contrast Amber */
	public static final SwtThemeConfiguration IDE_HIGH_CONTRAST_AMBER = createPalette(
			ID_IDE_HIGH_CONTRAST_AMBER, "IDE High Contrast Amber", CAT_HIGH_CONTRAST,
			"Zero-blue-light CRT phosphor amber high-contrast IDE (#0A0800 background, #FFB000 amber ink & #FFD700 focus).",
			true, true, IdeWidgetStyle.HIGH_CONTRAST_OUTLINE,
			"#0A0800", "#FFB000", "#0A0800", "#FFB000", "#120E00", "#FFB000", "#FFB000", "#0A0800",
			"#0A0800", "#FFB000", "#1C1500", "#FFD700", "#FFB000", "#0A0800",
			"#0F0B00", "#FFB000", "#140F00", "#2E2200",
			"#FFD700", "#FFE44D", "#CC8D00", "#0A0800",
			"#140F00", "#FFD700",
			"#0A0800", "#FFD700", "#FFD700", "#120E00", "#CC8D00", "#261C00",
			"#241B00", "#FFB000", "#332600", "#805800", "#FFD700"
	);

	// =========================================================================
	// CATEGORY 3: DEVELOPER & SYNTAX CLASSICS (10)
	// =========================================================================

	/** 11. IDE One Dark */
	public static final SwtThemeConfiguration IDE_ONE_DARK = createPalette(
			ID_IDE_ONE_DARK, "IDE One Dark", CAT_DEVELOPER,
			"Balanced slate-charcoal IDE (#21252B chrome / #282C34 editor) with #528BFF royal blue accent.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#21252B", "#ABB2BF", "#21252B", "#ABB2BF", "#181A1F", "#9DA5B4", "#528BFF", "#FFFFFF",
			"#282C34", "#ABB2BF", "#2C313C", "#636D83", "#3E4451", "#FFFFFF",
			"#1D1F23", "#181A1F", "#2C313A", "#383E4A",
			"#528BFF", "#6D9EFF", "#3B74EB", "#FFFFFF",
			"#21252B", "#9DA5B4",
			"#282C34", "#D7DAE0", "#528BFF", "#21252B", "#7F848E", "#2C313A",
			"#2C313A", "#323842", "#2C313A", "#5C6370", "#61AFEF"
	);

	/** 12. IDE Dracula */
	public static final SwtThemeConfiguration IDE_DRACULA = createPalette(
			ID_IDE_DRACULA, "IDE Dracula", CAT_DEVELOPER,
			"Iconic dark violet-slate IDE (#21222C chrome / #282A36 editor) with #BD93F9 purple and #FF79C6 pink highlights.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#191A21", "#F8F8F2", "#21222C", "#F8F8F2", "#191A21", "#BD93F9", "#BD93F9", "#191A21",
			"#282A36", "#F8F8F2", "#343746", "#6272A4", "#44475A", "#F8F8F2",
			"#21222C", "#44475A", "#343746", "#44475A",
			"#BD93F9", "#FF79C6", "#9B6BDF", "#191A21",
			"#191A21", "#F8F8F2",
			"#282A36", "#F8F8F2", "#FF79C6", "#21222C", "#6272A4", "#343746",
			"#343746", "#44475A", "#313342", "#6272A4", "#8BE9FD"
	);

	/** 13. IDE Monokai */
	public static final SwtThemeConfiguration IDE_MONOKAI = createPalette(
			ID_IDE_MONOKAI, "IDE Monokai", CAT_DEVELOPER,
			"Warm espresso-charcoal IDE (#1E1F1C chrome / #272822 editor) with vibrant #A6E22E lime & #FD971F orange accents.",
			true, false, IdeWidgetStyle.FLAT_SQUARE,
			"#1E1F1C", "#F8F8F2", "#1E1F1C", "#F8F8F2", "#171814", "#CFCFC2", "#A6E22E", "#1E1F1C",
			"#272822", "#F8F8F2", "#3E3D32", "#90908A", "#49483E", "#F8F8F2",
			"#22231E", "#414339", "#34352F", "#49483E",
			"#FD971F", "#A6E22E", "#E07D0B", "#1E1F1C",
			"#414339", "#F8F8F2",
			"#272822", "#F8F8F2", "#FD971F", "#1E1F1C", "#88846F", "#34352F",
			"#383830", "#49483E", "#34352F", "#75715E", "#66D9EF"
	);

	/** 14. IDE Nord */
	public static final SwtThemeConfiguration IDE_NORD = createPalette(
			ID_IDE_NORD, "IDE Nord", CAT_DEVELOPER,
			"Arctic polar-night slate IDE (#242933 chrome / #2E3440 editor) with #88C0D0 frost cyan accent.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#242933", "#D8DEE9", "#242933", "#D8DEE9", "#1E222A", "#E5E9F0", "#5E81AC", "#ECEFF4",
			"#2E3440", "#D8DEE9", "#3B4252", "#616E88", "#434C5E", "#ECEFF4",
			"#292E39", "#3B4252", "#3B4252", "#434C5E",
			"#88C0D0", "#8FBCBB", "#5E81AC", "#2E3440",
			"#2E3440", "#88C0D0",
			"#2E3440", "#ECEFF4", "#88C0D0", "#242933", "#7B88A1", "#3B4252",
			"#3B4252", "#434C5E", "#353C4A", "#616E88", "#81A1C1"
	);

	/** 15. IDE Solarized Dark */
	public static final SwtThemeConfiguration IDE_SOLARIZED_DARK = createPalette(
			ID_IDE_SOLARIZED_DARK, "IDE Solarized Dark", CAT_DEVELOPER,
			"Precision CIELAB deep-teal dark IDE (#00212B chrome / #002B36 editor) with #268BD2 blue and #2AA198 cyan accents.",
			true, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#00212B", "#93A1A1", "#002530", "#839496", "#073642", "#93A1A1", "#268BD2", "#FDF6E3",
			"#002B36", "#839496", "#073642", "#586E75", "#0B4F6C", "#FDF6E3",
			"#073642", "#0D4756", "#073642", "#0F4B5C",
			"#268BD2", "#2AA198", "#1A6CA8", "#FDF6E3",
			"#073642", "#93A1A1",
			"#002B36", "#EEE8D5", "#2AA198", "#00212B", "#657B83", "#073642",
			"#073642", "#0B4F6C", "#073642", "#586E75", "#268BD2"
	);

	/** 16. IDE Solarized Light */
	public static final SwtThemeConfiguration IDE_SOLARIZED_LIGHT = createPalette(
			ID_IDE_SOLARIZED_LIGHT, "IDE Solarized Light", CAT_DEVELOPER,
			"Warm parchment CIELAB light IDE (#EEE8D5 chrome / #FDF6E3 editor) with #268BD2 blue & #2AA198 cyan accents.",
			false, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#E6DFCB", "#586E75", "#EEE8D5", "#586E75", "#E1DAC4", "#586E75", "#268BD2", "#FDF6E3",
			"#FDF6E3", "#657B83", "#EEE8D5", "#93A1A1", "#D3CBB7", "#073642",
			"#FDF6E3", "#D3CBB7", "#E8E1CD", "#DDD5BF",
			"#268BD2", "#2AA198", "#1B6DA8", "#FDF6E3",
			"#EEE8D5", "#586E75",
			"#FDF6E3", "#073642", "#268BD2", "#E6DFCB", "#657B83", "#DDD5BF",
			"#E6DFCB", "#268BD2", "#DDD5BF", "#93A1A1", "#268BD2"
	);

	/** 17. IDE Tokyo Night */
	public static final SwtThemeConfiguration IDE_TOKYO_NIGHT = createPalette(
			ID_IDE_TOKYO_NIGHT, "IDE Tokyo Night", CAT_DEVELOPER,
			"Midnight neon-indigo IDE (#16161E chrome / #1A1B26 editor) with #7AA2F7 sky blue accent and bottom-underlined tabs.",
			true, false, IdeWidgetStyle.BOTTOM_UNDERLINE,
			"#16161E", "#A9B1D6", "#16161E", "#A9B1D6", "#13131A", "#A9B1D6", "#3D59A1", "#FFFFFF",
			"#1A1B26", "#C0CAF5", "#24283B", "#565F89", "#283457", "#FFFFFF",
			"#1F2335", "#292E42", "#24283B", "#2F3549",
			"#7AA2F7", "#89DDFF", "#3D59A1", "#16161E",
			"#16161E", "#7AA2F7",
			"#1A1B26", "#C0CAF5", "#7AA2F7", "#16161E", "#565F89", "#24283B",
			"#24283B", "#283457", "#1F2335", "#565F89", "#7DCFFF"
	);

	/** 18. IDE Mocha Pastel */
	public static final SwtThemeConfiguration IDE_MOCHA_PASTEL = createPalette(
			ID_IDE_MOCHA_PASTEL, "IDE Mocha Pastel", CAT_DEVELOPER,
			"Soothing espresso-pastel dark IDE (#181825 chrome / #1E1E2E editor) with #89B4FA periwinkle & soft pill controls.",
			true, false, IdeWidgetStyle.SOFT_PILL,
			"#11111B", "#CDD6F4", "#181825", "#CDD6F4", "#11111B", "#BAC2DE", "#89B4FA", "#11111B",
			"#1E1E2E", "#CDD6F4", "#2A2B3C", "#6C7086", "#45475A", "#CDD6F4",
			"#181825", "#313244", "#313244", "#45475A",
			"#89B4FA", "#B4BEFE", "#74C7EC", "#11111B",
			"#11111B", "#CDD6F4",
			"#1E1E2E", "#CDD6F4", "#CBA6F7", "#181825", "#6C7086", "#313244",
			"#313244", "#45475A", "#2A2B3C", "#6C7086", "#89DCEB"
	);

	/** 19. IDE Warm Retro Dark */
	public static final SwtThemeConfiguration IDE_GRUVBOX_DARK = createPalette(
			ID_IDE_GRUVBOX_DARK, "IDE Warm Retro Dark", CAT_DEVELOPER,
			"Earthy retro groove dark IDE (#1D2021 chrome / #282828 editor) with #EBDBB2 cream text and #FE8019 amber accent.",
			true, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#1D2021", "#EBDBB2", "#1D2021", "#EBDBB2", "#141617", "#D5C4A1", "#D65D0E", "#FBF1C7",
			"#282828", "#EBDBB2", "#32302F", "#928374", "#504945", "#FBF1C7",
			"#1D2021", "#3C3836", "#3C3836", "#504945",
			"#FE8019", "#FABD2F", "#D65D0E", "#1D2021",
			"#3C3836", "#EBDBB2",
			"#282828", "#FBF1C7", "#FE8019", "#1D2021", "#928374", "#3C3836",
			"#3C3836", "#504945", "#32302F", "#7C6F64", "#83A598"
	);

	/** 20. IDE Slate Midnight */
	public static final SwtThemeConfiguration IDE_SLATE_MIDNIGHT = createPalette(
			ID_IDE_SLATE_MIDNIGHT, "IDE Slate Midnight", CAT_DEVELOPER,
			"Crisp obsidian-slate dark IDE (#010409 / #0D1117 editor / #161B22 panels) with #2F81F7 sapphire accent.",
			true, false, IdeWidgetStyle.BOTTOM_UNDERLINE,
			"#010409", "#E6EDF3", "#161B22", "#E6EDF3", "#010409", "#8B949E", "#1F6FEB", "#FFFFFF",
			"#0D1117", "#E6EDF3", "#161B22", "#6E7681", "#1F4277", "#FFFFFF",
			"#0D1117", "#30363D", "#21262D", "#30363D",
			"#2F81F7", "#58A6FF", "#1F6FEB", "#FFFFFF",
			"#161B22", "#E6EDF3",
			"#0D1117", "#E6EDF3", "#F78166", "#010409", "#8B949E", "#161B22",
			"#21262D", "#1F6FEB", "#21262D", "#6E7681", "#58A6FF"
	);

	// =========================================================================
	// CATEGORY 4: ATMOSPHERIC & TINTED IDE THEMES (8)
	// =========================================================================

	/** 21. IDE Deep Abyss */
	public static final SwtThemeConfiguration IDE_ABYSS = createPalette(
			ID_IDE_ABYSS, "IDE Deep Abyss", CAT_ATMOSPHERIC,
			"Deep ocean midnight IDE (#060621 chrome / #000C18 editor) with bioluminescent #0088FF blue highlights.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#060621", "#85A2C2", "#051336", "#99B3CC", "#081C4A", "#99B3CC", "#0063B1", "#FFFFFF",
			"#000C18", "#B4C7DB", "#082050", "#406385", "#0E3A6E", "#FFFFFF",
			"#051336", "#153263", "#0B224F", "#123473",
			"#0088FF", "#33A0FF", "#005BB5", "#FFFFFF",
			"#082050", "#B4C7DB",
			"#000C18", "#FFFFFF", "#0088FF", "#051336", "#5E7C9E", "#0B224F",
			"#0B2559", "#0E4180", "#081D45", "#4A6685", "#38A6FF"
	);

	/** 22. IDE Tomorrow Blue */
	public static final SwtThemeConfiguration IDE_TOMORROW_BLUE = createPalette(
			ID_IDE_TOMORROW_BLUE, "IDE Tomorrow Blue", CAT_ATMOSPHERIC,
			"Rich sapphire-navy IDE (#001733 chrome / #002451 editor) with crisp white code and #4B9EFF sky accents.",
			true, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#001733", "#FFFFFF", "#001C40", "#E6F0FF", "#001126", "#BBDAFF", "#0050A8", "#FFFFFF",
			"#002451", "#FFFFFF", "#00346E", "#7285B7", "#003F8E", "#FFFFFF",
			"#001733", "#003F8E", "#00346E", "#004999",
			"#4B9EFF", "#78B7FF", "#0066CC", "#001733",
			"#001126", "#BBDAFF",
			"#002451", "#FFFFFF", "#FFC58F", "#001733", "#7285B7", "#00346E",
			"#00346E", "#004B9E", "#002E66", "#5A739E", "#99FFFF"
	);

	/** 23. IDE Cool Breeze */
	public static final SwtThemeConfiguration IDE_COOL_BREEZE = createPalette(
			ID_IDE_COOL_BREEZE, "IDE Cool Breeze", CAT_ATMOSPHERIC,
			"Refreshing icy-azure light IDE (#E3EEF8 shell / #EDF4FB panels) with #006CBE ocean blue accent.",
			false, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#E3EEF8", "#182635", "#EDF4FB", "#182635", "#D7E7F5", "#2C4257", "#006CBE", "#FFFFFF",
			"#FFFFFF", "#182635", "#ECF4FC", "#1D78A8", "#B3D8F7", "#0B1824",
			"#FFFFFF", "#B8D0E8", "#E5F0FA", "#C7E0F7",
			"#006CBE", "#1A85D6", "#005294", "#FFFFFF",
			"#006CBE", "#FFFFFF",
			"#FFFFFF", "#0E2238", "#006CBE", "#DCEAF7", "#415B76", "#C7E0F7",
			"#DFEEFA", "#006CBE", "#C5DCF0", "#8EA4BA", "#005FB8"
	);

	/** 24. IDE Sunny Day */
	public static final SwtThemeConfiguration IDE_SUNNY_DAY = createPalette(
			ID_IDE_SUNNY_DAY, "IDE Sunny Day", CAT_ATMOSPHERIC,
			"Warm sand-gold light IDE (#F7EFE2 shell / #FFFDF9 editor) with #C26B00 amber accent.",
			false, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#F7EFE2", "#2B2118", "#FBF6EE", "#2B2118", "#F0E4D0", "#4F3E2E", "#C26B00", "#FFFFFF",
			"#FFFDF9", "#2B2118", "#F8F0E3", "#9C5700", "#F7D89C", "#1F160E",
			"#FFFFFF", "#DFCBB0", "#F4E9D8", "#F2D8B3",
			"#C26B00", "#DB7B05", "#995400", "#FFFFFF",
			"#C26B00", "#FFFFFF",
			"#FFFDF9", "#2B2118", "#C26B00", "#EFE3CF", "#66523E", "#F2D8B3",
			"#F5EAD9", "#C26B00", "#E6D5BC", "#A69583", "#A85800"
	);

	/** 25. IDE Velvet Plum */
	public static final SwtThemeConfiguration IDE_VELVET_PLUM = createPalette(
			ID_IDE_VELVET_PLUM, "IDE Velvet Plum", CAT_ATMOSPHERIC,
			"Deep royal-plum dark IDE (#241B2F shell / #171120 editor) with #A855F7 amethyst & violet accents.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#241B2F", "#F2ECF9", "#1E1628", "#DFD6EC", "#281E35", "#C8B8DF", "#8B3F9E", "#FFFFFF",
			"#171120", "#EAE2F5", "#231A30", "#A78BFA", "#4C2878", "#FFFFFF",
			"#2B2038", "#433259", "#332642", "#46345B",
			"#A855F7", "#C084FC", "#7E22CE", "#FFFFFF",
			"#68217A", "#FFFFFF",
			"#171120", "#FFFFFF", "#A855F7", "#241B2F", "#A393BA", "#372948",
			"#2F233E", "#5B2C86", "#342744", "#75648C", "#C084FC"
	);

	/** 26. IDE Crimson Ember */
	public static final SwtThemeConfiguration IDE_CRIMSON_EMBER = createPalette(
			ID_IDE_CRIMSON_EMBER, "IDE Crimson Ember", CAT_ATMOSPHERIC,
			"Glowing ember dark IDE (#2B1B1E shell / #1A1012 editor) with bold #E03E52 crimson highlights.",
			true, false, IdeWidgetStyle.FLUENT_SUBTLE,
			"#2B1B1E", "#F7ECEE", "#231618", "#E6D5D8", "#2E1D20", "#CFAFB5", "#C42B3E", "#FFFFFF",
			"#1A1012", "#F0E1E4", "#27181B", "#F47280", "#691E29", "#FFFFFF",
			"#332024", "#4D2E33", "#3B2428", "#523238",
			"#E03E52", "#F25C6E", "#B52638", "#FFFFFF",
			"#A82032", "#FFFFFF",
			"#1A1012", "#FFFFFF", "#E03E52", "#2B1B1E", "#B09298", "#3D2529",
			"#362124", "#78222E", "#3B2428", "#82646A", "#FB7185"
	);

	/** 27. IDE Emerald Forest */
	public static final SwtThemeConfiguration IDE_EMERALD_FOREST = createPalette(
			ID_IDE_EMERALD_FOREST, "IDE Emerald Forest", CAT_ATMOSPHERIC,
			"Deep evergreen dark IDE (#1A2723 shell / #101917 editor) with #10B981 emerald accents.",
			true, false, IdeWidgetStyle.MODERN_ROUNDED,
			"#1A2723", "#EAF5F1", "#15201D", "#D3E6DF", "#1D2B27", "#A8C7BC", "#0D9468", "#FFFFFF",
			"#101917", "#E2F0EB", "#182622", "#34D399", "#164E3E", "#FFFFFF",
			"#20302B", "#2E4740", "#243832", "#314D45",
			"#10B981", "#34D399", "#059669", "#FFFFFF",
			"#0D7A58", "#FFFFFF",
			"#101917", "#FFFFFF", "#10B981", "#1A2723", "#8AAFA3", "#263B35",
			"#21332E", "#13634B", "#253833", "#5E7D73", "#34D399"
	);

	/** 28. IDE Rose Dawn */
	public static final SwtThemeConfiguration IDE_ROSE_DAWN = createPalette(
			ID_IDE_ROSE_DAWN, "IDE Rose Dawn", CAT_ATMOSPHERIC,
			"Soft dawn-linen light IDE (#F2E9E1 chrome / #FAF4ED editor) with #B4637A rosewood accents and pill geometry.",
			false, false, IdeWidgetStyle.SOFT_PILL,
			"#F2E9E1", "#575279", "#F6EFE8", "#575279", "#EBE0D6", "#575279", "#B4637A", "#FFFFFF",
			"#FAF4ED", "#575279", "#F4EDE8", "#9893A5", "#DFDAD9", "#464261",
			"#FFFAF3", "#DFDAD9", "#EFE6DD", "#E8D8CE",
			"#B4637A", "#D7827E", "#944B60", "#FFFFFF",
			"#B4637A", "#FFFFFF",
			"#FAF4ED", "#575279", "#D7827E", "#EFE6DD", "#797593", "#E8DCD2",
			"#F0E6DD", "#B4637A", "#E4D9D1", "#9893A5", "#907AA9"
	);

	private static final List<SwtThemeConfiguration> ALL_THEMES = List.of(
			// Core Modern & Classic
			IDE_DARK,
			IDE_DARK_MODERN,
			IDE_LIGHT,
			IDE_LIGHT_MODERN,
			IDE_BLUE,
			IDE_BLUE_EXTRA_CONTRAST,
			IDE_QUIET_LIGHT,
			// High Contrast & Accessibility
			IDE_HIGH_CONTRAST,
			IDE_HIGH_CONTRAST_LIGHT,
			IDE_HIGH_CONTRAST_AMBER,
			// Developer & Syntax Classics
			IDE_ONE_DARK,
			IDE_DRACULA,
			IDE_MONOKAI,
			IDE_NORD,
			IDE_SOLARIZED_DARK,
			IDE_SOLARIZED_LIGHT,
			IDE_TOKYO_NIGHT,
			IDE_MOCHA_PASTEL,
			IDE_GRUVBOX_DARK,
			IDE_SLATE_MIDNIGHT,
			// Atmospheric & Tinted
			IDE_ABYSS,
			IDE_TOMORROW_BLUE,
			IDE_COOL_BREEZE,
			IDE_SUNNY_DAY,
			IDE_VELVET_PLUM,
			IDE_CRIMSON_EMBER,
			IDE_EMERALD_FOREST,
			IDE_ROSE_DAWN
	);

	private IdeThemes() {
	}

	public static List<SwtThemeConfiguration> getAllThemes() {
		return ALL_THEMES;
	}

	private static SwtThemeConfiguration createPalette(
			String id,
			String name,
			String category,
			String description,
			boolean dark,
			boolean highContrast,
			IdeWidgetStyle widgetStyle,
			String shellBg,
			String shellFg,
			String viewBg,
			String viewFg,
			String viewHeaderBg,
			String viewHeaderFg,
			String viewHeaderActiveBg,
			String viewHeaderActiveFg,
			String editorBg,
			String editorFg,
			String editorCurrentLine,
			String editorLineNumber,
			String editorSelectionBg,
			String editorSelectionFg,
			String inputBg,
			String border,
			String buttonBg,
			String buttonHover,
			String accent,
			String accentHover,
			String accentPressed,
			String accentFg,
			String statusBarBg,
			String statusBarFg,
			String tabActiveBg,
			String tabActiveFg,
			String tabActiveAccent,
			String tabInactiveBg,
			String tabInactiveFg,
			String tabHoverBg,
			String listHoverBg,
			String listSelectionBg,
			String listUnfocusedSelectionBg,
			String disabledFg,
			String linkColor) {

		RGB borderRgb = parseHex(border);
		RGB viewBgRgb = parseHex(viewBg);
		RGB shellBgRgb = parseHex(shellBg);
		RGB darkShadowRgb = borderRgb.blend(new RGB(0, 0, 0), dark ? 0.45 : 0.30);
		RGB lightHighlightRgb = borderRgb.blend(new RGB(255, 255, 255), dark ? 0.25 : 0.65);
		RGB readOnlyBgRgb = parseHex(inputBg).blend(viewBgRgb, 0.5);
		RGB occurrenceRgb = parseHex(editorSelectionBg).blend(parseHex(editorBg), 0.45);
		RGB searchMatchRgb = dark ? new RGB(122, 78, 18) : new RGB(248, 219, 143);
		RGB tooltipBgRgb = dark ? shellBgRgb.blend(new RGB(255, 255, 255), 0.06) : new RGB(251, 251, 253);

		String selectionTextFg = highContrast
				? (isDarkColor(parseHex(listSelectionBg)) ? "#FFFFFF" : "#000000") //$NON-NLS-1$ //$NON-NLS-2$
				: (isDarkColor(parseHex(listSelectionBg)) ? "#FFFFFF" : viewFg); //$NON-NLS-1$

		return SwtThemeConfiguration.builder(id, name)
				.e4ThemeId(SwtThemeConfiguration.E4_THEME_PREFIX + id)
				.category(category)
				.description(description)
				.dark(dark)
				.highContrast(highContrast)
				.widgetStyle(widgetStyle)
				.cornerRadius(widgetStyle.getButtonRadius())
				.tabAccentHeight(widgetStyle.getTabAccentHeight())
				// Core tokens
				.color(TOKEN_BACKGROUND, viewBg)
				.color(TOKEN_FOREGROUND, viewFg)
				.color(TOKEN_DISABLED, disabledFg)
				// IDE Chrome & Structural tokens
				.color(TOKEN_SHELL_BACKGROUND, shellBg)
				.color(TOKEN_SHELL_FOREGROUND, shellFg)
				.color(TOKEN_VIEW_BACKGROUND, viewBg)
				.color(TOKEN_VIEW_FOREGROUND, viewFg)
				.color(TOKEN_VIEW_HEADER_BACKGROUND, viewHeaderBg)
				.color(TOKEN_VIEW_HEADER_FOREGROUND, viewHeaderFg)
				.color(TOKEN_VIEW_HEADER_ACTIVE_BACKGROUND, viewHeaderActiveBg)
				.color(TOKEN_VIEW_HEADER_ACTIVE_FOREGROUND, viewHeaderActiveFg)
				.color(TOKEN_BORDER, border)
				.color(TOKEN_ACCENT, accent)
				.color(TOKEN_ACCENT_HOVER, accentHover)
				.color(TOKEN_ACCENT_PRESSED, accentPressed)
				.color(TOKEN_ACCENT_FOREGROUND, accentFg)
				.color(TOKEN_STATUSBAR_BACKGROUND, statusBarBg)
				.color(TOKEN_STATUSBAR_FOREGROUND, statusBarFg)
				// Editor tokens
				.color(TOKEN_EDITOR_BACKGROUND, editorBg)
				.color(TOKEN_EDITOR_FOREGROUND, editorFg)
				.color(TOKEN_EDITOR_CURRENT_LINE, editorCurrentLine)
				.color(TOKEN_EDITOR_LINE_NUMBER, editorLineNumber)
				.color(TOKEN_EDITOR_SELECTION_BACKGROUND, editorSelectionBg)
				.color(TOKEN_EDITOR_SELECTION_FOREGROUND, editorSelectionFg)
				.color(TOKEN_EDITOR_OCCURRENCE, occurrenceRgb)
				.color(TOKEN_EDITOR_SEARCH_MATCH, searchMatchRgb)
				// Tab tokens
				.color(TOKEN_TAB_HEADER_BACKGROUND, shellBg)
				.color(TOKEN_TAB_ACTIVE_BACKGROUND, tabActiveBg)
				.color(TOKEN_TAB_ACTIVE_FOREGROUND, tabActiveFg)
				.color(TOKEN_TAB_ACTIVE_ACCENT, tabActiveAccent)
				.color(TOKEN_TAB_INACTIVE_BACKGROUND, tabInactiveBg)
				.color(TOKEN_TAB_INACTIVE_FOREGROUND, tabInactiveFg)
				.color(TOKEN_TAB_HOVER_BACKGROUND, tabHoverBg)
				.color(TOKEN_TAB_HOVER_FOREGROUND, tabActiveFg)
				// Button & CheckBox & Radio tokens
				.color("button.background", buttonBg) //$NON-NLS-1$
				.color("button.background.hover", buttonHover) //$NON-NLS-1$
				.color("button.background.toggle", accentPressed) //$NON-NLS-1$
				.color("button.background.selection", accent) //$NON-NLS-1$
				.color("button.outline", border) //$NON-NLS-1$
				.color("button.outline.disabled", borderRgb.blend(viewBgRgb, 0.5)) //$NON-NLS-1$
				.color("button.box", highContrast ? parseHex(shellFg) : borderRgb.blend(parseHex(viewFg), 0.35)) //$NON-NLS-1$
				.color("button.box.disabled", disabledFg) //$NON-NLS-1$
				.color("button.gray", disabledFg) //$NON-NLS-1$
				// Text & Input tokens
				.color("text.background", inputBg) //$NON-NLS-1$
				.color("text.background.readonly", readOnlyBgRgb) //$NON-NLS-1$
				.color("text.foreground", editorFg) //$NON-NLS-1$
				.color("text.selection.background", editorSelectionBg) //$NON-NLS-1$
				.color("text.selection.foreground", editorSelectionFg) //$NON-NLS-1$
				.color("text.border", border) //$NON-NLS-1$
				// List tokens
				.color("list.background", editorBg) //$NON-NLS-1$
				.color("list.border", border) //$NON-NLS-1$
				.color("list.selection.background", listSelectionBg) //$NON-NLS-1$
				.color("list.selection.foreground", selectionTextFg) //$NON-NLS-1$
				// Table & Tree tokens
				.color(TOKEN_TABLE_BACKGROUND, editorBg)
				.color(TOKEN_TABLE_FOREGROUND, editorFg)
				.color(TOKEN_TABLE_HEADER_BACKGROUND, viewHeaderBg)
				.color(TOKEN_TABLE_HEADER_FOREGROUND, viewHeaderFg)
				.color(TOKEN_TABLE_HEADER_BORDER, border)
				.color(TOKEN_TABLE_SELECTION_BACKGROUND, listSelectionBg)
				.color(TOKEN_TABLE_SELECTION_FOREGROUND, selectionTextFg)
				.color(TOKEN_TABLE_SELECTION_UNFOCUSED_BACKGROUND, listUnfocusedSelectionBg)
				.color(TOKEN_TABLE_HOVER_BACKGROUND, listHoverBg)
				.color(TOKEN_TABLE_GRIDLINE, borderRgb.blend(parseHex(editorBg), 0.55))
				.color(TOKEN_TREE_ARROW, parseHex(viewFg).blend(viewBgRgb, 0.25))
				.color(TOKEN_TREE_ARROW_HOVER, accent)
				// Toolbar & CoolBar tokens
				.color("toolbar.separator", border) //$NON-NLS-1$
				.color("toolbar.shadowOut", border) //$NON-NLS-1$
				.color("toolbar.background.hover", buttonHover) //$NON-NLS-1$
				.color("toolbar.border.hover", accentHover) //$NON-NLS-1$
				.color("toolbar.background.selection", listHoverBg) //$NON-NLS-1$
				.color("toolbar.selection.border", accent) //$NON-NLS-1$
				.color("coolBar.shadow.normal", border) //$NON-NLS-1$
				.color("coolBar.shadow.highlight", lightHighlightRgb) //$NON-NLS-1$
				// Group & Label tokens
				.color("group.shadowIn1", border) //$NON-NLS-1$
				.color("group.shadowIn2", darkShadowRgb) //$NON-NLS-1$
				.color("group.shadowOut1", darkShadowRgb) //$NON-NLS-1$
				.color("group.shadowOut2", lightHighlightRgb) //$NON-NLS-1$
				.color("label.shadowIn1", border) //$NON-NLS-1$
				.color("label.shadowIn2", lightHighlightRgb) //$NON-NLS-1$
				.color("label.shadowOut1", lightHighlightRgb) //$NON-NLS-1$
				.color("label.shadowOut2", border) //$NON-NLS-1$
				// Link, Scale, Slider, ProgressBar, Tooltip tokens
				.color("link.link", linkColor) //$NON-NLS-1$
				.color("scale.handle.background", accent) //$NON-NLS-1$
				.color("scale.handle.background.hover", accentHover) //$NON-NLS-1$
				.color("scale.handle.background.drag", accentPressed) //$NON-NLS-1$
				.color("scale.handle.outline", border) //$NON-NLS-1$
				.color("scale.notch.foreground", border) //$NON-NLS-1$
				.color("slider.track.background", shellBg) //$NON-NLS-1$
				.color("slider.track.border", border) //$NON-NLS-1$
				.color("slider.thumb.background", buttonBg) //$NON-NLS-1$
				.color("slider.thumb.border", border) //$NON-NLS-1$
				.color("slider.thumb.hover", accentHover) //$NON-NLS-1$
				.color(TOKEN_PROGRESS_TRACK_BACKGROUND, inputBg)
				.color(TOKEN_PROGRESS_TRACK_BORDER, border)
				.color(TOKEN_PROGRESS_BAR_NORMAL, accent)
				.color(TOKEN_PROGRESS_BAR_PAUSED, dark ? "#F59E0B" : "#D97706") //$NON-NLS-1$ //$NON-NLS-2$
				.color(TOKEN_PROGRESS_BAR_ERROR, dark ? "#EF4444" : "#DC2626") //$NON-NLS-1$ //$NON-NLS-2$
				.color(TOKEN_TOOLTIP_BACKGROUND, tooltipBgRgb)
				.color(TOKEN_TOOLTIP_FOREGROUND, shellFg)
				.color(TOKEN_TOOLTIP_BORDER, border)
				// JFace semantic tokens
				.color(TOKEN_JFACE_ERROR, dark ? "#F48771" : "#C72E0F") //$NON-NLS-1$ //$NON-NLS-2$
				.color(TOKEN_JFACE_WARNING, dark ? "#CCA700" : "#895503") //$NON-NLS-1$ //$NON-NLS-2$
				.color(TOKEN_JFACE_INFO, dark ? "#75BEFF" : "#0066BF") //$NON-NLS-1$ //$NON-NLS-2$
				.color(TOKEN_JFACE_HYPERLINK, linkColor)
				.color(TOKEN_JFACE_ACTIVE_HYPERLINK, accentHover)
				.color(TOKEN_JFACE_QUALIFIER, disabledFg)
				.color(TOKEN_JFACE_DECORATIONS, dark ? "#9CDCFE" : "#005A9E") //$NON-NLS-1$ //$NON-NLS-2$
				.color(TOKEN_JFACE_COUNTER, accent)
				.color(TOKEN_JFACE_CONTENT_ASSIST_BACKGROUND, inputBg)
				.color(TOKEN_JFACE_CONTENT_ASSIST_FOREGROUND, editorFg)
				.build();
	}

	private static boolean isDarkColor(RGB rgb) {
		double luminance = (0.2126 * rgb.red + 0.7152 * rgb.green + 0.0722 * rgb.blue) / 255.0;
		return luminance < 0.55;
	}
}
