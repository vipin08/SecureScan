package org.zaproxy.zap.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Deprecated
public class CommonUserAgents {

    private static Map<String, String> nameToString = null;
    private static Map<String, String> stringToName = null;

    static {
        nameToString = new HashMap<>();
        stringToName = new HashMap<>();
    }

    public static String getStringFromName(String name) {
        return nameToString.get(name);
    }

    public static String getNameFromString(String str) {
        return stringToName.get(str);
    }

    public static String[] getNames() {
        Set<String> keys = nameToString.keySet();
        String[] names = new String[keys.size()];
        int i = 0;
        for (String key : keys) {
            names[i] = key;
            i++;
        }
        Arrays.sort(names);
        return names;
    }
}
