package org.zaproxy.zap;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.nio.file.Files;
import java.util.stream.Stream;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ZapBootstrapUnitTest {

    private static Configuration configuration;

    @BeforeEach
    void setup() throws Exception {
        System.setProperty("zap.user.log", Files.createTempDirectory("zap-log").toString());
        Configurator.reconfigure(
                getClass()
                        .getResource("/org/zaproxy/zap/resources/log4j2-home.properties")
                        .toURI());
        configuration = LoggerContext.getContext().getConfiguration();
    }

    @AfterEach
    void cleanupEach() {
        if (configuration != null) {
            configuration.stop();
        }
    }

    @AfterAll
    static void cleanupAll() throws Exception {
        Configurator.reconfigure(
                ZapBootstrapUnitTest.class.getResource("/log4j2-test.properties").toURI());
    }

    static Stream<Level> levelProvider() {
        return Stream.of(Level.DEBUG, Level.ERROR, Level.WARN, Level.INFO);
    }

    @ParameterizedTest
    @MethodSource("levelProvider")
    void shouldSetLogLevel(Level level) {

        ZapBootstrap.setLogLevel(level);

        assertLevel(getParosLoggerConfig(), level);
        assertLevel(getZapLoggerConfig(), level);
    }

    @Test
    void shouldNotSetNullLevel() {

        configuration.getRootLogger().setLevel(Level.DEBUG);

        ZapBootstrap.setLogLevel(null);

        assertLevel(getParosLoggerConfig(), Level.INFO);
        assertLevel(getZapLoggerConfig(), Level.INFO);
    }

    private static LoggerConfig getZapLoggerConfig() {
        return configuration.getLoggerConfig("org.zaproxy");
    }

    private static LoggerConfig getParosLoggerConfig() {
        return configuration.getLoggerConfig("org.parosproxy.paros");
    }

    private static void assertLevel(LoggerConfig loggerConfig, Level level) {
        assertThat(loggerConfig, is(notNullValue()));
        assertThat(loggerConfig.getLevel(), is(equalTo(level)));
    }
}
