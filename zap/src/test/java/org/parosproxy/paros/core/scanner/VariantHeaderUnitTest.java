package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpHeaderField;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;

class VariantHeaderUnitTest {

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantHeader variantHeader = new VariantHeader();

        List<NameValuePair> parameters = variantHeader.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldNotAllowToModifyReturnedParametersList() {

        VariantHeader variantHeader = new VariantHeader();
        NameValuePair header = header("Name", "Value", 0);

        assertThrows(
                UnsupportedOperationException.class,
                () -> variantHeader.getParamList().add(header));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage undefinedMessage = null;

        assertThrows(
                IllegalArgumentException.class, () -> variantHeader.setMessage(undefinedMessage));
    }

    @Test
    void shouldNotExtractAnyParameterIfThereAreNoHeaders() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage messageWithHeaders = createMessageWithoutInjectableHeaders();

        variantHeader.setMessage(messageWithHeaders);

        assertThat(variantHeader.getParamList(), is(empty()));
    }

    @Test
    void shouldNotExtractAnyParameterIfThereAreNoInjectableHeaders() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage messageWithHeaders =
                createMessageWithHeaders(
                        header(HttpRequestHeader.CONTENT_LENGTH, "A"),
                        header(HttpRequestHeader.PRAGMA, "1"),
                        header(HttpRequestHeader.CACHE_CONTROL, "B"),
                        header(HttpRequestHeader.COOKIE, "3"),
                        header(HttpRequestHeader.AUTHORIZATION, "C"),
                        header(HttpRequestHeader.PROXY_AUTHORIZATION, "5"),
                        header(HttpRequestHeader.CONNECTION, "D"),
                        header(HttpRequestHeader.PROXY_CONNECTION, "7"),
                        header(HttpRequestHeader.IF_MODIFIED_SINCE, "E"),
                        header(HttpRequestHeader.IF_NONE_MATCH, "9"),
                        header(HttpRequestHeader.X_CSRF_TOKEN, "F"),
                        header(HttpRequestHeader.X_CSRFTOKEN, "11"),
                        header(HttpRequestHeader.X_XSRF_TOKEN, "G"),
                        header(HttpRequestHeader.X_ZAP_SCAN_ID, "13"),
                        header(HttpRequestHeader.X_ZAP_REQUESTID, "H"),
                        header(HttpRequestHeader.X_SECURITY_PROXY, "15"));

        variantHeader.setMessage(messageWithHeaders);

        assertThat(variantHeader.getParamList(), is(empty()));
    }

    @Test
    void shouldExtractParametersFromInjectableHeaders() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage messageWithHeaders =
                createMessageWithHeaders(
                        header("X-Header-A", "X"),
                        header("X-Header-B", "Y"),
                        header("X-Header-C", "Z"));

        variantHeader.setMessage(messageWithHeaders);

        assertThat(variantHeader.getParamList().size(), is(equalTo(3)));
        assertThat(
                variantHeader.getParamList(),
                contains(
                        header("X-Header-A", "X", 0),
                        header("X-Header-B", "Y", 1),
                        header("X-Header-C", "Z", 2)));
    }

    @Test
    void shouldExtractParametersFromInjectableHeadersEvenIfThereAreNoInjectableHeaders() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage messageWithHeaders =
                createMessageWithHeaders(
                        header(HttpRequestHeader.CONTENT_LENGTH, "A"),
                        header("X-Header-A", "X"),
                        header(HttpRequestHeader.CONNECTION, "D"),
                        header("X-Header-B", "Y"),
                        header(HttpRequestHeader.PROXY_AUTHORIZATION, "5"),
                        header("X-Header-C", "Z"));

        variantHeader.setMessage(messageWithHeaders);

        assertThat(variantHeader.getParamList().size(), is(equalTo(3)));
        assertThat(
                variantHeader.getParamList(),
                contains(
                        header("X-Header-A", "X", 0),
                        header("X-Header-B", "Y", 1),
                        header("X-Header-C", "Z", 2)));
    }

    @Test
    void shouldNotAccumulateExtractedParameters() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage messageWithHeaders =
                createMessageWithHeaders(
                        header("X-Header-A", "X"),
                        header("X-Header-B", "Y"),
                        header("X-Header-C", "Z"));
        HttpMessage otherMessageWithHeaders =
                createMessageWithHeaders(
                        header("X-Header-D", "1"),
                        header("X-Header-E", "2"),
                        header("X-Header-F", "3"));

        variantHeader.setMessage(messageWithHeaders);
        variantHeader.setMessage(otherMessageWithHeaders);

        assertThat(variantHeader.getParamList().size(), is(equalTo(3)));
        assertThat(
                variantHeader.getParamList(),
                contains(
                        header("X-Header-D", "1", 0),
                        header("X-Header-E", "2", 1),
                        header("X-Header-F", "3", 2)));
    }

    @Test
    void shouldInjectHeaderValueModification() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage message =
                createMessageWithHeaders(
                        header("X-Header-A", "X"),
                        header("X-Header-B", "Y"),
                        header("X-Header-C", "Z"));
        variantHeader.setMessage(message);

        String injectedHeader =
                variantHeader.setParameter(
                        message, header("X-Header-A", "X", 0), "X-Header-A", "Value");

        assertThat(injectedHeader, is(equalTo("X-Header-A: Value")));
        assertThat(message, containsHeader("X-Header-A", "Value"));
    }

    @Test
    void shouldOverrideHostHeaderOnValueModification() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage message = createMessageWithHeaders(header("host", "X"));
        variantHeader.setMessage(message);

        String injectedHeader =
                variantHeader.setParameter(message, header("host", "X", 0), "host", "Value");

        assertThat(injectedHeader, is(equalTo("host: Value")));
        assertThat(message, containsHeader("host", "Value"));
        assertThat(message.getUserObject(), is(Map.of("host", "Value")));
    }

    @Test
    void shouldRemoveHeaderIfInjectedHeaderValueIsNull() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage message =
                createMessageWithHeaders(
                        header("X-Header-A", "X"),
                        header("X-Header-B", "Y"),
                        header("X-Header-C", "Z"));
        variantHeader.setMessage(message);

        String injectedHeader =
                variantHeader.setParameter(
                        message, header("X-Header-A", "X", 0), "X-Header-A", null);

        assertThat(injectedHeader, is(equalTo("")));
        assertThat(message.getRequestHeader().getHeader("X-Header-A"), is((String) null));
    }

    @Test
    void shouldIgnoreChangesToHeaderName() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage message =
                createMessageWithHeaders(
                        header("X-Header-A", "X"),
                        header("X-Header-B", "Y"),
                        header("X-Header-C", "Z"));
        variantHeader.setMessage(message);

        String injectedHeader =
                variantHeader.setParameter(
                        message, header("X-Header-A", "X", 0), "X-Header-Z", "X");

        assertThat(injectedHeader, is(equalTo("X-Header-A: X")));
        assertThat(message, containsHeader("X-Header-A", "X"));
    }

    @Test
    void shouldHaveSameEffectInjectingEscapedHeaderValueModification() {

        VariantHeader variantHeader = new VariantHeader();
        HttpMessage message =
                createMessageWithHeaders(
                        header("X-Header-A", "X"),
                        header("X-Header-B", "Y"),
                        header("X-Header-C", "Z"));
        variantHeader.setMessage(message);

        String injectedHeader =
                variantHeader.setEscapedParameter(
                        message, header("X-Header-A", "X", 0), "X-Header-A", "Value");

        assertThat(injectedHeader, is(equalTo("X-Header-A: Value")));
        assertThat(message, containsHeader("X-Header-A", "Value"));
    }

    private static HttpMessage createMessageWithoutInjectableHeaders() {
        HttpMessage message = new HttpMessage();
        try {
            message.setRequestHeader("GET / HTTP/1.1\r\n");
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }

    private static HttpMessage createMessageWithHeaders(NameValuePair... headers) {
        HttpMessage message = new HttpMessage();
        try {
            StringBuilder requestHeaderBuilder = new StringBuilder("GET / HTTP/1.1\r\n");
            for (NameValuePair header : headers) {
                requestHeaderBuilder.append(header.getName());
                requestHeaderBuilder.append(": ");
                requestHeaderBuilder.append(header.getValue());
                requestHeaderBuilder.append("\r\n");
            }
            message.setRequestHeader(requestHeaderBuilder.toString());
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }

    private static NameValuePair header(String name, String value) {
        return new NameValuePair(NameValuePair.TYPE_HEADER, name, value, 0);
    }

    private static NameValuePair header(String name, String value, int position) {
        return new NameValuePair(NameValuePair.TYPE_HEADER, name, value, position);
    }

    private static Matcher<HttpMessage> containsHeader(final String name, final String value) {
        return new BaseMatcher<>() {

            @Override
            public boolean matches(Object actualValue) {
                HttpMessage message = (HttpMessage) actualValue;
                List<HttpHeaderField> headers = message.getRequestHeader().getHeaders();
                if (headers.isEmpty()) {
                    return false;
                }

                for (HttpHeaderField header : headers) {
                    if (name.equals(header.getName()) && value.equals(header.getValue())) {
                        return true;
                    }
                }
                return false;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("header ").appendValue(name + ": " + value);
            }

            @Override
            public void describeMismatch(Object item, Description description) {
                HttpMessage message = (HttpMessage) item;
                List<HttpHeaderField> headers = message.getRequestHeader().getHeaders();
                if (headers.isEmpty()) {
                    description.appendText("has no headers");
                } else {
                    description.appendText("was ").appendValue(headers);
                }
            }
        };
    }
}
