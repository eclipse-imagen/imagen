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
package org.eclipse.imagen;

import java.awt.image.renderable.ParameterBlock;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Vector;
import org.eclipse.imagen.media.util.CaselessStringArrayTable;

/**
 * A convenience subclass of <code>ParameterBlock</code> that allows the use of default parameter values and
 * getting/setting sources and parameters by name. A <code>ParameterBlockImageN</code> is constructed using either an
 * <code>OperationDescriptor</code>, or an operation name (that will be looked up in the appropriate default <code>
 * OperationRegistry</code>) and a mode which should be in <code>OperationDescriptor.getSupportedModes()</code> (such as
 * rendered, renderable, collection or renderableCollection). If the mode is not specified <code>ParameterBlockImageN
 * </code> will by default work with the first mode in the array of <code>String</code>s returned by <code>
 * OperationDescriptor.getSupportedModes()</code>.
 *
 * <p>Once constructed, a <code>ParameterBlockImageN</code> appears to have no sources. It contains all the parameters
 * required by its <code>OperationDescriptor</code> for a specified mode, each having its default value as given by the
 * <code>OperationDescriptor</code>. Such a <code>ParameterBlockImageN</code> may not yet be usable, its sources (if
 * any) are not set, and some or all of its parameters may have inapproriate values. The <code>addSource</code> methods
 * of <code>ParameterBlock</code> may be used to initialize the source values, and the <code>set(value, index)</code>
 * methods may be used to modify new parameter values. The preferred way of setting parameter values is the <code>
 * setParameter(name, value)</code> described below. The <code>add()</code> methods should not be used since the
 * parameter list is already long enough to hold all of the parameters required by the <code>OperationDescriptor</code>.
 *
 * <p>Additionally, <code>ParameterBlockImageN</code> offers <code>setParameter(name, value)</code> methods that take a
 * parameter name; the index of the parameter is determined from the <code>OperationDescriptor</code> and the
 * corresponding parameter is set. (users are strongly recommended to use this method instead of the equivalent <code>
 * set(value, index)</code> or the deprecated <code>set(value, name)</code> methods). As in <code>ParameterBlock</code>,
 * all parameters are stored internally as subclasses of Object and all get/set methods that take or return values of
 * primitive types are simply convenience methods that transform values between the primitive types and their
 * corresponding wrapper classes.
 *
 * <p>The <code>OperationDescriptor</code> that is used to initialize a <code>ParameterBlockImageN</code> at
 * construction is not serializable and thus cannot be serialized using the default serialization mechanism. The
 * operation name is serialized instead and included in the serialized <code>ParameterBlockImageN</code> stream. During
 * de-serialization, the operation name is de-serialized and then looked up in the default <code>OperationRegistry
 * </code> available at the time of de-serialization. If no <code>OperationDescriptor</code> has been registered with
 * this <code>
 * OperationRegistry</code> under the given operation name, a NotSerializableException will be thrown. The serialization
 * of <code>ParameterBlockImageN</code> works correctly only if the <code>OperationDescriptor</code> registered for the
 * operation name in question is identical to the <code>OperationDescriptor</code> that was registered with the <code>
 * OperationRegistry</code> available at serialization time.
 *
 * <p>All parameter names are treated in a case-insensitive but retentive manner.
 *
 * <p><strong>Warning:</strong> Serialized objects of this class will not be compatible with future releases. The
 * current serialization support is appropriate for short term storage or RMI between applications running the same
 * version of ImageN.
 */
public class ParameterBlockImageN extends ParameterBlock implements ParameterList {

    /** The <code>OperationDescriptor</code> associated with this <code>ParameterBlockImageN</code>. */
    private transient OperationDescriptor odesc;

    /** The operation mode. */
    private String modeName;

    /** The ParameterListDescriptor for the specific mode for the operator. */
    private ParameterListDescriptor pld;

