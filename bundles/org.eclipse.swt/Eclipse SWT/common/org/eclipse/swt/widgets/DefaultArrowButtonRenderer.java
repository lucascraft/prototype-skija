/*******************************************************************************
 * Copyright (c) 2024-2026 SAP, Syntevo GmbH, Eclipse SWT Skija Initiative and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Denis Ungemach (SAP)
 *     Thomas Singer (Syntevo)
 *     Eclipse SWT Skija Initiative - crisp themed Skija chevron & opaque surface clear
 *******************************************************************************/
package org.eclipse.swt.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.theme.SwtThemeConfiguration;

public class DefaultArrowButtonRenderer extends ButtonRenderer {

	public DefaultArrowButtonRenderer(Button button) {
		super(button);
	}

	public Point computeDefaultSize() {
		final int style = button.getStyle();
		int borderWidth = (style & SWT.BORDER) != 0 ? 6 : 0;
		int width = 20 + borderWidth;
		int height = 18 + borderWidth;
		return new Point(width, height);
	}

	@Override
	protected void paint(GC gc, int width, int height) {
		if (width <= 0 || height <= 0) {
			return;
		}
		gc.setAntialias(SWT.ON);
		SwtThemeConfiguration theme = button.getDisplay().getActiveTheme();
		boolean inCombo = button.getParent() instanceof CCombo;
		boolean hovered = isHover();
		boolean pressed = isPressed();

		Color bgColor;
		if (inCombo) {
			if (pressed && theme != null) {
				bgColor = theme.getColor(SwtThemeConfiguration.TOKEN_BUTTON_HOVER_BACKGROUND);
			} else if (hovered && theme != null) {
				bgColor = theme.getColor(SwtThemeConfiguration.TOKEN_LIST_HOVER_BACKGROUND);
			} else if (theme != null && button.getParent() instanceof CCombo ccombo && !ccombo.hasExplicitBackground()) {
				bgColor = theme.getColor(SwtThemeConfiguration.TOKEN_INPUT_BACKGROUND);
			} else {
				bgColor = button.getParent().getBackground();
			}
		} else if (theme != null) {
			if (pressed || hovered) {
				bgColor = theme.getColor(SwtThemeConfiguration.TOKEN_BUTTON_HOVER_BACKGROUND);
			} else {
				bgColor = theme.getColor(SwtThemeConfiguration.TOKEN_BUTTON_BACKGROUND);
			}
		} else {
			bgColor = button.getBackground();
		}

		gc.setBackground(bgColor);
		gc.fillRectangle(0, 0, width, height);

		final int style = button.getStyle();
		if (!inCombo && (style & SWT.BORDER) != 0) {
			Color borderColor = theme != null
					? theme.getColor(SwtThemeConfiguration.TOKEN_BUTTON_BORDER)
					: getColor(COLOR_FOREGROUND);
			gc.setForeground(borderColor);
			int r = theme != null ? theme.resolveButtonRadius(height) : 4;
			if (r > 0) {
				gc.drawRoundRectangle(0, 0, width - 1, height - 1, r * 2, r * 2);
			} else {
				gc.drawRectangle(0, 0, width - 1, height - 1);
			}
		}

		Color arrowColor;
		if (!button.isEnabled()) {
			arrowColor = theme != null
					? theme.getColor(SwtThemeConfiguration.TOKEN_DISABLED_FOREGROUND)
					: getColor(COLOR_DISABLED);
		} else if (hovered && theme != null) {
			arrowColor = theme.getColor(SwtThemeConfiguration.TOKEN_ACCENT);
		} else if (theme != null) {
			arrowColor = theme.getColor(SwtThemeConfiguration.TOKEN_INPUT_FOREGROUND);
		} else {
			arrowColor = getColor(COLOR_FOREGROUND);
		}

		gc.setForeground(arrowColor);
		int prevLineWidth = gc.getLineWidth();
		int prevCap = gc.getLineCap();
		int prevJoin = gc.getLineJoin();
		gc.setLineWidth(2);
		gc.setLineCap(SWT.CAP_ROUND);
		gc.setLineJoin(SWT.JOIN_ROUND);

		int cx = width / 2;
		int cy = height / 2;
		int arm = Math.max(3, Math.min(4, Math.min(width, height) / 4));

		if ((style & SWT.DOWN) != 0) {
			gc.drawPolyline(new int[] { cx - arm, cy - arm / 2, cx, cy + (arm - arm / 2), cx + arm, cy - arm / 2 });
		} else if ((style & SWT.LEFT) != 0) {
			gc.drawPolyline(new int[] { cx + arm / 2, cy - arm, cx - (arm - arm / 2), cy, cx + arm / 2, cy + arm });
		} else if ((style & SWT.RIGHT) != 0) {
			gc.drawPolyline(new int[] { cx - arm / 2, cy - arm, cx + (arm - arm / 2), cy, cx - arm / 2, cy + arm });
		} else {
			gc.drawPolyline(new int[] { cx - arm, cy + arm / 2, cx, cy - (arm - arm / 2), cx + arm, cy + arm / 2 });
		}

		gc.setLineWidth(prevLineWidth);
		gc.setLineCap(prevCap);
		gc.setLineJoin(prevJoin);
	}
}
