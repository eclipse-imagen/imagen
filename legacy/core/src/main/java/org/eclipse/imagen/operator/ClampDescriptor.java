/*
 * Copyright (c) 2019, Oracle and/or its affiliates. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen.operator;

import java.awt.*;
import java.awt.image.RenderedImage;
import java.awt.image.renderable.ParameterBlock;
import java.awt.image.renderable.RenderableImage;
import org.eclipse.imagen.*;
import org.eclipse.imagen.registry.RenderableRegistryMode;
import org.eclipse.imagen.registry.RenderedRegistryMode;

/**
 * An <code>OperationDescriptor</code> describing the "Clamp" operation.
 *
 * <p>The Clamp operation takes one rendered or renderable source image, and sets all the pixels whose value is below a
 * "low" value to that low value and all the pixels whose value is above a "high" value to that high value. The pixels
 * whose value is between the "low" value and the "high" value are left unchanged.
 *
 * <p>A different set of "low" and "high" values may be applied to each band of the source image, or the same set of
 * "low" and "high" values may be applied to all bands of the source. If the number of "low" and "high" values supplied
 * is less than the number of bands of the source, then the values from entry 0 are applied to all the bands. Each "low"
 * value must be less than or equal to its corresponding "high" value.
 *
 * <p>The destination pixel values are defined by the pseudocode:
 *
 * <pre>
 * lowVal = (low.length < dstNumBands) ?
 *          low[0] : low[b];
 * highVal = (high.length < dstNumBands) ?
 *           high[0] : high[b];
 *
 * if (src[x][y][b] < lowVal) {
 *     dst[x][y][b] = lowVal;
 * } else if (src[x][y][b] > highVal) {
 *     dst[x][y][b] = highVal;
 * } else {
 *     dst[x][y][b] = src[x][y][b];
 * }
 * </pre>
 *
 * <p>
 *
 * <table border=1>
 * <caption>Resource List</caption>
 * <tr><th>Name</th>        <th>Value</th></tr>
 * <tr><td>GlobalName</td>  <td>Clamp</td></tr>
 * <tr><td>LocalName</td>   <td>Clamp</td></tr>
 * <tr><td>Vendor</td>      <td>org.eclipse.imagen.media</td></tr>
 * <tr><td>Description</td> <td>Clamps the pixel values of an image
 *                              to a specified range.</td></tr>
 * <tr><td>DocURL</td>      <td>http://java.sun.com/products/java-media/jai/forDevelopers/jai-apidocs/javax/media/jai/operator/ClampDescriptor.html</td></tr>
 * <tr><td>Version</td>     <td>1.0</td></tr>
 * <tr><td>arg0Desc</td>    <td>The lower boundary for each band.</td></tr>
 * <tr><td>arg1Desc</td>    <td>The upper boundary for each band.</td></tr>
 * </table>
 *
 * <p>
 *
 * <table border=1>
 * <caption>Parameter List</caption>
 * <tr><th>Name</th> <th>Class Type</th>
 *                   <th>Default Value</th></tr>
 * <tr><td>low</td>  <td>double[]</td>
 *                   <td>{0.0}</td>
 * <tr><td>high</td> <td>double[]</td>
 *                   <td>{255.0}</td>
 * </table>
 *
 * @see org.eclipse.imagen.OperationDescriptor
 */
public class ClampDescriptor extends OperationDescriptorImpl {

    /**
     * The resource strings that provide the general documentation and specify the parameter list for this operation.
     */
    private static final String[][] resources = {
        {"GlobalName", "Clamp"},
        {"LocalName", "Clamp"},
        {"Vendor", "org.eclipse.imagen.media"},
        {"Description", "Clamps the pixel values of an image to a specified range."},
        {
            "DocURL",
            "http://java.sun.com/products/java-media/jai/forDevelopers/jai-apidocs/javax/media/jai/operator/ClampDescriptor.html"
        },
        {"Version", "1.1"},
        {"arg0Desc", "The lower boundary for each band."},
        {"arg1Desc", "The upper boundary for each band."}
    };

