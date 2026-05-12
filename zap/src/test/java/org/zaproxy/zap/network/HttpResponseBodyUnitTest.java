package org.zaproxy.zap.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class HttpResponseBodyUnitTest extends HttpBodyTestUtils {

    private static final byte[] BODY_1_BYTES_UTF_16 =
            BODY_1_STRING.getBytes(StandardCharsets.UTF_16);

    @Test
    void shouldCreateBodyWithNullByteArray() {

        HttpResponseBody httpBody = new HttpResponseBody((byte[]) null);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithByteArray() {

        HttpResponseBody httpBody = new HttpResponseBody(BODY_1_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldCreateBodyWithNullString() {

        HttpResponseBody httpBody = new HttpResponseBody((String) null);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithStringUsingDefaultCharset() {

        HttpResponseBody httpBody = new HttpResponseBody(BODY_1_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldCreateBodyWithStringDeterminingItsCharset() {

        HttpResponseBody httpBody = new HttpResponseBody(BODY_1_STRING);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_UTF_8)));
    }

    @Test
    void shouldCreateBodyWithInitialCapacity() {

        int initialCapacity = 1024;
        HttpResponseBody httpBody = new HttpResponseBody(initialCapacity);

        assertThat(httpBody.length(), is(equalTo(initialCapacity)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(initialCapacity)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithZeroLengthIfInitialCapacityIsNegative() {

        HttpResponseBody httpBody = new HttpResponseBody(-1);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldLimitInitialCapacityTo128kBytes() {

        HttpResponseBody httpBody = new HttpResponseBody(500000);

        assertThat(httpBody.length(), is(equalTo(LIMIT_INITIAL_CAPACITY)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(LIMIT_INITIAL_CAPACITY)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldHaveEmptyStringRepresentationByDefault() {

        HttpResponseBody httpBody = new HttpResponseBody();

        String stringRepresentation = httpBody.toString();

        assertThat(stringRepresentation, is(equalTo("")));
    }

    @Test
    void shouldProduceStringRepresentationWithCharsetSet() {

        HttpResponseBody httpBody = new HttpResponseBody(BODY_1_BYTES_UTF_8);
        httpBody.setCharset(UTF_8_NAME);

        String stringRepresentation = httpBody.toString();

        assertThat(stringRepresentation, is(equalTo(BODY_1_STRING_UTF_8)));
    }

    @Test
    void shouldHaveIso8859CharsetByDefault() {

        HttpResponseBody httpBody = new HttpResponseBody();

        String charset = httpBody.getCharset();

        assertThat(charset, is(equalTo(DEFAULT_CHARSET_NAME)));
    }

    @Test
    void shouldDefaultToIso8859CharsetIfCharsetOfContentsIsNotSetNorDefined() {

        HttpResponseBody httpBody = new HttpResponseBody(BODY_1_BYTES_UTF_16);

        String stringRepresentation = httpBody.toString();

        assertThat(httpBody.getCharset(), is(equalTo(DEFAULT_CHARSET_NAME)));
        assertThat(stringRepresentation, is(startsWith("þÿ"))); 
    }

    @Test
    void shouldDefaultToUft8CharsetIfCharsetOfContentsIsNotSetNorDefinedButMatchUtf8() {

        HttpResponseBody httpBody = new HttpResponseBody(BODY_1_BYTES_UTF_8);

        String stringRepresentation = httpBody.toString();

        assertThat(httpBody.getCharset(), is(equalTo(UTF_8_NAME)));
        assertThat(stringRepresentation, is(equalTo(BODY_1_STRING_UTF_8)));
    }

    @Test
    void shouldDefaultToIso8859CharsetIfCharsetOfTheContentsIsDefinedButUnsupported() {

        String contents = "<meta  charset='UnsupportedCharset-12345' />";
        HttpResponseBody httpBody = new HttpResponseBody(contents);

        String stringRepresentation = httpBody.toString();

        assertThat(httpBody.getCharset(), is(equalTo(DEFAULT_CHARSET_NAME)));
        assertThat(stringRepresentation, is(equalTo(contents)));
    }

    @Test
    void shouldUseCharsetOfTheContentsIfDefinedAndSupported() {

        String contents = "<meta  charset='UTF-8' />";
        HttpResponseBody httpBody = new HttpResponseBody(contents);

        String stringRepresentation = httpBody.toString();

        assertThat(httpBody.getCharset(), is(equalTo(UTF_8_NAME)));
        assertThat(stringRepresentation, is(equalTo(contents)));
    }
}
