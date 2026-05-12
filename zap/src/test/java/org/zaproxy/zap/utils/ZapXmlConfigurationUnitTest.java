package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.commons.configuration.ConfigurationException;
import org.junit.jupiter.api.Test;

class ZapXmlConfigurationUnitTest {

    private static final String INDENTED_XML =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n"
                    + "<a>\n"
                    + "    <b>1</b>\n"
                    + "    <c/>\n"
                    + "    <d>\n"
                    + "        <e/>\n"
                    + "        <f>2</f>\n"
                    + "    </d>\n"
                    + "</a>\n";

    @Test
    void shouldBeInstantiatedWithDelimeterParsingDisabledAndSetNullChar() {

        ZapXmlConfiguration config = new ZapXmlConfiguration();

        boolean isParsingDisabled = config.isDelimiterParsingDisabled();
        char delimChar = config.getListDelimiter();

        assertThat(isParsingDisabled, is(equalTo(true)));
        assertThat(delimChar, is(equalTo('\0')));
    }

    @Test
    void shouldSetVariousPropertiesAsExpected()
            throws ConfigurationException, UnsupportedEncodingException {

        ZapXmlConfiguration config = new ZapXmlConfiguration();
        String aString = "Some string 🙂.";
        String bString = "";
        String cString = null;
        int aInt = 120;
        boolean aBoolean = true;

        config.setProperty("aString", aString);
        config.setProperty("bString", bString);
        config.setProperty("cString", cString);
        config.setProperty("aInt", aInt);
        config.setProperty("aBoolean", aBoolean);

        List<Object> aStringList = config.getList("aString");
        assertThat(aStringList.size(), is(equalTo(1)));
        assertThat(aStringList.get(0), is(equalTo(aString)));

        List<Object> bStringList = config.getList("bString");
        assertThat(bStringList.size(), is(equalTo(1)));
        assertThat(bStringList.get(0), is(equalTo(bString)));

        List<Object> cStringList = config.getList("cString");
        assertThat(cStringList.size(), is(equalTo(0)));

        List<Object> aIntList = config.getList("aInt");
        int aActualInt = config.getInt("aInt");
        assertThat(aIntList.size(), is(equalTo(1)));

        assertThat(aIntList.get(0), is(equalTo("120")));
        assertThat(aActualInt, is(equalTo(120)));

        List<Object> aBooleanList = config.getList("aBoolean");
        boolean aActualBoolean = config.getBoolean("aBoolean");
        assertThat(aBooleanList.size(), is(equalTo(1)));

        assertThat(aBooleanList.get(0), is(equalTo("true")));
        assertThat(aActualBoolean, is(equalTo(true)));
    }

    @Test
    void shouldSetListOfPropertiesAsExpected() {

        ZapXmlConfiguration config = new ZapXmlConfiguration();
        String aString = "Some string 🙂.{2,2}";
        String bString = "Some other string";
        List<String> aList = List.of(aString, bString);

        config.setProperty("aList", aList);

        List<Object> readList = config.getList("aList");
        assertThat(readList.size(), is(equalTo(2)));
        assertThat(readList.get(0), is(equalTo(aString)));
    }

    @Test
    void shouldSetListOfNonPrimitivesAsExpected() throws IOException, ConfigurationException {

        ZapXmlConfiguration config = new ZapXmlConfiguration();
        CustomObject coOne = new CustomObject("coOne");
        String stringTwo = "foo,bar";
        CustomObject coTwo = new CustomObject(stringTwo);
        List<CustomObject> customObjects = List.of(coOne, coTwo);

        config.setProperty("customObjects", customObjects);

        List<Object> readList = config.getList("customObjects");
        assertThat(readList.size(), is(equalTo(2)));
        assertThat(((CustomObject) readList.get(1)).getValue(), is(equalTo(stringTwo)));
    }

    @Test
    void shouldSaveNewConfigurationIndented() throws Exception {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ZapXmlConfiguration conf = new ZapXmlConfiguration();
        conf.setRootElementName("a");
        conf.setProperty("b", "1");
        conf.setProperty("c", "");
        conf.setProperty("d.e", "");
        conf.setProperty("d.f", "2");

        conf.save(outputStream);

        assertThat(contents(outputStream), is(equalTo(INDENTED_XML)));
    }

    @Test
    void shouldSaveLoadedConfigurationIndented() throws Exception {

        ByteArrayInputStream inputStream =
                new ByteArrayInputStream(INDENTED_XML.getBytes(StandardCharsets.UTF_8));
        ZapXmlConfiguration conf = new ZapXmlConfiguration(inputStream);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        conf.save(outputStream);

        assertThat(contents(outputStream), is(equalTo(INDENTED_XML)));
    }

    private static String contents(ByteArrayOutputStream outputStream)
            throws UnsupportedEncodingException {
        return outputStream
                .toString(StandardCharsets.UTF_8.name())
                .replaceAll(System.lineSeparator(), "\n");
    }

    private static class CustomObject {
        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return value;
        }
    }
}
