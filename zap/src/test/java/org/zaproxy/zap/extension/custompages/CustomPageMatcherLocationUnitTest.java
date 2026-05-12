package org.zaproxy.zap.extension.custompages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Arrays;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;

class CustomPageMatcherLocationUnitTest {

    @BeforeEach
    void setup() {
        Constant.messages = mock(I18N.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void shouldFindLocationByValidId(int id) {

        CustomPageMatcherLocation location =
                CustomPageMatcherLocation.getCustomPagePageMatcherLocationWithId(id);

        assertTrue(Arrays.asList(CustomPageMatcherLocation.values()).contains(location));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 15, Integer.MAX_VALUE})
    void shouldReturnDefaultLocationForInvalidId(int id) {

        CustomPageMatcherLocation location =
                CustomPageMatcherLocation.getCustomPagePageMatcherLocationWithId(id);

        assertEquals(CustomPageMatcherLocation.getDefaultLocation(), location);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1, 2})
    void shouldNotReturnNullOrEmptyStringRepresentation(int id) {

        CustomPageMatcherLocation location =
                CustomPageMatcherLocation.getCustomPagePageMatcherLocationWithId(id);

        assertNotNull(location.toString());
        assertTrue(!location.toString().isEmpty());
    }

    @Test
    void shouldHaveExpectedI18nLocationNames() {

        I18N i18n = new I18N(Locale.ENGLISH);

        assertEquals("URL", i18n.getString(CustomPageMatcherLocation.URL.getNameKey()));
        assertEquals(
                "Response",
                i18n.getString(CustomPageMatcherLocation.RESPONSE_CONTENT.getNameKey()));
    }
}
