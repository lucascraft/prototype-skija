package org.eclipse.swt.widgets;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;
import org.eclipse.swt.theme.*;

public class CheckBoxPainter {

	static final String COLOR_SELECTION = "button.background.selection"; //$NON-NLS-1$
	static final String COLOR_BOX = "button.box"; //$NON-NLS-1$
	static final String COLOR_BOX_DISABLED = "button.box.disabled"; //$NON-NLS-1$
	static final String COLOR_GRAYED = "button.gray"; //$NON-NLS-1$
	static final String COLOR_DISABLED = "disabled"; //$NON-NLS-1$

	public static void paintCheckbox(GC gc, int x, int y, boolean enabled, boolean checked, boolean grayed,
			int boxSize, ColorProvider colorProvider) {
		Color fgBef = gc.getForeground();
		Color bgBef = gc.getBackground();
		int lwBef = gc.getLineWidth();

		int arc = (colorProvider instanceof SwtThemeConfiguration theme) ? theme.getEffectiveCheckboxArc() : 3;
		int borderWidth = (colorProvider instanceof SwtThemeConfiguration theme) ? theme.getEffectiveBorderWidth() : 1;

		if (checked) {
			Color fill = colorProvider.getColor(enabled ? (grayed ? COLOR_GRAYED : COLOR_SELECTION) : COLOR_DISABLED);
			gc.setBackground(fill);
			if (arc > 0) {
				gc.fillRoundRectangle(x, y, boxSize + 1, boxSize + 1, arc, arc);
			} else {
				gc.fillRectangle(x, y, boxSize + 1, boxSize + 1);
			}
			gc.setForeground(fill);
			if (arc > 0) {
				gc.drawRoundRectangle(x, y, boxSize, boxSize, arc, arc);
			} else {
				gc.drawRectangle(x, y, boxSize, boxSize);
			}

			// Crisp IDE vector checkmark / indeterminate bar
			Color glyphColor = (colorProvider instanceof SwtThemeConfiguration theme)
					? theme.getColor(SwtThemeConfiguration.TOKEN_ACCENT_FOREGROUND)
					: new Color(255, 255, 255);
			gc.setForeground(glyphColor);
			gc.setLineWidth(2);
			gc.setLineCap(SWT.CAP_ROUND);
			gc.setLineJoin(SWT.JOIN_ROUND);
			if (grayed) {
				int midY = y + boxSize / 2;
				gc.drawLine(x + 3, midY, x + boxSize - 3, midY);
			} else {
				int x1 = x + Math.max(2, boxSize / 4);
				int y1 = y + boxSize / 2;
				int x2 = x + Math.max(4, (boxSize * 5) / 12);
				int y2 = y + boxSize - Math.max(2, boxSize / 4);
				int x3 = x + boxSize - Math.max(2, boxSize / 5);
				int y3 = y + Math.max(2, boxSize / 4);
				gc.drawPolyline(new int[] { x1, y1, x2, y2, x3, y3 });
			}
			gc.setLineWidth(lwBef);
		} else {
			if (colorProvider instanceof SwtThemeConfiguration theme) {
				gc.setBackground(theme.getColor("text.background")); //$NON-NLS-1$
				if (arc > 0) {
					gc.fillRoundRectangle(x, y, boxSize, boxSize, arc, arc);
				} else {
					gc.fillRectangle(x, y, boxSize, boxSize);
				}
			}
			gc.setLineWidth(borderWidth);
			gc.setForeground(colorProvider.getColor(enabled ? COLOR_BOX : COLOR_BOX_DISABLED));
			if (arc > 0) {
				gc.drawRoundRectangle(x, y, boxSize, boxSize, arc, arc);
			} else {
				gc.drawRectangle(x, y, boxSize, boxSize);
			}
			gc.setLineWidth(lwBef);
		}

		gc.setForeground(fgBef);
		gc.setBackground(bgBef);
	}
}
