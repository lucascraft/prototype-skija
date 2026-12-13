/*******************************************************************************
 * Copyright (c) 2025, 2026 Syntevo GmbH, Eclipse SWT Skija Initiative and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Syntevo GmbH - initial API and implementation
 *     Eclipse SWT Skija Initiative - runtime IDE theme & widget style support
 *******************************************************************************/
package org.eclipse.swt.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Device;
import org.eclipse.swt.graphics.DeviceData;
import org.eclipse.swt.theme.SwtThemeConfiguration;
import org.eclipse.swt.theme.SwtThemeManager;

public abstract class DisplayCommon extends Device {

	private ColorProvider colorProvider;
	private RendererFactory rendererFactory;
	private SwtThemeConfiguration activeTheme;

	public DisplayCommon(DeviceData data) {
		super(data);

		SwtThemeConfiguration startupTheme = SwtThemeManager.resolveConfiguredStartupTheme();
		if (startupTheme != null) {
			this.activeTheme = startupTheme;
			this.colorProvider = startupTheme;
		} else {
			this.colorProvider = DefaultColorProvider.createLightInstance();
		}
		this.rendererFactory = new DefaultRendererFactory();
	}

	/**
	 * @noreference this is still experimental API and might be removed
	 */
	public final RendererFactory getRendererFactory() {
		return rendererFactory;
	}

	/**
	 * @noreference this is still experimental API and might be removed
	 */
	public final void setRendererFactory(RendererFactory rendererFactory) {
		if (rendererFactory == null) SWT.error(SWT.ERROR_NULL_ARGUMENT);
		this.rendererFactory = rendererFactory;
	}

	/**
	 * Return the color provider used for custom-drawn controls.
	 * @return a non-null instance of the color provider
	 */
	public final ColorProvider getColorProvider() {
		return colorProvider;
	}

	/**
	 * Set the color provider used for custom-drawn controls and trigger redraws.
	 * @param colorProvider a non-null color provider
	 */
	public final void setColorProvider(ColorProvider colorProvider) {
		if (colorProvider == null) SWT.error(SWT.ERROR_NULL_ARGUMENT);
		this.colorProvider = colorProvider;
		if (colorProvider instanceof SwtThemeConfiguration swtTheme) {
			this.activeTheme = swtTheme;
		}
		if (this instanceof Display display && !display.isDisposed()) {
			for (Shell shell : display.getShells()) {
				if (shell != null && !shell.isDisposed()) {
					redrawTree(shell);
				}
			}
		}
	}

	/**
	 * Returns the currently active runtime {@link SwtThemeConfiguration}, or
	 * {@code null} if using the unconfigured default {@link ColorProvider}.
	 */
	public final SwtThemeConfiguration getActiveTheme() {
		return activeTheme;
	}

	/**
	 * Internal hook used by {@link SwtThemeManager} on the UI thread.
	 */
	public final void setActiveThemeInternal(SwtThemeConfiguration theme) {
		if (theme == null) SWT.error(SWT.ERROR_NULL_ARGUMENT);
		this.activeTheme = theme;
		this.colorProvider = theme;
	}

	public final void fireSettingsChanged() {
		if (this instanceof Display display && !display.isDisposed()) {
			display.sendEvent(SWT.Settings, null);
		}
	}

	/**
	 * Applies a {@link SwtThemeConfiguration} at runtime and updates all open
	 * shells and controls on this display.
	 */
	public final void applyTheme(SwtThemeConfiguration theme) {
		if (this instanceof Display display) {
			SwtThemeManager.applyTheme(display, theme);
		}
	}

	/**
	 * Applies a registered IDE theme by ID (e.g. {@code "ide_dark"},
	 * {@code "ide_dark_modern"}, {@code "ide_light"}) at runtime without restart.
	 */
	public final boolean applyTheme(String themeId) {
		if (this instanceof Display display) {
			return SwtThemeManager.applyTheme(display, themeId);
		}
		return false;
	}

	/**
	 * Consulted by platform {@code Display.getSystemColor(int)} implementations
	 * to return semantic runtime theme colors when a theme is active.
	 */
	protected final Color getThemedSystemColor(int id) {
		SwtThemeConfiguration theme = this.activeTheme;
		return theme != null ? theme.getSystemColor(id) : null;
	}

	private static void redrawTree(Control control) {
		if (control == null || control.isDisposed()) {
			return;
		}
		if (control instanceof Composite composite) {
			for (Control child : composite.getChildren()) {
				redrawTree(child);
			}
		}
		control.redraw();
	}
}
