/* Copyright (c) 2026 Jody Garnett and others
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Apache License, Version 2.0
 * which accompanies this distribution and is available at
 * http://www.opensource.org/licenses/apache2.0.php.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen.media.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.imagen.ImageN;
import org.eclipse.imagen.util.ImagingListener;
import org.junit.Test;

public class ImageUtilTest {

    @Test
    public void copyRenderingHints() {
        RenderingHints hints = new RenderingHints(ImageN.KEY_REPLACE_INDEX_COLOR_MODEL, Boolean.TRUE);
        Map<Object, Object> copy = ImageUtil.copyConfiguration(hints);
        assertTrue(copy instanceof RenderingHints);
        assertNotSame(hints, copy);
        assertEquals(hints, copy);
    }

    @Test
    public void copyMapWithProperty() {
        Map<Object, Object> config = new HashMap<>();
        config.put("test", "value");
        Map<Object, Object> copy = ImageUtil.copyConfiguration(config);
        copy.put(ImageN.KEY_REPLACE_INDEX_COLOR_MODEL, Boolean.FALSE);
        assertEquals("value", copy.get("test"));
        assertEquals(1, config.size());
    }

    @Test
    public void imagingListenerFromMap() {
        ImagingListener listener = (message, thrown, where, isRetryable) -> false;
        Map<Object, Object> config = new HashMap<>();
        config.put("test", "value");
        config.put(ImageN.KEY_IMAGING_LISTENER, listener);
        assertSame(listener, ImageUtil.getImagingListener(config));
        assertSame(ImageN.getDefaultInstance().getImagingListener(), ImageUtil.getImagingListener((Map<?, ?>) null));
    }
}
