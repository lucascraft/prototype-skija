package org.eclipse.swt.widgets;

import java.util.*;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;

public class TreeItemRenderer {



	/** Gap between icon and text */
	private static final int GAP = 3;
	/** Left and right margins */
	private static final int DEFAULT_MARGIN = 3;
	/** Left and right margins */
	private static final int DEFAULT_MARGIN_UP_DOWN = 2;
	/** a string inserted in the middle of text that has been shortened */

	private static final int leftMargin = 3;
	private static final int rightMargin = DEFAULT_MARGIN;
	private static final int topMargin = DEFAULT_MARGIN_UP_DOWN;
	private static final int bottomMargin = DEFAULT_MARGIN_UP_DOWN;
	public static final int INDENT_WIDTH = 15;
	private static final int ARROW_SIDE_LENGTH = 20;
	private static final int BOX_SIZE = 12;

	private final TreeItem item;
	private boolean selected;
	private boolean hovered;

	private final Map<Integer, Point> computedCellSizes = new HashMap<>();
	private final Map<Integer, Rectangle> internalComputedCellTextBounds = new HashMap<>();
	private final Map<Integer, Rectangle> internalComputedCellImage = new HashMap<>();

	private Point computedSize;

	public TreeItemRenderer(TreeItem tableItem) {
		this.item = tableItem;
	}

