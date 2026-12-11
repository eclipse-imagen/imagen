/* Copyright (c) 2026 Jody Garnett and others
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Apache License, Version 2.0
 * which accompanies this distribution and is available at
 * http://www.opensource.org/licenses/apache2.0.php.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen.media.opimage;

import static org.junit.Assert.assertEquals;

import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.imagen.ImageN;
import org.eclipse.imagen.InterpolationNearest;
import org.junit.Test;

public class ConfigHelperTest {

    private final BufferedImage binary = new BufferedImage(8, 4, BufferedImage.TYPE_BYTE_BINARY);

    private static Map<Object, Object> config() {
        Map<Object, Object> config = new HashMap<>();
        config.put("test", "value");
        return config;
    }

    @Test
    public void translateIntWithMap() {
        TranslateIntOpImage image = new TranslateIntOpImage(binary, config(), 2, 3);
        assertEquals(2, image.getMinX());
        assertEquals(3, image.getMinY());
        assertEquals("value", image.getProperty("test"));
    }

    @Test
    public void transposeBinaryWithMap() {
        TransposeBinaryOpImage image = new TransposeBinaryOpImage(binary, config(), null, 4);
        assertEquals(4, image.getWidth());
        assertEquals(8, image.getHeight());
        assertEquals("value", image.getProperty("test"));
    }

    @Test
    public void affineNearestBinaryWithMap() {
        AffineNearestBinaryOpImage image = new AffineNearestBinaryOpImage(
                binary, null, config(), null, new AffineTransform(), new InterpolationNearest(), null);
        assertEquals(8, image.getWidth());
        assertEquals(4, image.getHeight());
        assertEquals("value", image.getProperty("test"));
    }

    @Test
    public void affineNearestBinaryWithHint() {
        Map<Object, Object> config = config();
        config.put(ImageN.KEY_REPLACE_INDEX_COLOR_MODEL, Boolean.FALSE);
        AffineNearestBinaryOpImage image = new AffineNearestBinaryOpImage(
                binary, null, config, null, new AffineTransform(), new InterpolationNearest(), null);
        assertEquals(8, image.getWidth());
        assertEquals("value", image.getProperty("test"));
    }
}
