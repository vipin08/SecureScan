package org.zaproxy.zap.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

class StandardParameterParserUnitTest {

    private StandardParameterParser spp;

    @BeforeEach
    void setUp() throws Exception {
        spp = new StandardParameterParser();
    }

    @Test
    void defaultValues() {
        assertEquals(spp.getDefaultKeyValuePairSeparator(), "&");
        assertEquals(spp.getDefaultKeyValueSeparator(), "=");
    }

    @Test
    void defaultParser() {
        assertEquals(spp.getKeyValuePairSeparators(), "&");
        assertEquals(spp.getKeyValueSeparators(), "=");
        assertEquals(spp.getStructuralParameters().size(), 0);

        @SuppressWarnings("deprecation")
        Map<String, String> res = spp.parse("a=b&b=c&d=f");
        assertEquals(res.size(), 3);
        assertEquals(res.get("a"), "b");
        assertEquals(res.get("b"), "c");
        assertEquals(res.get("d"), "f");

        List<NameValuePair> res2 = spp.parseParameters("a=b&b=c&d=f&d=g");
        assertEquals(res2.size(), 4);
        assertEquals(res2.get(0).getName(), "a");
        assertEquals(res2.get(0).getValue(), "b");
        assertEquals(res2.get(1).getName(), "b");
        assertEquals(res2.get(1).getValue(), "c");
        assertEquals(res2.get(2).getName(), "d");
        assertEquals(res2.get(2).getValue(), "f");
        assertEquals(res2.get(3).getName(), "d");
        assertEquals(res2.get(3).getValue(), "g");
    }

