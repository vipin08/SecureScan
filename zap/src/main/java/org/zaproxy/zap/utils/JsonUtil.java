package org.zaproxy.zap.utils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import net.sf.json.regexp.RegexpMatcher;
import net.sf.json.regexp.RegexpUtils;
import net.sf.json.util.JSONUtils;
import org.zaproxy.zap.model.SessionStructure;

public final class JsonUtil {

    private JsonUtil() {}

    private static final String FUNCTION_PATTERN = "^function[ ]?\\(.*\\)[ ]?\\{.*\\}$";
    private static final RegexpMatcher FUNCTION_MACTHER = RegexpUtils.getMatcher(FUNCTION_PATTERN);

    private static boolean isFunction(String value) {
        return FUNCTION_MACTHER.matches(value);
    }

    public static String getJsonFriendlyString(String value) {
        if (!"null".equals(value) && (JSONUtils.mayBeJSON(value) || isFunction(value))) {
            return "'" + value + "'";
        }
        return value;
    }

    public static List<String> toStringList(JSONArray array) {
        List<String> list = new ArrayList<>();
        Iterator<?> iter = JSONArray.toCollection(array).iterator();
        while (iter.hasNext()) {
            list.add(iter.next().toString());
        }
        return list;
    }

    public static String getJsonKeyString(Object obj) throws JSONException {
        StringBuilder sb = new StringBuilder();
        appendJsonKeyString(obj, sb);
        if (sb.length() > SessionStructure.MAX_NODE_NAME_SIZE) {
            return sb.substring(0, SessionStructure.MAX_NODE_NAME_SIZE - 3) + "...";
        }

        return sb.toString();
    }

    private static void appendJsonKeyString(Object obj, StringBuilder sb) throws JSONException {
        try {
            appendJsonObjectKeyString(JSONObject.fromObject(obj), sb);
        } catch (JSONException e) {
            appendJsonArrayKeyString(JSONArray.fromObject(obj), sb);
        }
    }

    private static void appendJsonObjectKeyString(JSONObject jsonObject, StringBuilder sb) {
        sb.append('{');
        String prefix = "";
        for (Object key : jsonObject.keySet()) {
            if (sb.length() > SessionStructure.MAX_NODE_NAME_SIZE) {
                break;
            }
            sb.append(prefix);
            prefix = ",";
            Object obj = jsonObject.get(key);
            sb.append(key);
            if (obj instanceof JSONObject jObj) {
                sb.append(":");
                appendJsonKeyString(jObj, sb);
            } else if (obj instanceof JSONArray jArr) {
                sb.append(":");
                appendJsonKeyString(jArr, sb);
            }
        }
        sb.append('}');
    }

    private static void appendJsonArrayKeyString(JSONArray jsonArray, StringBuilder sb) {
        sb.append('[');
        String postfix = "..";
        Object[] oa = jsonArray.toArray();
        String lastChild = null;
        for (int i = 0; i < oa.length; i++) {
            if (sb.length() > SessionStructure.MAX_NODE_NAME_SIZE) {
                break;
            }
            if (oa[i].getClass().isPrimitive() || oa[i] instanceof String) {
                continue;
            }
            StringBuilder sb2 = new StringBuilder();
            appendJsonKeyString(oa[i], sb2);

            if (lastChild == null) {
                lastChild = sb2.toString();
                sb.append(lastChild);
            } else if (lastChild.equals(sb2.toString())) {
                sb.append(postfix);
                postfix = "";
            } else {
                lastChild = sb2.toString();
                sb.append(',');
                sb.append(lastChild);
                postfix = "..";
            }
        }
        sb.append(']');
    }
}
