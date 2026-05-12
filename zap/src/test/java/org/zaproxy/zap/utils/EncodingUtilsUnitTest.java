package org.zaproxy.zap.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.Map;
import org.junit.jupiter.api.Test;

class EncodingUtilsUnitTest {

    @Test
    void shouldEncodeEmptyMapToEmptyString() {

        Map<String, String> input = Map.of();

        String result = EncodingUtils.mapToString(input);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldEncodeEmptyMapEntryToEmptyPairString() {

        Map<String, String> input = Map.of("", "");

        String result = EncodingUtils.mapToString(input);

        assertThat(result).isEqualTo(":");
    }

    @Test
    void shouldDecodeEmptyStringToEmptyMap() {

        String input = "";

        Map<String, String> result = EncodingUtils.stringToMap(input);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldDecodeEmptyPairStringToEmptyMapEntry() {

        String input = ":";

        Map<String, String> result = EncodingUtils.stringToMap(input);

        assertThat(result).contains(entry("", ""));
    }
}
