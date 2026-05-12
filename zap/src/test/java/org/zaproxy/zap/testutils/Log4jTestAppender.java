package org.zaproxy.zap.testutils;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

public class Log4jTestAppender extends AbstractAppender {

    private final List<AppendedLogEvent> logEvents;

    public Log4jTestAppender() {
        super("ZAP-TestAppender", null, null, false, new Property[0]);

        logEvents = new ArrayList<>();
        start();
    }

    @Override
    public void append(LogEvent event) {
        logEvents.add(
                new AppendedLogEvent(
                        event.getLevel(),
                        event.getMessage().getFormattedMessage(),
                        event.getThrown()));
    }

    public List<AppendedLogEvent> getLogEvents() {
        return logEvents;
    }

    public static class AppendedLogEvent {
        private final Level level;
        private final String message;
        private final Throwable exception;

        private AppendedLogEvent(Level level, String message, Throwable exception) {
            this.level = level;
            this.message = message;
            this.exception = exception;
        }

        public Level getLevel() {
            return level;
        }

        public String getMessage() {
            return message;
        }

        public Throwable getException() {
            return exception;
        }
    }
}
