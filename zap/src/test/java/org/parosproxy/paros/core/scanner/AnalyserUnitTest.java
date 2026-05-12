package org.parosproxy.paros.core.scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.regex.Pattern;
import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AnalyserUnitTest {

    @Test
    void shouldNotFailToCreatePathRegexWithReservedCharsInQuery() throws Exception {

        URI uri = new URI("http:

        String regex = Analyser.getPathRegex(uri);

        assertDoesNotThrow(() -> Pattern.compile(regex));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "https:
                "https:
                "http:
                "http:
            })
    void shouldReturnCompileableRegexString(String url) throws Exception {

        URI uri = new URI(url, true);

        String regex = Analyser.getPathRegex(uri);

        assertDoesNotThrow(() -> Pattern.compile(regex));
    }
}
