package org.zaproxy.zap.extension.script;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ScriptWrapperUnitTest {

    @Test
    void shouldSetContents() {

        String contents = "Abc";
        ScriptWrapper scriptWrapper = new ScriptWrapper();

        scriptWrapper.setContents(contents);

        assertThat(scriptWrapper.getContents(), is(equalTo(contents)));
    }

    @Test
    void shouldIncreaseModCountIfContentsChanged() {

        String contents = "Abc";
        ScriptWrapper scriptWrapper = new ScriptWrapper();
        int oldModCount = scriptWrapper.getModCount();

        scriptWrapper.setContents(contents);

        assertThat(scriptWrapper.getModCount(), is(not(equalTo(oldModCount))));
    }

    @Test
    void shouldNotIncreaseModCountIfContentsNotChanged() {

        String contents = "Abc";
        ScriptWrapper scriptWrapper = new ScriptWrapper();
        scriptWrapper.setContents(contents);
        int oldModCount = scriptWrapper.getModCount();

        scriptWrapper.setContents(contents);

        assertThat(scriptWrapper.getModCount(), is(equalTo(oldModCount)));
    }

    @Test
    void shouldNotChangeScriptWhenEnabled() {

        var scriptWrapper = new ScriptWrapper();
        scriptWrapper.setEngine(Mockito.mock(ScriptEngineWrapper.class));
        scriptWrapper.setChanged(false);
        scriptWrapper.setEnabled(false);

        scriptWrapper.setEnabled(true);

        assertThat(scriptWrapper.isEnabled(), is(true));
        assertThat(scriptWrapper.isChanged(), is(false));
    }

    @Test
    void shouldNotEnableScriptWithNullEngine() {

        var scriptWrapper = new ScriptWrapper();
        scriptWrapper.setEngine(null);
        scriptWrapper.setChanged(false);
        scriptWrapper.setEnabled(false);

        scriptWrapper.setEnabled(true);

        assertThat(scriptWrapper.isEnabled(), is(false));
    }
}
