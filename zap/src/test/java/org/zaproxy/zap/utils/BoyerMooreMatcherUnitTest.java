package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BoyerMooreMatcherUnitTest {

    private static final String CONTENT = "The quick brown fox jumps over the lazy dog.";

    @Test
    void shouldFailToCreateMatcherIfPatternIsNull() {

        String pattern = null;

        assertThrows(NullPointerException.class, () -> new BoyerMooreMatcher(pattern));
    }

    @Test
    void shouldFailToFindInNullContent() {

        BoyerMooreMatcher matcher = new BoyerMooreMatcher("");

        assertThrows(NullPointerException.class, () -> matcher.findInContent(null));
    }

    @Test
    void shouldReturnPatternPassedInConstructor() {

        String pattern = "pattern";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        String retrievedPattern = matcher.getPattern();

        assertThat(retrievedPattern, is(equalTo(pattern)));
    }

    @Test
    void shouldFindPatternAtBeginOfContent() {

        String pattern = "The quick";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent(CONTENT);

        assertThat(idxOccurrence, is(equalTo(0)));
    }

    @Test
    void shouldFindPatternInMiddleOfContent() {

        String pattern = "jumps";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent(CONTENT);

        assertThat(idxOccurrence, is(equalTo(20)));
    }

    @Test
    void shouldFindPatternAtEndOfContent() {

        String pattern = "lazy dog.";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent(CONTENT);

        assertThat(idxOccurrence, is(equalTo(35)));
    }

    @Test
    void shouldFindPatternEqualToContent() {

        String pattern = CONTENT;
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent(CONTENT);

        assertThat(idxOccurrence, is(equalTo(0)));
    }

    @Test
    void shouldReturnIdxOfFirstOccurrenceIfPatternRepeated() {

        String pattern = "e";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent("A e B e C e D");

        assertThat(idxOccurrence, is(equalTo(2)));
    }

    @Test
    void shouldFindEmptyPatternAtIdxZero() {

        String pattern = "";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent(CONTENT);

        assertThat(idxOccurrence, is(equalTo(0)));
    }

    @Test
    void shouldNotFindAnNonexistentPattern() {

        String pattern = "not in content";
        BoyerMooreMatcher matcher = new BoyerMooreMatcher(pattern);

        int idxOccurrence = matcher.findInContent(CONTENT);

        assertThat(idxOccurrence, is(equalTo(-1)));
    }
}
