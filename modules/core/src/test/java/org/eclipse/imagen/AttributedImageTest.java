/* Copyright (c) 2026 Jody Garnett and others
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Apache License, Version 2.0
 * which accompanies this distribution and is available at
 * http://www.opensource.org/licenses/apache2.0.php.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.awt.image.BufferedImage;
import org.junit.Test;

public class AttributedImageTest {

    private final PlanarImage image =
            PlanarImage.wrapRenderedImage(new BufferedImage(1, 1, BufferedImage.TYPE_BYTE_GRAY));

    @Test
    public void equalInstancesHaveEqualHashCodes() {
        AttributedImage a = new AttributedImage(image, new String("attr"));
        AttributedImage b = new AttributedImage(image, new String("attr"));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void nullAttribute() {
        AttributedImage a = new AttributedImage(image, null);
        AttributedImage b = new AttributedImage(image, null);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new AttributedImage(image, "attr"));
    }
}