    /**
     * A <code>CaselessStringArrayTable</code> of parameter indices hashed by <code>CaselessStringKey</code> versions of
     * the parameter names.
     */
    private CaselessStringArrayTable paramIndices;

    /**
     * A <code>CaselessStringArrayTable</code> source indices hashed by <code>CaselessStringKey</code> versions of the
     * source names.
     */
    private CaselessStringArrayTable sourceIndices;

    /** The number of parameters. Cached for convenience. */
    private int numParameters;

    /** The names of the parameters. Cached for convenience. */
    private String[] paramNames;

    /** The Class types of the parameters. */
    private Class<?>[] paramClasses;

    /** The Class types of the sources. */
    private Class<?>[] sourceClasses;

    private static String getDefaultMode(OperationDescriptor odesc) {

        if (odesc == null) throw new IllegalArgumentException("The input argument(s) may not be null.");

        return odesc.getSupportedModes()[0];
    }

    /**
     * Constructs a <code>ParameterBlockImageN</code> for use with an operation described by a particular <code>
     * OperationDescriptor</code>. It uses the first mode in the array of <code>String</code>s returned by <code>
     * OperationDescriptor.getSupportedModes()</code> to get the <code>ParameterListDescriptor</code> from <code>
     * OperationDescriptor</code>. The default values of the parameters are filled in.
     *
     * @param odesc the OperationDescriptor describing the parameters to be managed.
     * @throws IllegalArgumentException if odesc is null
     */
    public ParameterBlockImageN(OperationDescriptor odesc) {
        this(odesc, getDefaultMode(odesc));
    }

    /**
     * Constructs a <code>ParameterBlockImageN</code> for a particular operation by name. The <code>OperationRegistry
     * </code> associated with the default instance of the <code>ImageN</code> class is used to locate the <code>
     * OperationDescriptor</code> associated with the operation name.
     *
     * <p>It uses the first mode in the array of <code>String</code>s returned by <code>
     * OperationDescriptor.getSupportedModes()</code> to get the <code>ParameterListDescriptor</code> from <code>
     * OperationDescriptor</code>. The default values of the parameters are filled in.
     *
     * @param operationName a <code>String</code> giving the name of the operation.
     * @throws IllegalArgumentException if operationName is null.
     */
    public ParameterBlockImageN(String operationName) {
        this((OperationDescriptor) ImageN.getDefaultInstance()
                .getOperationRegistry()
                .getDescriptor(OperationDescriptor.class, operationName));
    }

    /**
     * Constructs a <code>ParameterBlockImageN</code> for use with an operation described by a particular <code>
     * OperationDescriptor</code> and a registry mode. The default values of the parameters are filled in.
     *
     * @param odesc the OperationDescriptor describing the parameters to be managed.
     * @param modeName the operation mode whose paramters are to be managed.
     * @throws IllegalArgumentException if modeName is null or odesc is null
     */
    public ParameterBlockImageN(OperationDescriptor odesc, String modeName) {

        if ((odesc == null) || (modeName == null))
            throw new IllegalArgumentException("The input argument(s) may not be null.");

        this.odesc = odesc;
        this.modeName = modeName;

        pld = odesc.getParameterListDescriptor(modeName);

        numParameters = pld.getNumParameters();
        paramNames = pld.getParamNames();

        paramIndices = pld instanceof ParameterListDescriptorImpl
                ? ((ParameterListDescriptorImpl) pld).getParamIndices()
                : new CaselessStringArrayTable(pld.getParamNames());
        sourceIndices = odesc instanceof OperationDescriptorImpl
                ? ((OperationDescriptorImpl) odesc).getSourceIndices()
                : new CaselessStringArrayTable(odesc.getSourceNames());

        paramClasses = pld.getParamClasses();
        sourceClasses = odesc.getSourceClasses(modeName);

        Object[] defaults = pld.getParamDefaults();

        parameters = new Vector<>(numParameters);

        for (int i = 0; i < numParameters; i++) {
            parameters.addElement(defaults[i]);
        }
    }

