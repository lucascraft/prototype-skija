/*******************************************************************************
 * Copyright (c) 2024-2026 SAP SE, Eclipse SWT Skija Initiative and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.swt.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.theme.SwtThemeConfiguration;

public class DefaultTextRenderer extends TextRenderer {

	static final String COLOR_FOREGROUND = "text.foreground"; //$NON-NLS-1$
	static final String COLOR_BACKGROUND = "text.background"; //$NON-NLS-1$
	static final String COLOR_BORDER = "text.border"; //$NON-NLS-1$
	static final String COLOR_BACKGROUND_READONLY = "text.background.readonly"; //$NON-NLS-1$
	static final String COLOR_SELECTION_BACKGROUND = "text.selection.background"; //$NON-NLS-1$
	static final String COLOR_SELECTION_FOREGROUND = "text.selection.foreground"; //$NON-NLS-1$

	public DefaultTextRenderer(Text text, TextModel model) {
		super(text, model);
	}

	@Override
	protected void paint(GC gc, int width, int height) {
		if (width <= 0 || height <= 0) {
			return;
		}
		gc.setAntialias(SWT.ON);
		gc.setTextAntialias(SWT.ON);
		gc.setFont(text.getFont());

		final boolean enabled = text.isEnabled();
		final int style = text.getStyle();
		final boolean editable = text.getEditable();
		final boolean hasBorder = (style & SWT.BORDER) != 0;
		final boolean focused = text.isFocusControl();
		final SwtThemeConfiguration theme = text.getDisplay().getActiveTheme();

		Color bgColor;
		if (!enabled || !editable) {
			bgColor = theme != null
					? theme.getColor(SwtThemeConfiguration.TOKEN_VIEW_HEADER_BACKGROUND)
					: getColor(COLOR_BACKGROUND_READONLY);
		} else {
			bgColor = text.getBackground();
		}

		Color fgColor;
		if (!enabled) {
			fgColor = theme != null
					? theme.getColor(SwtThemeConfiguration.TOKEN_DISABLED_FOREGROUND)
					: getColor(COLOR_DISABLED);
		} else {
			fgColor = text.getForeground();
		}

		int cornerRadius = (hasBorder && theme != null) ? theme.resolveInputRadius(height) : (hasBorder ? 4 : 0);

		// 1. Always clear 100% of the Skija surface so stale copied pixels never ghost through
		if (hasBorder && cornerRadius > 0) {
			Composite parent = text.getParent();
			Color outerBg = (parent != null && !parent.isDisposed()) ? parent.getBackground() : bgColor;
			gc.setBackground(outerBg);
			gc.fillRectangle(0, 0, width, height);

			gc.setBackground(bgColor);
			gc.fillRoundRectangle(0, 0, width - 1, height - 1, cornerRadius * 2, cornerRadius * 2);
		} else {
			gc.setBackground(bgColor);
			gc.fillRectangle(0, 0, width, height);
		}

		gc.setForeground(fgColor);
		gc.setBackground(bgColor);

		final Rectangle visibleArea = getVisibleArea();
		final Rectangle clientArea = new Rectangle(0, 0, width, height);
		final int padX = hasBorder ? 6 : 4;
		final int padY = hasBorder ? 1 : 0;

		// 2. Clip text, selection, and caret strictly inside the padded input box
		Rectangle prevClip = gc.getClipping();
		int clipW = Math.max(1, width - (hasBorder ? 4 : 2));
		int clipH = Math.max(1, height - 2 * padY);
		gc.setClipping(hasBorder ? 2 : 1, padY, clipW, clipH);

		String[] lines = text.getDisplayLines();
		boolean isTextEmpty = lines.length == 1 && lines[0].isEmpty();
		String message = text.getMessage();
		if (isTextEmpty && !focused && message != null && !message.isEmpty()) {
			drawPlaceholderMessage(gc, clientArea, style, padX, theme);
		} else {
			if (focused && model.isTextSelected()) {
				drawSelectionBackground(gc, visibleArea, theme);
			}
			drawText(visibleArea, clientArea, style, gc);
			if (focused && model.isTextSelected()) {
				drawSelectedText(gc, visibleArea, theme);
			}
			if (focused) {
				drawCaret(gc, visibleArea);
			}
		}

		gc.setClipping(prevClip);

		// 3. Draw crisp Skija input border & focus accent outline
		if (hasBorder) {
			Color borderColor;
			if (focused) {
				borderColor = theme != null
						? theme.getColor(SwtThemeConfiguration.TOKEN_INPUT_FOCUS_BORDER)
						: getColor(COLOR_SELECTION_BACKGROUND);
			} else {
				borderColor = theme != null
						? theme.getColor(SwtThemeConfiguration.TOKEN_INPUT_BORDER)
						: getColor(COLOR_BORDER);
			}
			gc.setForeground(borderColor);
			if (cornerRadius > 0) {
				gc.drawRoundRectangle(0, 0, width - 1, height - 1, cornerRadius * 2, cornerRadius * 2);
			} else {
				gc.drawRectangle(0, 0, width - 1, height - 1);
			}
		}
	}

	private void drawPlaceholderMessage(GC gc, Rectangle clientArea, int style, int padX, SwtThemeConfiguration theme) {
		Color oldFg = gc.getForeground();
		Color placeholderFg = theme != null
				? theme.getColor(SwtThemeConfiguration.TOKEN_DISABLED_FOREGROUND)
				: getColor(COLOR_DISABLED);
		gc.setForeground(placeholderFg);
		int lineHeight = getLineHeight(gc);
		int y = ((style & SWT.SINGLE) != 0)
				? Math.max(0, (clientArea.height - lineHeight) / 2)
				: (((style & SWT.BORDER) != 0) ? 4 : 2);
		gc.drawText(text.getMessage(), padX, y, true);
		gc.setForeground(oldFg);
	}

	@Override
	public Color getDefaultBackground() {
		SwtThemeConfiguration theme = text.getDisplay().getActiveTheme();
		if (theme != null) {
			return theme.getColor(SwtThemeConfiguration.TOKEN_INPUT_BACKGROUND);
		}
		return getColor(COLOR_BACKGROUND);
	}

	@Override
	public Color getDefaultForeground() {
		SwtThemeConfiguration theme = text.getDisplay().getActiveTheme();
		if (theme != null) {
			return theme.getColor(SwtThemeConfiguration.TOKEN_INPUT_FOREGROUND);
		}
		return getColor(COLOR_FOREGROUND);
	}

	@Override
	protected Rectangle getVisibleArea() {
		Rectangle clientArea = text.getClientArea();

		ScrollBar horizontalBar = text.getHorizontalBar();
		ScrollBar verticalBar = text.getVerticalBar();

		int hOffset = (horizontalBar != null) ? horizontalBar.getSelection() : text.getHorizontalScrollOffset();
		int vOffset = (verticalBar != null) ? verticalBar.getSelection() : 0;

		clientArea.x += hOffset;
		clientArea.y += vOffset;

		return clientArea;
	}

	private int computeBaseX(String completeLine, Rectangle clientArea, int style, GC gc) {
		int padX = ((style & SWT.BORDER) != 0) ? 6 : 4;
		int innerWidth = Math.max(0, clientArea.width - 2 * padX);
		if ((style & (SWT.CENTER | SWT.RIGHT)) != 0) {
			int lineWidth = gc.textExtent(completeLine).x;
			if (lineWidth < innerWidth) {
				if ((style & SWT.CENTER) != 0) {
					return padX + (innerWidth - lineWidth) / 2;
				}
				return padX + (innerWidth - lineWidth);
			}
		}
		return padX;
	}

	private int computeLineY(int lineNumber, Rectangle clientArea, int style, int lineHeight) {
		if ((style & SWT.SINGLE) != 0) {
			return Math.max(0, (clientArea.height - lineHeight) / 2);
		}
		int padY = ((style & SWT.BORDER) != 0) ? 4 : 2;
		return padY + lineNumber * lineHeight;
	}

	@Override
	protected Point getLocationByTextLocation(TextLocation textLocation, GC gc) {
		gc.setFont(text.getFont());
		String[] displayLines = text.getDisplayLines();
		int safeLine = Math.max(0, Math.min(textLocation.line, displayLines.length - 1));
		String completeText = displayLines[safeLine];
		int safeCol = Math.max(0, Math.min(textLocation.column, completeText.length()));
		String beforeSelection = completeText.substring(0, safeCol);
		int beforeWidth = beforeSelection.isEmpty() ? 0 : gc.textExtent(beforeSelection).x;
		int lineHeight = getLineHeight(gc);

		Rectangle clientArea = text.getClientArea();
		final int style = text.getStyle();
		int x = computeBaseX(completeText, clientArea, style, gc) + beforeWidth;
		int y = computeLineY(safeLine, clientArea, style, lineHeight);
		return new Point(x, y);
	}

	@Override
	protected int getLineHeight(GC gc) {
		gc.setFont(text.getFont());
		int fmHeight = gc.getFontMetrics().getHeight();
		if (fmHeight > 0) {
			return fmHeight;
		}
		return Math.max(14, gc.textExtent("Mg").y); //$NON-NLS-1$
	}

	private void drawText(Rectangle visibleArea, Rectangle clientArea, int style, GC gc) {
		String[] lines = text.getDisplayLines();
		int lineHeight = getLineHeight(gc);
		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];
			if (!line.isEmpty()) {
				int x = computeBaseX(line, clientArea, style, gc) - visibleArea.x;
				int y = computeLineY(i, clientArea, style, lineHeight) - visibleArea.y;
				gc.drawText(line, x, y, true);
			}
		}
	}

	private void drawSelectionBackground(GC gc, Rectangle visibleArea, SwtThemeConfiguration theme) {
		int textLength = text.getDisplayText().length();
		int start = Math.min(Math.max(model.getSelectionStart(), 0), textLength);
		int end = Math.min(Math.max(model.getSelectionEnd(), 0), textLength);
		if (start >= end) {
			return;
		}

		TextLocation startLocation = model.getLocation(start);
		TextLocation endLocation = model.getLocation(end);
		String[] textLines = text.getDisplayLines();
		int lineHeight = getLineHeight(gc);

		Color oldBg = gc.getBackground();
		Color selBg = theme != null
				? theme.getColor(SwtThemeConfiguration.TOKEN_SELECTION_BACKGROUND)
				: getColor(COLOR_SELECTION_BACKGROUND);
		gc.setBackground(selBg);

		for (int i = startLocation.line; i <= endLocation.line && i < textLines.length; i++) {
			int colStart = (i == startLocation.line) ? startLocation.column : 0;
			int colEnd = (i == endLocation.line) ? endLocation.column : textLines[i].length();
			Point pStart = getLocationByTextLocation(new TextLocation(i, colStart), gc);
			Point pEnd = getLocationByTextLocation(new TextLocation(i, colEnd), gc);
			int rx = pStart.x - visibleArea.x;
			int ry = pStart.y - visibleArea.y;
			int rw = Math.max(2, pEnd.x - pStart.x);
			gc.fillRectangle(rx, ry, rw, lineHeight);
		}
		gc.setBackground(oldBg);
	}

	private void drawSelectedText(GC gc, Rectangle visibleArea, SwtThemeConfiguration theme) {
		int textLength = text.getDisplayText().length();
		int start = Math.min(Math.max(model.getSelectionStart(), 0), textLength);
		int end = Math.min(Math.max(model.getSelectionEnd(), 0), textLength);
		if (start >= end) {
			return;
		}

		TextLocation startLocation = model.getLocation(start);
		TextLocation endLocation = model.getLocation(end);
		String[] textLines = text.getDisplayLines();

		Color oldFg = gc.getForeground();
		Color selFg = theme != null
				? theme.getColor(SwtThemeConfiguration.TOKEN_SELECTION_FOREGROUND)
				: getColor(COLOR_SELECTION_FOREGROUND);
		gc.setForeground(selFg);

		for (int i = startLocation.line; i <= endLocation.line && i < textLines.length; i++) {
			int colStart = (i == startLocation.line) ? startLocation.column : 0;
			int colEnd = (i == endLocation.line) ? endLocation.column : textLines[i].length();
			colStart = Math.max(0, Math.min(colStart, textLines[i].length()));
			colEnd = Math.max(colStart, Math.min(colEnd, textLines[i].length()));
			String selectedSlice = textLines[i].substring(colStart, colEnd);
			if (!selectedSlice.isEmpty()) {
				Point pStart = getLocationByTextLocation(new TextLocation(i, colStart), gc);
				gc.drawText(selectedSlice, pStart.x - visibleArea.x, pStart.y - visibleArea.y, true);
			}
		}
		gc.setForeground(oldFg);
	}

	private void drawCaret(GC gc, Rectangle visibleArea) {
		final TextCaret caret = text.getCaret();
		if (caret == null || caret.isDisposed()) {
			return;
		}
		int caretOffset = model.getCaretOffset();
		if (caretOffset >= 0) {
			TextLocation textLocation = model.getLocation(caretOffset);
			Point caretLocation = getLocationByTextLocation(textLocation, gc);
			int x = caretLocation.x - visibleArea.x;
			int y = caretLocation.y - visibleArea.y;
			caret.updateCaretLayout(x, y, 2, getLineHeight(gc));
		}
		caret.paint(gc);
	}
}
