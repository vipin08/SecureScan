package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

class XMLStringUtilUnitTest {

    @Test
    void shouldNotEscapeXmlWithoutControlCharacters() {

        String xml = "ABCDEF";

        String result = XMLStringUtil.escapeControlChrs(xml);

        assertThat(result, is(xml));
    }

    @Test
    void shouldNotRemoveAnythingFromXmlWithoutControlCharacters() {

        String xml = "ABCDEF";

        String result = XMLStringUtil.removeControlChrs(xml);

        assertThat(result, is(xml));
    }

    @Test
    void shouldEscapeControlCharacters() {

        String xml = "A\u0000B\u0001C\u0010D\uFFFEE\uFFFFF";

        String result = XMLStringUtil.escapeControlChrs(xml);

        assertThat(result, is("A\\x0000B\\x0001C\\x0010D\\xfffeE\\xffffF"));
    }

    @Test
    void shouldRemoveControlCharacters() {

        String xml = "A\u0000B\u0001C\u0010D\uFFFEE\uFFFFF";

        String result = XMLStringUtil.removeControlChrs(xml);

        assertThat(result, is("ABCDEF"));
    }
}
