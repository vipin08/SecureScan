package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

class VariantCookieUnitTest {

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantCookie variantCookie = new VariantCookie();

        List<NameValuePair> parameters = variantCookie.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldNotAllowToModifyReturnedParametersList() {

        VariantCookie variantCookie = new VariantCookie();
        NameValuePair cookie = cookie("Name", "Value", 0);

        assertThrows(
                UnsupportedOperationException.class,
                () -> variantCookie.getParamList().add(cookie));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage undefinedMessage = null;

        assertThrows(
                IllegalArgumentException.class, () -> variantCookie.setMessage(undefinedMessage));
    }

    @Test
    void shouldNotExtractAnyParameterIfThereAreNoCookieHeaders() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithoutCookies();

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList(), is(empty()));
    }

    @Test
    void shouldNotExtractAnyParameterIfTheCookieHeadersDontHaveCookies() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithCookies("", "");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList(), is(empty()));
    }

    @Test
    void shouldExtractParametersFromWellformedCookieHeader() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithCookies("a=b; c=\"d\"; e=f");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(3)));
        assertThat(
                variantCookie.getParamList(),
                contains(cookie("a", "b", 0), cookie("c", "\"d\"", 1), cookie("e", "f", 2)));
    }

    @Test
    void shouldExtractParametersFromWellformedCookieHeaders() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithCookies("a=b; c=d; e=f", "g=h; i=j; k=l");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(6)));
        assertThat(
                variantCookie.getParamList(),
                contains(
                        cookie("a", "b", 0),
                        cookie("c", "d", 1),
                        cookie("e", "f", 2),
                        cookie("g", "h", 3),
                        cookie("i", "j", 4),
                        cookie("k", "l", 5)));
    }

    @Test
    void shouldExtractParametersFromMalformedCookieHeader() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithCookies("a=; =d;e;g=\"h; i=j\"");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(5)));
        assertThat(
                variantCookie.getParamList(),
                contains(
                        cookie("a", "", 0),
                        cookie("", "d", 1),
                        cookie(null, "e", 2),
                        cookie("g", "\"h", 3),
                        cookie("i", "j\"", 4)));
    }

    @Test
    void shouldExtractParametersFromMalformedCookieHeaders() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies =
                createMessageWithCookies("a=;=d; e", "g; =j;l=", "n=\"", "=\"");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(8)));
        assertThat(
                variantCookie.getParamList(),
                contains(
                        cookie("a", "", 0),
                        cookie("", "d", 1),
                        cookie(null, "e", 2),
                        cookie(null, "g", 3),
                        cookie("", "j", 4),
                        cookie("l", "", 5),
                        cookie("n", "\"", 6),
                        cookie("", "\"", 7)));
    }

    @Test
    void shouldNotDecodeValueFromExtractedParameters() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies =
                createMessageWithCookies("a=b; c=d; e=%26%27%28%29%2A", "=%27", "%26");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(5)));
        assertThat(
                variantCookie.getParamList(),
                contains(
                        cookie("a", "b", 0),
                        cookie("c", "d", 1),
                        cookie("e", "%26%27%28%29%2A", 2),
                        cookie("", "%27", 3),
                        cookie(null, "%26", 4)));
    }

    @Test
    void shouldDecodeValueFromExtractedParameters() {

        VariantCookie variantCookie = new VariantCookie(true);
        HttpMessage messageWithCookies =
                createMessageWithCookies("a=b; c=d; e=%26%27%28%29%2A", "=%27", "%26");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(5)));
        assertThat(
                variantCookie.getParamList(),
                contains(
                        cookie("a", "b", 0),
                        cookie("c", "d", 1),
                        cookie("e", "&'()*", 2),
                        cookie("", "'", 3),
                        cookie(null, "&", 4)));
    }

    @Test
    void shouldNotDecodeNameFromExtractedParameters() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithCookies("%29=b; c=d; e=f", "%26=");

        variantCookie.setMessage(messageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(4)));
        assertThat(
                variantCookie.getParamList(),
                contains(
                        cookie("%29", "b", 0),
                        cookie("c", "d", 1),
                        cookie("e", "f", 2),
                        cookie("%26", "", 3)));
    }

    @Test
    void shouldNotAccumulateExtractedParameters() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage messageWithCookies = createMessageWithCookies("a=b; c=d; e=f");
        HttpMessage otherMessageWithCookies = createMessageWithCookies("g=h; i=j; k=l");

        variantCookie.setMessage(messageWithCookies);
        variantCookie.setMessage(otherMessageWithCookies);

        assertThat(variantCookie.getParamList().size(), is(equalTo(3)));
        assertThat(
                variantCookie.getParamList(),
                contains(cookie("g", "h", 0), cookie("i", "j", 1), cookie("k", "l", 2)));
    }

    @Test
    void shouldInjectCookieModificationOnWellformedHeader() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie = variantCookie.setParameter(message, cookie("a", "b", 0), "y", "z");

        assertThat(injectedCookie, is(equalTo("y=z")));
        assertThat(message, containsCookieHeader("y=z; c=d; e=f"));
    }

    @Test
    void shouldInjectCookieModificationOnMalformedHeader() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a; =b; =d; e=;");
        variantCookie.setMessage(message);

        String injectedCookie = variantCookie.setParameter(message, cookie(null, "b", 1), "y", "z");

        assertThat(injectedCookie, is(equalTo("y=z")));
        assertThat(message, containsCookieHeader("a; y=z; d; e="));
    }

    @Test
    void shouldInjectUnencodedUnescapedCookieValueModification() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setParameter(message, cookie("a", "b", 0), "y", "&'()");

        assertThat(injectedCookie, is(equalTo("y=&'()")));
        assertThat(message, containsCookieHeader("y=&'(); c=d; e=f"));
    }

    @Test
    void shouldInjectEncodedUnescapedCookieValueModification() {

        VariantCookie variantCookie = new VariantCookie(true);
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setParameter(message, cookie("a", "b", 0), "y", "&'()");

        assertThat(injectedCookie, is(equalTo("y=%26%27%28%29")));
        assertThat(message, containsCookieHeader("y=%26%27%28%29; c=d; e=f"));
    }

    @Test
    void shouldInjectEscapedCookieValueModification() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setEscapedParameter(
                        message, cookie("a", "b", 0), "y", "%26%27%28%29");

        assertThat(injectedCookie, is(equalTo("y=%26%27%28%29")));
        assertThat(message, containsCookieHeader("y=%26%27%28%29; c=d; e=f"));
    }

    @Test
    void shouldIgnorePreviouslyInjectCookieModifications() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String previouslyInjectedCookie =
                variantCookie.setParameter(message, cookie("a", "b", 0), "y", "z");
        String injectedCookie = variantCookie.setParameter(message, cookie("e", "f", 2), "i", "j");

        assertThat(previouslyInjectedCookie, is(equalTo("y=z")));
        assertThat(injectedCookie, is(equalTo("i=j")));
        assertThat(message, containsCookieHeader("a=b; c=d; i=j"));
    }

    @Test
    void shouldMergeCookieHeadersWhenInjectingCookieModifications() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b", "c=d", "e=f");
        variantCookie.setMessage(message);

        String injectedCookie = variantCookie.setParameter(message, cookie("c", "d", 1), "y", "z");

        assertThat(injectedCookie, is(equalTo("y=z")));
        assertThat(message, containsCookieHeader("a=b; y=z; e=f"));
    }

    @Test
    void shouldIgnoreNameOfCookieAndUsePositionWhenInjectingCookieModifications() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setParameter(message, cookie("DifferentName", "d", 1), "y", "z");

        assertThat(injectedCookie, is(equalTo("y=z")));
        assertThat(message, containsCookieHeader("a=b; y=z"));
    }

    @Test
    void shouldIgnoreValueOfOriginalCookieAndUsePositionWhenInjectingCookieModifications() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setParameter(message, cookie("c", "DifferentValue", 1), "y", "z");

        assertThat(injectedCookie, is(equalTo("y=z")));
        assertThat(message, containsCookieHeader("a=b; y=z"));
    }

    @Test
    void shouldNotInjectCookieModificationsIfPositionOfCookieDoesNotExist() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d");
        variantCookie.setMessage(message);

        variantCookie.setParameter(message, cookie("c", "d", 3), "y", "z");

        assertThat(message, containsCookieHeader("a=b; c=d"));
    }

    @Test
    void shouldRemoveCookieNameIfNameNotInjected() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie = variantCookie.setParameter(message, cookie("e", "f", 2), null, "z");

        assertThat(injectedCookie, is(equalTo("z")));
        assertThat(message, containsCookieHeader("a=b; c=d; z"));
    }

    @Test
    void shouldRemoveCookieValueIfValueNotInjected() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie = variantCookie.setParameter(message, cookie("c", "d", 1), "c", null);

        assertThat(injectedCookie, is(equalTo("c=")));
        assertThat(message, containsCookieHeader("a=b; c=; e=f"));
    }

    @Test
    void shouldRemoveCookieIfNameAndValueAreNotInjected() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b; c=d; e=f");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setParameter(message, cookie("c", "d", 1), null, null);

        assertThat(injectedCookie, is(nullValue()));
        assertThat(message, containsCookieHeader("a=b; e=f"));
    }

    @Test
    void shouldRemoveCookieHeaderIfOnlyCookieIsRemoved() {

        VariantCookie variantCookie = new VariantCookie();
        HttpMessage message = createMessageWithCookies("a=b");
        variantCookie.setMessage(message);

        String injectedCookie =
                variantCookie.setParameter(message, cookie("a", "b", 0), null, null);

        assertThat(injectedCookie, is(nullValue()));
        assertThat(message, hasNoCookieHeaders());
    }

    private static HttpMessage createMessageWithoutCookies() {
        HttpMessage message = new HttpMessage();
        try {
            message.setRequestHeader("GET / HTTP/1.1\r\nHost: example.com\r\n");
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }

    private static HttpMessage createMessageWithCookies(String... cookieHeaders) {
        HttpMessage message = new HttpMessage();
        try {
            StringBuilder requestHeaderBuilder =
                    new StringBuilder("GET / HTTP/1.1\r\nHost: example.com\r\n");
            for (String cookieHeader : cookieHeaders) {
                requestHeaderBuilder.append("Cookie: ");
                requestHeaderBuilder.append(cookieHeader);
                requestHeaderBuilder.append("\r\n");
            }
            message.setRequestHeader(requestHeaderBuilder.toString());
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }

    private static NameValuePair cookie(String name, String value, int position) {
        return new NameValuePair(NameValuePair.TYPE_COOKIE, name, value, position);
    }

    private static Matcher<HttpMessage> containsCookieHeader(final String cookies) {
        return new BaseMatcher<>() {

            @Override
            public boolean matches(Object actualValue) {
                HttpMessage message = (HttpMessage) actualValue;
                List<String> cookieLines =
                        message.getRequestHeader().getHeaderValues(HttpHeader.COOKIE);
                if (cookieLines.size() != 1) {
                    return false;
                }
                return cookies.equals(cookieLines.get(0));
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("cookie header ").appendValue(cookies);
            }

            @Override
            public void describeMismatch(Object item, Description description) {
                HttpMessage message = (HttpMessage) item;
                List<String> cookieLines =
                        message.getRequestHeader().getHeaderValues(HttpHeader.COOKIE);
                if (cookieLines.isEmpty()) {
                    description.appendText("has no cookie headers");
                } else if (cookieLines.size() == 1) {
                    description.appendText("was ").appendValue(cookieLines.get(0));
                } else {
                    description.appendText("has multiple cookie headers ").appendValue(cookieLines);
                }
            }
        };
    }

    private static Matcher<HttpMessage> hasNoCookieHeaders() {
        return new BaseMatcher<>() {

            @Override
            public boolean matches(Object actualValue) {
                HttpMessage message = (HttpMessage) actualValue;
                return message.getRequestHeader().getHeaderValues(HttpHeader.COOKIE).isEmpty();
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("no cookie header");
            }

            @Override
            public void describeMismatch(Object item, Description description) {
                HttpMessage message = (HttpMessage) item;
                List<String> cookieLines =
                        message.getRequestHeader().getHeaderValues(HttpHeader.COOKIE);
                if (cookieLines.size() == 1) {
                    description
                            .appendText("has one cookie header ")
                            .appendValue(cookieLines.get(0));
                } else {
                    description.appendText("has multiple cookie headers ").appendValue(cookieLines);
                }
            }
        };
    }
}
