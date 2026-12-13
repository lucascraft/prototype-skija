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

import java.util.Dictionary;
import java.util.Hashtable;

import org.eclipse.e4.ui.css.swt.theme.ITheme;
import org.eclipse.e4.ui.css.swt.theme.IThemeEngine;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;

/**
 * OSGi bundle activator for {@code org.eclipse.swt.skija.themes}.
 * <p>
 * Subscribes to Eclipse e4 {@link IThemeEngine.Events#THEME_CHANGED} and
 * {@code APP_STARTUP_COMPLETE} lifecycle events so themes are applied right at
 * startup and live runtime switches anywhere in Eclipse stay 100% synchronized.
 * </p>
 */
public class Activator extends AbstractUIPlugin {

	public static final String PLUGIN_ID = "org.eclipse.swt.skija.themes"; //$NON-NLS-1$
	private static final String TOPIC_APP_STARTUP_COMPLETE = "org/eclipse/e4/ui/LifeCycle/appStartupComplete"; //$NON-NLS-1$

	private static Activator plugin;
	private ServiceRegistration<?> themeEventRegistration;

	@Override
	public void start(BundleContext context) throws Exception {
		super.start(context);
		plugin = this;
		registerLifecycleAndThemeListeners(context);

		// If a Display already exists on activation, synchronize pre-window state immediately
		Display current = Display.findDisplay(Thread.currentThread());
		if (current != null && !current.isDisposed()) {
			IdeThemeManager.getInstance().preInitializeBeforeWorkbenchWindow();
		} else {
			Display defaultDisplay = Display.getDefault();
			if (defaultDisplay != null && !defaultDisplay.isDisposed()) {
				defaultDisplay.asyncExec(() -> IdeThemeManager.getInstance().preInitializeBeforeWorkbenchWindow());
			}
		}
	}

	private void registerLifecycleAndThemeListeners(BundleContext context) {
		try {
			EventHandler handler = event -> {
				String topic = event.getTopic();
				if (TOPIC_APP_STARTUP_COMPLETE.equals(topic)) {
					IdeThemeManager.getInstance().initializeOnStartup();
				} else if (IThemeEngine.Events.THEME_CHANGED.equals(topic)) {
					Object themeObj = event.getProperty(IThemeEngine.Events.THEME);
					if (themeObj instanceof ITheme e4Theme) {
						IdeThemeManager.getInstance().onE4ThemeChanged(e4Theme.getId());
					}
				}
			};
			Dictionary<String, Object> props = new Hashtable<>();
			props.put(EventConstants.EVENT_TOPIC,
					new String[] { IThemeEngine.Events.THEME_CHANGED, TOPIC_APP_STARTUP_COMPLETE });
			themeEventRegistration = context.registerService(EventHandler.class.getName(), handler, props);
		} catch (Throwable ignored) {
			// EventAdmin optional in minimal headless OSGi containers
		}
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		if (themeEventRegistration != null) {
			try {
				themeEventRegistration.unregister();
			} catch (IllegalStateException ignored) {
			}
			themeEventRegistration = null;
		}
		plugin = null;
		super.stop(context);
	}

	public static Activator getDefault() {
		return plugin;
	}
}
