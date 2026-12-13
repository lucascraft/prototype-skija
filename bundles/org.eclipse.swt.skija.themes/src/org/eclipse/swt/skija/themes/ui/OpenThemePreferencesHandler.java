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
package org.eclipse.swt.skija.themes.ui;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.dialogs.PreferencesUtil;
import org.eclipse.ui.handlers.HandlerUtil;

/**
 * Opens the {@code IDE Themes & Styles (Skija)} preference page when the main
 * toolbar pulldown button itself is clicked.
 */
public class OpenThemePreferencesHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		Shell shell = HandlerUtil.getActiveShell(event);
		PreferencesUtil.createPreferenceDialogOn(
				shell,
				IdeThemesPreferencePage.PAGE_ID,
				new String[] { IdeThemesPreferencePage.PAGE_ID, "org.eclipse.ui.preferencePages.Views" }, //$NON-NLS-1$
				null).open();
		return null;
	}
}
