package org.zaproxy.zap.extension.ruleconfig;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class RuleConfigParamUnitTest {

    ZapXmlConfiguration configuration;

    RuleConfigParam rcp;

    @BeforeEach
    void setUp() throws Exception {
        rcp = new RuleConfigParam();
        configuration = new ZapXmlConfiguration();
        rcp.load(configuration);
    }

    @Test
    void shouldReturnNullIfNoKey() {
        assertThat(rcp.getRuleConfig("key"), is(equalTo(null)));
    }

    @Test
    void shouldRecordAddedRuleCorrectly() {
        rcp.addRuleConfig("key", "defaultValue", "value");
        assertThat(rcp.getRuleConfig("key").getKey(), is(equalTo("key")));
        assertThat(rcp.getRuleConfig("key").getDefaultValue(), is(equalTo("defaultValue")));
        assertThat(rcp.getRuleConfig("key").getValue(), is(equalTo("value")));
        assertThat(configuration.getString("key"), is(equalTo("value")));
    }

    @Test
    void shouldUpdateRuleCorrectly() {
        rcp.addRuleConfig("key", "defaultValue", "value");
        rcp.setRuleConfigValue("key", "new value");
        assertThat(rcp.getRuleConfig("key").getKey(), is(equalTo("key")));
        assertThat(rcp.getRuleConfig("key").getDefaultValue(), is(equalTo("defaultValue")));
        assertThat(rcp.getRuleConfig("key").getValue(), is(equalTo("new value")));
        assertThat(configuration.getString("key"), is(equalTo("new value")));
    }

    @Test
    void shouldFailToUpdateMissingKey() {

        rcp.addRuleConfig("key", "defaultValue", "value");

        assertThrows(
                IllegalArgumentException.class, () -> rcp.setRuleConfigValue("key2", "new value"));
    }

    @Test
    void shouldFailToResetMissingKey() {

        rcp.addRuleConfig("key", "defaultValue", "value");

        assertThrows(IllegalArgumentException.class, () -> rcp.resetRuleConfigValue("key2"));
    }

    @Test
    void shouldResetRuleCorrectly() {
        rcp.addRuleConfig("key", "defaultValue", "value");
        rcp.resetRuleConfigValue("key");
        assertThat(rcp.getRuleConfig("key").getKey(), is(equalTo("key")));
        assertThat(rcp.getRuleConfig("key").getDefaultValue(), is(equalTo("defaultValue")));
        assertThat(rcp.getRuleConfig("key").getValue(), is(equalTo("defaultValue")));
        assertThat(configuration.getString("key"), is(equalTo("defaultValue")));
    }

    @Test
    void shouldResetAllRulesCorrectly() {
        rcp.addRuleConfig("key1", "defaultValue1", "value1");
        rcp.addRuleConfig("key2", "defaultValue2", "value2");
        rcp.resetAllRuleConfigValues();

        assertThat(rcp.getRuleConfig("key1").getKey(), is(equalTo("key1")));
        assertThat(rcp.getRuleConfig("key1").getDefaultValue(), is(equalTo("defaultValue1")));
        assertThat(rcp.getRuleConfig("key1").getValue(), is(equalTo("defaultValue1")));
        assertThat(rcp.getRuleConfig("key2").getKey(), is(equalTo("key2")));
        assertThat(rcp.getRuleConfig("key2").getDefaultValue(), is(equalTo("defaultValue2")));
        assertThat(rcp.getRuleConfig("key2").getValue(), is(equalTo("defaultValue2")));
        assertThat(configuration.getString("key1"), is(equalTo("defaultValue1")));
        assertThat(configuration.getString("key2"), is(equalTo("defaultValue2")));
    }
}
