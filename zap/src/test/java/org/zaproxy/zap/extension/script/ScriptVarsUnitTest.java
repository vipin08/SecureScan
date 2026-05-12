package org.zaproxy.zap.extension.script;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Map;
import javax.script.ScriptContext;
import javax.script.SimpleScriptContext;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScriptVarsUnitTest {

    @BeforeEach
    void setUp() {
        ScriptVars.clear();
    }

    @Test
    void shouldNotAllowToModifyReturnedGlobalVariables() {

        Map<String, String> vars = ScriptVars.getGlobalVars();

        assertThrows(
                UnsupportedOperationException.class, () -> vars.put(createKey(), createValue()));
    }

    @Test
    void shouldSetGlobalVariable() {

        String key = createKey();
        String value = createValue();

        ScriptVars.setGlobalVar(key, value);

        assertThat(ScriptVars.getGlobalVars(), hasEntry(key, value));
        assertThat(ScriptVars.getGlobalVar(key), is(equalTo(value)));
    }

    @Test
    void shouldClearGlobalVariableWithNullValue() {

        String key = createKey();
        String value = createValue();
        ScriptVars.setGlobalVar(key, value);

        ScriptVars.setGlobalVar(key, null);

        assertThat(ScriptVars.getGlobalVars(), not(hasEntry(key, value)));
        assertThat(ScriptVars.getGlobalVar(key), is(nullValue()));
    }

    @Test
    void shouldNotSetGlobalVariableWithNullKey() {

        String key = null;

        assertThrows(
                IllegalArgumentException.class, () -> ScriptVars.setGlobalVar(key, createValue()));
    }

    @Test
    void shouldNotSetGlobalVariableIfMoreThanAllowed() {

        for (int i = 0; i <= ScriptVars.MAX_GLOBAL_VARS; i++) {
            ScriptVars.setGlobalVar(createKey(), createValue());
        }

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setGlobalVar(createKey(), createValue()));
    }

    @Test
    void shouldHaveNoScriptVariablesByDefault() {

        String scriptName = "ScriptName";

        Map<String, String> vars = ScriptVars.getScriptVars(scriptName);

        assertThat(vars, is(notNullValue()));
        assertThat(vars.size(), is(equalTo(0)));
    }

    @Test
    void shouldReturnNullForNoScriptVariableSet() {

        String scriptName = "ScriptName";
        String key = createKey();

        String value = ScriptVars.getScriptVar(scriptName, key);

        assertThat(value, is(nullValue()));
    }

    @Test
    void shouldNotAllowToModifyReturnedScriptVariables() {

        String scriptName = "ScriptName";
        Map<String, String> vars = ScriptVars.getScriptVars(scriptName);

        assertThrows(
                UnsupportedOperationException.class, () -> vars.put(createKey(), createValue()));
    }

    @Test
    void shouldSetScriptVariableUsingScriptContext() {

        String key = createKey();
        String value = createValue();
        String scriptName = "ScriptName";
        ScriptContext scriptContext = createScriptContextWithName(scriptName);

        ScriptVars.setScriptVar(scriptContext, key, value);

        assertThat(ScriptVars.getScriptVars(scriptName), hasEntry(key, value));
        assertThat(ScriptVars.getScriptVar(scriptContext, key), is(equalTo(value)));
    }

    @Test
    void shouldClearScriptVariableWithNullValueUsingScriptContext() {

        String key = createKey();
        String value = createValue();
        String scriptName = "ScriptName";
        ScriptContext scriptContext = createScriptContextWithName(scriptName);
        ScriptVars.setScriptVar(scriptContext, key, value);

        ScriptVars.setScriptVar(scriptContext, key, null);

        assertThat(ScriptVars.getScriptVars(scriptName), not(hasEntry(key, value)));
        assertThat(ScriptVars.getScriptVar(scriptContext, key), is(nullValue()));
    }

    @Test
    void shouldNotSetScriptVariableUsingNullScriptContext() {

        ScriptContext scriptContext = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptContext, createKey(), createValue()));
    }

    @Test
    void shouldNotSetScriptVariableUsingNullScriptNameInScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptContext, createKey(), createValue()));
    }

    @Test
    void shouldNotSetScriptVariableUsingNonStringScriptNameInScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName(10);

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptContext, createKey(), createValue()));
    }

    @Test
    void shouldNotSetScriptVariableWithNullKeyUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptContext, null, createValue()));
    }

    @Test
    void shouldNotSetScriptVariableWithInvalidKeyLengthUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptVar(
                                scriptContext, createKeyWithInvalidLength(), createValue()));
    }

    @Test
    void shouldNotSetScriptVariableWithInvalidValueLengthUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptVar(
                                scriptContext, createKey(), createValueWithInvalidLength()));
    }

    @Test
    void shouldNotSetScriptVariableIfMoreThanAllowedUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");
        for (int i = 0; i <= ScriptVars.MAX_SCRIPT_VARS; i++) {
            ScriptVars.setScriptVar(scriptContext, createKey(), createValue());
        }

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptContext, createKey(), createValue()));
    }

    @Test
    void shouldNotReturnScriptVariablesFromOtherScriptsUsingScriptContext() {

        ScriptContext scriptContext1 = createScriptContextWithName("ScriptName1");
        ScriptContext scriptContext2 = createScriptContextWithName("ScriptName2");
        String key = createKey();

        ScriptVars.setScriptVar(scriptContext1, key, createValue());

        assertThat(ScriptVars.getScriptVar(scriptContext2, key), is(nullValue()));
    }

    @Test
    void shouldSetScriptVariableUsingScriptName() {

        String key = createKey();
        String value = createValue();
        String scriptName = "ScriptName";

        ScriptVars.setScriptVar(scriptName, key, value);

        assertThat(ScriptVars.getScriptVars(scriptName), hasEntry(key, value));
        assertThat(ScriptVars.getScriptVar(scriptName, key), is(equalTo(value)));
    }

    @Test
    void shouldClearScriptVariableWithNullValueUsingScriptName() {

        String key = createKey();
        String value = createValue();
        String scriptName = "ScriptName";
        ScriptVars.setScriptVar(scriptName, key, value);

        ScriptVars.setScriptVar(scriptName, key, null);

        assertThat(ScriptVars.getScriptVars(scriptName), not(hasEntry(key, value)));
        assertThat(ScriptVars.getScriptVar(scriptName, key), is(nullValue()));
    }

    @Test
    void shouldNotSetScriptVariableUsingNullScriptName() {

        String scriptName = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptName, createKey(), createValue()));
    }

    @Test
    void shouldNotAllowToModifyReturnedScriptVariablesSet() {

        String scriptName = "ScriptName";
        ScriptVars.setScriptVar(scriptName, createKey(), createValue());
        Map<String, String> vars = ScriptVars.getScriptVars(scriptName);

        assertThrows(
                UnsupportedOperationException.class, () -> vars.put(createKey(), createValue()));
    }

    @Test
    void shouldNotSetScriptVariableWithNullKeyUsingScriptName() {

        String key = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar("ScriptName", key, createValue()));
    }

    @Test
    void shouldNotSetScriptVariableWithInvalidKeyLengthUsingScriptName() {

        String key = createKeyWithInvalidLength();

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar("ScriptName", key, createValue()));
    }

    @Test
    void shouldNotSetScriptVariableWithInvalidValueLengthUsingScriptName() {

        String value = createValueWithInvalidLength();

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar("ScriptName", createKey(), value));
    }

    @Test
    void shouldNotSetScriptVariableIfMoreThanAllowedUsingScriptName() {

        String scriptName = "ScriptName";
        for (int i = 0; i <= ScriptVars.MAX_SCRIPT_VARS; i++) {
            ScriptVars.setScriptVar(scriptName, createKey(), createValue());
        }

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptVar(scriptName, createKey(), createValue()));
    }

    @Test
    void shouldNotReturnScriptVariablesFromOtherScriptsUsingScriptName() {

        String scriptName1 = "ScriptName1";
        String scriptName2 = "ScriptName2";
        String key = createKey();

        ScriptVars.setScriptVar(scriptName1, key, createValue());

        assertThat(ScriptVars.getScriptVar(scriptName2, key), is(nullValue()));
    }

    @Test
    void shouldClearGlobalAndScriptVariables() {

        String scriptName = "ScriptName";
        ScriptVars.setScriptVar(scriptName, createKey(), createValue());
        ScriptVars.setScriptCustomVar(scriptName, createKey(), createCustomValue());
        ScriptVars.setGlobalVar(createKey(), createValue());
        ScriptVars.setGlobalCustomVar(createKey(), createCustomValue());

        ScriptVars.clear();

        assertThat(ScriptVars.getGlobalVars().size(), is(equalTo(0)));
        assertThat(ScriptVars.getGlobalCustomVars().size(), is(equalTo(0)));
        assertThat(ScriptVars.getScriptVars(scriptName).size(), is(equalTo(0)));
        assertThat(ScriptVars.getScriptCustomVars(scriptName).size(), is(equalTo(0)));
    }

    @Test
    void shouldClearGlobalVariables() {

        String scriptName = "ScriptName";
        ScriptVars.setScriptVar(scriptName, createKey(), createValue());
        ScriptVars.setScriptCustomVar(scriptName, createKey(), createCustomValue());
        ScriptVars.setGlobalVar(createKey(), createValue());
        ScriptVars.setGlobalCustomVar(createKey(), createCustomValue());

        ScriptVars.clearGlobalVars();

        assertThat(ScriptVars.getGlobalVars().size(), is(equalTo(0)));
        assertThat(ScriptVars.getGlobalCustomVars().size(), is(equalTo(0)));
        assertThat(ScriptVars.getScriptVars(scriptName).size(), is(equalTo(1)));
    }

    @Test
    void shouldClearScriptVariables() {

        String scriptName1 = "ScriptName1";
        String scriptName2 = "ScriptName2";
        ScriptVars.setScriptVar(scriptName1, createKey(), createValue());
        ScriptVars.setScriptCustomVar(scriptName1, createKey(), createCustomValue());
        ScriptVars.setScriptVar(scriptName2, createKey(), createValue());
        ScriptVars.setScriptCustomVar(scriptName2, createKey(), createCustomValue());
        ScriptVars.setGlobalVar(createKey(), createValue());
        ScriptVars.setGlobalCustomVar(createKey(), createCustomValue());

        ScriptVars.clearScriptVars(scriptName1);

        assertThat(ScriptVars.getScriptVars(scriptName1).size(), is(equalTo(0)));
        assertThat(ScriptVars.getScriptCustomVars(scriptName1).size(), is(equalTo(0)));
        assertThat(ScriptVars.getGlobalVars().size(), is(equalTo(1)));
        assertThat(ScriptVars.getGlobalCustomVars().size(), is(equalTo(1)));
        assertThat(ScriptVars.getScriptVars(scriptName2).size(), is(equalTo(1)));
        assertThat(ScriptVars.getScriptCustomVars(scriptName2).size(), is(equalTo(1)));
    }

    @Test
    void shouldNotAllowToModifyReturnedGlobalCustomVariables() {

        Map<String, Object> vars = ScriptVars.getGlobalCustomVars();

        assertThrows(
                UnsupportedOperationException.class,
                () -> vars.put(createKey(), createCustomValue()));
    }

    @Test
    void shouldSetGlobalCustomVariable() {

        String key = createKey();
        Object value = createCustomValue();

        ScriptVars.setGlobalCustomVar(key, value);

        assertThat(ScriptVars.getGlobalCustomVars(), hasEntry(key, value));
        assertThat(ScriptVars.getGlobalCustomVar(key), is(equalTo(value)));
    }

    @Test
    void shouldClearGlobalCustomVariableWithNullValue() {

        String key = createKey();
        Object value = createCustomValue();
        ScriptVars.setGlobalCustomVar(key, value);

        ScriptVars.setGlobalCustomVar(key, null);

        assertThat(ScriptVars.getGlobalCustomVars(), not(hasEntry(key, value)));
        assertThat(ScriptVars.getGlobalCustomVar(key), is(nullValue()));
    }

    @Test
    void shouldNotSetGlobalCustomVariableWithNullKey() {

        String key = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setGlobalCustomVar(key, createCustomValue()));
    }

    @Test
    void shouldNotSetGlobalCustomVariableIfMoreThanAllowed() {

        for (int i = 0; i <= ScriptVars.MAX_GLOBAL_VARS; i++) {
            ScriptVars.setGlobalCustomVar(createKey(), createCustomValue());
        }

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setGlobalCustomVar(createKey(), createCustomValue()));
    }

    @Test
    void shouldHaveNoScriptCustomVariablesByDefault() {

        String scriptName = "ScriptName";

        Map<String, Object> vars = ScriptVars.getScriptCustomVars(scriptName);

        assertThat(vars, is(notNullValue()));
        assertThat(vars.size(), is(equalTo(0)));
    }

    @Test
    void shouldReturnNullForNoScriptCustomVariableSet() {

        String scriptName = "ScriptName";
        String key = createKey();

        Object value = ScriptVars.getScriptCustomVar(scriptName, key);

        assertThat(value, is(nullValue()));
    }

    @Test
    void shouldNotAllowToModifyReturnedScriptCustomVariables() {

        String scriptName = "ScriptName";
        Map<String, Object> vars = ScriptVars.getScriptCustomVars(scriptName);

        assertThrows(
                UnsupportedOperationException.class,
                () -> vars.put(createKey(), createCustomValue()));
    }

    @Test
    void shouldSetScriptCustomVariableUsingScriptContext() {

        String key = createKey();
        Object value = createCustomValue();
        String scriptName = "ScriptName";
        ScriptContext scriptContext = createScriptContextWithName(scriptName);

        ScriptVars.setScriptCustomVar(scriptContext, key, value);

        assertThat(ScriptVars.getScriptCustomVars(scriptName), hasEntry(key, value));
        assertThat(ScriptVars.getScriptCustomVar(scriptContext, key), is(equalTo(value)));
    }

    @Test
    void shouldClearScriptCustomVariableWithNullValueUsingScriptContext() {

        String key = createKey();
        Object value = createCustomValue();
        String scriptName = "ScriptName";
        ScriptContext scriptContext = createScriptContextWithName(scriptName);
        ScriptVars.setScriptCustomVar(scriptContext, key, value);

        ScriptVars.setScriptCustomVar(scriptContext, key, null);

        assertThat(ScriptVars.getScriptCustomVars(scriptName), not(hasEntry(key, value)));
        assertThat(ScriptVars.getScriptCustomVar(scriptContext, key), is(nullValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableUsingNullScriptContext() {

        ScriptContext scriptContext = null;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptCustomVar(
                                scriptContext, createKey(), createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableUsingNullScriptNameInScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName(null);

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptCustomVar(
                                scriptContext, createKey(), createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableUsingNonStringScriptNameInScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName(10);

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptCustomVar(
                                scriptContext, createKey(), createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableWithNullKeyUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptCustomVar(scriptContext, null, createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableWithInvalidKeyLengthUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptCustomVar(
                                scriptContext, createKeyWithInvalidLength(), createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableIfMoreThanAllowedUsingScriptContext() {

        ScriptContext scriptContext = createScriptContextWithName("ScriptName");
        for (int i = 0; i <= ScriptVars.MAX_SCRIPT_VARS; i++) {
            ScriptVars.setScriptCustomVar(scriptContext, createKey(), createCustomValue());
        }

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        ScriptVars.setScriptCustomVar(
                                scriptContext, createKey(), createCustomValue()));
    }

    @Test
    void shouldNotReturnScriptCustomVariablesFromOtherScriptsUsingScriptContext() {

        ScriptContext scriptContext1 = createScriptContextWithName("ScriptName1");
        ScriptContext scriptContext2 = createScriptContextWithName("ScriptName2");
        String key = createKey();

        ScriptVars.setScriptCustomVar(scriptContext1, key, createCustomValue());

        assertThat(ScriptVars.getScriptCustomVar(scriptContext2, key), is(nullValue()));
    }

    @Test
    void shouldSetScriptCustomVariableUsingScriptName() {

        String key = createKey();
        Object value = createCustomValue();
        String scriptName = "ScriptName";

        ScriptVars.setScriptCustomVar(scriptName, key, value);

        assertThat(ScriptVars.getScriptCustomVars(scriptName), hasEntry(key, value));
        assertThat(ScriptVars.getScriptCustomVar(scriptName, key), is(equalTo(value)));
    }

    @Test
    void shouldClearScriptCustomVariableWithNullValueUsingScriptName() {

        String key = createKey();
        Object value = createCustomValue();
        String scriptName = "ScriptName";
        ScriptVars.setScriptCustomVar(scriptName, key, value);

        ScriptVars.setScriptCustomVar(scriptName, key, null);

        assertThat(ScriptVars.getScriptCustomVars(scriptName), not(hasEntry(key, value)));
        assertThat(ScriptVars.getScriptCustomVar(scriptName, key), is(nullValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableUsingNullScriptName() {

        String scriptName = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptCustomVar(scriptName, createKey(), createCustomValue()));
    }

    @Test
    void shouldNotAllowToModifyReturnedScriptCustomVariablesSet() {

        String scriptName = "ScriptName";
        ScriptVars.setScriptCustomVar(scriptName, createKey(), createCustomValue());
        Map<String, Object> vars = ScriptVars.getScriptCustomVars(scriptName);

        assertThrows(
                UnsupportedOperationException.class,
                () -> vars.put(createKey(), createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableWithNullKeyUsingScriptName() {

        String key = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptCustomVar("ScriptName", key, createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableWithInvalidKeyLengthUsingScriptName() {

        String key = createKeyWithInvalidLength();

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptCustomVar("ScriptName", key, createCustomValue()));
    }

    @Test
    void shouldNotSetScriptCustomVariableIfMoreThanAllowedUsingScriptName() {

        String scriptName = "ScriptName";
        for (int i = 0; i <= ScriptVars.MAX_SCRIPT_VARS; i++) {
            ScriptVars.setScriptCustomVar(scriptName, createKey(), createCustomValue());
        }

        assertThrows(
                IllegalArgumentException.class,
                () -> ScriptVars.setScriptCustomVar(scriptName, createKey(), createCustomValue()));
    }

    @Test
    void shouldNotReturnScriptCustomVariablesFromOtherScriptsUsingScriptName() {

        String scriptName1 = "ScriptName1";
        String scriptName2 = "ScriptName2";
        String key = createKey();

        ScriptVars.setScriptCustomVar(scriptName1, key, createCustomValue());

        assertThat(ScriptVars.getScriptCustomVar(scriptName2, key), is(nullValue()));
    }

    private static String createKey() {
        return "Key-" + Math.random();
    }

    private static String createValue() {
        return "Value-" + Math.random();
    }

    private static Object createCustomValue() {
        return Arrays.asList(createValue());
    }

    private static String createKeyWithInvalidLength() {
        return StringUtils.repeat("A", ScriptVars.MAX_KEY_SIZE + 1);
    }

    private static String createValueWithInvalidLength() {
        return StringUtils.repeat("A", ScriptVars.MAX_VALUE_SIZE + 1);
    }

    private static ScriptContext createScriptContextWithName(Object scriptName) {
        ScriptContext context = new SimpleScriptContext();
        context.setAttribute(
                ExtensionScript.SCRIPT_NAME_ATT, scriptName, ScriptContext.ENGINE_SCOPE);
        return context;
    }
}