    /**
     * Constructs a <code>ParameterBlockImageN</code> for a particular operation by name and a registry mode. The <code>
     * OperationRegistry</code> associated with the default instance of the <code>ImageN</code> class is used to locate
     * the <code>OperationDescriptor</code> associated with the operation name. The default values of the parameters are
     * filled in.
     *
     * @param operationName a <code>String</code> giving the name of the operation.
     * @param modeName the operation mode whose paramters are to be managed.
     * @throws IllegalArgumentException if operationName or modeName is null
     */
    public ParameterBlockImageN(String operationName, String modeName) {
        this(
                (OperationDescriptor)
                        ImageN.getDefaultInstance().getOperationRegistry().getDescriptor(modeName, operationName),
                modeName);
    }

    /**
     * Returns the zero-relative index of a named source within the list of sources.
     *
     * @param sourceName a <code>String</code> containing the parameter name.
     * @throws IllegalArgumentException if source is null or if there is no source with the specified name.
     */
    public int indexOfSource(String sourceName) {
        return sourceIndices.indexOf(sourceName);
    }

    /**
     * Returns the zero-relative index of a named parameter within the list of parameters.
     *
     * @param paramName a <code>String</code> containing the parameter name.
     * @throws IllegalArgumentException if paramName is null or if there is no parameter with the specified name.
     */
    public int indexOfParam(String paramName) {
        return paramIndices.indexOf(paramName);
    }

    /** Returns the <code>OperationDescriptor</code> associated with this <code>ParameterBlockImageN</code>. */
    public OperationDescriptor getOperationDescriptor() {
        return odesc;
    }

    /**
     * Returns the <code>ParameterListDescriptor</code> that provides descriptions of the parameters associated with the
     * operator and mode.
     */
    public ParameterListDescriptor getParameterListDescriptor() {
        return pld;
    }

    /** Get the operation mode used to determine parameter names, classes and default values. */
    public String getMode() {
        return modeName;
    }

    /**
     * Sets a named source to a given <code>Object</code> value.
     *
     * @param sourceName a <code>String</code> naming a source.
     * @param source an <code>Object</code> value for the source.
     * @throws IllegalArgumentException if <code>source</code> is null.
     * @throws IllegalArgumentException if <code>sourceName</code> is null.
     * @throws IllegalArgumentException if <code>source</code> is not an instance of (any of) the expected class(es).
     * @throws IllegalArgumentException if the associated operation has no source with the supplied name.
     */
    public ParameterBlockImageN setSource(String sourceName, Object source) {
        if ((source == null) || (sourceName == null)) {
            throw new IllegalArgumentException("The input argument(s) may not be null.");
        }

        int index = indexOfSource(sourceName);

        if (!sourceClasses[index].isInstance(source)) {
            throw new IllegalArgumentException(
                    "The supplied source does not have the correct class type for either rendered or renderable mode.");
        }

        if (index >= odesc.getNumSources()) {
            addSource(source);
        } else {
            setSource(source, index);
        }

        return this;
    }

    /**
     * Returns an array of <code>Class</code> objects describing the types of the parameters. This is a more efficient
     * implementation than that of the superclass as the parameter classes are known a priori.
     */
    public Class[] getParamClasses() {
        // Just return the Class array obtained from the OD's PLD.
        return paramClasses;
    }

    /**
     * Gets the named parameter as an <code>Object</code>.
     *
     * @throws IllegalStateException if the param value is <code>ParameterListDescriptor.NO_PARAMETER_DEFAULT</code>
     */
    private Object getObjectParameter0(String paramName) {

        Object obj = getObjectParameter(indexOfParam(paramName));

        if (obj == ParameterListDescriptor.NO_PARAMETER_DEFAULT)
            throw new IllegalStateException(
                    paramName + ":" + "the parameter value has not yet been set and has no default value.");

        return obj;
    }

