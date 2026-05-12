package org.parosproxy.paros.common;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.configuration.FileConfiguration;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class AbstractParamUnitTest {

    private static final String VALUE_KEY = "config.value";
    private static final String VALUE = "Value X";

    private static final String VALUES_KEY = "config.values";
    private static final String VALUES_VALUE_KEY = "value";
    private static final List<String> VALUES;

    static {
        VALUES = new ArrayList<>(5);
        VALUES.add("Value 1");
        VALUES.add("Value 2");
        VALUES.add("Value 3");
        VALUES.add("Value 4");
        VALUES.add("Value 5");
    }

    @Test
    void shouldNotHaveConfigByDefault() {

        AbstractParam param = createTestAbstractParam();

        assertThat(param.getConfig(), is(equalTo(null)));
    }

    @Test
    void shouldParseLoadedFileConfiguration() {

        TestAbstractParam param = createTestAbstractParam();
        FileConfiguration config = createTestConfig();

        param.load(config);

        assertThat(param.getValue(), is(equalTo(VALUE)));
        assertThat(param.getValues(), is(equalTo(VALUES)));
    }

    @Test
    void shouldBeCloneableByDefault() {

        TestAbstractParam param = createTestAbstractParam();

        TestAbstractParam clone = param.clone();

        assertThat(clone, is(not(equalTo(null))));
        assertThat(clone.getValue(), is(equalTo(null)));
        assertThat(clone.getValues(), is(equalTo(null)));
    }

    @Test
    void shouldHaveLoadedConfigsAfterCloning() {

        TestAbstractParam param = createTestAbstractParam();
        FileConfiguration config = createTestConfig();
        param.load(config);

        TestAbstractParam clone = param.clone();

        assertThat(clone, is(not(equalTo(null))));
        assertThat(clone.getValue(), is(equalTo(VALUE)));
        assertThat(clone.getValues(), is(equalTo(VALUES)));
    }

    @Test
    void shouldUseDefaultWithNoEnum() {

        AbstractParam param = new TestParam();
        String key = "enum";
        TestEnum defaultValue = TestEnum.A;

        TestEnum value = param.getEnum(key, defaultValue);

        assertThat(value, is(equalTo(defaultValue)));
    }

    @Test
    void shouldUseDefaultWithInvalidEnum() {

        TestParam param = new TestParam();
        String key = "enum";
        TestEnum defaultValue = TestEnum.B;
        param.getConfig().setProperty(key, "Not Valid");

        TestEnum value = param.getEnum(key, defaultValue);

        assertThat(value, is(equalTo(defaultValue)));
    }

    @ParameterizedTest
    @EnumSource(TestEnum.class)
    void shouldReadWithValidEnum(TestEnum enumValue) {

        AbstractParam param = new TestParam();
        String key = "enum";
        TestEnum defaultValue = TestEnum.C;
        param.getConfig().setProperty(key, enumValue.name());

        TestEnum value = param.getEnum(key, defaultValue);

        assertThat(value, is(equalTo(enumValue)));
    }

    private static TestAbstractParam createTestAbstractParam() {
        return new TestAbstractParam();
    }

    private static class TestAbstractParam extends AbstractParam {

        private String value;
        private List<String> values;

        @Override
        protected void parse() {
            if (getConfig() == null) {
                return;
            }

            value = getConfig().getString(VALUE_KEY);
            List<HierarchicalConfiguration> fields =
                    ((HierarchicalConfiguration) getConfig()).configurationsAt(VALUES_KEY);
            values = new ArrayList<>(fields.size());
            for (HierarchicalConfiguration sub : fields) {
                values.add(sub.getString(VALUES_VALUE_KEY));
            }
        }

        String getValue() {
            return value;
        }

        List<String> getValues() {
            return values;
        }

        @Override
        public TestAbstractParam clone() {
            return (TestAbstractParam) super.clone();
        }
    }

    private static FileConfiguration createTestConfig() {
        ZapXmlConfiguration config = new ZapXmlConfiguration();
        config.setProperty(VALUE_KEY, VALUE);
        for (int i = 0, size = VALUES.size(); i < size; ++i) {
            config.setProperty(VALUES_KEY + "(" + i + ")." + VALUES_VALUE_KEY, VALUES.get(i));
        }
        return config;
    }

    private enum TestEnum {
        A,
        B,
        C;

        @Override
        public String toString() {
            return "toString: " + name();
        }
    }

    private static class TestParam extends AbstractParam {

        TestParam() {
            load(new ZapXmlConfiguration());
        }

        @Override
        protected void parse() {}
    }
}
