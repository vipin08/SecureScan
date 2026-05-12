package org.zaproxy.zap.extension.script;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.script.ScriptContext;

public final class ScriptVars {

    static final int MAX_KEY_SIZE = 30;
    static final int MAX_VALUE_SIZE = 1024 * 1024;
    static final int MAX_SCRIPT_VARS = 20;
    static final int MAX_GLOBAL_VARS = 50;

    private static Map<String, String> globalVars = Collections.synchronizedMap(new HashMap<>());
    private static Map<String, Object> globalCustomVars =
            Collections.synchronizedMap(new HashMap<>());
    private static Map<String, Map<String, String>> scriptVars =
            Collections.synchronizedMap(new HashMap<>());
    private static Map<String, Map<String, Object>> scriptCustomVars =
            Collections.synchronizedMap(new HashMap<>());

    private ScriptVars() {}

    public static void setGlobalVar(String key, String value) {
        if (value != null) {
            validateValueLength(value);
        }
        setVar(globalVars, key, value);
    }

    private static <T> void setVar(Map<String, T> vars, String key, T value) {
        validateKey(key);

        if (value == null) {
            vars.remove(key);
        } else {
            if (vars.size() > MAX_GLOBAL_VARS) {
                throw new IllegalArgumentException(
                        "Maximum number of global variables reached: " + MAX_GLOBAL_VARS);
            }
            vars.put(key, value);
        }
    }

    private static void validateKey(String key) {
        if (key == null || key.length() > MAX_KEY_SIZE) {
            throw new IllegalArgumentException(
                    "Invalid key - must be non null and have a length less than " + MAX_KEY_SIZE);
        }
    }

    private static void validateValueLength(String value) {
        if (value.length() > MAX_VALUE_SIZE) {
            throw new IllegalArgumentException(
                    "Invalid value - must have a length less than " + MAX_VALUE_SIZE);
        }
    }

    public static String getGlobalVar(String key) {
        return globalVars.get(key);
    }

    public static Map<String, String> getGlobalVars() {
        return Collections.unmodifiableMap(globalVars);
    }

    public static void setGlobalCustomVar(String key, Object value) {
        setVar(globalCustomVars, key, value);
    }

    public static Object getGlobalCustomVar(String key) {
        return globalCustomVars.get(key);
    }

    public static Map<String, Object> getGlobalCustomVars() {
        return Collections.unmodifiableMap(globalCustomVars);
    }

    public static void setScriptVar(ScriptContext context, String key, String value) {
        setScriptVarImpl(getScriptName(context), key, value);
    }

    private static String getScriptName(ScriptContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Invalid context - must be non null");
        }
        Object scriptName = context.getAttribute(ExtensionScript.SCRIPT_NAME_ATT);
        if (scriptName == null) {
            throw new IllegalArgumentException("Failed to find script name in the script context.");
        }
        if (!(scriptName instanceof String)) {
            throw new IllegalArgumentException(
                    "The script name is not a String: " + scriptName.getClass().getCanonicalName());
        }
        return (String) scriptName;
    }

    public static void setScriptVar(String scriptName, String key, String value) {
        validateScriptName(scriptName);
        setScriptVarImpl(scriptName, key, value);
    }

    private static void setScriptVarImpl(String scriptName, String key, String value) {
        if (value != null) {
            validateValueLength(value);
        }
        setVar(scriptVars, scriptName, key, value);
    }

    private static <T> void setVar(
            Map<String, Map<String, T>> vars, String scriptName, String key, T value) {
        validateKey(key);

        Map<String, T> scVars =
                vars.computeIfAbsent(scriptName, k -> Collections.synchronizedMap(new HashMap<>()));

        if (value == null) {
            scVars.remove(key);
        } else {
            if (scVars.size() > MAX_SCRIPT_VARS) {
                throw new IllegalArgumentException(
                        "Maximum number of script variables reached: " + MAX_SCRIPT_VARS);
            }
            scVars.put(key, value);
        }
    }

    private static void validateScriptName(String scriptName) {
        if (scriptName == null) {
            throw new IllegalArgumentException("The script name must not be null.");
        }
    }

    public static String getScriptVar(ScriptContext context, String key) {
        return getScriptVarImpl(getScriptName(context), key);
    }

    public static String getScriptVar(String scriptName, String key) {
        validateScriptName(scriptName);
        return getScriptVarImpl(scriptName, key);
    }

    private static String getScriptVarImpl(String scriptName, String key) {
        return getVar(scriptVars, scriptName, key);
    }

    private static <T> T getVar(Map<String, Map<String, T>> vars, String scriptName, String key) {
        Map<String, T> scVars = vars.get(scriptName);
        if (scVars == null) {

            return null;
        }

        return scVars.get(key);
    }

    public static Map<String, String> getScriptVars(String scriptName) {
        return Collections.unmodifiableMap(
                scriptVars.getOrDefault(scriptName, Collections.emptyMap()));
    }

    public static void setScriptCustomVar(ScriptContext context, String key, Object value) {
        setScriptCustomVarImpl(getScriptName(context), key, value);
    }

    public static void setScriptCustomVar(String scriptName, String key, Object value) {
        validateScriptName(scriptName);
        setScriptCustomVarImpl(scriptName, key, value);
    }

    private static void setScriptCustomVarImpl(String scriptName, String key, Object value) {
        setVar(scriptCustomVars, scriptName, key, value);
    }

    public static Object getScriptCustomVar(ScriptContext context, String key) {
        return getScriptCustomVarImpl(getScriptName(context), key);
    }

    public static Object getScriptCustomVar(String scriptName, String key) {
        validateScriptName(scriptName);
        return getScriptCustomVarImpl(scriptName, key);
    }

    private static Object getScriptCustomVarImpl(String scriptName, String key) {
        return getVar(scriptCustomVars, scriptName, key);
    }

    public static Map<String, Object> getScriptCustomVars(String scriptName) {
        return Collections.unmodifiableMap(
                scriptCustomVars.getOrDefault(scriptName, Collections.emptyMap()));
    }

    public static void clearGlobalVars() {
        globalVars.clear();
        globalCustomVars.clear();
    }

    public static void clearScriptVars(String scriptName) {
        scriptVars.remove(scriptName);
        scriptCustomVars.remove(scriptName);
    }

    public static void clear() {
        clearGlobalVars();
        scriptVars.clear();
        scriptCustomVars.clear();
    }
}
