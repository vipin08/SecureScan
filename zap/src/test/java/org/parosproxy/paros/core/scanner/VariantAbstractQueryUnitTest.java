package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

class VariantAbstractQueryUnitTest {

    private static final int NAME_VALUE_PAIR_TYPE = -1;

    @Test
    void shouldHaveParametersListEmptyByDefault() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();

        List<NameValuePair> parameters = variantAbstractQuery.getParamList();

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldNotAllowToModifyReturnedParametersList() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        NameValuePair param = param("Name", "Value", 0);

        assertThrows(
                UnsupportedOperationException.class,
                () -> variantAbstractQuery.getParamList().add(param));
    }

    @Test
    void shouldFailToProcessUndefinedParameters() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        List<org.zaproxy.zap.model.NameValuePair> undefinedParameters = null;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        variantAbstractQuery.setParameters(
                                NAME_VALUE_PAIR_TYPE, undefinedParameters));
    }

    @Test
    void shouldCreateOneDummyNameValuePairIfNoParametersProvidedAndAddQueryParamTrue() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        variantAbstractQuery.setAddQueryParam(true);
        List<org.zaproxy.zap.model.NameValuePair> noParameters = parameters();

        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, noParameters);

        assertThat(
                variantAbstractQuery.getParamList(),
                contains(param(NAME_VALUE_PAIR_TYPE, "query", "query", 0)));
    }

    @Test
    void shouldNotCreateOneDummyNameValuePairIfNoParametersProvidedAndAddQueryParamFalse() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        variantAbstractQuery.setAddQueryParam(false);
        List<org.zaproxy.zap.model.NameValuePair> noParameters = parameters();

        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, noParameters);

        assertThat(variantAbstractQuery.getParamList(), is(empty()));
    }

    @Test
    void shouldCreateNameValuePairsFromProvidedParameters() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter("a", "b"), parameter("c", "d"));

        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);

        assertThat(
                variantAbstractQuery.getParamList(),
                contains(
                        param(NAME_VALUE_PAIR_TYPE, "a", "b", 0),
                        param(NAME_VALUE_PAIR_TYPE, "c", "d", 1)));
    }

    @Test
    void shouldCreateNameValuePairsFromProvidedParametersWithNullNameOrValue() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter(null, "b"), parameter("c", null));

        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);

        assertThat(
                variantAbstractQuery.getParamList(),
                contains(
                        param(NAME_VALUE_PAIR_TYPE, "", "b", 0),
                        param(NAME_VALUE_PAIR_TYPE, "c", "", 1)));
    }

    @Test
    void shouldCreateNameValuePairsWithIndexedNamesFromProvidedArrayParameters() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(
                        parameter("a[]", "b"),
                        parameter("a[]", "d"),
                        parameter("e", "f"),
                        parameter("g[]", "h"),
                        parameter("i", "j"));

        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);

        assertThat(
                variantAbstractQuery.getParamList(),
                contains(
                        param(NAME_VALUE_PAIR_TYPE, "a[0]", "b", 0),
                        param(NAME_VALUE_PAIR_TYPE, "a[1]", "d", 1),
                        param(NAME_VALUE_PAIR_TYPE, "e", "f", 2),
                        param(NAME_VALUE_PAIR_TYPE, "g[0]", "h", 3),
                        param(NAME_VALUE_PAIR_TYPE, "i", "j", 4)));
    }

    @Test
    void shouldNotAccumulateProvidedParameters() {

        VariantAbstractQuery variantAbstractQuery = new VariantAbstractQueryImpl();
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter("a", "b"), parameter("c", "d"));
        List<org.zaproxy.zap.model.NameValuePair> otherParameters =
                parameters(parameter("e", "f"), parameter("g", "h"));
        int otherType = -2;

        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        variantAbstractQuery.setParameters(otherType, otherParameters);

        assertThat(
                variantAbstractQuery.getParamList(),
                contains(param(otherType, "e", "f", 0), param(otherType, "g", "h", 1)));
    }

    @Test
    void shouldNotCallGetEscapedValueForInjectedValueIfEscapedWhenSettingParameter() {

        List<String> values = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedValue(HttpMessage msg, String value) {
                        values.add(value);
                        return value;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter("a", "b"), parameter("c", "d"), parameter("e", "f"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setEscapedParameter(message, param("a", "b", 0), "y", "escaped");

        assertThat(values, contains("d", "f"));
    }

    @Test
    void shouldCallGetEscapedValueForInjectedValueIfNotEscapedWhenSettingParameter() {

        List<String> values = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedValue(HttpMessage msg, String value) {
                        values.add(value);
                        return value;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter("a", "b"), parameter("c", "d"), parameter("e", "f"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("a", "b", 0), "y", "not-escaped");

        assertThat(values, contains("not-escaped", "d", "f"));
    }

    @Test
    void shouldCallGetEscapedNameForEachNameWhenSettingParameter() {

        List<String> names = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedName(HttpMessage msg, String name) {
                        names.add(name);
                        return name;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter("a", "b"), parameter("c", "d"), parameter("e", "f"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("a", "b", 0), "y", "z");

        assertThat(names, contains("y", "c", "e"));
    }

    @Test
    void shouldUseOriginalNamesForArraysWhenSettingParameter() {

        List<String> names = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedName(HttpMessage msg, String name) {
                        names.add(name);
                        return name;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(
                        parameter("a[]", "b"),
                        parameter("a[]", "d"),
                        parameter("e", "f"),
                        parameter("g[]", "h"),
                        parameter("i", "j"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("e", "f", 2), "e", "f");

        assertThat(names, contains("a[]", "a[]", "e", "g[]", "i"));
    }

    @Test
    void shouldUseInjectedNameWhenSettingArrayParameter() {

        List<String> names = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedName(HttpMessage msg, String name) {
                        names.add(name);
                        return name;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters = parameters(parameter("a[]", "b"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("a[]", "b", 0), "y", "z");

        assertThat(names, contains("y"));
    }

    @Test
    void shouldUseInjectedNameEvenIfEqualToIndexedNameWhenSettingArrayParameter() {

        List<String> names = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedName(HttpMessage msg, String name) {
                        names.add(name);
                        return name;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters = parameters(parameter("a[]", "b"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("a[]", "b", 0), "a[0]", "z");

        assertThat(names, contains("a[0]"));
    }

    @Test
    void shouldSetNameAndValueOfDummyParameter() {

        List<String> names = new ArrayList<>();
        List<String> values = new ArrayList<>();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected String getEscapedName(HttpMessage msg, String name) {
                        names.add(name);
                        return name;
                    }

                    @Override
                    protected String getEscapedValue(HttpMessage msg, String value) {
                        values.add(value);
                        return value;
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> noParameters = parameters();
        variantAbstractQuery.setAddQueryParam(true);
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, noParameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("query", "query", 0), "y", "z");

        assertThat(names, contains("y"));
        assertThat(values, contains("z"));
    }

    @Test
    void shouldCallBuildMessageWhenSettingParameter() {

        MutableBoolean buildMessageCalled = new MutableBoolean();
        VariantAbstractQuery variantAbstractQuery =
                new VariantAbstractQueryImpl() {

                    @Override
                    protected void buildMessage(HttpMessage msg, String query) {
                        buildMessageCalled.setValue(true);
                    }
                };
        List<org.zaproxy.zap.model.NameValuePair> parameters =
                parameters(parameter("a", "b"), parameter("c", "d"));
        variantAbstractQuery.setParameters(NAME_VALUE_PAIR_TYPE, parameters);
        HttpMessage message = createMessage();

        variantAbstractQuery.setParameter(message, param("a", "b", 0), "y", "z");

        assertTrue(buildMessageCalled.isTrue());
    }

    private static HttpMessage createMessage() {
        HttpMessage message = new HttpMessage();
        try {
            message.setRequestHeader("GET / HTTP/1.1\r\nHost: example.com\r\n");
        } catch (HttpMalformedHeaderException e) {
            throw new RuntimeException(e);
        }
        return message;
    }

    private static NameValuePair param(String name, String value, int position) {
        return param(NAME_VALUE_PAIR_TYPE, name, value, position);
    }

    private static NameValuePair param(int type, String name, String value, int position) {
        return new NameValuePair(type, name, value, position);
    }

    private static org.zaproxy.zap.model.NameValuePair parameter(String name, String value) {
        return new org.zaproxy.zap.model.NameValuePair() {

            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getValue() {
                return value;
            }
        };
    }

    private static List<org.zaproxy.zap.model.NameValuePair> parameters(
            org.zaproxy.zap.model.NameValuePair... parameters) {
        if (parameters == null || parameters.length == 0) {
            return Collections.emptyList();
        }
        return Arrays.asList(parameters);
    }

    private static class VariantAbstractQueryImpl extends VariantAbstractQuery {

        @Override
        public void setMessage(HttpMessage msg) {

        }

        @Override
        protected void buildMessage(HttpMessage msg, String query) {

        }

        @Override
        protected String getEscapedValue(HttpMessage msg, String value) {
            return value;
        }

        @Override
        protected String getUnescapedValue(String value) {
            return value;
        }
    }
}
