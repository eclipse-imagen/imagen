/* JAI-Ext - OpenSource Java Advanced Image Extensions Library
 *    http://www.geo-solutions.it/
 *    Copyright 2014 GeoSolutions
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.imagen.media.contrastenhancement;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Vector;

/**
 * Utility class for working with property file resources.
 *
 * <p>Scans for {@code it/geosolutions/jaiext/contrastenhancement} bundle.
 *
 * @deprecated not used by ImageN; use {@link org.eclipse.imagen.media.util.PropertyUtil}
 */
@Deprecated(since = "0.9.3")
public class PropertyUtil {

    private static Map<String, ResourceBundle> BUNDLES = new HashMap<String, ResourceBundle>();
    /** Properties directory to scan for property bundle */
    private static String propertiesDir = "it/geosolutions/jaiext/contrastenhancement";

    /**
     * Look up file from classpath, includes {@code java.home} location due to previous life as javax plugin.
     *
     * @param path
     * @return
     * @throws IOException
     * @throws FileNotFoundException
     */
    public static InputStream getFileFromClasspath(String path) throws IOException, FileNotFoundException {
        InputStream is;

        final String sep = File.separator;
        String tmpHome = null;
        try {
            tmpHome = System.getProperty("java.home");
        } catch (Exception e) {
            tmpHome = null; // Redundant
        }

        final String home = tmpHome;
        final String urlHeader = (tmpHome == null) ? null : (home + sep + "lib" + sep);

        if (home != null) {
            String libExtPath = urlHeader + "ext" + sep + path;
            File libExtFile = new File(libExtPath);
            try {
                if (libExtFile.exists()) {
                    is = new FileInputStream(libExtFile);
                    if (is != null) {
                        return is;
                    }
                }
            } catch (java.security.AccessControlException e) {
                // When the files are packed into jar files, the
                // permission to access these files in a security environment
                // isn't granted in the policy files in most of the cases.
                // Thus, this java.security.AccessControlException is
                // thrown.  To continue the searching in the jar files,
                // catch this exception and do nothing here.
                // The fix of 4531516.
            }
        }

        is = PropertyUtil.class.getResourceAsStream("/" + path);
        if (is != null) {
            return is;
        }

        return null;
    }

    /** Get bundle from .properties files in {@code javax/media/jai} dir. */
    private static ResourceBundle getBundle(String packageName) {
        ResourceBundle bundle = null;

        InputStream in = null;
        try {
            in = getFileFromClasspath(propertiesDir + "/" + packageName + ".properties");
            if (in != null) {
                bundle = new PropertyResourceBundle(in);
                BUNDLES.put(packageName, bundle);

                return bundle;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lookup property string in the package.
     *
     * @param packageName Name of package to locate property bundle.
     * @param key Property key
     * @return Property string located.
     */
    public static String getString(String packageName, String key) {
        ResourceBundle b = (ResourceBundle) BUNDLES.get(packageName);
        if (b == null) {
            b = getBundle(packageName);
        }

        return b.getString(key);
    }

    /**
     * Utility method to search the full list of property names for matches. If <code>propertyNames</code> is <code>null
     * </code> then <code>null</code> is returned.
     *
     * @param propertyNames List of property names to search
     * @param prefix Prefix used to match
     * @return Matching property names, or {@code null} if propertyNames were {@code null}
     * @exception IllegalArgumentException if <code>prefix</code> is {@code null} and {@code propertyNames} is non-
     *     <code>null</code>.
     */
    public static String[] getPropertyNames(String[] propertyNames, String prefix) {
        if (propertyNames == null) {
            return null;
        } else if (prefix == null) {
            throw new IllegalArgumentException("The property name prefix may not be null");
        }

        prefix = prefix.toLowerCase();

        Vector names = new Vector();
        for (int i = 0; i < propertyNames.length; i++) {
            if (propertyNames[i].toLowerCase().startsWith(prefix)) {
                names.addElement(propertyNames[i]);
            }
        }

        if (names.size() == 0) {
            return null;
        }

        // Copy the strings from the Vector over to a String array.
        String[] prefixNames = new String[names.size()];
        int count = 0;
        for (Iterator it = names.iterator(); it.hasNext(); ) {
            prefixNames[count++] = (String) it.next();
        }

        return prefixNames;
    }
}
