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

class CustomPageUnitTest {

    @BeforeEach
    void setup() {
        Constant.messages = mock(I18N.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void shouldFindTypeByValidId(int id) {

        CustomPage.Type type = CustomPage.Type.getCustomPageTypeWithId(id);

        assertTrue(Arrays.asList(CustomPage.Type.values()).contains(type));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 15, Integer.MAX_VALUE})
    void shouldReturnDefaultTypeForInvalidId(int id) {

        CustomPage.Type type = CustomPage.Type.getCustomPageTypeWithId(id);

        assertEquals(CustomPage.Type.getDefaultType(), type);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1, 2, 3})
    void shouldNotReturnNullOrEmptyStringRepresentation(int id) {

        CustomPage.Type type = CustomPage.Type.getCustomPageTypeWithId(id);

        assertNotNull(type.toString());
        assertTrue(!type.toString().isEmpty());
    }

    @Test
    void shouldHaveExpectedI18nTypeNames() {

        I18N i18n = new I18N(Locale.ENGLISH);

        assertEquals("Error Page", i18n.getString(CustomPage.Type.ERROR_500.getNameKey()));
        assertEquals("Not Found", i18n.getString(CustomPage.Type.NOTFOUND_404.getNameKey()));
        assertEquals("Ok", i18n.getString(CustomPage.Type.OK_200.getNameKey()));
        assertEquals("Other", i18n.getString(CustomPage.Type.OTHER.getNameKey()));
        assertEquals("Auth. Issue", i18n.getString(CustomPage.Type.AUTH_4XX.getNameKey()));
    }
}