    /**
     * Gets a named parameter as an Object. Parameters belonging to a primitive type, such as <code>int</code>, will be
     * returned as a member of the corresponding <code>Number</code> subclass, such as <code>Integer</code>.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public Object getObjectParameter(String paramName) {
        return getObjectParameter0(paramName);
    }

    /**
     * A convenience method to return a parameter as a <code>byte</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public byte getByteParameter(String paramName) {
        return ((Byte) getObjectParameter0(paramName)).byteValue();
    }

    /**
     * A convenience method to return a parameter as a <code>boolean</code>. An exception will be thrown if the
     * parameter is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public boolean getBooleanParameter(String paramName) {
        return ((Boolean) getObjectParameter0(paramName)).booleanValue();
    }

    /**
     * A convenience method to return a parameter as a <code>char</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public char getCharParameter(String paramName) {
        return ((Character) getObjectParameter0(paramName)).charValue();
    }

    /**
     * A convenience method to return a parameter as an <code>short</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public short getShortParameter(String paramName) {
        return ((Short) getObjectParameter0(paramName)).shortValue();
    }

    /**
     * A convenience method to return a parameter as an <code>int</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public int getIntParameter(String paramName) {
        return ((Integer) getObjectParameter0(paramName)).intValue();
    }

    /**
     * A convenience method to return a parameter as a <code>long</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public long getLongParameter(String paramName) {
        return ((Long) getObjectParameter0(paramName)).longValue();
    }

    /**
     * A convenience method to return a parameter as a <code>float</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public float getFloatParameter(String paramName) {
        return ((Float) getObjectParameter0(paramName)).floatValue();
    }

    /**
     * A convenience method to return a parameter as a <code>double</code>. An exception will be thrown if the parameter
     * is of a different type.
     *
     * @param paramName the name of the parameter to be returned.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws ClassCastException if the parameter is of a different type.
     * @throws IllegalStateException if the parameter value is still ParameterListDescriptor.NO_PARAMETER_DEFAULT
     */
    public double getDoubleParameter(String paramName) {
        return ((Double) getObjectParameter0(paramName)).doubleValue();
    }

    // NEW ParameterList methods.

    /**
     * Sets a named parameter to a <code>byte</code> value. Checks are made to verify that the parameter is of the right
     * <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param b a <code>byte</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>Byte
     *     </code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, byte b) {
        return setParameter0(paramName, new Byte(b));
    }

    /**
     * Sets a named parameter to a <code>boolean</code> value. Checks are made to verify that the parameter is of the
     * right <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param b a <code>boolean</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>
     *     Boolean</code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, boolean b) {
        return setParameter0(paramName, new Boolean(b));
    }

    /**
     * Sets a named parameter to a <code>char</code> value. Checks are made to verify that the parameter is of the right
     * <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param c a <code>char</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>
     *     Character</code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, char c) {
        return setParameter0(paramName, new Character(c));
    }

    /**
     * Sets a named parameter to a <code>short</code> value. Checks are made to verify that the parameter is of the
     * right <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param s a <code>short</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>Short
     *     </code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, short s) {
        return setParameter0(paramName, new Short(s));
    }

    /**
     * Sets a named parameter to an <code>int</code> value. Checks are made to verify that the parameter is of the right
     * <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param i an <code>int</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>
     *     Integer</code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, int i) {
        return setParameter0(paramName, new Integer(i));
    }

    /**
     * Sets a named parameter to a <code>long</code> value. Checks are made to verify that the parameter is of the right
     * <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param l a <code>long</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>Long
     *     </code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, long l) {
        return setParameter0(paramName, new Long(l));
    }

    /**
     * Sets a named parameter to a <code>float</code> value. Checks are made to verify that the parameter is of the
     * right <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param f a <code>float</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>Float
     *     </code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, float f) {
        return setParameter0(paramName, new Float(f));
    }

    /**
     * Sets a named parameter to a <code>double</code> value. Checks are made to verify that the parameter is of the
     * right <code>Class</code> type and that the value is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param d a <code>double</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the class type of parameter pointed to by the paramName is not a <code>Double
     *     </code>
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, double d) {
        return setParameter0(paramName, new Double(d));
    }

    /**
     * Sets a named parameter to an <code>Object</code> value. The value may be <code>null</code>, an instance of the
     * class expected for this parameter, or a <code>DeferredData</code> instance the <code>getDataClass()</code> method
     * of which returns the expected class. If the object is a <code>DeferredData</code> instance, then its wrapped data
     * value is checked for validity if and only if its <code>isValid()</code> method returns <code>true</code>. If the
     * object is not a <code>DeferredData</code> instance, then it is always checked for validity.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param obj an <code>Object</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if the parameter value is invalid.
     */
    public ParameterBlockImageN setParameter(String paramName, Object obj) {
        return setParameter0(paramName, obj);
    }

