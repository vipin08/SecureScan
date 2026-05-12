package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

class VariantDdnPathUnitTest {
    @BeforeEach
    void init() {
        Model model = mock(Model.class);
        Control.initSingletonForTesting(model);
        Model.setSingletonForTesting(model);
    }

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantDdnPath variantDdnPath = new VariantDdnPath();

        List<NameValuePair> parameters = variantDdnPath.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldFailToExtractParametersFromUndefinedMessage() {

        VariantDdnPath variantDdnPath = new VariantDdnPath();
        HttpMessage undefinedMessage = null;

        assertThrows(NullPointerException.class, () -> variantDdnPath.setMessage(undefinedMessage));
    }

    private static Stream<Arguments> shouldExtractSingleDdnAsParam() {
        return Stream.of(
                Arguments.of("/«param»", "/example", 1),
                Arguments.of("/user/«param»", "/user/example", 2),
                Arguments.of("/user/«param»/account", "/user/example/account", 2));
    }

    @ParameterizedTest
    @MethodSource
    void shouldExtractSingleDdnAsParam(String ddnPath, String actualPath, int ddnPosition) {

        VariantDdnPath variantDdnPath = new VariantDdnPath();

        addParamsFromPath(variantDdnPath, ddnPath, actualPath);

        assertThat(variantDdnPath.getParamList().size(), is(1));
        NameValuePair param = variantDdnPath.getParamList().get(0);
        assertThat(param.getName(), is("«param»"));
        assertThat(param.getValue(), is("example"));
        assertThat(param.getPosition(), is(ddnPosition));
    }

    @Test
    void shouldExtractMultipleDdnsAsParams() {

        VariantDdnPath variantDdnPath = new VariantDdnPath();
        String ddnPath = "/user/«param1»/account/«param2»/«param3»";
        String actualPath = "/user/value1/account/value2/value3";

        addParamsFromPath(variantDdnPath, ddnPath, actualPath);

        assertThat(variantDdnPath.getParamList().size(), is(3));
        assertThat(variantDdnPath.getParamList().get(0).getName(), is("«param1»"));
        assertThat(variantDdnPath.getParamList().get(0).getValue(), is("value1"));
        assertThat(variantDdnPath.getParamList().get(1).getName(), is("«param2»"));
        assertThat(variantDdnPath.getParamList().get(1).getValue(), is("value2"));
        assertThat(variantDdnPath.getParamList().get(2).getName(), is("«param3»"));
        assertThat(variantDdnPath.getParamList().get(2).getValue(), is("value3"));
    }

    @Test
    void shouldReplaceDdnWithPayload() throws Exception {

        VariantDdnPath variantDdnPath = new VariantDdnPath();
        HttpMessage msg = createMessageWithPath("/user/username");
        NameValuePair nameValuePair =
                new NameValuePair(NameValuePair.TYPE_URL_PATH, "«username»", "example", 2);

        variantDdnPath.setEscapedParameter(msg, nameValuePair, "", "../../etc/passwd");

        assertThat(msg.getRequestHeader().getURI().getPath(), is("/user/../../etc/passwd"));
    }

    private static void addParamsFromPath(
            VariantDdnPath variantDdnPath, String ddnPath, String actualPath) {
        variantDdnPath.addParamsFromTreePath(Arrays.asList(ddnPath.split("/")), actualPath);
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
}
