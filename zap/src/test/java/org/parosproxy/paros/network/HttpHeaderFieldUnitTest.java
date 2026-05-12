package org.parosproxy.paros.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HttpHeaderFieldUnitTest {

    private static final String NAME = "name";
    private static final String VALUE = "value";

    static Stream<Arguments> constructorArgsProvider() {
        return Stream.of(
                arguments(NAME, VALUE),
                arguments(NAME, null),
                arguments(null, VALUE),
                arguments(null, null));
    }

    @ParameterizedTest
    @MethodSource("constructorArgsProvider")
    void shouldCreateHttpHeaderField(String name, String value) {

        HttpHeaderField headerField = new HttpHeaderField(name, value);

        assertThat(headerField.getName(), is(equalTo(name)));
        assertThat(headerField.getValue(), is(equalTo(value)));
    }

    static Stream<Arguments> hashCodesProvider() {
        return Stream.of(
                arguments(NAME, VALUE, 216558599),
                arguments(NAME, null, 104585878),
                arguments(null, VALUE, 111973682),
                arguments(null, null, 961));
    }

    @ParameterizedTest
    @MethodSource("hashCodesProvider")
    void shouldProduceConsistentHashCodes(String name, String value, int expectedHashCode) {

        HttpHeaderField headerField = new HttpHeaderField(name, value);

        int hashCode = headerField.hashCode();

        assertThat(hashCode, is(equalTo(expectedHashCode)));
    }

    @Test
    void shouldBeEqualToItself() {

        HttpHeaderField headerField = new HttpHeaderField(NAME, VALUE);

        boolean equals = headerField.equals(headerField);

        assertThat(equals, is(equalTo(true)));
    }

    @ParameterizedTest
    @MethodSource("constructorArgsProvider")
    void shouldBeEqualToDifferentHttpHeaderFieldWithSameContents(String name, String value) {

        HttpHeaderField headerField = new HttpHeaderField(name, value);
        HttpHeaderField otherEqualHttpHeaderField = new HttpHeaderField(name, value);

        boolean equals = headerField.equals(otherEqualHttpHeaderField);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEqualToNull() {

        HttpHeaderField headerField = new HttpHeaderField(NAME, VALUE);

        boolean equals = headerField.equals(null);

        assertThat(equals, is(equalTo(false)));
    }

    static Stream<Arguments> differencesProvider() {
        return Stream.of(
                arguments(NAME, VALUE, "OtherName", VALUE),
                arguments(null, VALUE, NAME, VALUE),
                arguments(NAME, VALUE, NAME, "OtherValue"),
                arguments(NAME, null, NAME, VALUE));
    }

    @ParameterizedTest
    @MethodSource("differencesProvider")
    void shouldNotBeEqualToHttpHeaderFieldWithDifferentContents(
            String name, String value, String otherName, String otherValue) {

        HttpHeaderField headerField = new HttpHeaderField(name, value);
        HttpHeaderField otherHttpHeaderField = new HttpHeaderField(otherName, otherValue);

        boolean equals = headerField.equals(otherHttpHeaderField);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldBeEqualToExtendedHttpHeaderField() {

        HttpHeaderField headerField = new HttpHeaderField(NAME, VALUE);
        HttpHeaderField otherHttpHeaderField = new HttpHeaderField(NAME, VALUE) {

                };

        boolean equals = headerField.equals(otherHttpHeaderField);

        assertThat(equals, is(equalTo(true)));
    }

    static Stream<Arguments> stringsProvider() {
        return Stream.of(
                arguments(NAME, VALUE, "[Name=" + NAME + ", Value=" + VALUE + "]"),
                arguments(NAME, null, "[Name=" + NAME + "]"),
                arguments(null, VALUE, "[Value=" + VALUE + "]"),
                arguments(null, null, "[]"));
    }

    @ParameterizedTest
    @MethodSource("stringsProvider")
    void shouldProduceConsistentStringRepresentations(
            String name, String value, String expectedString) {

        HttpHeaderField headerField = new HttpHeaderField(name, value);

        String toString = headerField.toString();

        assertThat(toString, is(equalTo(expectedString)));
    }
}
