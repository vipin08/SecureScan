package org.zaproxy.zap.extension.api;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

import java.util.Locale;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;

class ApiExceptionUnitTest {

    @BeforeAll
    static void beforeAll() {
        Constant.messages = new I18N(Locale.ROOT);
    }

    @AfterAll
    static void afterAll() {
        Constant.messages = null;
    }

    @ParameterizedTest
    @EnumSource
    void shouldHaveResourceMessageForAllTypes(ApiException.Type type) {

        ApiException ex = new ApiException(type);

        String toString = ex.toString();

        assertThat(toString, not(startsWith("!api.error.")));
    }
}
