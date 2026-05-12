package org.zaproxy.zap.extension.log4j;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Deprecated
@SuppressWarnings("removal")
class ExtensionLog4jUnitTest {

    static class ErrorAppenderUnitTest {

        private Logger logger;
        private List<String> logEvents;

        private org.zaproxy.zap.extension.log4j.ExtensionLog4j.ErrorAppender errorAppender;

        @BeforeEach
        void setup() {
            logEvents = new ArrayList<>();
            errorAppender =
                    new org.zaproxy.zap.extension.log4j.ExtensionLog4j.ErrorAppender(
                            logEvents::add);

            LoggerContext context = LoggerContext.getContext();
            LoggerConfig rootLoggerconfig = context.getConfiguration().getRootLogger();
            rootLoggerconfig
                    .getAppenders()
                    .values()
                    .forEach(context.getRootLogger()::removeAppender);
            rootLoggerconfig.addAppender(errorAppender, null, null);
            rootLoggerconfig.setLevel(Level.ALL);
            context.updateLoggers();

            logger = LogManager.getLogger(ErrorAppenderUnitTest.class);
        }

        @AfterEach
        void cleanup() throws Exception {
            Configurator.reconfigure(getClass().getResource("/log4j2-test.properties").toURI());
        }

        @Test
        void shouldLogError() {

            Level level = Level.ERROR;
            String message = "Log Message";

            logger.log(level, message);

            assertThat(logEvents, hasSize(1));
            assertThat(logEvents.get(0), startsWith(message));
        }

        @ParameterizedTest
        @ValueSource(strings = {"FATAL", "WARN", "INFO", "DEBUG", "TRACE"})
        void shouldIgnoreLogEventsOtherThanError(String levelName) {

            Level level = Level.getLevel(levelName);
            String message = "Log Message";

            logger.log(level, message);

            assertThat(logEvents, hasSize(0));
        }
    }
}
