package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ContentMatcherUnitTest {

    @Test
    void shouldCreateContentMatcherFromFile() throws Exception {

        String file = "content-matcher-patterns.xml";

        ContentMatcher matcher = ContentMatcher.getInstance(file);

        assertThat(patternsOf(matcher), contains("Regex 1", "Regex 2"));
        assertThat(stringsOf(matcher), contains("String 1", "String 2"));
    }

    private static List<String> patternsOf(ContentMatcher matcher) {
        return matcher.getPatterns().stream().map(Pattern::pattern).collect(Collectors.toList());
    }

    private static List<String> stringsOf(ContentMatcher matcher) {
        return matcher.getStrings().stream()
                .map(BoyerMooreMatcher::getPattern)
                .collect(Collectors.toList());
    }
}
