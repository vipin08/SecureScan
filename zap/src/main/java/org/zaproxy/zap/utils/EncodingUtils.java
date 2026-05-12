package org.zaproxy.zap.utils;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class EncodingUtils {

    public static String mapToString(Map<String, String> map) {
        StringBuilder stringBuilder = new StringBuilder();

        for (String key : map.keySet()) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append("&");
            }
            String value = map.get(key);
            stringBuilder.append(
                    key != null ? Base64.getEncoder().encodeToString(key.getBytes()) : "");
            stringBuilder.append(":");
            stringBuilder.append(
                    value != null ? Base64.getEncoder().encodeToString(value.getBytes()) : "");
        }

        return stringBuilder.toString();
    }

    public static Map<String, String> stringToMap(String input) {
        Map<String, String> map = new HashMap<>();
        if (input.isEmpty()) {
            return map;
        }

        String[] nameValuePairs = input.split("&");
        for (String nameValuePair : nameValuePairs) {
            String[] nameValue = nameValuePair.split(":", 2);
            map.put(
                    new String(Base64.getDecoder().decode(nameValue[0])),
                    nameValue.length > 1
                            ? new String(Base64.getDecoder().decode(nameValue[1]))
                            : "");
        }

        return map;
    }
}