    /** The parameter class list for this operation. */
    private static final Class<?>[] paramClasses = {double[].class, double[].class};

    /** The parameter name list for this operation. */
    private static final String[] paramNames = {"low", "high"};

    /** The parameter default value list for this operation. */
    private static final Object[] paramDefaults = {new double[] {0.0}, new double[] {255.0}};

    /** Constructor. */
    public ClampDescriptor() {
        super(resources, 1, paramClasses, paramNames, paramDefaults);
    }

    /** Returns <code>true</code> since renderable operation is supported. */
    public boolean isRenderableSupported() {
        return true;
    }

    /**
     * Validates the input parameters.
     *
     * <p>In addition to the standard checks performed by the superclass method, this method checks that "low" and
     * "high" have length at least 1 and that each "low" value is less than or equal to the corresponding "high" value.
     */
    protected boolean validateParameters(ParameterBlock args, StringBuffer msg) {
        if (!super.validateParameters(args, msg)) {
            return false;
        }

        double[] low = (double[]) args.getObjectParameter(0);
        double[] high = (double[]) args.getObjectParameter(1);

        if (low.length < 1 || high.length < 1) {
            msg.append(getName() + " " + "operation requires each parameter to have at least 1 array element.");
            return false;
        }

        int length = Math.min(low.length, high.length);
        for (int i = 0; i < length; i++) {
            if (low[i] > high[i]) {
                msg.append(
                        getName() + " "
                                + "operation requires each lower boundary to be less than or equal to its corresponding upper boundary.");
                return false;
            }
        }

        return true;
    }

    /**
     * Clamps the pixel values of an image to a specified range.
     *
     * <p>Creates a <code>ParameterBlockImageN</code> from all supplied arguments except <code>hints</code> and invokes
     * {@link ImageN#create(String,ParameterBlock,RenderingHints)}.
     *
     * @see ImageN
     * @see ParameterBlockImageN
     * @see RenderedOp
     * @param source0 <code>RenderedImage</code> source 0.
     * @param low The lower boundary for each band. May be <code>null</code>.
     * @param high The upper boundary for each band. May be <code>null</code>.
     * @param hints The <code>RenderingHints</code> to use. May be <code>null</code>.
     * @return The <code>RenderedOp</code> destination.
     * @throws IllegalArgumentException if <code>source0</code> is <code>null</code>.
     */
    public static RenderedOp create(RenderedImage source0, double[] low, double[] high, RenderingHints hints) {
        ParameterBlockImageN pb = new ParameterBlockImageN("Clamp", RenderedRegistryMode.MODE_NAME);

        pb.setSource("source0", source0);

        pb.setParameter("low", low);
        pb.setParameter("high", high);

        return ImageN.create("Clamp", pb, hints);
    }

    /**
     * Clamps the pixel values of an image to a specified range.
     *
     * <p>Creates a <code>ParameterBlockImageN</code> from all supplied arguments except <code>hints</code> and invokes
     * {@link ImageN#createRenderable(String,ParameterBlock,RenderingHints)}.
     *
     * @see ImageN
     * @see ParameterBlockImageN
     * @see RenderableOp
     * @param source0 <code>RenderableImage</code> source 0.
     * @param low The lower boundary for each band. May be <code>null</code>.
     * @param high The upper boundary for each band. May be <code>null</code>.
     * @param hints The <code>RenderingHints</code> to use. May be <code>null</code>.
     * @return The <code>RenderableOp</code> destination.
     * @throws IllegalArgumentException if <code>source0</code> is <code>null</code>.
     */
    public static RenderableOp createRenderable(
            RenderableImage source0, double[] low, double[] high, RenderingHints hints) {
        ParameterBlockImageN pb = new ParameterBlockImageN("Clamp", RenderableRegistryMode.MODE_NAME);

        pb.setSource("source0", source0);

        pb.setParameter("low", low);
        pb.setParameter("high", high);

        return ImageN.createRenderable("Clamp", pb, hints);
    }
}
