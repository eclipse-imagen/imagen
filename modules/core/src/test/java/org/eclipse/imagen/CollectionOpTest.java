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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.awt.image.renderable.RenderContext;
import java.awt.image.renderable.RenderableImage;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Vector;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.Test;

public class CollectionOpTest {

    private static final RenderContext CONTEXT = new RenderContext(new AffineTransform());

    @Test
    public void createRenderingRendersRenderableElements() {
        BufferedImage rendering = new BufferedImage(1, 1, BufferedImage.TYPE_BYTE_GRAY);
        CollectionOp op = renderableOp(new Vector<>(List.of(new StubRenderable(rendering), "other")));

        Collection<?> result = op.createRendering(CONTEXT);

        assertEquals(List.of(rendering, "other"), List.copyOf(result));
    }

    @Test
    public void createRenderingKeepsSortedSetOrder() {
        TreeSet<String> sorted = new TreeSet<>(Comparator.reverseOrder());
        sorted.addAll(List.of("a", "b", "c"));
        CollectionOp op = renderableOp(sorted);

        Collection<?> result = op.createRendering(CONTEXT);

        assertTrue(result instanceof SortedSet);
        assertSame(sorted.comparator(), ((SortedSet<?>) result).comparator());
        assertEquals(List.of("c", "b", "a"), List.copyOf(result));
    }

    @Test
    public void setImageFactoryOnlyOnce() {
        CollectionOp op = renderableOp(List.of());
        op.setImageFactory(null);

        assertThrows(IllegalStateException.class, () -> op.setImageFactory(null));
    }

    @Test
    public void setImageFactoryNotBlockedBySharedBooleanMonitor() throws Exception {
        CollectionOp op = renderableOp(List.of());
        synchronized (Boolean.FALSE) {
            CompletableFuture.runAsync(() -> op.setImageFactory(null)).get(5, TimeUnit.SECONDS);
        }
    }

    private static CollectionOp renderableOp(Collection<?> collection) {
        CollectionOp op = new CollectionOp(null, "test", null, null, true);
        op.imageCollection = collection;
        return op;
    }

    private static class StubRenderable implements RenderableImage {
        final RenderedImage rendering;

        StubRenderable(RenderedImage rendering) {
            this.rendering = rendering;
        }

        @Override
        public RenderedImage createRendering(RenderContext renderContext) {
            return rendering;
        }

        @Override
        public RenderedImage createDefaultRendering() {
            return rendering;
        }

        @Override
        public RenderedImage createScaledRendering(int w, int h, RenderingHints hints) {
            return rendering;
        }

        @Override
        public Vector<RenderableImage> getSources() {
            return null;
        }

        @Override
        public Object getProperty(String name) {
            return Image.UndefinedProperty;
        }

        @Override
        public String[] getPropertyNames() {
            return null;
        }

        @Override
        public boolean isDynamic() {
            return false;
        }

        @Override
        public float getWidth() {
            return 1;
        }

        @Override
        public float getHeight() {
            return 1;
        }

        @Override
        public float getMinX() {
            return 0;
        }

        @Override
        public float getMinY() {
            return 0;
        }
    }
}