    @Test
    void shouldReturnEmptyListWhenParsingNullString() {

        List<NameValuePair> parameters = spp.parseParameters(null);

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldReturnEmptyNameValuePairWhenParsingEmptyString() {

        List<NameValuePair> parameters = spp.parseParameters("");

        assertThat(parameters, hasSize(1));
        assertThat(parameters.get(0).getName(), is(equalTo("")));
        assertThat(parameters.get(0).getValue(), is(equalTo("")));
    }

    @Test
    void shouldKeepOriginalNameIfMalformedWhenParsing() {

        List<NameValuePair> parameters = spp.parseParameters("%x=1&b=2");

        assertThat(parameters, hasSize(2));
        assertThat(parameters.get(0).getName(), is(equalTo("%x")));
        assertThat(parameters.get(0).getValue(), is(equalTo("1")));
        assertThat(parameters.get(1).getName(), is(equalTo("b")));
        assertThat(parameters.get(1).getValue(), is(equalTo("2")));
    }

    @Test
    void shouldKeepOriginalValueIfMalformedWhenParsing() {

        List<NameValuePair> parameters = spp.parseParameters("a=%x&b=2");

        assertThat(parameters, hasSize(2));
        assertThat(parameters.get(0).getName(), is(equalTo("a")));
        assertThat(parameters.get(0).getValue(), is(equalTo("%x")));
        assertThat(parameters.get(1).getName(), is(equalTo("b")));
        assertThat(parameters.get(1).getValue(), is(equalTo("2")));
    }

    @Test
    void shouldParseParametersKeepingEmptyValueWhenAbsent() {

        List<NameValuePair> parameters = spp.parseParameters("a&b");

        assertThat(parameters, hasSize(2));
        assertThat(parameters.get(0).getName(), is(equalTo("a")));
        assertThat(parameters.get(0).getValue(), is(equalTo("")));
        assertThat(parameters.get(1).getName(), is(equalTo("b")));
        assertThat(parameters.get(1).getValue(), is(equalTo("")));
    }

    @Test
    void shouldReturnEmptyListWhenRawParsingNullString() {

        List<NameValuePair> parameters = spp.parseRawParameters(null);

        assertThat(parameters, is(empty()));
    }

    @Test
    void shouldReturnEmptyNameAndNullValueWhenRawParsingEmptyString() {

        List<NameValuePair> parameters = spp.parseRawParameters("");

        assertThat(parameters, hasSize(1));
        assertThat(parameters.get(0).getName(), is(equalTo("")));
        assertThat(parameters.get(0).getValue(), is(nullValue()));
    }

    @Test
    void shouldNotDecodeNameNorValueWhenRawParsing() {

        List<NameValuePair> parameters = spp.parseRawParameters("%x=1&b%25=%20");

        assertThat(parameters, hasSize(2));
        assertThat(parameters.get(0).getName(), is(equalTo("%x")));
        assertThat(parameters.get(0).getValue(), is(equalTo("1")));
        assertThat(parameters.get(1).getName(), is(equalTo("b%25")));
        assertThat(parameters.get(1).getValue(), is(equalTo("%20")));
    }

    @Test
    void shouldHaveEmptyNamesForMissingNamesWhenRawParsing() {

        List<NameValuePair> parameters = spp.parseRawParameters("=1&=2");

        assertThat(parameters, hasSize(2));
        assertThat(parameters.get(0).getName(), is(equalTo("")));
        assertThat(parameters.get(0).getValue(), is(equalTo("1")));
        assertThat(parameters.get(1).getName(), is(equalTo("")));
        assertThat(parameters.get(1).getValue(), is(equalTo("2")));
    }

    @Test
    void shouldHaveNullValuesForMissingValuesWhenRawParsing() {

        List<NameValuePair> parameters = spp.parseRawParameters("a&b");

        assertThat(parameters, hasSize(2));
        assertThat(parameters.get(0).getName(), is(equalTo("a")));
        assertThat(parameters.get(0).getValue(), is(nullValue()));
        assertThat(parameters.get(1).getName(), is(equalTo("b")));
        assertThat(parameters.get(1).getValue(), is(nullValue()));
    }

    @Test
    void nonDefaultParser() {
        spp.setKeyValuePairSeparators(";");
        spp.setKeyValueSeparators(":=");
        List<String> sps = new ArrayList<>();
        sps.add("page");
        spp.setStructuralParameters(sps);
        @SuppressWarnings("deprecation")
        Map<String, String> res = spp.parse("a=b&c;b:c");
        List<NameValuePair> res2 = spp.parseParameters("a=b&c;b:c");

        assertEquals(spp.getKeyValuePairSeparators(), ";");
        assertEquals(spp.getKeyValueSeparators(), ":=");
        assertEquals(spp.getStructuralParameters().size(), 1);
        assertEquals(spp.getStructuralParameters().get(0), "page");

        assertEquals(res.size(), 2);
        assertEquals(res.get("a"), "b&c");
        assertEquals(res.get("b"), "c");

        assertEquals(res2.size(), 2);
        assertEquals(res2.get(0).getName(), "a");
        assertEquals(res2.get(0).getValue(), "b&c");
        assertEquals(res2.get(1).getName(), "b");
        assertEquals(res2.get(1).getValue(), "c");
    }

    @Test
    void saveAndLoad() {
        spp.setKeyValuePairSeparators(";");
        spp.setKeyValueSeparators(":=");
        List<String> sps = new ArrayList<>();
        sps.add("page");
        spp.setStructuralParameters(sps);

        StandardParameterParser spp2 = new StandardParameterParser();
        spp2.init(spp.getConfig());

        @SuppressWarnings("deprecation")
        Map<String, String> res = spp2.parse("a=b&c;b:c");
        List<NameValuePair> res2 = spp2.parseParameters("a=b&c;b:c");

        assertEquals(spp2.getKeyValuePairSeparators(), ";");
        assertEquals(spp2.getKeyValueSeparators(), ":=");
        assertEquals(spp2.getStructuralParameters().size(), 1);
        assertEquals(spp2.getStructuralParameters().get(0), "page");

        assertEquals(res.size(), 2);
        assertEquals(res.get("a"), "b&c");
        assertEquals(res.get("b"), "c");
        assertEquals(res2.size(), 2);

        assertEquals(res2.get(0).getName(), "a");
        assertEquals(res2.get(0).getValue(), "b&c");
        assertEquals(res2.get(1).getName(), "b");
        assertEquals(res2.get(1).getValue(), "c");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldInitWithNullAndEmptyConfig(String config) {

        StandardParameterParser parser = new StandardParameterParser("A", "B");
        parser.setStructuralParameters(Arrays.asList("C", "D"));

        parser.init(config);

        assertThat(parser.getKeyValuePairSeparators(), is(equalTo("&")));
        assertThat(parser.getDefaultKeyValuePairSeparator(), is(equalTo("&")));
        assertThat(parser.getKeyValueSeparators(), is(equalTo("=")));
        assertThat(parser.getDefaultKeyValueSeparator(), is(equalTo("=")));
        assertThat(parser.getStructuralParameters(), hasSize(0));
    }

    @Test
    void ancestorPath() throws Exception {

        assertEquals(
                "", spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path",
                spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path/to",
                spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path/to/element",
                spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path",
                spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path",
                spp.getAncestorPath(
                        new URI("http:

        List<String> structuralParameters = new ArrayList<>();
        structuralParameters.add("page");
        structuralParameters.add("type");
        spp.setStructuralParameters(structuralParameters);
        assertEquals(
                "/path?page=12",
                spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path?page=12&type=1",
                spp.getAncestorPath(
                        new URI("http:

        Context context = new Context(null, 0);
        Pattern p = Pattern.compile("http:
        StructuralNodeModifier ddn =
                new StructuralNodeModifier(StructuralNodeModifier.Type.DataDrivenNode, p, "DDN");
        context.addDataDrivenNodes(ddn);
        spp.setContext(context);
        assertEquals(
                "/path/to/(.+?)",
                spp.getAncestorPath(new URI("http:
        assertEquals(
                "/path/to/(.+?)/aa",
                spp.getAncestorPath(new URI("http:
    }
}
