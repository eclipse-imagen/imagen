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
import static org.junit.Assert.assertNotEquals;

import java.awt.color.ColorSpace;
import org.junit.Test;

public class SimpleCMYKColorSpaceTest {

    @Test
    public void testEqualsHashCode() {
        ColorSpace cmyk = SimpleCMYKColorSpace.getInstance();
        assertEquals(cmyk, SimpleCMYKColorSpace.getInstance());
        assertEquals(cmyk.hashCode(), SimpleCMYKColorSpace.getInstance().hashCode());
        assertNotEquals(cmyk, ColorSpace.getInstance(ColorSpace.CS_sRGB));
    }
}
