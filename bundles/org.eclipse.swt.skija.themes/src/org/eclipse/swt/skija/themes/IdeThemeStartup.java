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

import org.eclipse.ui.IStartup;

/**
 * Early Workbench startup hook ensuring SWT Skija widgets, JFace
 * {@code ColorRegistry}, and Eclipse e4 CSS are synchronized from launch.
 */
public class IdeThemeStartup implements IStartup {

	@Override
	public void earlyStartup() {
		IdeThemeManager.getInstance().initializeOnStartup();
	}
}
