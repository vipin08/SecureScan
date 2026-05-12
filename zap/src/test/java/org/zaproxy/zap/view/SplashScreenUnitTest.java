package org.zaproxy.zap.view;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;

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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.zaproxy.zap.view.SplashScreen.SplashScreenAppender;

class SplashScreenUnitTest {

    static class SplashScreenAppenderUnitTest {

        private Logger logger;
        private List<String> logEvents;

        private SplashScreenAppender splashScreenAppender;

        @BeforeEach
        void setup() {
            logEvents = new ArrayList<>();
            splashScreenAppender = new SplashScreenAppender(logEvents::add);

            LoggerContext context = LoggerContext.getContext();
            LoggerConfig rootLoggerconfig = context.getConfiguration().getRootLogger();
            rootLoggerconfig
                    .getAppenders()
                    .values()
                    .forEach(context.getRootLogger()::removeAppender);
            rootLoggerconfig.addAppender(splashScreenAppender, null, null);
            rootLoggerconfig.setLevel(Level.ALL);
            context.updateLoggers();

            logger = LogManager.getLogger(SplashScreenAppenderUnitTest.class);
        }

        @AfterEach
        void cleanup() throws Exception {
            Configurator.reconfigure(getClass().getResource("/log4j2-test.properties").toURI());
        }

        @ParameterizedTest
        @ValueSource(strings = {"ERROR", "INFO"})
        void shouldLogInfoAndError(String levelName) {

            Level level = Level.getLevel(levelName);
            String message = "Log Message";

            logger.log(level, message);

            assertThat(logEvents, hasSize(1));
            assertThat(logEvents.get(0), containsString(levelName + ": " + message));
        }

        @ParameterizedTest
        @ValueSource(strings = {"FATAL", "WARN", "DEBUG", "TRACE"})
        void shouldIgnoreLogEventsOtherThanInfoAndError(String levelName) {

            Level level = Level.getLevel(levelName);
            String message = "Log Message";

            logger.log(level, message);

            assertThat(logEvents, hasSize(0));
        }
    }
}
