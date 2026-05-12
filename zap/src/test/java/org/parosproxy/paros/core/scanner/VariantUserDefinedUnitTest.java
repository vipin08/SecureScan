package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

class VariantUserDefinedUnitTest {

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantUserDefined variant = new VariantUserDefined();

        List<NameValuePair> parameters = variant.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantUserDefined variant = new VariantUserDefined();
        HttpMessage undefinedMessage = null;

        assertThrows(IllegalArgumentException.class, () -> variant.setMessage(undefinedMessage));
    }

    @ParameterizedTest
    @CsvSource({
        "0,26,1", 
        "29,29,1", 
        "0,0,1", 
        "5,8,1", 
        "30,35,1", 
        "35,35,1", 
        "30,30,1", 
        "31,34,1", 
        "25,33,0", 
        "40,40,0", 
        "33,40,0" 
    })
    void shouldProcessBoundsAsExpected(int start, int end, int expected) {

        HttpMessage msg = createBasicMessage();
        int[][] injPoints = new int[1][];
        injPoints[0] = new int[2];
        injPoints[0][0] = start;
        injPoints[0][1] = end;

        VariantUserDefined.setInjectionPoints(
                msg.getRequestHeader().getURI().toString(), injPoints);
        VariantUserDefined variant = new VariantUserDefined();

        variant.setMessage(msg);

        assertThat(variant.getParamList().size(), is(equalTo(expected)));
    }

    private static HttpMessage createBasicMessage() {
        HttpMessage message = new HttpMessage();
        try {
            message.setRequestHeader("GET / HTTP/1.1\r\n");
            message.setRequestBody("foobar");
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }
}
