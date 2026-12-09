/*
 * Copyright (c) 2026 Eclipse ImageN contributors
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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.awt.Image;
import java.awt.Rectangle;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.imagen.media.util.PropertyGeneratorImpl;
import org.eclipse.imagen.registry.RenderedRegistryMode;
import org.junit.Test;

public class RenderedOpStoredPropertyTest {

    /** A node that is not rendered yet, ImageN.create would render it right away */
    private static RenderedOp constant() {
        ParameterBlockImageN pb = new ParameterBlockImageN("Constant", RenderedRegistryMode.MODE_NAME);
        pb.setParameter("width", 64f).setParameter("height", 64f).setParameter("bandValues", new Byte[] {0});
        return new RenderedOp("Constant", pb, null);
    }

    /** A property generator counting how many times it computes the property */
    private static class CountingGenerator extends PropertyGeneratorImpl {
        private static final long serialVersionUID = 1L;
        final AtomicInteger calls = new AtomicInteger();
        final Object value;

        CountingGenerator(String name, Object value) {
            super(new String[] {name}, new Class[] {value.getClass()}, new Class[] {RenderedOp.class});
            this.value = value;
        }

        @Override
        public Object getProperty(String name, Object op) {
            validate(name, op);
            calls.incrementAndGet();
            return value;
        }
    }

    @Test
    public void testDerivedPropertyNotComputed() {
        RenderedOp op = constant();
        CountingGenerator generator = new CountingGenerator("test_property", "the value");
        op.addPropertyGenerator(generator);

        assertEquals(Image.UndefinedProperty, op.getStoredProperty("test_property"));
        assertEquals(0, generator.calls.get());

        assertEquals("the value", op.getProperty("test_property"));
        assertEquals(1, generator.calls.get());
        // once derived it is available, case insensitive, without computing it again
        assertEquals("the value", op.getStoredProperty("TEST_PROPERTY"));
        assertEquals(1, generator.calls.get());
    }

    @Test
    public void testLocalProperty() {
        RenderedOp op = constant();
        op.setProperty("test_property", "local");
        assertEquals("local", op.getStoredProperty("test_property"));
        assertEquals(Image.UndefinedProperty, op.getStoredProperty("missing"));
    }

    @Test
    public void testDoesNotRender() {
        RenderedOp op = constant();
        assertEquals(Image.UndefinedProperty, op.getStoredProperty("ROI"));
        assertEquals(Image.UndefinedProperty, op.getStoredProperty("image_width"));
        assertNull(op.theImage);
    }

    @Test
    public void testROIInsideBounds() {
        RenderedOp op = constant();
        ROI roi = new ROIShape(new Rectangle(8, 8, 16, 16));
        op.setProperty("ROI", roi);
        assertSame(roi, op.getStoredProperty("ROI"));
        assertSame(roi, op.getProperty("ROI"));
    }

    @Test
    public void testROIClipCached() {
        RenderedOp op = constant();
        ROI roi = new ROIShape(new Rectangle(-10, -10, 100, 100));
        op.setProperty("ROI", roi);
        // without a rendering getStoredProperty would not return the ROI anyway, the bounds are unknown
        assertNotNull("setting a property renders the node", op.theImage);
        // the ROI exceeds the bounds and has not been clipped yet
        assertEquals(Image.UndefinedProperty, op.getStoredProperty("ROI"));

        ROI clipped = (ROI) op.getProperty("ROI");
        assertEquals(new Rectangle(0, 0, 64, 64), clipped.getBounds());
        // clipped once, then reused, also by getStoredProperty
        assertSame(clipped, op.getProperty("ROI"));
        assertSame(clipped, op.getStoredProperty("ROI"));

        // a new ROI value is clipped again
        ROI other = new ROIShape(new Rectangle(-5, -5, 40, 40));
        op.setProperty("ROI", other);
        assertEquals(Image.UndefinedProperty, op.getStoredProperty("ROI"));
        ROI otherClipped = (ROI) op.getProperty("ROI");
        assertNotSame(clipped, otherClipped);
        assertEquals(new Rectangle(0, 0, 35, 35), otherClipped.getBounds());
    }

    @Test
    public void testROIClipBoundsChange() {
        RenderedOp op = constant();
        op.setProperty("ROI", new ROIShape(new Rectangle(-10, -10, 100, 100)));
        assertEquals(new Rectangle(0, 0, 64, 64), ((ROI) op.getProperty("ROI")).getBounds());

        // same ROI, new rendering with a smaller width
        op.setParameter(32f, 0);

        assertEquals(new Rectangle(0, 0, 32, 64), ((ROI) op.getProperty("ROI")).getBounds());
        assertEquals(new Rectangle(0, 0, 32, 64), ((ROI) op.getStoredProperty("ROI")).getBounds());
    }

    @Test
    public void testDisposeReleasesClip() {
        RenderedOp op = constant();
        op.setProperty("ROI", new ROIShape(new Rectangle(-10, -10, 100, 100)));
        ROI clipped = (ROI) op.getProperty("ROI");
        assertSame(clipped, op.getStoredProperty("ROI"));

        op.dispose();

        assertEquals(Image.UndefinedProperty, op.getStoredProperty("ROI"));
    }

    @Test
    public void testSyntheticProperty() {
        RenderedOp op = constant();
        assertEquals(Image.UndefinedProperty, op.getStoredProperty("image_width"));
        assertEquals(64, op.getProperty("image_width"));
        assertEquals(64, op.getStoredProperty("image_width"));
    }
}