    /**
     * Checks to see if the specified parameter is valid.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param obj an Object value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if <code>obj</code> is non-<code>null</code> and not an instance of the class
     *     expected for the indicated parameter or if <code>obj</code> is an invalid value for the indicated parameter.
     * @return the index of the parameter
     */
    private int checkParameter(String paramName, Object obj) {
        int index = indexOfParam(paramName);

        if (obj != null) {

            if (obj == ParameterListDescriptor.NO_PARAMETER_DEFAULT) {
                throw new IllegalArgumentException(paramName + ":" + "can not set parameter to NO_PARAMETER_DEFAULT");
            }

            if (obj instanceof DeferredData) {
                DeferredData dd = (DeferredData) obj;
                if (!paramClasses[index].isAssignableFrom(dd.getDataClass())) {
                    throw new IllegalArgumentException(
                            paramName + ":" + "The parameter does not have the correct class type.");
                }

                if (dd.isValid() && !pld.isParameterValueValid(paramName, dd.getData())) {
                    throw new IllegalArgumentException(paramName + ":" + "the parameter value is not valid.");
                }
            } else if (!paramClasses[index].isInstance(obj)) {
                throw new IllegalArgumentException(
                        paramName + ":" + "The parameter does not have the correct class type.");
            }
        }

        if (obj == null || !(obj instanceof DeferredData)) {
            if (!pld.isParameterValueValid(paramName, obj)) {
                throw new IllegalArgumentException(paramName + ":" + "the parameter value is not valid.");
            }
        }

        return index;
    }

    /**
     * Sets a named parameter to an Object value. The value may be <code>null</code>, an instance of the class expected
     * for this parameter, or a <code>DeferredData</code> instance the <code>getDataClass()</code> method of which
     * returns the expected class. If the object is a <code>DeferredData</code> instance, then its wrapped data value is
     * checked for validity if and only if its <code>isValid()</code> method returns <code>true</code>. If the object is
     * not a <code>DeferredData</code> instance, then it is always checked for validity.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param obj an Object value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @throws IllegalArgumentException if <code>obj</code> is non-<code>null</code> and not an instance of the class
     *     expected for the indicated parameter or if <code>obj</code> is an invalid value for the indicated parameter.
     */
    private ParameterBlockImageN setParameter0(String paramName, Object obj) {

        int index = checkParameter(paramName, obj);

        parameters.setElementAt(obj, index);
        return this;
    }

    /* ----- Superclass methods overridden for consistent behavior. ----- */

