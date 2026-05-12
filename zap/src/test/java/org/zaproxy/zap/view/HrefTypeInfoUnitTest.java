package org.zaproxy.zap.view;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.I18N;

class HrefTypeInfoUnitTest {

    private static final int TEST_TYPE = 1234;

    @BeforeEach
    void setUp() {
        Constant.messages = mock(I18N.class);

        HrefTypeInfo.values.remove(TEST_TYPE);
    }

    @Test
    void shouldAddTypeInfo() {

        int type = TEST_TYPE;
        HrefTypeInfo typeInfo = new HrefTypeInfo(type, "Name");

        HrefTypeInfo.addType(typeInfo);

        assertThat(HrefTypeInfo.getFromType(type), is(sameInstance(typeInfo)));
    }

    @Test
    void shouldNotAddSameType() {

        int type = TEST_TYPE;
        HrefTypeInfo typeInfo = new HrefTypeInfo(type, "Name");
        HrefTypeInfo otherTypeInfo = new HrefTypeInfo(type, "Other Name");

        HrefTypeInfo.addType(typeInfo);
        HrefTypeInfo.addType(otherTypeInfo);

        assertThat(HrefTypeInfo.getFromType(type), is(sameInstance(typeInfo)));
    }

    @Test
    void shouldThrowWhenAddingNullType() {

        HrefTypeInfo typeInfo = null;

        assertThrows(NullPointerException.class, () -> HrefTypeInfo.addType(typeInfo));
    }

    @Test
    void shouldRemoveTypeInfo() {

        int type = TEST_TYPE;
        HrefTypeInfo typeInfo = new HrefTypeInfo(type, "Name");
        HrefTypeInfo.addType(typeInfo);

        HrefTypeInfo.removeType(typeInfo);

        assertThat(HrefTypeInfo.getFromType(type), is(HrefTypeInfo.UNDEFINED_TYPE));
    }

    @Test
    void shouldThrowWhenRemovingNullType() {

        HrefTypeInfo typeInfo = null;

        assertThrows(NullPointerException.class, () -> HrefTypeInfo.removeType(typeInfo));
    }

    @Test
    void shouldNotOverrideNoType() {

        int type = HrefTypeInfo.NO_TYPE.getType();
        HrefTypeInfo typeInfo = new HrefTypeInfo(type, "Name");

        HrefTypeInfo.addType(typeInfo);

        assertThat(HrefTypeInfo.getFromType(type), is(sameInstance(HrefTypeInfo.NO_TYPE)));
    }

    @Test
    void shouldNotOverrideUndefinedType() {

        int type = HrefTypeInfo.UNDEFINED_TYPE.getType();
        HrefTypeInfo typeInfo = new HrefTypeInfo(type, "Name");

        HrefTypeInfo.addType(typeInfo);

        assertThat(HrefTypeInfo.getFromType(type), is(sameInstance(HrefTypeInfo.UNDEFINED_TYPE)));
    }
}
