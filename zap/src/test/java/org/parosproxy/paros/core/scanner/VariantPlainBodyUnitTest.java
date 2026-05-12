package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

class VariantPlainBodyUnitTest {

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantPlainBody variant = new VariantPlainBody();

        List<NameValuePair> parameters = variant.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldNotAllowToModifyReturnedParametersList() {

        VariantPlainBody variant = new VariantPlainBody();
        NameValuePair nvp = new NameValuePair(NameValuePair.TYPE_POST_DATA, "foo", "bar", 0);

        assertThrows(UnsupportedOperationException.class, () -> variant.getParamList().add(nvp));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantPlainBody variant = new VariantPlainBody();
        HttpMessage undefinedMessage = null;

        assertThrows(IllegalArgumentException.class, () -> variant.setMessage(undefinedMessage));
    }

    @Test
    void shouldNotExtractAnyParameterIfThereIsNoBodyContent() {

        VariantPlainBody variant = new VariantPlainBody();
        HttpMessage msg = createBasicMessage();

        variant.setMessage(msg);

        assertThat(variant.getParamList(), is(empty()));
    }

    @Test
    void shouldNotExtractAnyParameterIfThereIsANonTextPlainContentType() {

        String body = "foobar";
        VariantPlainBody variant = new VariantPlainBody();
        HttpMessage msg = createBasicMessage();
        msg.setRequestBody(body);
        msg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, "application/foo");

        variant.setMessage(msg);

        assertThat(variant.getParamList(), is(empty()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"text/plain"})
    @NullSource
    void shouldExtractParameterIfThereIsBodyContentAndNoOrPlainTextContentType(String contentType) {

        String body = "foobar";
        VariantPlainBody variant = new VariantPlainBody();
        HttpMessage msg = createBasicMessage();
        msg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, contentType);
        msg.setRequestBody(body);

        variant.setMessage(msg);

        assertThat(variant.getParamList(), hasSize(1));
        NameValuePair nvp = variant.getParamList().get(0);
        assertThat(nvp.getName(), is(emptyString()));
        assertThat(nvp.getValue(), is(equalTo(body)));
    }

    private static HttpMessage createBasicMessage() {
        HttpMessage message = new HttpMessage();
        try {
            message.setRequestHeader("GET / HTTP/1.1\r\n");
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }
}
