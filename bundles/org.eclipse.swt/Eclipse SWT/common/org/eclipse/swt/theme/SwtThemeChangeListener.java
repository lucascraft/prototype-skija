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
 * Listener notified whenever the active runtime {@link SwtThemeConfiguration}
 * changes on a {@link org.eclipse.swt.widgets.Display}.
 */
@FunctionalInterface
public interface SwtThemeChangeListener {

	/**
	 * Called on the SWT UI thread after a new theme has been applied.
	 *
	 * @param previousTheme the previously active theme, or {@code null}
	 * @param newTheme      the newly applied theme (never {@code null})
	 */
	void themeChanged(SwtThemeConfiguration previousTheme, SwtThemeConfiguration newTheme);
}
