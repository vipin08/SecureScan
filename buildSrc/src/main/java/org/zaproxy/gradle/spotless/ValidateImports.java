package org.zaproxy.gradle.spotless;

import com.diffplug.spotless.FormatterFunc;
import java.util.Map;
import java.util.Objects;

public class ValidateImports implements FormatterFunc {

    private final Map<String, String> invalidImports;

    public ValidateImports(Map<String, String> invalidImports) {
        this.invalidImports = Objects.requireNonNull(invalidImports);
    }

    @Override
    public String apply(String input) throws Exception {
        for (var entry : invalidImports.entrySet()) {
            if (input.contains(entry.getKey())) {
                throw new InvalidImportException(entry.getValue());
            }
        }
        return input;
    }

    private static final class InvalidImportException extends AssertionError {

        private static final long serialVersionUID = 1L;

        InvalidImportException(String message) {
            super(message);
        }

        @Override
        public synchronized Throwable fillInStackTrace() {
            return this;
        }
    }
}
