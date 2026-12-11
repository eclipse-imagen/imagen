/* Copyright (c) 2026 Jody Garnett and others
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Apache License, Version 2.0
 * which accompanies this distribution and is available at
 * http://www.opensource.org/licenses/apache2.0.php.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen.media.translate;

import static org.junit.Assert.assertEquals;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class TranslateIntConfigurationTest {

    @Test
    public void translateWithMap() {
        Map<Object, Object> config = new HashMap<>();
        config.put("test", "value");
        TranslateIntOpImage image =
                new TranslateIntOpImage(new BufferedImage(8, 4, BufferedImage.TYPE_BYTE_BINARY), config, 2, 3);
        assertEquals(2, image.getMinX());
        assertEquals(3, image.getMinY());
        assertEquals("value", image.getProperty("test"));
    }
}