	void doPaint(GC gc) {
		Rectangle b = item.getFullBounds();

		Color bgBefore = gc.getBackground();
		Tree parent = getParent();
		final boolean hasMeasure = parent.hooks(SWT.MeasureItem) || parent.filters(SWT.MeasureItem);
		final boolean hasErase = parent.hooks(SWT.EraseItem) || parent.filters(SWT.EraseItem);
		final boolean hasPaint = parent.hooks(SWT.PaintItem) || parent.filters(SWT.PaintItem);
		final boolean ownerDraw = hasMeasure || hasErase || hasPaint;

		var theme = parent.getDisplay().getActiveTheme();
		Color selBg = theme != null
				? theme.getColor(parent.isFocusControl()
						? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_BACKGROUND
						: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_UNFOCUSED_BACKGROUND)
				: Table.SELECTION_COLOR;
		Color hoverBg = theme != null
				? theme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_HOVER_BACKGROUND)
				: getParent().getDisplay().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW);

		int selArc = theme != null ? theme.getEffectiveSelectionArc() : 0;

		if (parent.selectedTreeItems.contains(item)) {
			this.selected = true;
			gc.setBackground(selBg);
			if (selArc > 0) {
				gc.fillRoundRectangle(b.x, b.y, b.width, b.height, selArc, selArc);
			} else {
				gc.fillRectangle(b);
			}
			if (theme != null && theme.hasSelectionLeftStripe()) {
				gc.setBackground(theme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_ACCENT));
				gc.fillRectangle(b.x, b.y + 1, 3, Math.max(2, b.height - 2));
				gc.setBackground(selBg);
			}
			if (parent.isFocusControl()) {
				if (theme != null) {
					Color prevFg = gc.getForeground();
					gc.setForeground(theme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_ACCENT));
					if (selArc > 0) {
						gc.drawRoundRectangle(b.x, b.y, b.width - 1, b.height - 1, selArc, selArc);
					} else {
						gc.drawRectangle(b.x, b.y, b.width - 1, b.height - 1);
					}
					gc.setForeground(prevFg);
				} else {
					gc.drawFocus(b.x, b.y, b.width - 1, b.height - 1);
				}
			}
		} else if (getParent().mouseHoverElement == item) {
			this.hovered = true;
			gc.setBackground(hoverBg);
			if (selArc > 0) {
				gc.fillRoundRectangle(b.x, b.y, b.width, b.height, selArc, selArc);
			} else {
				gc.fillRectangle(b);
			}
		} else {
			this.selected = false;
			this.hovered = false;
		}
		drawArrowArea(gc);
		drawCheckbox(gc);

		if (parent.columnsExist()) {
			for (int i = 0; i < parent.getColumnCount(); i++) {
				drawItemCell(gc, i, ownerDraw, hasMeasure, hasErase, hasPaint);
			}
		} else {
			drawItem(gc, ownerDraw, hasMeasure, hasErase, hasPaint);
		}

		gc.setBackground(bgBefore);
	}

	Point getArrowRectangleSize() {
		return new Point(ARROW_SIDE_LENGTH, ARROW_SIDE_LENGTH);
	}

	Point getCheckBoxSize() {
		if ((getParent().getStyle() & SWT.CHECK) == 0) {
			return null;
		}

		return new Point(BOX_SIZE, BOX_SIZE);
	}

	Rectangle getArrowRectangle() {
		var itemLocation = item.getLocation();
		var size = getArrowRectangleSize();

		int indent = item.getIndent() * TreeItemRenderer.INDENT_WIDTH;

		return new Rectangle(itemLocation.x + leftMargin + indent, itemLocation.y + topMargin, size.x, size.y);
	}

	Rectangle getCheckboxRectangle() {
		if ((getParent().getStyle() & SWT.CHECK) == 0) {
			return null;
		}

		var itemLocation = item.getLocation();
		var arrowBounds = getArrowRectangle();
		var size = getCheckBoxSize();

		return new Rectangle(arrowBounds.x + arrowBounds.width + GAP, itemLocation.y + topMargin, size.x, size.y);
	}

	private void drawArrowArea(GC gc) {
		Rectangle arrowBounds = getArrowRectangle();

		Color prev = gc.getBackground();
		try {
			if (item.getItemCount() == 0) {
				return;
			}

			drawArrow(gc, arrowBounds, item.getExpanded() ? SWT.DOWN : SWT.RIGHT);
		} finally {
			gc.setBackground(prev);
		}
	}

	private void drawArrow(GC gc, Rectangle arrowBounds2, int style) {
		var theme = item.getDisplay().getActiveTheme();
		boolean useSelArrowFg = this.selected && theme != null
				&& (item.getParent().isFocusControl() || theme.isDark() || theme.isHighContrast());
		Color arrowColor = theme != null
				? theme.getColor(useSelArrowFg
						? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND
						: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TREE_ARROW)
				: item.getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY);

		int cx = arrowBounds2.x + arrowBounds2.width / 2;
		int cy = arrowBounds2.y + arrowBounds2.height / 2;

		if (theme != null) {
			// Crisp IDE vector chevron ('>' collapsed, 'v' expanded)
			Color prevFg = gc.getForeground();
			int prevLw = gc.getLineWidth();
			gc.setForeground(arrowColor);
			gc.setLineWidth(2);
			gc.setLineCap(SWT.CAP_ROUND);
			gc.setLineJoin(SWT.JOIN_ROUND);
			if ((style & SWT.DOWN) != 0) {
				gc.drawPolyline(new int[] { cx - 4, cy - 2, cx, cy + 2, cx + 4, cy - 2 });
			} else {
				gc.drawPolyline(new int[] { cx - 2, cy - 4, cx + 2, cy, cx - 2, cy + 4 });
			}
			gc.setLineWidth(prevLw);
			gc.setForeground(prevFg);
			return;
		}

		gc.setBackground(arrowColor);

		int width = arrowBounds2.width;
		int height = arrowBounds2.height;

		int centerHeight = height / 2;
		int centerWidth = width / 2;

		// TODO: in the next version use a bezier path

		int[] curve;
		if ((style & SWT.DOWN) != 0) {
			curve = new int[] { centerWidth, centerHeight + 5, centerWidth - 5, centerHeight - 5, centerWidth + 5,
					centerHeight - 5 };

		} else if ((style & SWT.LEFT) != 0) {
			curve = new int[] { centerWidth - 5, centerHeight, centerWidth + 5, centerHeight + 5, centerWidth + 5,
					centerHeight - 5 };

		} else if ((style & SWT.RIGHT) != 0) {
			curve = new int[] { centerWidth + 5, centerHeight, centerWidth - 5, centerHeight - 5, centerWidth - 5,
					centerHeight + 5 };

		} else {
			curve = new int[] { centerWidth, centerHeight - 5, centerWidth - 5, centerHeight + 5, centerWidth + 5,
					centerHeight + 5 };
		}

		curve = translateCurve(arrowBounds2.x, arrowBounds2.y, curve);

		gc.fillPolygon(curve);
	}

	private int[] translateCurve(int x, int y, int[] curve) {
		int[] newCurve = new int[curve.length];

		for (int i = 0; i < curve.length / 2; i++) {
			int px = curve[2 * i];
			int py = curve[2 * i + 1];

			newCurve[2 * i] = px + x;
			newCurve[2 * i + 1] = py + y;
		}

		return newCurve;
	}

	private Tree getParent() {
		return item.getParent();
	}

	private void drawCheckbox(GC gc) {
		if ((getParent().getStyle() & SWT.CHECK) == 0) {
			return;
		}

		var prevF = gc.getForeground();
		var prevB = gc.getBackground();

		var checkboxBounds = getCheckboxRectangle();

		CheckBoxPainter.paintCheckbox(gc, checkboxBounds.x, checkboxBounds.y, item.getParent().isEnabled(),
				item.getChecked(), item.getGrayed(), BOX_SIZE, item.getParent().getColorProvider());
		gc.setForeground(prevF);
		gc.setBackground(prevB);
	}



	private int computeInitialDetail(Tree parent) {
		int detail = SWT.FOREGROUND | SWT.BACKGROUND;
		if (this.selected) {
			detail |= SWT.SELECTED;
			if (parent.isFocusControl()) {
				detail |= SWT.FOCUSED;
			}
		}
		if (this.hovered) {
			detail |= SWT.HOT;
		}
		return detail;
	}

	private void applyCellColorsAndFont(GC gc, int columnIndex, boolean fillCustomCellBg, Rectangle cellBounds) {
		Tree parent = item.getParent();
		var cellTheme = parent.getDisplay().getActiveTheme();

		Font itemFont = item.getFont(columnIndex);
		if (itemFont != null && !itemFont.isDisposed()) {
			gc.setFont(itemFont);
		}

		Color bgCell = item.getBackground(columnIndex);
		if (bgCell != null && !bgCell.isDisposed() && !this.selected && !this.hovered) {
			gc.setBackground(bgCell);
			if (fillCustomCellBg && cellBounds != null) {
				gc.fillRectangle(cellBounds);
			}
		} else if (this.selected) {
			gc.setBackground(cellTheme != null
					? cellTheme.getColor(parent.isFocusControl()
							? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_BACKGROUND
							: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_UNFOCUSED_BACKGROUND)
					: Table.SELECTION_COLOR);
		} else if (this.hovered) {
			gc.setBackground(cellTheme != null
					? cellTheme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_HOVER_BACKGROUND)
					: parent.getDisplay().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));
		}

		Color fgCol = item.getForeground(columnIndex);
		if (this.selected && cellTheme != null) {
			boolean useSelectionFg = parent.isFocusControl() || cellTheme.isDark() || cellTheme.isHighContrast();
			gc.setForeground(cellTheme.getColor(useSelectionFg
					? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND
					: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
		} else if (fgCol != null && !fgCol.isDisposed() && !this.selected) {
			gc.setForeground(fgCol);
		} else if (cellTheme != null) {
			gc.setForeground(cellTheme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
		}
	}

	private void drawItemCell(GC gc, int columnIndex, boolean ownerDraw, boolean hasMeasure, boolean hasErase,
			boolean hasPaint) {
		Tree parent = item.getParent();
		Rectangle colBounds = getBounds(columnIndex);
		gc.setClipping(colBounds);

		Color prevBG = gc.getBackground();
		Color prevFG = gc.getForeground();
		Font prevFont = gc.getFont();

		try {
			Image image = item.getImage(columnIndex);
			Rectangle imgRec = image != null ? getImageBounds(columnIndex) : null;
			Rectangle textRec = getTextBounds(columnIndex);

			applyCellColorsAndFont(gc, columnIndex, !ownerDraw, colBounds);

			if (ownerDraw) {
				int contentX = (imgRec != null && imgRec.width > 0) ? imgRec.x : textRec.x;
				int contentW = Math.max(0, (textRec.x + textRec.width) - contentX);

				Event event = new Event();
				event.item = item;
				event.index = columnIndex;
				event.gc = gc;
				event.x = contentX;
				event.y = colBounds.y;
				event.width = contentW;
				event.height = colBounds.height;
				event.detail = computeInitialDetail(parent);
				event.doit = true;

				if (hasMeasure) {
					parent.sendEvent(SWT.MeasureItem, event);
				}
				if (hasErase) {
					parent.sendEvent(SWT.EraseItem, event);
					if (!event.doit) {
						event.detail &= ~(SWT.BACKGROUND | SWT.FOREGROUND);
					}
				}

				applyCellColorsAndFont(gc, columnIndex, false, null);

				if ((event.detail & SWT.FOREGROUND) != 0) {
					if (image != null && imgRec != null) {
						drawImage(image, imgRec, gc);
					}
					drawText(item.getText(columnIndex), textRec, gc);
				}

				if (hasPaint) {
					event.gc = gc;
					event.x = contentX;
					event.y = colBounds.y;
					parent.sendEvent(SWT.PaintItem, event);
				}
			} else {
				if (image != null && imgRec != null) {
					drawImage(image, imgRec, gc);
				}
				drawText(item.getText(columnIndex), textRec, gc);
			}
		} finally {
			gc.setFont(prevFont);
			gc.setForeground(prevFG);
			gc.setBackground(prevBG);
			gc.setClipping((Rectangle) null);
		}
	}

	private void drawText(String text, Rectangle textRec, GC gc) {
		if (Tree.FILL_TEXT_AREAS) {
			Color pBG = gc.getBackground();
			gc.setBackground(item.getParent().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));

			gc.fillRectangle(textRec);
			gc.setBackground(pBG);
		}

		if (Tree.DRAW_TEXTS) {
			gc.drawText(text, textRec.x, textRec.y, true);
		}
	}

	private void drawImage(Image image, Rectangle rec, GC gc) {
		if (image != null) {
			if (Tree.FILL_IMAGE_AREAS) {
				var pBG = gc.getBackground();

				gc.setBackground(item.getParent().getDisplay().getSystemColor(SWT.COLOR_RED));
				gc.fillRectangle(rec);
				gc.setBackground(pBG);
			}

			if (Tree.DRAW_IMAGES) {
				gc.drawImage(image, rec.x, rec.y);
			}
		}
	}

	private Rectangle getBounds(int columnIndex) {
		return item.getBounds(columnIndex);
	}

	private void drawItem(GC gc, boolean ownerDraw, boolean hasMeasure, boolean hasErase, boolean hasPaint) {
		final Tree parent = getParent();
		Rectangle b = item.getFullBounds();
		Rectangle clientArea = parent.getClientArea();
		Rectangle rowClip = new Rectangle(b.x, b.y, Math.max(b.width, Math.max(0, clientArea.width - b.x)), b.height);
		gc.setClipping(rowClip);

		Color prevBG = gc.getBackground();
		Color prevFG = gc.getForeground();
		Font prevFont = gc.getFont();

		try {
			Image image = item.getImage();
			Rectangle imgRec = image != null ? getImageBounds(0) : null;
			Rectangle textRec = getTextBounds(0);

			applyCellColorsAndFont(gc, 0, !ownerDraw, b);

			if (ownerDraw) {
				int contentX = (imgRec != null && imgRec.width > 0) ? imgRec.x : textRec.x;
				int contentW = Math.max(0, (textRec.x + textRec.width) - contentX);

				Event event = new Event();
				event.item = item;
				event.index = 0;
				event.gc = gc;
				event.x = contentX;
				event.y = b.y;
				event.width = contentW;
				event.height = b.height;
				event.detail = computeInitialDetail(parent);
				event.doit = true;

				if (hasMeasure) {
					parent.sendEvent(SWT.MeasureItem, event);
				}

				if (hasErase) {
					parent.sendEvent(SWT.EraseItem, event);
					if (!event.doit) {
						event.detail &= ~(SWT.BACKGROUND | SWT.FOREGROUND);
					}
				}

				applyCellColorsAndFont(gc, 0, false, null);

				if ((event.detail & SWT.FOREGROUND) != 0) {
					if (image != null && imgRec != null) {
						drawImage(image, imgRec, gc);
					}
					drawText(item.getText(), textRec, gc);
				}

				if (hasPaint) {
					gc.setClipping(rowClip);
					event.gc = gc;
					event.x = contentX;
					event.y = b.y;
					parent.sendEvent(SWT.PaintItem, event);
				}
			} else {
				if (image != null && imgRec != null) {
					drawImage(image, imgRec, gc);
				}
				drawText(item.getText(), textRec, gc);
			}
		} finally {
			gc.setFont(prevFont);
			gc.setForeground(prevFG);
			gc.setBackground(prevBG);
			gc.setClipping((Rectangle) null);
		}
	}

	private void drawBackground(Event event, GC gc) {
		var rowTheme = item.getParent().getDisplay().getActiveTheme();
		var bgCol = item.getBackground();
		if (bgCol != null && !this.selected && !this.hovered) {
			gc.setBackground(bgCol);
		}

		var fgCol = item.getForeground();
		if (this.selected && rowTheme != null) {
			gc.setForeground(rowTheme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND));
		} else if (fgCol != null && !this.selected && !this.hovered) {
			gc.setForeground(fgCol);
		}
		if (this.hovered) {
			gc.setBackground(rowTheme != null
					? rowTheme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_HOVER_BACKGROUND)
					: item.getParent().getDisplay().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));
		}
		if (this.selected) {
			gc.setBackground(rowTheme != null
					? rowTheme.getColor(item.getParent().isFocusControl()
							? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_BACKGROUND
							: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_UNFOCUSED_BACKGROUND)
					: Table.SELECTION_COLOR);
		}
	}

	public Point computeCellSize(int colIndex) {
		final Point cellSize = computedCellSizes.get(colIndex);
		if (cellSize != null) {
			return cellSize;
		}

		if (!item.getParent().columnsExist()) {
			return computeSize(false);
		}

		Image image = item.getImage(colIndex);
		String text = item.getText(colIndex);

		int contentHeight = 0;
		int curX = leftMargin;
		Rectangle imgB = null;
		int imgX = curX;

		if (image != null) {
			imgB = image.getBounds();
			contentHeight = Math.max(contentHeight, imgB.height);
			curX += imgB.width + (text != null ? GAP : 0);
		}

		Point textSize = text != null ? getParent().computeTextExtent(text) : new Point(0, 0);
		contentHeight = Math.max(contentHeight, textSize.y);
		int height = Math.max(guessItemHeight(getParent()), topMargin + contentHeight + bottomMargin);

		if (imgB != null) {
			int imgY = Math.max(topMargin, (height - imgB.height) / 2);
			internalComputedCellImage.put(colIndex, new Rectangle(imgX, imgY, imgB.width, imgB.height));
		}
		int textY = Math.max(topMargin, (height - textSize.y) / 2);
		internalComputedCellTextBounds.put(colIndex, new Rectangle(curX, textY, textSize.x, textSize.y));

		int width = curX + textSize.x + rightMargin;

		var p = new Point(width, height);
		computedCellSizes.put(colIndex, p);

		return p;
	}

	/**
	 *
	 * TODO: The text extent calls cause da drastic performance decrease with skija.
	 * This should be improved: no height calculations, just use the default height
	 * from textMetrics. And check for multiple lines of text.
	 *
	 */
	Point computeSize(boolean changed) {
		if (!changed && this.computedSize != null) {
			return computedSize;
		}

		// guess the line height for the text. Currently only support for one line
		int lineHeight = guessItemHeight(getParent());

		int currentWidth = 0;

		// 1.) Indent

		currentWidth += item.getIndent() * TreeItemRenderer.INDENT_WIDTH;
		// 2.) Expand Arrow

		Point expand = getArrowRectangleSize();

		// Bad design: two calculations for arrow rectangle: here and in
		// getRectangleSize
		lineHeight = Math.max(expand.y + topMargin + bottomMargin, lineHeight);

		currentWidth += leftMargin + expand.x + GAP;

		// 3.) Checkbox

		Point checkbox = getCheckBoxSize();

		if (checkbox != null) {
			currentWidth += checkbox.x + GAP;
			lineHeight = Math.max(checkbox.y + topMargin + bottomMargin, lineHeight);
		}

		// 4.) Image
		Rectangle imgB = null;
		int imgX = currentWidth;
		if (item.getImage() != null) {
			imgB = item.getImage().getBounds();
			lineHeight = Math.max(imgB.height + topMargin + bottomMargin, lineHeight);
			currentWidth += imgB.width + GAP;
		}

		// 5.) Text

		String text = item.getText();
		if (text == null) {
			text = "T"; // dummy text for minimal size calculation
		}

		Point textExtent = getParent().computeTextExtent(text);
		lineHeight = Math.max(textExtent.y + topMargin + bottomMargin, lineHeight);

		if (imgB != null) {
			int imgY = Math.max(topMargin, (lineHeight - imgB.height) / 2);
			internalComputedCellImage.put(0, new Rectangle(imgX, imgY, imgB.width, imgB.height));
		}

		int textY = Math.max(topMargin, (lineHeight - textExtent.y) / 2);
		Rectangle rec = new Rectangle(currentWidth, textY, textExtent.x, textExtent.y);
		internalComputedCellTextBounds.put(0, rec);

		currentWidth += textExtent.x;

		currentWidth += rightMargin;

		if (getParent().columnsExist()) {
			currentWidth = getParent().getTotalColumnWidth();
		}

		this.computedSize = new Point(currentWidth, lineHeight);

		return this.computedSize;
	}

	void clearCache() {
		this.computedCellSizes.clear();
		this.internalComputedCellTextBounds.clear();
		this.internalComputedCellImage.clear();
		computedSize = null;
	}

	public static int guessItemHeight(Tree table) {
		int textHeight = Tree.guessTextHeight(table);
		return textHeight + topMargin + bottomMargin;
	}

	public Rectangle getTextBounds(int index) {
		if (internalComputedCellTextBounds.get(index) == null) {
			computeCellSize(index);
		}

		Rectangle internal = internalComputedCellTextBounds.get(index);

		Rectangle outer = item.getParent().columnsExist() && index != 0
				? getBounds(index)
				: item.getFullBounds();

		return new Rectangle(outer.x + internal.x, outer.y + internal.y, internal.width, internal.height);
	}

	public Rectangle getImageBounds(int index) {
		if (item.getImage(index) == null) {
			return new Rectangle(0, 0, 0, 0);
		}

		if (internalComputedCellImage.get(index) == null) {
			computeCellSize(index);
		}

		Rectangle internal = internalComputedCellImage.get(index);

		Rectangle outer = item.getParent().columnsExist() && index != 0
				? getBounds(index)
				: item.getFullBounds();

		return new Rectangle(outer.x + internal.x, outer.y + internal.y, internal.width, internal.height);
	}
}
