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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.ActionContributionItem;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IContributionItem;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.swt.skija.themes.IdeThemeManager;
import org.eclipse.swt.theme.IdeWidgetStyle;
import org.eclipse.swt.theme.SwtThemeConfiguration;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.actions.CompoundContributionItem;
import org.eclipse.ui.dialogs.PreferencesUtil;

/**
 * Dynamic menu contribution populating {@code Window -> IDE Theme & Style}
 * and the main toolbar {@code IDE Theme} pulldown menu for instant 1-click
 * zero-restart color theme and widget style switching across SWT Skija, JFace,
 * and Eclipse Workbench.
 */
public class IdeThemeMenuContribution extends CompoundContributionItem {

	@Override
	protected IContributionItem[] getContributionItems() {
		IdeThemeManager mgr = IdeThemeManager.getInstance();
		SwtThemeConfiguration active = mgr.getActiveTheme();
		String activeId = active != null ? active.getId() : ""; //$NON-NLS-1$
		IdeWidgetStyle activeStyle = mgr.getWidgetStyleOverride();

		List<IContributionItem> items = new ArrayList<>();

		// 1. Categorized IDE Color Themes submenus
		for (Map.Entry<String, List<SwtThemeConfiguration>> entry : mgr.getAvailableThemesByCategory().entrySet()) {
			MenuManager categoryMenu = new MenuManager(entry.getKey());
			for (SwtThemeConfiguration theme : entry.getValue()) {
				IAction action = new Action(theme.getName(), IAction.AS_RADIO_BUTTON) {
					@Override
					public void run() {
						if (isChecked()) {
							mgr.applyTheme(theme, true);
						}
					}
				};
				action.setChecked(theme.getId().equals(activeId));
				action.setToolTipText(theme.getDescription());
				categoryMenu.add(action);
			}
			items.add(categoryMenu);
		}

		items.add(new Separator());

		// 2. Runtime Skija Widget Visual Style submenu
		MenuManager styleMenu = new MenuManager("Widget Visual Style (Skija)"); //$NON-NLS-1$
		for (IdeWidgetStyle style : IdeWidgetStyle.values()) {
			IAction styleAction = new Action(style.getLabel(), IAction.AS_RADIO_BUTTON) {
				@Override
				public void run() {
					if (isChecked()) {
						mgr.setWidgetStyleOverride(style, true);
					}
				}
			};
			styleAction.setChecked(style == activeStyle);
			styleAction.setToolTipText(style.getDescription());
			styleMenu.add(styleAction);
		}
		items.add(styleMenu);

		items.add(new Separator());

		// 3. Skija Rendering Toggle & Preference Page Launcher
		IAction skijaToggle = new Action("Use Skija Custom Widget Rendering", IAction.AS_CHECK_BOX) { //$NON-NLS-1$
			@Override
			public void run() {
				mgr.setSkijaEnabled(isChecked(), true);
			}
		};
		skijaToggle.setChecked(mgr.isSkijaEnabled());
		items.add(new ActionContributionItem(skijaToggle));

		IAction openPrefs = new Action("IDE Theme & Style Preferences...") { //$NON-NLS-1$
			@Override
			public void run() {
				PreferencesUtil.createPreferenceDialogOn(
						Display.getDefault().getActiveShell(),
						IdeThemesPreferencePage.PAGE_ID,
						new String[] { IdeThemesPreferencePage.PAGE_ID },
						null).open();
			}
		};
		items.add(new ActionContributionItem(openPrefs));

		return items.toArray(IContributionItem[]::new);
	}
}
