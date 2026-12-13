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

/**
 * Vendor-agnostic runtime widget visual styles for Skija custom-drawn SWT controls.
 * <p>
 * Controls corner radii, pill geometry, border weights, selection indicator stripes,
 * and active tab indicator placement across Buttons, CheckBoxes, Tables, Trees,
 * ProgressBars, TabFolders, and CTabFolders at runtime without restarting.
 * </p>
 */
public enum IdeWidgetStyle {

	/**
	 * Theme Default: delegates to each theme's built-in widget style preset.
	 */
	THEME_DEFAULT(
			"theme_default", //$NON-NLS-1$
			"Theme Default",
			"Uses the recommended widget geometry configured by the active IDE color theme.",
			2, 2, 0, 2, 1, 2, false, false, false),

	/**
	 * Sharp Flat IDE: 0px corners, crisp 1px hairline borders, top active tab bar.
	 */
	FLAT_SQUARE(
			"flat_square", //$NON-NLS-1$
			"Sharp Flat IDE",
			"Crisp 0px square corners, 1px hairline borders, and top 2px active tab accent bar.",
			0, 0, 0, 0, 1, 2, false, false, false),

	/**
	 * Subtle Micro-Rounded IDE: balanced 3px corners and clean flat surfaces.
	 */
	FLUENT_SUBTLE(
			"fluent_subtle", //$NON-NLS-1$
			"Subtle Micro-Rounded IDE",
			"Balanced 3px micro-rounded buttons and inputs with clean flat list selection.",
			3, 2, 2, 2, 1, 2, false, false, false),

	/**
	 * Modern Rounded IDE: smooth 6px rounded controls, rounded list selection pills, and left accent bar.
	 */
	MODERN_ROUNDED(
			"modern_rounded", //$NON-NLS-1$
			"Modern Rounded IDE",
			"Smooth 6px Skija rounded buttons, rounded tree/table selection pills, and left accent indicator.",
			6, 4, 5, 4, 1, 3, false, false, true),

	/**
	 * Bottom-Underline Tabs IDE: modern bottom active tab underline with rounded controls and selection stripe.
	 */
	BOTTOM_UNDERLINE(
			"bottom_underline", //$NON-NLS-1$
			"Bottom-Underline Tabs IDE",
			"Modern bottom-underlined active editor/view tabs with 4px rounded controls and left selection bar.",
			4, 3, 4, 4, 1, 3, true, false, true),

	/**
	 * Soft Pill & Capsule IDE: full capsule buttons/progress bars and soft 8px selection pills.
	 */
	SOFT_PILL(
			"soft_pill", //$NON-NLS-1$
			"Soft Pill & Capsule IDE",
			"Full capsule-rounded buttons and progress bars with 8px soft selection pills.",
			12, 5, 8, 12, 1, 3, false, true, true),

	/**
	 * High-Contrast Outline IDE: bold 2px borders and 4px active tab bar for maximum legibility.
	 */
	HIGH_CONTRAST_OUTLINE(
			"high_contrast_outline", //$NON-NLS-1$
			"Bold High-Contrast Outline",
			"High-visibility 2px widget outlines, 4px active tab bar, and strong selection indicator.",
			0, 0, 0, 0, 2, 4, false, false, true);

	private final String id;
	private final String label;
	private final String description;
	private final int buttonRadius;
	private final int checkboxRadius;
	private final int selectionRadius;
	private final int progressRadius;
	private final int borderWidth;
	private final int tabAccentHeight;
	private final boolean tabAccentOnBottom;
	private final boolean pillButtons;
	private final boolean selectionLeftStripe;

	IdeWidgetStyle(
			String id,
			String label,
			String description,
			int buttonRadius,
			int checkboxRadius,
			int selectionRadius,
			int progressRadius,
			int borderWidth,
			int tabAccentHeight,
			boolean tabAccentOnBottom,
			boolean pillButtons,
			boolean selectionLeftStripe) {
		this.id = id;
		this.label = label;
		this.description = description;
		this.buttonRadius = buttonRadius;
		this.checkboxRadius = checkboxRadius;
		this.selectionRadius = selectionRadius;
		this.progressRadius = progressRadius;
		this.borderWidth = borderWidth;
		this.tabAccentHeight = tabAccentHeight;
		this.tabAccentOnBottom = tabAccentOnBottom;
		this.pillButtons = pillButtons;
		this.selectionLeftStripe = selectionLeftStripe;
	}

	public String getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public String getDescription() {
		return description;
	}

	public int getButtonRadius() {
		return buttonRadius;
	}

	public int getCheckboxRadius() {
		return checkboxRadius;
	}

	public int getSelectionRadius() {
		return selectionRadius;
	}

	public int getProgressRadius() {
		return progressRadius;
	}

	public int getBorderWidth() {
		return borderWidth;
	}

	public int getTabAccentHeight() {
		return tabAccentHeight;
	}

	public boolean isTabAccentOnBottom() {
		return tabAccentOnBottom;
	}

	public boolean isPillButtons() {
		return pillButtons;
	}

	public boolean hasSelectionLeftStripe() {
		return selectionLeftStripe;
	}

	public static IdeWidgetStyle fromId(String id) {
		if (id == null || id.isBlank()) {
			return THEME_DEFAULT;
		}
		String normalized = id.trim();
		for (IdeWidgetStyle style : values()) {
			if (style.id.equalsIgnoreCase(normalized) || style.name().equalsIgnoreCase(normalized)) {
				return style;
			}
		}
		return THEME_DEFAULT;
	}
}
