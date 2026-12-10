/* Copyright (c) 2026 Jody Garnett and others
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Apache License, Version 2.0
 * which accompanies this distribution and is available at
 * http://www.opensource.org/licenses/apache2.0.php.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen.operator;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import javax.imageio.ImageIO;
import org.eclipse.imagen.ImageN;
import org.eclipse.imagen.OperationRegistry;
import org.eclipse.imagen.ParameterBlockImageN;
import org.eclipse.imagen.RegistryMode;
import org.eclipse.imagen.RenderedOp;
import org.eclipse.imagen.media.codec.ByteArraySeekableStream;
import org.eclipse.imagen.media.codecimpl.util.ImagingException;
import org.junit.Test;

public class CodecTest {

    @Test
    public void testDescriptorsRegistered() throws Exception {
        Set<String> expected = new TreeSet<>();
        try (InputStream in = getClass().getResourceAsStream("/META-INF/registryFile.imagen");
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] keys = line.trim().split("\\s+");
                if (keys.length > 1 && keys[0].equals("descriptor")) {
                    expected.add(keys[1]);
                }
            }
        }
        OperationRegistry registry = ImageN.getDefaultInstance().getOperationRegistry();
        Set<String> registered = new TreeSet<>();
        for (Object descriptorClass : RegistryMode.getDescriptorClasses()) {
            for (Object descriptor : registry.getDescriptors((Class) descriptorClass)) {
                registered.add(descriptor.getClass().getName());
            }
        }
        expected.removeAll(registered);
        assertTrue("Not registered: " + expected, expected.isEmpty());
    }

    @Test
    public void testBMP() throws Exception {
        BufferedImage image = new BufferedImage(4, 2, BufferedImage.TYPE_3BYTE_BGR);
        WritableRaster raster = image.getRaster();
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 4; x++) {
                raster.setPixel(x, y, new int[] {x * 10, y * 20, 200});
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(image, "bmp", bytes));

        ParameterBlockImageN pb =
                new ParameterBlockImageN("BMP").set(new ByteArraySeekableStream(bytes.toByteArray()), "stream");
        RenderedOp op = ImageN.create("BMP", pb);

        assertEquals(4, op.getWidth());
        assertEquals(2, op.getHeight());
        Raster data = op.getData();
        assertEquals(image.getRGB(3, 1), op.getAsBufferedImage().getRGB(3, 1));
        assertEquals(3, data.getNumBands());
    }

    @Test
    public void testGIF() throws Exception {
        byte[] gif = gifBytes();
        RenderedOp op =
                ImageN.create("GIF", new ParameterBlockImageN("GIF").set(new ByteArraySeekableStream(gif), "stream"));

        Raster expected = ImageIO.read(new ByteArrayInputStream(gif)).getRaster();
        Raster actual = op.getData();
        assertEquals(4, actual.getWidth());
        assertEquals(2, actual.getHeight());
        assertArrayEquals(expected.getPixels(0, 0, 4, 2, (int[]) null), actual.getPixels(0, 0, 4, 2, (int[]) null));
    }

    @Test(expected = ImagingException.class)
    public void testGIFTruncated() throws Exception {
        byte[] gif = gifBytes();
        byte[] truncated = Arrays.copyOf(gif, gif.length - 4);
        RenderedOp op = ImageN.create(
                "GIF", new ParameterBlockImageN("GIF").set(new ByteArraySeekableStream(truncated), "stream"));
        op.getData();
    }

    private static byte[] gifBytes() throws Exception {
        BufferedImage image = new BufferedImage(4, 2, BufferedImage.TYPE_BYTE_INDEXED);
        WritableRaster raster = image.getRaster();
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 4; x++) {
                raster.setSample(x, y, 0, x + y * 4);
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(image, "gif", bytes));
        return bytes.toByteArray();
    }
}
