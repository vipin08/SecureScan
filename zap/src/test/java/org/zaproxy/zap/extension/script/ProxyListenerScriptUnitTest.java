package org.zaproxy.zap.extension.script;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

import java.util.concurrent.Callable;
import javax.script.ScriptException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.quality.Strictness;
import org.parosproxy.paros.extension.history.ProxyListenerLog;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.extension.script.ScriptsCache.CachedScript;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;
import org.zaproxy.zap.extension.script.ScriptsCache.InterfaceErrorMessageProvider;

class ProxyListenerScriptUnitTest extends WithConfigsTest {

    private static final String SCRIPT_TYPE = ExtensionScript.TYPE_PROXY;
    private static final Class<ProxyScript> TARGET_INTERFACE = ProxyScript.class;

    private ExtensionScript extensionScript;
    private HttpMessage message;

    @BeforeEach
    void setUp() {
        extensionScript = mock(ExtensionScript.class);
    }

    @Test
    void shouldThrowExceptionIfExtensionScriptIsNull() {

        ExtensionScript extensionScript = null;

        assertThrows(NullPointerException.class, () -> new ProxyListenerScript(extensionScript));
    }

    @Test
    void shouldHaveListenerOrderLowerThanProxyListenerOrder() {

        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        int listenerOrder = proxyListenerScript.getArrangeableListenerOrder();

        assertThat(listenerOrder, is(lessThan(ProxyListenerLog.PROXY_LISTENER_ORDER)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldCreateScriptsCacheWithExpectedConfiguration() {

        new ProxyListenerScript(extensionScript);

        ArgumentCaptor<Configuration<ProxyScript>> argumentCaptor =
                ArgumentCaptor.forClass(Configuration.class);
        verify(extensionScript).createScriptsCache(argumentCaptor.capture());
        Configuration<ProxyScript> configuration = argumentCaptor.getValue();
        assertThat(configuration.getScriptType(), is(equalTo(SCRIPT_TYPE)));
        assertThat(configuration.getTargetInterface(), is(equalTo(TARGET_INTERFACE)));
        InterfaceErrorMessageProvider errorMessageProvider =
                configuration.getInterfaceErrorMessageProvider();
        assertThat(errorMessageProvider, is(not(nullValue())));
        assertThat(errorMessageProvider.getErrorMessage(null), is(not(nullValue())));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldRefreshScriptsAndCallOnHttpRequestSend() throws Exception {

        ProxyScript script = mockProxyScript();
        CachedScript<ProxyScript> cachedScript = createCachedScript(script);
        ScriptsCache<ProxyScript> scriptsCache = createScriptsCache(cachedScript);
        given(extensionScript.<ProxyScript>createScriptsCache(any())).willReturn(scriptsCache);
        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        boolean forwardMessage = proxyListenerScript.onHttpRequestSend(message);

        assertThat(forwardMessage, is(equalTo(true)));
        verify(scriptsCache, times(1)).refresh();
        verify(scriptsCache, times(1)).getCachedScripts();
        verify(script, times(1)).proxyRequest(message);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldHandleExceptionsThrownByScriptsOnHttpRequestSend() throws Exception {

        ProxyScript script = mockProxyScript();
        Exception exception = mock(ScriptException.class);
        given(script.proxyRequest(any())).willThrow(exception);
        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        CachedScript<ProxyScript> cachedScript = createCachedScript(script, scriptWrapper);
        ScriptsCache<ProxyScript> scriptsCache = createScriptsCache(cachedScript);
        given(extensionScript.<ProxyScript>createScriptsCache(any())).willReturn(scriptsCache);
        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        boolean forwardMessage = proxyListenerScript.onHttpRequestSend(message);

        assertThat(forwardMessage, is(equalTo(true)));
        verify(extensionScript, times(1)).handleScriptException(scriptWrapper, exception);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldDropMessageOnHttpRequestSend() throws Exception {

        ProxyScript script1 = mockProxyScript();
        given(script1.proxyRequest(any())).willReturn(false);
        CachedScript<ProxyScript> cachedScript1 = createCachedScript(script1);
        ProxyScript script2 = mockProxyScript();
        CachedScript<ProxyScript> cachedScript2 = createCachedScript(script2);
        ScriptsCache<ProxyScript> scriptsCache = createScriptsCache(cachedScript1, cachedScript2);
        given(extensionScript.<ProxyScript>createScriptsCache(any())).willReturn(scriptsCache);
        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        boolean forwardMessage = proxyListenerScript.onHttpRequestSend(message);

        assertThat(forwardMessage, is(equalTo(false)));
        verify(script1, times(1)).proxyRequest(message);
        verify(script2, times(0)).proxyRequest(message);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldCallOnHttpResponseReceive() throws Exception {

        ProxyScript script = mockProxyScript();
        CachedScript<ProxyScript> cachedScript = createCachedScript(script);
        ScriptsCache<ProxyScript> scriptsCache = createScriptsCache(cachedScript);
        given(extensionScript.<ProxyScript>createScriptsCache(any())).willReturn(scriptsCache);
        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        boolean forwardMessage = proxyListenerScript.onHttpResponseReceive(message);

        assertThat(forwardMessage, is(equalTo(true)));
        verify(scriptsCache, times(0)).refresh();
        verify(scriptsCache, times(1)).getCachedScripts();
        verify(script, times(1)).proxyResponse(message);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldHandleExceptionsThrownByScriptsOnHttpResponseReceive() throws Exception {

        ProxyScript script = mockProxyScript();
        Exception exception = mock(ScriptException.class);
        given(script.proxyResponse(any())).willThrow(exception);
        ScriptWrapper scriptWrapper = mock(ScriptWrapper.class);
        CachedScript<ProxyScript> cachedScript = createCachedScript(script, scriptWrapper);
        ScriptsCache<ProxyScript> scriptsCache = createScriptsCache(cachedScript);
        given(extensionScript.<ProxyScript>createScriptsCache(any())).willReturn(scriptsCache);
        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        boolean forwardMessage = proxyListenerScript.onHttpResponseReceive(message);

        assertThat(forwardMessage, is(equalTo(true)));
        verify(extensionScript, times(1)).handleScriptException(scriptWrapper, exception);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldDropMessageOnHttpResponseReceive() throws Exception {

        ProxyScript script1 = mockProxyScript();
        given(script1.proxyResponse(any())).willReturn(false);
        CachedScript<ProxyScript> cachedScript1 = createCachedScript(script1);
        ProxyScript script2 = mockProxyScript();
        CachedScript<ProxyScript> cachedScript2 = createCachedScript(script2);
        ScriptsCache<ProxyScript> scriptsCache = createScriptsCache(cachedScript1, cachedScript2);
        given(extensionScript.<ProxyScript>createScriptsCache(any())).willReturn(scriptsCache);
        ProxyListenerScript proxyListenerScript = new ProxyListenerScript(extensionScript);

        boolean forwardMessage = proxyListenerScript.onHttpResponseReceive(message);

        assertThat(forwardMessage, is(equalTo(false)));
        verify(script1, times(1)).proxyResponse(message);
        verify(script2, times(0)).proxyResponse(message);
    }

    private static ProxyScript mockProxyScript() throws ScriptException {
        ProxyScript script = mock(TARGET_INTERFACE, withSettings().strictness(Strictness.LENIENT));
        given(script.proxyRequest(any())).willReturn(true);
        given(script.proxyResponse(any())).willReturn(true);
        return script;
    }

    private static <T> CachedScript<T> createCachedScript(T script) {
        return createCachedScript(script, null);
    }

    @SuppressWarnings("unchecked")
    private static <T> CachedScript<T> createCachedScript(T script, ScriptWrapper scriptWrapper) {
        CachedScript<T> cachedScript =
                mock(CachedScript.class, withSettings().strictness(Strictness.LENIENT));
        given(cachedScript.getScript()).willReturn(script);
        try {
            given(cachedScript.execute(any()))
                    .willAnswer(a -> ((Callable<?>) a.getArgument(0)).call());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (scriptWrapper != null) {
            given(cachedScript.getScriptWrapper()).willReturn(scriptWrapper);
        }
        return cachedScript;
    }

    @SuppressWarnings("unchecked")
    private static <T> ScriptsCache<T> createScriptsCache(CachedScript<T>... cachedScripts) {
        ScriptsCache<T> scriptsCache = mock(ScriptsCache.class);
        given(scriptsCache.getCachedScripts()).willReturn(asList(cachedScripts));
        return scriptsCache;
    }
}