    /**
     * Adds an object to the list of parameters.
     *
     * <p>This method always throws an <code>IllegalStateException</code> because the <code>ParameterBlockImageN</code>
     * constructor initializes all parameters with their default values.
     *
     * @throws IllegalStateException if parameters are added to an already initialized ParameterBlockImageN
     * @deprecated use {@link #setParameter(String, Object)} or {@link #set(Object, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(Object obj) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Replaces an Object in the list of parameters.
     *
     * @param obj The new value of the parameter.
     * @param index The zero-relative index of the parameter.
     * @throws ArrayIndexOutOfBoundsException if <code>index</code> is negative or not less than the number of
     *     parameters expected for the associated operation.
     * @throws IllegalArgumentException if <code>obj</code> is non-<code>null</code> and not an instance of the class
     *     expected for the indicated parameter or if <code>obj</code> is an invalid value for the indicated parameter.
     */
    public ParameterBlockImageN set(Object obj, int index) {
        if (index < 0 || index >= pld.getNumParameters()) {
            throw new ArrayIndexOutOfBoundsException();
        }

        // Not the most efficient implementation but has minimum duplication.
        setParameter0(paramNames[index], obj);

        return this;
    }

    /**
     * Sets the entire <code>Vector</code> of parameters to a given <code>Vector</code>. The <code>Vector</code> is
     * saved by reference.
     *
     * @throws IllegalArgumentException if the size of the supplied <code>Vector</code> does not equal the number of
     *     parameters of the associated operation.
     * @throws IllegalArgumentException if a non-<code>null</code>, non-<code>DeferredData</code> value is not an
     *     instance of the class expected for the indicated parameter or if <code>obj</code> is an invalid value for the
     *     indicated parameter.
     * @throws IllegalArgumentException if a non-<code>null</code>, <code>DeferredData</code> value does not wrap an
     *     instance of the class expected for the indicated parameter or if it is valid but its wrapped value is invalid
     *     for the indicated parameter.
     */
    public void setParameters(Vector parameters) {
        if (parameters == null || parameters.size() != numParameters) {
            throw new IllegalArgumentException(
                    "The length of the supplied parameter Vector does not match the number of parameters of the corresponding operation.");
        }

        for (int i = 0; i < numParameters; i++) {
            checkParameter(paramNames[i], parameters.get(i));
        }

        this.parameters = parameters;
    }

    @Override
    public ParameterBlockImageN addSource(Object source) {
        super.addSource(source);
        return this;
    }

