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
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class Log4jBootstrapConfigurationTest {

    private static Configuration configuration;

    @BeforeAll
    static void setup() throws Exception {
        URI uri = Log4jBootstrapConfigurationTest.class.getResource("/log4j2.properties").toURI();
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

        assertThat(name, is(equalTo("ZAP Bootstrap Config")));
    }

    @Test
    void shouldHaveRootLevelSetToError() {

        Level level = configuration.getRootLogger().getLevel();

        assertThat(level, is(equalTo(Level.ERROR)));
    }

    @Test
    void shouldHaveAppenderInRootLevel() {

        Map<String, Appender> appenders = configuration.getRootLogger().getAppenders();

        assertThat(appenders.values(), hasSize(1));
        assertThat(appenders.get("stdout"), is(notNullValue()));
    }
}
