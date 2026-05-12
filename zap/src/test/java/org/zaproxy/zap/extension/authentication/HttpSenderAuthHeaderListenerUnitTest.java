package org.zaproxy.zap.extension.authentication;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import java.util.HashMap;
import java.util.List;
import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpHeaderField;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.extension.script.ScriptVars;

class HttpSenderAuthHeaderListenerUnitTest {

    private HttpSenderAuthHeaderListener authHeaderListener;
    private HttpMessage msg;
    private int origHeaderCount;

    @BeforeEach
    void setUp() throws Exception {
        ScriptVars.clear();
        msg = new HttpMessage(new URI("https:
        origHeaderCount = msg.getRequestHeader().getHeaders().size();
    }

    @Test
    void shouldListenerOrderMaxInt() {

        HashMap<String, String> map = new HashMap<>();
        HttpSenderAuthHeaderListener listener = new HttpSenderAuthHeaderListener(map::get);

        assertThat(listener.getListenerOrder(), is(equalTo(Integer.MAX_VALUE)));
    }

    @Test
    void shouldTreatEmptyStringsAsNulls() {

        HashMap<String, String> map = new HashMap<>();
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, "");
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE, "");
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, "");
        new HttpSenderAuthHeaderListener(map::get);

        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(HttpHeader.AUTHORIZATION)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(null)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(null)));
    }

    @Test
    void shouldNotAddAuthHeaderWhenNotDefined() {

        HashMap<String, String> map = new HashMap<>();
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);

        authHeaderListener.onHttpRequestSend(msg, -1, null);

        assertThat(msg.getRequestHeader().getHeaders().size(), is(origHeaderCount));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(HttpHeader.AUTHORIZATION)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(null)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(null)));
    }

    @Test
    void shouldAddAuthHeaderWhenDefined() {

        HashMap<String, String> map = new HashMap<>();
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);

        authHeaderListener.onHttpRequestSend(msg, -1, null);

        assertThat(msg.getRequestHeader().getHeaders().size(), is(origHeaderCount + 1));
        assertThat(msg.getRequestHeader().getHeader(HttpHeader.AUTHORIZATION), is(headerValue));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(HttpHeader.AUTHORIZATION)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(null)));
    }

    @Test
    void shouldIgnoreEmptyValue() {

        HashMap<String, String> map = new HashMap<>();
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, "");
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);

        authHeaderListener.onHttpRequestSend(msg, -1, null);

        assertThat(msg.getRequestHeader().getHeaders().size(), is(origHeaderCount));
    }

    @Test
    void shouldAddSpecifiedHeaderWhenDefined() {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "My-header";
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);

        authHeaderListener.onHttpRequestSend(msg, -1, null);

        assertThat(msg.getRequestHeader().getHeaders().size(), is(origHeaderCount + 1));
        assertThat(msg.getRequestHeader().getHeader(headerType), is(headerValue));
    }

    @Test
    void shouldIgnoreEmptyHeaderType() {

        HashMap<String, String> map = new HashMap<>();
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, "");
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);

        authHeaderListener.onHttpRequestSend(msg, -1, null);

        assertThat(msg.getRequestHeader().getHeaders().size(), is(origHeaderCount + 1));
        assertThat(msg.getRequestHeader().getHeader(HttpHeader.AUTHORIZATION), is(headerValue));
    }

    @Test
    void shouldNotChangeResponse() {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "My-header";
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);

        authHeaderListener.onHttpResponseReceive(msg, -1, null);

        assertThat(msg.getRequestHeader().getHeaders().size(), is(origHeaderCount));
    }

    @Test
    void shouldAddSpecifiedHeaderToSpecifiedHost() throws Exception {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "My-header";
        String headerValue = "example header value";
        String headerHost = "localhost";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE, headerHost);
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);
        HttpMessage msgLocal = new HttpMessage(new URI("https:
        HttpMessage msgRemote = new HttpMessage(new URI("https:

        authHeaderListener.onHttpRequestSend(msgLocal, -1, null);
        authHeaderListener.onHttpRequestSend(msgRemote, -1, null);

        assertThat(msgLocal.getRequestHeader().getHeader(headerType), is(headerValue));
        assertThat(msgRemote.getRequestHeader().getHeader(headerType), is(emptyOrNullString()));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(headerType)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(headerHost)));
    }

    @Test
    void shouldIgnoreEmptyHost() throws Exception {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "My-header";
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE, "");
        authHeaderListener = new HttpSenderAuthHeaderListener(map::get);
        HttpMessage msgLocal = new HttpMessage(new URI("https:
        HttpMessage msgRemote = new HttpMessage(new URI("https:

        authHeaderListener.onHttpRequestSend(msgLocal, -1, null);
        authHeaderListener.onHttpRequestSend(msgRemote, -1, null);

        assertThat(msgLocal.getRequestHeader().getHeader(headerType), is(headerValue));
        assertThat(msgRemote.getRequestHeader().getHeader(headerType), is(headerValue));
    }

    @Test
    void shouldAddDefaultHeaderGivenValueForGivenSite() {

        HashMap<String, String> map = new HashMap<>();
        String headerValue = "example header value";
        String headerHost = "example";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE, headerHost);
        HttpSenderAuthHeaderListener listener = new HttpSenderAuthHeaderListener(map::get);

        listener.onHttpRequestSend(msg, 0, null);
        HttpRequestHeader header = msg.getRequestHeader();

        assertThat(header.getHeaders().size(), is(equalTo(origHeaderCount + 1)));
        assertThat(header.getHeader(HttpHeader.AUTHORIZATION), is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(HttpHeader.AUTHORIZATION)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(headerHost)));
    }

    @Test
    void shouldAddSpecifiedHeaderWhenSetDirectly() {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "my-header";
        String headerValue = "example header value";
        HttpSenderAuthHeaderListener listener = new HttpSenderAuthHeaderListener(map::get);
        ScriptVars.setGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        ScriptVars.setGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);

        listener.onHttpRequestSend(msg, 0, null);
        HttpRequestHeader header = msg.getRequestHeader();

        assertThat(header.getHeaders().size(), is(equalTo(origHeaderCount + 1)));
        assertThat(header.getHeader(HttpHeader.AUTHORIZATION), is(equalTo(null)));
        assertThat(header.getHeader(headerType), is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(headerType)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(null)));
    }

    @Test
    void shouldNotAddSpecifiedHeaderWhenUnsetDirectly() {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "my-header";
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        HttpSenderAuthHeaderListener listener = new HttpSenderAuthHeaderListener(map::get);
        ScriptVars.setGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, null);

        listener.onHttpRequestSend(msg, 0, null);
        List<HttpHeaderField> headers = msg.getRequestHeader().getHeaders();

        assertThat(headers.size(), is(equalTo(origHeaderCount)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(headerType)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(null)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(null)));
    }

    @Test
    void shouldAddDefaultHeaderWhenSpecifiedHeaderUnsetDirectly() {

        HashMap<String, String> map = new HashMap<>();
        String headerType = "my-header";
        String headerValue = "example header value";
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE, headerValue);
        map.put(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, headerType);
        HttpSenderAuthHeaderListener listener = new HttpSenderAuthHeaderListener(map::get);
        ScriptVars.setGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER, null);

        listener.onHttpRequestSend(msg, 0, null);
        HttpRequestHeader header = msg.getRequestHeader();

        assertThat(header.getHeaders().size(), is(equalTo(origHeaderCount + 1)));
        assertThat(header.getHeader(HttpHeader.AUTHORIZATION), is(equalTo(headerValue)));
        assertThat(header.getHeader("my-header"), is(equalTo(null)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER),
                is(equalTo(HttpHeader.AUTHORIZATION)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_VALUE),
                is(equalTo(headerValue)));
        assertThat(
                ScriptVars.getGlobalVar(HttpSenderAuthHeaderListener.ZAP_AUTH_HEADER_SITE),
                is(equalTo(null)));
    }
}
