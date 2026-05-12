package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

class VariantURLPathUnitTest {

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantURLPath variantUrlPath = new VariantURLPath();

        List<NameValuePair> parameters = variantUrlPath.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage undefinedMessage = null;

        assertThrows(NullPointerException.class, () -> variantUrlPath.setMessage(undefinedMessage));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/"})
    void shouldExtractEmptyParameterIfThereIsNoPathOrItIsEmpty(String path) {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath(path);

        variantUrlPath.setMessage(message);

        assertThat(variantUrlPath.getParamList(), contains(parameter("", 1)));
    }

    @Test
    void shouldExtractParametersFromPathSegments() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");

        variantUrlPath.setMessage(message);

        assertThat(
                variantUrlPath.getParamList(),
                contains(
                        parameter("X", 1), parameter("Y", 2), parameter("Z", 3), parameter("", 4)));
    }

    @Test
    void shouldExtractParametersFromEncodedPathSegments() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/+%2F%20/Z/%/%A/");

        variantUrlPath.setMessage(message);

        assertThat(
                variantUrlPath.getParamList(),
                contains(
                        parameter("X", 1),
                        parameter("+/ ", 2),
                        parameter("Z", 3),
                        parameter("%", 4),
                        parameter("%A", 5),
                        parameter("", 6)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/"})
    void shouldInjectSegmentModificationToNoPathAndEmptyPath(String path) {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath(path);
        variantUrlPath.setMessage(message);

        String injectedValue = variantUrlPath.setParameter(message, parameter("", 1), "", "Value");

        assertThat(injectedValue, is(equalTo("Value")));
        assertThat(message, containsPath("/Value"));
    }

    @Test
    void shouldInjectSegmentModification() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setParameter(message, parameter("X", 1), "X", "Value");

        assertThat(injectedValue, is(equalTo("Value")));
        assertThat(message, containsPath("/Value/Y/Z"));
    }

    @Test
    void shouldInjectAndEscapeSegmentModification() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setParameter(message, parameter("X", 1), "X", "Value A");

        assertThat(injectedValue, is(equalTo("Value A")));
        assertThat(message, containsPath("/Value%20A/Y/Z"));
    }

    @Test
    void shouldInjectEscapedSegmentModification() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setEscapedParameter(message, parameter("X", 1), "X", "Value%20A");

        assertThat(injectedValue, is(equalTo("Value%20A")));
        assertThat(message, containsPath("/Value%20A/Y/Z"));
    }

    @Test
    void shouldInjectAndEscapeLastSegmentModification() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setParameter(message, parameter("", 4), "", "Value A");

        assertThat(injectedValue, is(equalTo("Value A")));
        assertThat(message, containsPath("/X/Y/Z/Value%20A"));
    }

    @Test
    void shouldInjectEscapedLastSegmentModification() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setEscapedParameter(message, parameter("", 4), "", "Value%20A");

        assertThat(injectedValue, is(equalTo("Value%20A")));
        assertThat(message, containsPath("/X/Y/Z/Value%20A"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldKeepEmptySegmentIfInjectedValueIsNullOrEmpty(String injection) {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setParameter(message, parameter("X", 1), "X", injection);

        assertThat(injectedValue, is(equalTo(injection)));
        assertThat(message, containsPath("
    }

    @Test
    void shouldIgnoreChangesToSegmentName() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        String injectedValue =
                variantUrlPath.setParameter(message, parameter("X", 1), "X-Y-Z", "X");

        assertThat(injectedValue, is(equalTo("X")));
        assertThat(message, containsPath("/X/Y/Z"));
    }

    @Test
    void shouldThrowExceptionOnIllegalPosition() {

        VariantURLPath variantUrlPath = new VariantURLPath();
        HttpMessage message = createMessageWithPath("/X/Y/Z/");
        variantUrlPath.setMessage(message);

        Exception e =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                variantUrlPath.setParameter(
                                        message, parameter("", 5), "", "Illegal"));

        assertThat(e.getClass(), is(equalTo(IllegalArgumentException.class)));
        assertThat(e.getMessage(), is(equalTo("Invalid position 5")));
    }

    private static HttpMessage createMessageWithPath(String path) {
        HttpMessage message = new HttpMessage();
        try {
            message.setRequestHeader("GET http:
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }

    private static NameValuePair parameter(String value, int position) {
        return new NameValuePair(NameValuePair.TYPE_URL_PATH, value, value, position);
    }

    private static Matcher<HttpMessage> containsPath(String path) {
        return new BaseMatcher<>() {

            @Override
            public boolean matches(Object actualValue) {
                HttpMessage message = (HttpMessage) actualValue;
                return path.equals(message.getRequestHeader().getURI().getEscapedPath());
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("URL path ").appendValue(path);
            }

            @Override
            public void describeMismatch(Object item, Description description) {
                HttpMessage message = (HttpMessage) item;
                String path = message.getRequestHeader().getURI().getEscapedPath();
                if (path.isEmpty()) {
                    description.appendText("has no path");
                } else {
                    description.appendText("was ").appendValue(path);
                }
            }
        };
    }
}
