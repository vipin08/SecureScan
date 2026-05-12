package org.zaproxy.zap.extension.script;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.stubbing.Answer;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;
import org.zaproxy.zap.extension.script.ScriptsCache.InterfaceErrorMessageProvider;
import org.zaproxy.zap.extension.script.ScriptsCache.ScriptAction;

class HttpSenderScriptListenerUnitTest extends WithConfigsTest {

    private static final String SCRIPT_TYPE = ExtensionScript.TYPE_HTTP_SENDER;
    private static final Class<HttpSenderScript> TARGET_INTERFACE = HttpSenderScript.class;

    private ExtensionScript extensionScript;
    private HttpMessage message;
    private int initiator;
    private HttpSender sender;

    @BeforeEach
    void setUp() {
        extensionScript = mock(ExtensionScript.class);
        message = mock(HttpMessage.class);
        initiator = HttpSender.MANUAL_REQUEST_INITIATOR;
        sender = mock(HttpSender.class);
    }

    @Test
    void shouldThrowExceptionIfExtensionScriptIsNull() {

        ExtensionScript extensionScript = null;

        assertThrows(
                NullPointerException.class, () -> new HttpSenderScriptListener(extensionScript));
    }

    @Test
    void shouldHaveHighestListenerOrder() {

        HttpSenderScriptListener httpSenderScriptListener =
                new HttpSenderScriptListener(extensionScript);

        int listenerOrder = httpSenderScriptListener.getListenerOrder();

        assertThat(listenerOrder, is(equalTo(Integer.MAX_VALUE)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldCreateScriptsCacheWithExpectedConfiguration() {

        new HttpSenderScriptListener(extensionScript);

        ArgumentCaptor<Configuration<HttpSenderScript>> argumentCaptor =
                ArgumentCaptor.forClass(Configuration.class);
        verify(extensionScript).createScriptsCache(argumentCaptor.capture());
        Configuration<HttpSenderScript> configuration = argumentCaptor.getValue();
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

        HttpSenderScript script = mock(TARGET_INTERFACE);
        ScriptsCache<HttpSenderScript> scriptsCache = createScriptsCache(script);
        given(extensionScript.<HttpSenderScript>createScriptsCache(any())).willReturn(scriptsCache);
        HttpSenderScriptListener httpSenderScriptListener =
                new HttpSenderScriptListener(extensionScript);

        httpSenderScriptListener.onHttpRequestSend(message, initiator, sender);

        verify(scriptsCache, times(1)).refresh();
        verify(scriptsCache, times(1)).execute(any(ScriptAction.class));
        ArgumentCaptor<HttpSenderScriptHelper> argumentCaptor =
                ArgumentCaptor.forClass(HttpSenderScriptHelper.class);
        verify(script, times(1))
                .sendingRequest(eq(message), eq(initiator), argumentCaptor.capture());
        assertThat(argumentCaptor.getValue().getHttpSender(), is(equalTo(sender)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldCallOnHttpResponseReceive() throws Exception {

        HttpSenderScript script = mock(TARGET_INTERFACE);
        ScriptsCache<HttpSenderScript> scriptsCache = createScriptsCache(script);
        given(extensionScript.<HttpSenderScript>createScriptsCache(any())).willReturn(scriptsCache);
        HttpSenderScriptListener httpSenderScriptListener =
                new HttpSenderScriptListener(extensionScript);

        httpSenderScriptListener.onHttpResponseReceive(message, initiator, sender);

        verify(scriptsCache, times(0)).refresh();
        verify(scriptsCache, times(1)).execute(any(ScriptAction.class));
        ArgumentCaptor<HttpSenderScriptHelper> argumentCaptor =
                ArgumentCaptor.forClass(HttpSenderScriptHelper.class);
        verify(script, times(1))
                .responseReceived(eq(message), eq(initiator), argumentCaptor.capture());
        assertThat(argumentCaptor.getValue().getHttpSender(), is(equalTo(sender)));
    }

    @SuppressWarnings("unchecked")
    private <T> ScriptsCache<T> createScriptsCache(T script) {
        ScriptsCache<T> scriptsCache = mock(ScriptsCache.class);
        Answer<Void> answer =
                invocation -> {
                    ScriptAction<T> action = (ScriptAction<T>) invocation.getArguments()[0];
                    action.apply(script);
                    return null;
                };
        doAnswer(answer).when(scriptsCache).execute(any(ScriptAction.class));
        return scriptsCache;
    }
}
