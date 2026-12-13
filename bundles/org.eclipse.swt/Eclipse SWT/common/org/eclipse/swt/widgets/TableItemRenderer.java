package org.eclipse.swt.widgets;

import java.util.*;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;

public class TableItemRenderer {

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
	private static final int BOX_SIZE = 12;

	private final TableItem item;
	private boolean selected;
	private boolean hovered;
	Rectangle checkboxBounds;

	private final Map<Integer, Point> computedCellSizes = new HashMap<>();
	private final Map<Integer, Rectangle> internalComputedCellTextBounds = new HashMap<>();
	private Map<Integer, Rectangle> internalComputedCellImage = new HashMap<>();
	private Point computedSize;

	public TableItemRenderer(TableItem tableItem) {
		this.item = tableItem;
	}

	void doPaint(GC gc) {
		Rectangle b = item.getBounds();

		Color bgBefore = gc.getBackground();
		Table parent = getParent();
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

		if (getParent().selectedTableItems.contains(item)) {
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
			if (theme != null && parent.isFocusControl()) {
				Color prevFg = gc.getForeground();
				gc.setForeground(theme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_ACCENT));
				if (selArc > 0) {
					gc.drawRoundRectangle(b.x, b.y, b.width - 1, b.height - 1, selArc, selArc);
				} else {
					gc.drawRectangle(new Rectangle(b.x, b.y, b.width - 1, b.height - 1));
				}
				gc.setForeground(prevFg);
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

	private Table getParent() {
		return item.getParent();
	}

	private void drawCheckbox(GC gc) {
		if ((getParent().getStyle() & SWT.CHECK) == 0)
			return;

		var itemBounds = item.getFullBounds();

		this.checkboxBounds = new Rectangle(itemBounds.x + 5, itemBounds.y + 3, BOX_SIZE, BOX_SIZE);

		CheckBoxPainter.paintCheckbox(gc, checkboxBounds.x, checkboxBounds.y, item.getParent().isEnabled(),
				item.getChecked(), item.getGrayed(), BOX_SIZE, item.getParent().getColorProvider());

	}

	private int computeInitialDetail(Table parent) {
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

	private void drawItemCell(GC gc, int columnIndex, boolean ownerDraw, boolean hasMeasure, boolean hasErase,
			boolean hasPaint) {
		var parent = item.getParent();
		var b = getBounds(columnIndex);
		gc.setClipping(b);

		var prevBG = gc.getBackground();
		var prevFG = gc.getForeground();
		var prevFont = gc.getFont();

		try {
			Font itemFont = item.getFont(columnIndex);
			if (itemFont != null && !itemFont.isDisposed()) {
				gc.setFont(itemFont);
			}

			var bgCell = item.getBackground(columnIndex);
			if (bgCell != null && !bgCell.isDisposed() && !this.selected && !this.hovered && !ownerDraw) {
				gc.setBackground(bgCell);
				gc.fillRectangle(b);
			}

			var fgCol = item.getForeground(columnIndex);
			var cellTheme = parent.getDisplay().getActiveTheme();
			boolean useSelectionFg = cellTheme != null
					&& (parent.isFocusControl() || cellTheme.isDark() || cellTheme.isHighContrast());
			if (this.selected && cellTheme != null) {
				gc.setForeground(cellTheme.getColor(useSelectionFg
						? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND
						: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			} else if (fgCol != null && !fgCol.isDisposed() && !this.selected) {
				gc.setForeground(fgCol);
			} else if (cellTheme != null) {
				gc.setForeground(cellTheme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			}

			boolean drawDefaultFg = true;
			Event event = null;
			if (ownerDraw) {
				event = new Event();
				event.item = item;
				event.index = columnIndex;
				event.gc = gc;
				event.x = b.x + leftMargin;
				event.y = b.y;
				event.width = Math.max(0, b.width - leftMargin);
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
				if (this.selected && cellTheme != null) {
					gc.setForeground(cellTheme.getColor(useSelectionFg
							? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND
							: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
				}
				drawDefaultFg = (event.detail & SWT.FOREGROUND) != 0;
			}

			if (drawDefaultFg) {
				int currentWidthPosition = b.x + leftMargin;
				var image = item.getImage(columnIndex);
				if (image != null) {
					var imgB = image.getBounds();
					int imgY = b.y + Math.max(topMargin, (b.height - imgB.height) / 2);
					if (Table.DRAW_IMAGES) {
						gc.drawImage(image, currentWidthPosition, imgY);
					}
					currentWidthPosition += imgB.width + GAP;
				}
				if (Table.DRAW_TEXTS) {
					var textSize = parent.computeTextExtent(item.getText(columnIndex));
					int textY = b.y + Math.max(topMargin, (b.height - textSize.y) / 2);
					gc.drawText(item.getText(columnIndex), currentWidthPosition, textY, true);
				}
			}

			if (ownerDraw && hasPaint && event != null) {
				event.gc = gc;
				event.x = b.x + leftMargin;
				event.y = b.y;
				parent.sendEvent(SWT.PaintItem, event);
			}
		} finally {
			gc.setFont(prevFont);
			gc.setForeground(prevFG);
			gc.setBackground(prevBG);
			gc.setClipping((Rectangle) null);
		}
	}

	private Rectangle getBounds(int columnIndex) {
		return item.getBounds(columnIndex);
	}

	private void drawItem(GC gc, boolean ownerDraw, boolean hasMeasure, boolean hasErase, boolean hasPaint) {
		final Table parent = getParent();
		var b = getBounds();
		Rectangle clientArea = parent.getClientArea();
		Rectangle rowClip = new Rectangle(b.x, b.y, Math.max(b.width, Math.max(0, clientArea.width - b.x)), b.height);
		gc.setClipping(rowClip);

		var prevBG = gc.getBackground();
		var prevFG = gc.getForeground();
		var prevFont = gc.getFont();

		try {
			Font itemFont = item.getFont();
			if (itemFont != null && !itemFont.isDisposed()) {
				gc.setFont(itemFont);
			}

			var bgCol = item.getBackground();
			if (bgCol != null && !bgCol.isDisposed() && !this.selected && !this.hovered && !ownerDraw) {
				gc.setBackground(bgCol);
				gc.fillRectangle(b);
			}

			var fgCol = item.getForeground();
			var rowTheme = parent.getDisplay().getActiveTheme();
			boolean useRowSelectionFg = rowTheme != null
					&& (parent.isFocusControl() || rowTheme.isDark() || rowTheme.isHighContrast());
			if (this.selected && rowTheme != null) {
				gc.setForeground(rowTheme.getColor(useRowSelectionFg
						? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND
						: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			} else if (fgCol != null && !fgCol.isDisposed() && !this.selected) {
				gc.setForeground(fgCol);
			} else if (rowTheme != null) {
				gc.setForeground(rowTheme.getColor(org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
			}

			boolean drawDefaultFg = true;
			Event event = null;
			if (ownerDraw) {
				event = new Event();
				event.item = item;
				event.index = 0;
				event.gc = gc;
				event.x = b.x + leftMargin;
				event.y = b.y;
				event.width = Math.max(0, b.width - leftMargin);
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
				if (this.selected && rowTheme != null) {
					gc.setForeground(rowTheme.getColor(useRowSelectionFg
							? org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_SELECTION_FOREGROUND
							: org.eclipse.swt.theme.SwtThemeConfiguration.TOKEN_TABLE_FOREGROUND));
				}
				drawDefaultFg = (event.detail & SWT.FOREGROUND) != 0;
			}

			if (drawDefaultFg) {
				int currentWidthPosition = b.x + leftMargin;
				var image = item.getImage();
				if (image != null) {
					var imgB = image.getBounds();
					int imgY = b.y + Math.max(topMargin, (b.height - imgB.height) / 2);
					if (Table.DRAW_IMAGES) {
						gc.drawImage(image, currentWidthPosition, imgY);
					}
					currentWidthPosition += imgB.width + GAP;
				}
				if (Table.DRAW_TEXTS) {
					var textSize = parent.computeTextExtent(item.getText());
					int textY = b.y + Math.max(topMargin, (b.height - textSize.y) / 2);
					gc.drawText(item.getText(), currentWidthPosition, textY, true);
				}
			}

			if (ownerDraw && hasPaint && event != null) {
				gc.setClipping(rowClip);
				event.gc = gc;
				event.x = b.x + leftMargin;
				event.y = b.y;
				parent.sendEvent(SWT.PaintItem, event);
			}
		} finally {
			gc.setFont(prevFont);
			gc.setForeground(prevFG);
			gc.setBackground(prevBG);
			gc.setClipping((Rectangle) null);
		}
	}

	private Rectangle getBounds() {
		return item.getBounds();
	}

	public Point computeCellSize(int colIndex) {
		final Point cellSize = computedCellSizes.get(colIndex);
		if (cellSize != null) {
			return cellSize;
		}

		var image = item.getImage(colIndex);
		var text = item.getText(colIndex);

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

		int lineHeight = 0;
		int imageHeight = 0;

		int width = leftMargin + rightMargin;

		// guess the line height for the text. Currently only support for one line

		lineHeight = guessItemHeight(getParent());

//		if (text != null && !text.isEmpty()) {
//			Point textExtent = computeTextExtent();
//			lineHeight = textExtent.y;
//			width += textExtent.x;
//		}
//
//		if (getParent().getColumnCount() > 0) {
//			for (int c = 0; c < getParent().getColumnCount(); c++) {
//				Point textExtent = computeTextExtent(c);
//				lineHeight = Math.max(lineHeight, textExtent.y);
//			}
//		}

		if (item.images != null) {
			for (var i : item.images) {
				if (i == null) {
					continue;
				}
				Rectangle imageBounds = i.getBounds();
				imageHeight = Math.max(imageBounds.height, imageHeight);
//				width += imageBounds.width;
//
//				if (text != null)
//					width += GAP;

			}
		} else if (item.image != null) {
			Rectangle imageBounds = item.image.getBounds();
			imageHeight = Math.max(imageBounds.height, imageHeight);
			width += imageBounds.width;
			if (item.text != null) {
				width += GAP;
			}
		}

		int height = topMargin + Math.max(lineHeight, imageHeight) + bottomMargin;

		if (getParent().getColumnCount() > 0) {
			width = getParent().getTotalColumnWidth();
		} else {
			Point textExtent = getParent().computeTextExtent(item.getText());
			lineHeight = textExtent.y;
			width += textExtent.x;
		}

		this.computedSize = new Point(width, height);

		return this.computedSize;
	}

	public void clearCache() {
		this.computedCellSizes.clear();
		this.internalComputedCellTextBounds.clear();
		this.internalComputedCellImage.clear();
		computedSize = null;
	}

	public static int guessItemHeight(Table table) {
		int textHeight = Table.guessTextHeight(table);
		return textHeight + topMargin + bottomMargin;
	}

	public Rectangle getTextBounds(int index) {

		if (internalComputedCellTextBounds.get(index) == null)
			computeCellSize(index);

		var internal = internalComputedCellTextBounds.get(index);

		var outer = getBounds(index);

		return new Rectangle(outer.x + internal.x, outer.y + internal.y, internal.width, internal.height);

	}

	public Rectangle getImageBounds(int index) {

		if (item.getImage(index) == null)
			return new Rectangle(0, 0, 0, 0);

		if (internalComputedCellImage.get(index) == null)
			computeCellSize(index);

		var internal = internalComputedCellImage.get(index);

		var outer = getBounds(index);

		return new Rectangle(outer.x + internal.x, outer.y + internal.y, internal.width, internal.height);
	}
}
