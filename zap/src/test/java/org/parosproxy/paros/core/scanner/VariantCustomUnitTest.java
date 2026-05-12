package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.script.ExtensionScript;
import org.zaproxy.zap.extension.script.ScriptWrapper;

class VariantCustomUnitTest {

    @Test
    void shouldCallScriptForGetLeafName() throws Exception {

        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        given(scriptWrapper.isEnabled()).willReturn(true);
        String nodeName = "name";
        String expectedName = "newname";
        ExtensionScript extScript = mock(ExtensionScript.class);
        VariantScript variantScript = mock(VariantScript.class);
        given(extScript.getInterface(scriptWrapper, VariantScript.class)).willReturn(variantScript);
        VariantCustom variantCustom = new VariantCustom(scriptWrapper, extScript);
        HttpMessage msg = mock(HttpMessage.class);
        given(variantScript.getLeafName(variantCustom, nodeName, msg)).willReturn(expectedName);

        String name = variantCustom.getLeafName(nodeName, msg);

        assertThat(name, is(equalTo(expectedName)));
    }

    @Test
    void shouldCallScriptForGetTreePath() throws Exception {

        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        given(scriptWrapper.isEnabled()).willReturn(true);
        String expectedPath = "newpath";
        List<String> list = new ArrayList<>();
        list.add(expectedPath);
        ExtensionScript extScript = mock(ExtensionScript.class);
        VariantScript variantScript = mock(VariantScript.class);
        given(extScript.getInterface(scriptWrapper, VariantScript.class)).willReturn(variantScript);
        VariantCustom variantCustom = new VariantCustom(scriptWrapper, extScript);
        HttpMessage msg = mock(HttpMessage.class);
        given(variantScript.getTreePath(variantCustom, msg)).willReturn(list);

        List<String> path = variantCustom.getTreePath(msg);

        assertThat(path.size(), is(equalTo(1)));
        assertThat(path.get(0), is(equalTo(expectedPath)));
    }

    @Test
    void shouldReturnNullLeafNameWithDisabledScript() throws Exception {

        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        given(scriptWrapper.isEnabled()).willReturn(false);
        String nodeName = "name";
        String expectedName = "newname";
        ExtensionScript extScript = mock(ExtensionScript.class);
        VariantScript variantScript = mock(VariantScript.class);
        given(extScript.getInterface(scriptWrapper, VariantScript.class)).willReturn(variantScript);
        VariantCustom variantCustom = new VariantCustom(scriptWrapper, extScript);
        HttpMessage msg = mock(HttpMessage.class);
        given(variantScript.getLeafName(variantCustom, nodeName, msg)).willReturn(expectedName);

        String name = variantCustom.getLeafName(nodeName, msg);

        assertThat(name, is(equalTo(null)));
    }

    @Test
    void shouldReturnNullTreePathWithDisabledScript() throws Exception {

        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        given(scriptWrapper.isEnabled()).willReturn(false);
        List<String> list = new ArrayList<>();
        ExtensionScript extScript = mock(ExtensionScript.class);
        VariantScript variantScript = mock(VariantScript.class);
        given(extScript.getInterface(scriptWrapper, VariantScript.class)).willReturn(variantScript);
        VariantCustom variantCustom = new VariantCustom(scriptWrapper, extScript);
        HttpMessage msg = mock(HttpMessage.class);
        given(variantScript.getTreePath(variantCustom, msg)).willReturn(list);

        List<String> path = variantCustom.getTreePath(msg);

        assertThat(path, is(equalTo(null)));
    }

    @Test
    void shouldReturnNullLeafNameWithScriptException() throws Exception {

        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        String nodeName = "name";
        ExtensionScript extScript = mock(ExtensionScript.class);
        VariantScript variantScript = mock(VariantScript.class);
        given(extScript.getInterface(scriptWrapper, VariantScript.class)).willReturn(variantScript);
        VariantCustom variantCustom = new VariantCustom(scriptWrapper, extScript);
        HttpMessage msg = mock(HttpMessage.class);
        given(variantScript.getLeafName(variantCustom, nodeName, msg))
                .willThrow(RuntimeException.class);

        String name = variantCustom.getLeafName(nodeName, msg);

        assertThat(name, is(equalTo(null)));
    }

    @Test
    void shouldReturnNullTreePathWithScriptException() throws Exception {

        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        String expectedPath = "newpath";
        List<String> list = new ArrayList<>();
        list.add(expectedPath);
        ExtensionScript extScript = mock(ExtensionScript.class);
        VariantScript variantScript = mock(VariantScript.class);
        given(extScript.getInterface(scriptWrapper, VariantScript.class)).willReturn(variantScript);
        VariantCustom variantCustom = new VariantCustom(scriptWrapper, extScript);
        HttpMessage msg = mock(HttpMessage.class);
        given(variantScript.getTreePath(variantCustom, msg)).willThrow(RuntimeException.class);

        List<String> path = variantCustom.getTreePath(msg);

        assertThat(path, is(equalTo(null)));
    }
}
