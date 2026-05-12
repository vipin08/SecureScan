package org.zaproxy.zap.extension.script;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.InvalidParameterException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;

class ExtensionScriptUnitTest {

    @BeforeEach
    void setUp() {
        WithConfigsTest.setUpConstantMessages();
    }

    @AfterEach
    void cleanUp() {
        Constant.messages = null;
    }

    @Test
    void shouldCreateScriptsCache() {

        ExtensionScript extensionScript = new ExtensionScript();
        @SuppressWarnings("unchecked")
        Configuration<Script> configuration = mock(Configuration.class);

        ScriptsCache<Script> scriptsCache = extensionScript.createScriptsCache(configuration);

        assertThat(scriptsCache, is(not(nullValue())));
    }

    @Test
    void shouldPersistScriptPropertiesWhenItIsEnabled() {

        var extensionScript = spy(new ExtensionScript());
        var scriptParam = mock(ScriptParam.class);
        when(extensionScript.getScriptParam()).thenReturn(scriptParam);
        var script = spy(new ScriptWrapper());
        script.setType(new ScriptType("scriptType", "scriptType", null, true));
        script.setEngine(mock(ScriptEngineWrapper.class));

        extensionScript.setEnabled(script, true);

        verify(script).setEnabled(true);
        verify(scriptParam).saveScriptProperties(script);
    }

    @Test
    void shouldReturnEngineWithGivenName() {

        ExtensionScript extensionScript = new ExtensionScript();
        ScriptEngineWrapper graalWrapper = mock(ScriptEngineWrapper.class);
        when(graalWrapper.getEngineName()).thenReturn("Test");
        extensionScript.registerScriptEngineWrapper(graalWrapper);

        ScriptEngineWrapper wrapper = extensionScript.getEngineWrapper("Test");

        assertThat(wrapper, is(not(nullValue())));
        assertThat(wrapper.getEngineName(), is("Test"));
    }

    @Test
    void shouldNotReturnEngineWithUnknownName() {

        ExtensionScript extensionScript = new ExtensionScript();
        ScriptEngineWrapper graalWrapper = mock(ScriptEngineWrapper.class);
        when(graalWrapper.getEngineName()).thenReturn("Test");
        extensionScript.registerScriptEngineWrapper(graalWrapper);

        assertThrows(
                InvalidParameterException.class, () -> extensionScript.getEngineWrapper("Unknown"));
    }

    @Test
    void shouldReturnGraalEngineInsteadOfNashorn() {

        ExtensionScript extensionScript = new ExtensionScript();
        ScriptEngineWrapper graalWrapper = mock(ScriptEngineWrapper.class);
        when(graalWrapper.getEngineName()).thenReturn("Graal.js");
        extensionScript.registerScriptEngineWrapper(graalWrapper);

        ScriptEngineWrapper wrapper = extensionScript.getEngineWrapper("Oracle Nashorn");

        assertThat(wrapper, is(not(nullValue())));
        assertThat(wrapper.getEngineName(), is("Graal.js"));
    }

    private interface Script {}
}
