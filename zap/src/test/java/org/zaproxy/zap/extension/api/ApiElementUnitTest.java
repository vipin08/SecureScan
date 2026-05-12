package org.zaproxy.zap.extension.api;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ApiElementUnitTest {

    private static final String ELEMENT_NAME = "Element Name";

    private static final List<String> DEFAULT_MANDATORY_PARAMS =
            List.of("Mandatory A", "Mandatory B", "Mandatory C");
    private static final List<String> DEFAULT_OPTIONAL_PARAMS =
            List.of("Optional 1", "Optional 2", "Optional 3");

    static class Constructor {

        @Test
        void shouldAllowValidMandatoryAndOptionalParams() {
            ApiElement api =
                    assertDoesNotThrow(
                            () ->
                                    new ApiElement(
                                            ELEMENT_NAME,
                                            DEFAULT_MANDATORY_PARAMS,
                                            DEFAULT_OPTIONAL_PARAMS));
            assertThat(api.getMandatoryParamNames(), is(equalTo(DEFAULT_MANDATORY_PARAMS)));
            assertThat(api.getOptionalParamNames(), is(equalTo(DEFAULT_OPTIONAL_PARAMS)));
        }

        @Test
        void shouldNotAllowDuplicatedMandatoryParams() {

            String duplicatedParam = "Param A";
            List<String> mandatoryParams = List.of(duplicatedParam, "Param B", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    new ApiElement(
                                            ELEMENT_NAME,
                                            mandatoryParams,
                                            DEFAULT_OPTIONAL_PARAMS));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
        }

        @Test
        void shouldNotAllowDuplicatedOptionalParams() {

            String duplicatedParam = "Param 1";
            List<String> optionalParams = List.of(duplicatedParam, "Param 2", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    new ApiElement(
                                            ELEMENT_NAME,
                                            DEFAULT_MANDATORY_PARAMS,
                                            optionalParams));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
        }

        @Test
        void shouldNotAllowDuplicatedMandatoryAndOptionalParams() {

            String duplicatedParam = "Param X";
            List<String> mandatoryParams = List.of("Param A", "Param B", duplicatedParam);
            List<String> optionalParams = List.of("Param 1", "Param 2", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> new ApiElement(ELEMENT_NAME, mandatoryParams, optionalParams));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  "})
        void shouldNotAllowNullOrBlankDefaultMethod(String defaultMethod) {
            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () ->
                                    new ApiElement(
                                            ELEMENT_NAME,
                                            defaultMethod,
                                            DEFAULT_MANDATORY_PARAMS,
                                            DEFAULT_OPTIONAL_PARAMS));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString("default method")));
        }
    }

    static class Setters {

        private ApiElement api;

        @BeforeEach
        void setup() {
            api = new ApiElement(ELEMENT_NAME, DEFAULT_MANDATORY_PARAMS, DEFAULT_OPTIONAL_PARAMS);
        }

        @Test
        void shouldAllowValidMandatoryParams() {

            List<String> mandatoryParams = List.of("Param A", "Param B", "Param C");

            api.setMandatoryParamNames(mandatoryParams);

            assertThat(api.getMandatoryParamNames(), is(equalTo(mandatoryParams)));
            assertThat(api.getOptionalParamNames(), is(equalTo(DEFAULT_OPTIONAL_PARAMS)));
        }

        @Test
        void shouldAllowValidOptionalParams() {

            List<String> optionalParams = List.of("Param 1", "Param 2", "Param 3");

            api.setOptionalParamNames(optionalParams);

            assertThat(api.getMandatoryParamNames(), is(equalTo(DEFAULT_MANDATORY_PARAMS)));
            assertThat(api.getOptionalParamNames(), is(equalTo(optionalParams)));
        }

        @Test
        void shouldNotAllowDuplicatedMandatoryParams() {

            String duplicatedParam = "Param A";
            List<String> mandatoryParams = List.of(duplicatedParam, "Param B", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> api.setMandatoryParamNames(mandatoryParams));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
            assertThat(api.getMandatoryParamNames(), is(equalTo(DEFAULT_MANDATORY_PARAMS)));
            assertThat(api.getOptionalParamNames(), is(equalTo(DEFAULT_OPTIONAL_PARAMS)));
        }

        @Test
        void shouldNotAllowMandatoryDuplicatingOptionalParams() {

            String duplicatedParam = "Optional 1";
            List<String> mandatoryParams = List.of("Param A", "Param B", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> api.setMandatoryParamNames(mandatoryParams));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
            assertThat(api.getMandatoryParamNames(), is(equalTo(DEFAULT_MANDATORY_PARAMS)));
            assertThat(api.getOptionalParamNames(), is(equalTo(DEFAULT_OPTIONAL_PARAMS)));
        }

        @Test
        void shouldNotAllowDuplicatedOptionalParams() {

            String duplicatedParam = "Param 1";
            List<String> optionalParams = List.of(duplicatedParam, "Param 2", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> api.setOptionalParamNames(optionalParams));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
            assertThat(api.getMandatoryParamNames(), is(equalTo(DEFAULT_MANDATORY_PARAMS)));
            assertThat(api.getOptionalParamNames(), is(equalTo(DEFAULT_OPTIONAL_PARAMS)));
        }

        @Test
        void shouldNotAllowOptionalDuplicatingMandatoryParams() {

            String duplicatedParam = "Mandatory A";
            List<String> mandatoryParams = List.of("Param 1", "Param 2", duplicatedParam);

            Exception ex =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> api.setOptionalParamNames(mandatoryParams));
            assertThat(
                    ex.getMessage(),
                    allOf(containsString(ELEMENT_NAME), containsString(duplicatedParam)));
            assertThat(api.getMandatoryParamNames(), is(equalTo(DEFAULT_MANDATORY_PARAMS)));
            assertThat(api.getOptionalParamNames(), is(equalTo(DEFAULT_OPTIONAL_PARAMS)));
        }
    }
}
