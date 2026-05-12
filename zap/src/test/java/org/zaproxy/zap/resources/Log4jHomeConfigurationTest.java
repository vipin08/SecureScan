package org.zaproxy.zap.resources;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.net.URI;
import java.util.Map;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class Log4jHomeConfigurationTest {

    private static Configuration configuration;

    @BeforeAll
    static void setup() throws Exception {
        URI uri = Log4jHomeConfigurationTest.class.getResource("log4j2-home.properties").toURI();
        configuration =
                ConfigurationFactory.getInstance()
                        .getConfiguration(null, ConfigurationSource.fromUri(uri));
        configuration.start();
    }

    @AfterAll
    static void cleanup() {
        if (configuration != null) {
            configuration.stop();
        }
    }

    @Test
    void shouldHaveExpectedName() {

        String name = configuration.getName();

        assertThat(name, is(equalTo("ZAP Home Config")));
    }

    @Test
    void shouldHaveRootLevelSetToInfo() {

        Level level = configuration.getRootLogger().getLevel();

        assertThat(level, is(equalTo(Level.INFO)));
    }

    @Test
    void shouldHaveAppendersInRootLevel() {

        Map<String, Appender> appenders = configuration.getRootLogger().getAppenders();

        assertThat(appenders.values(), hasSize(2));
        assertThat(appenders.get("stdout"), is(notNullValue()));
        assertThat(appenders.get("RollingFile"), is(notNullValue()));
    }

    @Test
    void shouldHaveParosPackageSetToInfo() {

        LoggerConfig loggerConfig = configuration.getLoggerConfig("org.parosproxy.paros");

        assertThat(loggerConfig, is(notNullValue()));
        assertThat(loggerConfig.getLevel(), is(equalTo(Level.INFO)));
    }

    @Test
    void shouldHaveZapPackageSetToInfo() {

        LoggerConfig loggerConfig = configuration.getLoggerConfig("org.zaproxy.zap");

        assertThat(loggerConfig, is(notNullValue()));
        assertThat(loggerConfig.getLevel(), is(equalTo(Level.INFO)));
    }

    @Test
    void shouldHaveCommonsHttpClientPackageSetToError() {

        LoggerConfig loggerConfig = configuration.getLoggerConfig("org.apache.commons.httpclient");

        assertThat(loggerConfig, is(notNullValue()));
        assertThat(loggerConfig.getLevel(), is(equalTo(Level.ERROR)));
    }

    @Test
    void shouldHaveJerichoSetToOff() {

        LoggerConfig loggerConfig = configuration.getLoggerConfig("net.htmlparser.jericho");

        assertThat(loggerConfig, is(notNullValue()));
        assertThat(loggerConfig.getLevel(), is(equalTo(Level.OFF)));
    }
}
