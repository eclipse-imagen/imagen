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

import java.io.ObjectStreamClass;
import org.junit.Test;

public class PerspectiveTransformTest {

    @Test
    public void equalInstancesHaveEqualHashCodes() {
        PerspectiveTransform a = new PerspectiveTransform(1, 2, 3, 4, 5, 6, 7, 8, 9);
        PerspectiveTransform b = new PerspectiveTransform(1, 2, 3, 4, 5, 6, 7, 8, 9);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void negativeZeroHashCode() {
        PerspectiveTransform a = new PerspectiveTransform(1, 0, 0, 0, 1, 0, 0, 0, 1);
        PerspectiveTransform b = new PerspectiveTransform(1, -0.0, 0, 0, 1, 0, 0, 0, 1);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void serialVersionUIDMatchesRelease() {
        assertEquals(
                -386107368777983928L,
                ObjectStreamClass.lookup(PerspectiveTransform.class).getSerialVersionUID());
    }
}
