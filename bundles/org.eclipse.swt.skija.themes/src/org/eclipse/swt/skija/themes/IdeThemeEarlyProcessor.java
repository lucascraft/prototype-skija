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
package org.eclipse.swt.skija.themes;

import org.eclipse.e4.core.di.annotations.Execute;

/**
 * E4 application model processor executed synchronously before any Workbench
 * window or widget is materialized so the active IDE theme, e4 CSS stylesheet,
 * JFace {@code ColorRegistry}, and {@code IdeWidgetStyle} are applied from the
 * very first rendered frame.
 */
public class IdeThemeEarlyProcessor {

	@Execute
	public void execute() {
		IdeThemeManager.getInstance().preInitializeBeforeWorkbenchWindow();
	}
}