    @Override
    public ParameterBlockImageN setSource(Object source, int index) {
        super.setSource(source, index);
        return this;
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, byte)} or {@link #set(byte, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(byte b) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, char)} or {@link #set(char, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(char c) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, short)} or {@link #set(short, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(short s) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, int)} or {@link #set(int, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(int i) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, long)} or {@link #set(long, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(long l) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, float)} or {@link #set(float, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(float f) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    /**
     * Not supported, all parameters are initialized with their default values.
     *
     * @throws IllegalStateException always
     * @deprecated use {@link #setParameter(String, double)} or {@link #set(double, int)}
     */
    @Deprecated(since = "0.9.3")
    @Override
    public ParameterBlockImageN add(double d) {
        throw new IllegalStateException("Use the set methods to add parameters to the ParameterBlockJAI");
    }

    @Override
    public ParameterBlockImageN set(byte b, int index) {
        super.set(b, index);
        return this;
    }

    @Override
    public ParameterBlockImageN set(char c, int index) {
        super.set(c, index);
        return this;
    }

    @Override
    public ParameterBlockImageN set(short s, int index) {
        super.set(s, index);
        return this;
    }

    @Override
    public ParameterBlockImageN set(int i, int index) {
        super.set(i, index);
        return this;
    }

    @Override
    public ParameterBlockImageN set(long l, int index) {
        super.set(l, index);
        return this;
    }

    @Override
    public ParameterBlockImageN set(float f, int index) {
        super.set(f, index);
        return this;
    }

    @Override
    public ParameterBlockImageN set(double d, int index) {
        super.set(d, index);
        return this;
    }

    /** ******************** DEPRECATED METHODS ************************ */

    /**
     * Returns the zero-relative index of a named parameter within the list of parameters.
     *
     * @param paramName a <code>String</code> containing the parameter name.
     * @throws IllegalArgumentException if paramName is null or if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use "indexOfParam" instead.
     * @see #indexOfParam
     */
    @Deprecated(since = "JAI 1.1")
    public int indexOf(String paramName) {
        return indexOfParam(paramName);
    }

    /**
     * Sets a named parameter to a <code>byte</code> value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param b a <code>byte</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, byte)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(byte b, String paramName) {
        return set(new Byte(b), paramName);
    }

    /**
     * Sets a named parameter to a <code>char</code> value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param c a <code>char</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, char)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(char c, String paramName) {
        return set(new Character(c), paramName);
    }

    /**
     * Sets a named parameter to a short value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param s a short value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, short)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(short s, String paramName) {
        return set(new Short(s), paramName);
    }

    /**
     * Sets a named parameter to an <code>int</code> value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param i an <code>int</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, int)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(int i, String paramName) {
        return set(new Integer(i), paramName);
    }

    /**
     * Sets a named parameter to a <code>long</code> value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param l a <code>long</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, long)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(long l, String paramName) {
        return set(new Long(l), paramName);
    }

    /**
     * Sets a named parameter to a <code>float</code> value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param f a <code>float</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, float)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(float f, String paramName) {
        return set(new Float(f), paramName);
    }

    /**
     * Sets a named parameter to a <code>double</code> value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param d a <code>double</code> value for the parameter.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, double)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(double d, String paramName) {
        return set(new Double(d), paramName);
    }

    /**
     * Sets a named parameter to an Object value.
     *
     * @param paramName a <code>String</code> naming a parameter.
     * @param obj an Object value for the parameter.
     * @throws IllegalArgumentException if obj is null, or if the class type of obj does not match the class type of
     *     parameter pointed to by the paramName.
     * @throws IllegalArgumentException if paramName is null.
     * @throws IllegalArgumentException if there is no parameter with the specified name.
     * @deprecated as of JAI 1.1 - use <code>setParameter</code> instead.
     * @see #setParameter(String, Object)
     */
    @Deprecated(since = "JAI 1.1")
    public ParameterBlockImageN set(Object obj, String paramName) {
        setParameter0(paramName, obj);
        return this;
    }

    // [De]serialization methods.

    /**
     * Serialize the <code>ParameterBlockImageN</code>.
     *
     * @throws IOException
     */
    private void writeObject(ObjectOutputStream out) throws IOException {
        // Write the non-static and non-transient fields.
        out.defaultWriteObject();

        // Write out the operation name of the OperationDescriptor.
        out.writeObject(odesc.getName());
    }

    /**
     * Deserialize the <code>ParameterBlockImageN</code>.
     *
     * @throws IOException
     * @throws NotSerializableException if no OperationDescriptor is registered with the current OperationRegistry under
     *     the deserialized operation name.
     */
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {

        // Read the non-static and non-transient fields.
        in.defaultReadObject();

        // Read the operation name
        String operationName = (String) in.readObject();

        // Try to get the OperationDescriptor registered under this name
        odesc = (OperationDescriptor)
                ImageN.getDefaultInstance().getOperationRegistry().getDescriptor(modeName, operationName);

        if (odesc == null) {
            throw new NotSerializableException(operationName + " "
                    + "does not have an OperationDescriptor registered with the OperationRegistry.");
        }
    }

    /**
     * Creates a copy of a <code>ParameterBlockImageN</code>. The source and parameter Vectors are cloned, but the
     * actual sources and parameters are copied by reference. This allows modifications to the order and number of
     * sources and parameters in the clone to be invisible to the original <code>ParameterBlockImageN</code>. Changes to
     * the shared sources or parameters themselves will still be visible.
     *
     * @return an Object clone of the <code>ParameterBlockImageN</code>.
     */
    public ParameterBlockImageN clone() {
        ParameterBlockImageN theClone = (ParameterBlockImageN) shallowClone();

        if (sources != null) {
            theClone.setSources((Vector) sources.clone());
        }

        if (parameters != null) {
            // Clone the parameter Vector without doing the parameter
            // validity checks.
            theClone.parameters = (Vector) parameters.clone();
        }
        return theClone;
    }
}
