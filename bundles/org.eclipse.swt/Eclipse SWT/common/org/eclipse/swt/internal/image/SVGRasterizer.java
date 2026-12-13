/*******************************************************************************
 * Copyright (c) 2025, 2026 Vector Informatik GmbH and others.
 *
 * This program and the accompanying materials are made available under the terms of the Eclipse
 * Public License 2.0 which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Michael Bangas (Vector Informatik GmbH) - initial API and implementation
 *******************************************************************************/
package org.eclipse.swt.internal.image;

import java.io.*;

import org.eclipse.swt.*;
import org.eclipse.swt.graphics.*;

/**
 * Defines the interface for an SVG rasterizer, responsible for converting SVG
 * data into rasterized images. Compatible across Eclipse 4.36 through 4.42+.
 */
public interface SVGRasterizer {

	public ImageData rasterizeSVG(InputStream stream, int zoom);

	public default ImageData rasterizeSVG(InputStream stream, int width, int height) {
		ImageData base = rasterizeSVG(stream, 100);
		if (base == null || (base.width == width && base.height == height)) {
			return base;
		}
		return base.scaledTo(width, height);
	}

	public default ImageData rasterizeSVG(InputStream stream, int zoom, RGB currentColor) {
		return rasterizeSVG(stream, zoom);
	}

	public default ImageData rasterizeSVG(InputStream stream, int width, int height, RGB currentColor) {
		return rasterizeSVG(stream, width, height);
	}
}
