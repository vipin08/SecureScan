package org.parosproxy.paros.network;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.network.HttpBodyTestUtils;
import org.zaproxy.zap.network.HttpEncoding;

class HttpBodyUnitTest extends HttpBodyTestUtils {

    @Test
    void shouldHaveZeroLengthByDefault() {

        HttpBody httpBody = new HttpBodyImpl();

        int length = httpBody.length();

        assertThat(length, is(equalTo(0)));
    }

    @Test
    void shouldHaveEmptyByteContentByDefault() {

        HttpBody httpBody = new HttpBodyImpl();

        byte[] content = httpBody.getBytes();

        assertThat(content, is(not(nullValue())));
        assertThat(content.length, is(equalTo(0)));
    }

    @Test
    void shouldHaveEmptyStringRepresentationByDefault() {

        HttpBody httpBody = new HttpBodyImpl();

        String stringRepresentation = httpBody.toString();

        assertThat(stringRepresentation, is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithNullByteArray() {

        HttpBody httpBody = new HttpBodyImpl((byte[]) null);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithByteArray() {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldCreateBodyWithNullString() {

        HttpBody httpBody = new HttpBodyImpl((String) null);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithStringUsingDefaultCharset() {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_STRING);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldCreateBodyWithInitialCapacity() {

        int initialCapacity = 1024;
        HttpBody httpBody = new HttpBodyImpl(initialCapacity);

        assertThat(httpBody.length(), is(equalTo(initialCapacity)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(initialCapacity)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldCreateBodyWithZeroLengthIfInitialCapacityIsNegative() {

        HttpBody httpBody = new HttpBodyImpl(-1);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldLimitInitialCapacityTo128kBytes() {

        HttpBody httpBody = new HttpBodyImpl(500000);

        assertThat(httpBody.length(), is(equalTo(LIMIT_INITIAL_CAPACITY)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(LIMIT_INITIAL_CAPACITY)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldDetermineCharsetByDefault() {

        HttpBody httpBody = new HttpBodyImpl();

        boolean determineCharset = httpBody.isDetermineCharset();

        assertThat(determineCharset, is(equalTo(true)));
    }

    @Test
    void shouldSetDetermineCharset() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setDetermineCharset(false);

        assertThat(httpBody.isDetermineCharset(), is(equalTo(false)));
    }

    @Test
    void shouldDetermineCharsetIfSetAndHasNoCharset() {

        HttpBodyImpl httpBody = new HttpBodyImpl();
        httpBody.setDetermineCharset(true);
        httpBody.setCharset(null);

        httpBody.setBody("X Y Z");

        assertThat(httpBody.isDetermineCharsetCalled(), is(equalTo(true)));
    }

    @Test
    void shouldNotDetermineCharsetIfNotSet() {

        HttpBodyImpl httpBody = new HttpBodyImpl();
        httpBody.setDetermineCharset(false);
        httpBody.setCharset(null);

        httpBody.setBody("X Y Z");

        assertThat(httpBody.isDetermineCharsetCalled(), is(equalTo(false)));
    }

    @Test
    void shouldHaveIso8859CharsetByDefault() {

        HttpBody httpBody = new HttpBodyImpl();

        String charset = httpBody.getCharset();

        assertThat(charset, is(equalTo(DEFAULT_CHARSET_NAME)));
    }

    @Test
    void shouldSetValidCharset() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setCharset(UTF_8_NAME);

        assertThat(httpBody.getCharset(), is(equalTo(UTF_8_NAME)));
    }

    @Test
    void shouldResetCharsetWithNullCharset() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setCharset(null);

        assertThat(httpBody.getCharset(), is(equalTo(DEFAULT_CHARSET_NAME)));
    }

    @Test
    void shouldResetCharsetWithEmptyCharset() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setCharset("");

        assertThat(httpBody.getCharset(), is(equalTo(DEFAULT_CHARSET_NAME)));
    }

    @Test
    void shouldIgnoreInvalidCharset() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setCharset("$_NotACharsetName");

        assertThat(httpBody.getCharset(), is(equalTo(UTF_8_NAME)));
    }

    @Test
    void shouldIgnoreUnsupportedCharset() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setCharset("UnsupportedCharset-12345");

        assertThat(httpBody.getCharset(), is(equalTo(UTF_8_NAME)));
    }

    @Test
    void shouldIgnoreAlreadySetCharset() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setCharset(UTF_8_NAME);

        assertThat(httpBody.getCharset(), is(equalTo(UTF_8_NAME)));
    }

    @Test
    void shouldIgnoreNullBytesBodySet() {

        HttpBody httpBody = new HttpBodyImpl("\0");

        httpBody.setBody((byte[]) null);

        assertThat(httpBody.length(), is(equalTo(1)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(new byte[] {0})));
        assertThat(httpBody.getBytes().length, is(equalTo(1)));
        assertThat(httpBody.toString(), is(equalTo("\0")));
    }

    @Test
    void shouldSetContentEncodings() {

        HttpBody httpBody = new HttpBodyImpl();
        List<HttpEncoding> encodings = Arrays.asList(mock(HttpEncoding.class));

        httpBody.setContentEncodings(encodings);

        assertThat(httpBody.getContentEncodings(), is(equalTo(encodings)));
    }

    @Test
    void shouldSetContentEncodingsAndCopyList() {

        HttpBody httpBody = new HttpBodyImpl();
        List<HttpEncoding> encodings = new ArrayList<>();
        encodings.add(mock(HttpEncoding.class));

        httpBody.setContentEncodings(encodings);
        encodings.add(mock(HttpEncoding.class));

        assertThat(httpBody.getContentEncodings(), is(not(equalTo(encodings))));
        assertThat(httpBody.getContentEncodings(), hasSize(1));
    }

    @Test
    void shouldSetContentEncodingsAndNotAllowModificationsToReturnedList() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));

        assertThrows(
                UnsupportedOperationException.class,
                () -> httpBody.getContentEncodings().add(mock(HttpEncoding.class)));
    }

    @Test
    void shouldSetEmptyContentEncodings() {

        HttpBody httpBody = new HttpBodyImpl();
        List<HttpEncoding> encodings = Collections.emptyList();

        httpBody.setContentEncodings(encodings);

        assertThat(httpBody.getContentEncodings(), is(equalTo(encodings)));
    }

    @Test
    void shouldResetContentEncodingErrorsWhenSettingContentEncodings() {

        HttpBody httpBody = new HttpBodyImpl();
        List<HttpEncoding> encodings = Collections.emptyList();

        httpBody.setContentEncodings(encodings);

        assertThat(httpBody.hasContentEncodingErrors(), is(equalTo(false)));
    }

    @Test
    void shouldToStringWithContentEncodingsSet() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        HttpEncoding contentEncoding = mock(HttpEncoding.class);
        String bodyData = "ABC";
        byte[] encodedContent = bytes(bodyData);
        given(contentEncoding.decode(any())).willReturn(encodedContent);

        httpBody.toString(); 
        httpBody.setContentEncodings(asList(contentEncoding));

        assertThat(httpBody.toString(), is(equalTo(bodyData)));
    }

    @Test
    void shouldThrowExceptionWhenSettingNullContentEncodings() {

        HttpBody httpBody = new HttpBodyImpl();
        List<HttpEncoding> encodings = null;

        assertThrows(NullPointerException.class, () -> httpBody.setContentEncodings(encodings));
    }

    @Test
    void shouldThrowExceptionWhenSettingANullContentEncoding() {

        HttpBody httpBody = new HttpBodyImpl();
        List<HttpEncoding> encodings = Arrays.asList(mock(HttpEncoding.class), null);

        assertThrows(NullPointerException.class, () -> httpBody.setContentEncodings(encodings));
    }

    @Test
    void shouldIgnoreNullStringBodySet() {

        HttpBody httpBody = new HttpBodyImpl("\0");

        httpBody.setBody((String) null);

        assertThat(httpBody.length(), is(equalTo(1)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(new byte[] {0})));
        assertThat(httpBody.getBytes().length, is(equalTo(1)));
        assertThat(httpBody.toString(), is(equalTo("\0")));
    }

    @Test
    void shouldSetBytesBodyUsingDefaultCharset() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setBody(BODY_1_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldSetBytesBodyUsingDefaultCharsetAndNotContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        HttpEncoding encoding = mock(HttpEncoding.class);
        httpBody.setContentEncodings(Arrays.asList(encoding));
        given(encoding.decode(BODY_1_BYTES_DEFAULT_CHARSET))
                .willReturn(BODY_1_BYTES_DEFAULT_CHARSET);

        httpBody.setBody(BODY_1_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
        verify(encoding).decode(BODY_1_BYTES_DEFAULT_CHARSET);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldSetStringBodyUsingDefaultCharset() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setBody(BODY_1_STRING);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldSetStringBodyUsingDefaultCharsetAndContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        HttpEncoding encoding = mock(HttpEncoding.class);
        httpBody.setContentEncodings(Arrays.asList(encoding));
        given(encoding.encode(BODY_1_BYTES_DEFAULT_CHARSET))
                .willReturn(BODY_1_BYTES_DEFAULT_CHARSET);

        httpBody.setBody(BODY_1_STRING);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_DEFAULT_CHARSET)));
        verify(encoding).encode(BODY_1_BYTES_DEFAULT_CHARSET);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldSetBytesBodyUsingCharsetSet() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setBody(BODY_1_BYTES_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_UTF_8)));
    }

    @Test
    void shouldSetBytesBodyUsingCharsetSetAndNotContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);
        HttpEncoding encoding = mock(HttpEncoding.class);
        httpBody.setContentEncodings(Arrays.asList(encoding));
        given(encoding.decode(BODY_1_BYTES_UTF_8)).willReturn(BODY_1_BYTES_UTF_8);

        httpBody.setBody(BODY_1_BYTES_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_UTF_8)));
        verify(encoding).decode(BODY_1_BYTES_UTF_8);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldSetStringBodyUsingCharsetSet() {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);

        httpBody.setBody(BODY_1_STRING_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_UTF_8)));
    }

    @Test
    void shouldSetStringBodyUsingCharsetSetAndContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setCharset(UTF_8_NAME);
        HttpEncoding encoding = mock(HttpEncoding.class);
        httpBody.setContentEncodings(Arrays.asList(encoding));
        given(encoding.encode(BODY_1_BYTES_UTF_8)).willReturn(BODY_1_BYTES_UTF_8);

        httpBody.setBody(BODY_1_STRING_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_UTF_8)));
        verify(encoding).encode(BODY_1_BYTES_UTF_8);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldIgnoreNullBytesBodyAppended() {

        HttpBody httpBody = new HttpBodyImpl("\0");

        httpBody.append((byte[]) null);

        assertThat(httpBody.length(), is(equalTo(1)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(new byte[] {0})));
        assertThat(httpBody.getBytes().length, is(equalTo(1)));
        assertThat(httpBody.toString(), is(equalTo("\0")));
    }

    @Test
    void shouldIgnoreNullStringBodyAppended() {

        HttpBody httpBody = new HttpBodyImpl("\0");

        httpBody.append((String) null);

        assertThat(httpBody.length(), is(equalTo(1)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(new byte[] {0})));
        assertThat(httpBody.getBytes().length, is(equalTo(1)));
        assertThat(httpBody.toString(), is(equalTo("\0")));
    }

    @Test
    void shouldAppendBytesBodyUsingDefaultCharset() {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_STRING);

        httpBody.append(BODY_2_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET)));
        assertThat(
                httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldAppendBytesBodyUsingDefaultCharsetAndNotContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_STRING);
        HttpEncoding encoding = mock(HttpEncoding.class);
        httpBody.setContentEncodings(Arrays.asList(encoding));
        given(encoding.decode(BODY_1_AND_2_BYTES_DEFAULT_CHARSET))
                .willReturn(BODY_1_AND_2_BYTES_DEFAULT_CHARSET);

        httpBody.append(BODY_2_BYTES_DEFAULT_CHARSET);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET)));
        assertThat(
                httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_DEFAULT_CHARSET)));
        verify(encoding).decode(BODY_1_AND_2_BYTES_DEFAULT_CHARSET);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldAppendStringBodyUsingDefaultCharset() {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_STRING);

        httpBody.append(BODY_2_STRING);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET)));
        assertThat(
                httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_DEFAULT_CHARSET)));
    }

    @Test
    void shouldAppendStringBodyUsingDefaultCharsetAndContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_STRING);
        HttpEncoding encoding = mock(HttpEncoding.class);
        given(encoding.decode(BODY_1_BYTES_DEFAULT_CHARSET))
                .willReturn(BODY_1_BYTES_DEFAULT_CHARSET);
        given(encoding.encode(BODY_1_AND_2_BYTES_DEFAULT_CHARSET))
                .willReturn(BODY_1_AND_2_BYTES_DEFAULT_CHARSET);
        given(encoding.decode(BODY_1_AND_2_BYTES_DEFAULT_CHARSET))
                .willReturn(BODY_1_AND_2_BYTES_DEFAULT_CHARSET);
        httpBody.setContentEncodings(asList(encoding));

        httpBody.append(BODY_2_STRING);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET)));
        assertThat(
                httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_DEFAULT_CHARSET.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_DEFAULT_CHARSET)));
        verify(encoding).decode(BODY_1_BYTES_DEFAULT_CHARSET);
        verify(encoding).encode(BODY_1_AND_2_BYTES_DEFAULT_CHARSET);
        verify(encoding).decode(BODY_1_AND_2_BYTES_DEFAULT_CHARSET);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldAppendBytesBodyUsingCharsetSet() {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_BYTES_UTF_8);
        httpBody.setCharset(UTF_8_NAME);

        httpBody.append(BODY_2_BYTES_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_UTF_8)));
    }

    @Test
    void shouldAppendBytesBodyUsingCharsetSetAndNotContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_BYTES_UTF_8);
        httpBody.setCharset(UTF_8_NAME);
        HttpEncoding encoding = mock(HttpEncoding.class);
        httpBody.setContentEncodings(asList(encoding));
        given(encoding.decode(BODY_1_AND_2_BYTES_UTF_8)).willReturn(BODY_1_AND_2_BYTES_UTF_8);

        httpBody.append(BODY_2_BYTES_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_UTF_8)));
        verify(encoding).decode(BODY_1_AND_2_BYTES_UTF_8);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldAppendStringBodyUsingCharsetSet() {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_BYTES_UTF_8);
        httpBody.setCharset(UTF_8_NAME);

        httpBody.append(BODY_2_STRING_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_UTF_8)));
    }

    @Test
    void shouldAppendStringBodyUsingCharsetSetAndContentEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl(BODY_1_BYTES_UTF_8);
        httpBody.setCharset(UTF_8_NAME);
        HttpEncoding encoding = mock(HttpEncoding.class);
        given(encoding.decode(BODY_1_BYTES_UTF_8)).willReturn(BODY_1_BYTES_UTF_8);
        given(encoding.encode(BODY_1_AND_2_BYTES_UTF_8)).willReturn(BODY_1_AND_2_BYTES_UTF_8);
        given(encoding.decode(BODY_1_AND_2_BYTES_UTF_8)).willReturn(BODY_1_AND_2_BYTES_UTF_8);
        httpBody.setContentEncodings(Arrays.asList(encoding));

        httpBody.append(BODY_2_STRING_UTF_8);

        assertThat(httpBody.length(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(BODY_1_AND_2_BYTES_UTF_8)));
        assertThat(httpBody.getBytes().length, is(equalTo(BODY_1_AND_2_BYTES_UTF_8.length)));
        assertThat(httpBody.toString(), is(equalTo(BODY_1_AND_2_STRING_UTF_8)));
        verify(encoding).decode(BODY_1_BYTES_UTF_8);
        verify(encoding).encode(BODY_1_AND_2_BYTES_UTF_8);
        verify(encoding).decode(BODY_1_AND_2_BYTES_UTF_8);
        verifyNoMoreInteractions(encoding);
    }

    @Test
    void shouldAppendFullByteArray() {

        byte[] chunk = {0, 1, 2, 3, 4, 5};
        HttpBody httpBody = new HttpBodyImpl();

        httpBody.append(chunk, chunk.length);

        assertThat(httpBody.length(), is(equalTo(chunk.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(chunk)));
        assertThat(httpBody.getBytes().length, is(equalTo(chunk.length)));
        assertThat(httpBody.toString(), is(equalTo("\0\1\2\3\4\5")));
    }

    @Test
    void shouldAppendByteArrayChunk() {

        byte[] bytes = {1, 2, 3, 4, 5};
        int chunkLen = 3;
        byte[] chunk = java.util.Arrays.copyOf(bytes, chunkLen);
        HttpBody httpBody = new HttpBodyImpl();

        httpBody.append(bytes, chunkLen);

        assertThat(httpBody.length(), is(equalTo(chunk.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(chunk)));
        assertThat(httpBody.getBytes().length, is(equalTo(chunk.length)));
        assertThat(httpBody.toString(), is(equalTo("\1\2\3")));
    }

    @Test
    void shouldAppendByteArrayToExistingData() {

        byte[] bytes = {1, 2, 3, 4, 5, 6, 7};
        byte[] chunk = Arrays.copyOfRange(bytes, 3, bytes.length);
        HttpBody httpBody = new HttpBodyImpl(Arrays.copyOf(bytes, bytes.length - chunk.length));

        httpBody.append(chunk, chunk.length);

        assertThat(httpBody.length(), is(equalTo(bytes.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(bytes)));
        assertThat(httpBody.getBytes().length, is(equalTo(bytes.length)));
        assertThat(httpBody.toString(), is(equalTo("\1\2\3\4\5\6\7")));
    }

    @Test
    void shouldAppendByteArrayToBodyWithHigherInitialCapacity() {

        int initialCapacity = 10;
        byte[] chunk = {1, 2, 3, 4, 5};
        HttpBody httpBody = new HttpBodyImpl(initialCapacity);
        byte[] expectedBytes = Arrays.copyOf(chunk, initialCapacity);

        httpBody.append(chunk, chunk.length);

        assertThat(httpBody.length(), is(equalTo(expectedBytes.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(expectedBytes)));
        assertThat(httpBody.getBytes().length, is(equalTo(expectedBytes.length)));
        assertThat(httpBody.toString(), is(equalTo("\1\2\3\4\5")));
    }

    @Test
    void shouldAppendByteArrayToBodyWithLowerInitialCapacity() {

        byte[] chunk = {1, 2, 3, 4, 5};
        HttpBody httpBody = new HttpBodyImpl(3);

        httpBody.append(chunk, chunk.length);

        assertThat(httpBody.length(), is(equalTo(chunk.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(chunk)));
        assertThat(httpBody.getBytes().length, is(equalTo(chunk.length)));
        assertThat(httpBody.toString(), is(equalTo("\1\2\3\4\5")));
    }

    @Test
    void shouldIgnoreAppendOfNullByteArray() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.append(null, 5);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldIgnoreAppendOfByteArrayIfNegativeLength() {

        byte[] chunk = {1, 2, 3, 4, 5};
        HttpBody httpBody = new HttpBodyImpl();

        httpBody.append(chunk, -1);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldApplyCharsetSetToStringRepresentation() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setCharset(UTF_8_NAME);
        httpBody.toString(); 
        httpBody.setBody(BODY_1_BYTES_UTF_8);

        assertThat(httpBody.toString(), is(equalTo(BODY_1_STRING_UTF_8)));
    }

    @Test
    void shouldExpandBodyWithSetLength() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setLength(50);

        assertThat(httpBody.length(), is(equalTo(50)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(50)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldTruncateBodyWithSetLength() {

        byte[] body = {1, 2, 3, 4, 5};
        HttpBody httpBody = new HttpBodyImpl(body);
        byte[] expectedBytes = Arrays.copyOf(body, 3);

        httpBody.setLength(expectedBytes.length);

        assertThat(httpBody.length(), is(equalTo(expectedBytes.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(expectedBytes)));
        assertThat(httpBody.getBytes().length, is(equalTo(expectedBytes.length)));
        assertThat(httpBody.toString(), is(equalTo("\1\2\3")));
    }

    @Test
    void shouldProduceSameStringRepresentationEvenIfBodyIsExpandedWithSetLength() {

        byte[] body = {1, 2, 3, 4, 5};
        HttpBody httpBody = new HttpBodyImpl(body);
        byte[] expectedBytes = concatenate(body, new byte[] {0, 0});

        httpBody.setLength(expectedBytes.length);

        assertThat(httpBody.length(), is(equalTo(expectedBytes.length)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(expectedBytes)));
        assertThat(httpBody.getBytes().length, is(equalTo(expectedBytes.length)));
        assertThat(httpBody.toString(), is(equalTo("\1\2\3\4\5")));
    }

    @Test
    void shouldIgnoreNegativeLengthSet() {

        HttpBody httpBody = new HttpBodyImpl();

        httpBody.setLength(-1);

        assertThat(httpBody.length(), is(equalTo(0)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(0)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldIgnoreSameLengthSet() {

        HttpBody httpBody = new HttpBodyImpl(50);

        httpBody.setLength(50);

        assertThat(httpBody.length(), is(equalTo(50)));
        assertThat(httpBody.getBytes(), is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(allZeroBytes()));
        assertThat(httpBody.getBytes().length, is(equalTo(50)));
        assertThat(httpBody.toString(), is(equalTo("")));
    }

    @Test
    void shouldReturnSameInstanceStringRepresentationOnConsecutiveCalls() {

        String body = " X Y Z ";
        HttpBody httpBody = new HttpBodyImpl(body);

        String string1 = httpBody.toString();
        String string2 = httpBody.toString();

        assertThat(string1, is(equalTo(body)));
        assertThat(string2, is(sameInstance(string2)));
    }

    @Test
    void shouldGetContentDecoded() throws IOException {

        String bodyData = "ABC";
        HttpBody httpBody = new HttpBodyImpl(bodyData);
        HttpEncoding contentEncoding = mock(HttpEncoding.class);
        byte[] decodedContent = bytes(bodyData);
        given(contentEncoding.decode(any())).willReturn(decodedContent);
        httpBody.setContentEncodings(asList(contentEncoding));

        byte[] content = httpBody.getContent();

        assertThat(content, is(sameInstance(decodedContent)));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
    }

    @Test
    void shouldGetSameDecodedContent() throws IOException {

        HttpBody httpBody = new HttpBodyImpl("");
        HttpEncoding contentEncoding = mock(HttpEncoding.class);
        given(contentEncoding.decode(any())).willReturn(bytes("ABC"));
        httpBody.setContentEncodings(asList(contentEncoding));

        byte[] content = httpBody.getContent();
        byte[] otherContent = httpBody.getContent();

        assertThat(content, is(sameInstance(otherContent)));
    }

    @Test
    void shouldGetContentSameAsBytesIfNoContentEncoding() {

        String body = " X Y Z ";
        HttpBody httpBody = new HttpBodyImpl(body);

        byte[] content = httpBody.getContent();

        assertThat(content, is(sameInstance(httpBody.getBytes())));
    }

    @Test
    void shouldSetContentAndEncode() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        HttpEncoding contentEncoding = mock(HttpEncoding.class);
        byte[] encodedContent = bytes("ABC");
        given(contentEncoding.encode(any())).willReturn(encodedContent);
        httpBody.setContentEncodings(asList(contentEncoding));
        String bodyData = "CBA";
        byte[] decodedContent = bytes(bodyData);

        httpBody.setContent(decodedContent);

        assertThat(httpBody.getBytes(), is(equalTo(encodedContent)));
        assertThat(httpBody.getContent(), is(sameInstance(decodedContent)));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
    }

    @Test
    void shouldReturnToStringForContentSet() {

        HttpBody httpBody = new HttpBodyImpl();
        String bodyData = "ABC";
        byte[] content = bytes(bodyData);

        httpBody.toString(); 
        httpBody.setContent(content);

        assertThat(httpBody.getBytes(), is(equalTo(content)));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
    }

    @Test
    void shouldSetContentWithoutEncodingIfNoContentEncoding() {

        HttpBody httpBody = new HttpBodyImpl();
        String bodyData = "ABC";
        byte[] content = bytes(bodyData);

        httpBody.setContent(content);

        assertThat(httpBody.getBytes(), is(equalTo(content)));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
    }

    @Test
    void shouldNotSetContentIfNull() {

        String bodyData = "ABC";
        HttpBody httpBody = new HttpBodyImpl(bodyData);

        httpBody.setContent(null);

        assertThat(httpBody.getBytes(), is(equalTo(bytes(bodyData))));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
    }

    @Test
    void shouldHandleContentEncodingErrorsWhenDecoding() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        HttpEncoding contentEncoding = mock(HttpEncoding.class);
        given(contentEncoding.decode(any())).willThrow(IOException.class);
        httpBody.setContentEncodings(asList(contentEncoding));
        String bodyData = "CBA";
        byte[] bodyBytes = bytes(bodyData);

        httpBody.setBody(bodyBytes);

        assertThat(httpBody.getBytes(), is(equalTo(bodyBytes)));
        assertThat(httpBody.getContent(), is(equalTo(bodyBytes)));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
        assertThat(httpBody.hasContentEncodingErrors(), is(equalTo(true)));
    }

    @Test
    void shouldHandleContentEncodingErrorsWhenEncoding() throws IOException {

        HttpBody httpBody = new HttpBodyImpl();
        HttpEncoding contentEncoding = mock(HttpEncoding.class);
        given(contentEncoding.encode(any())).willThrow(IOException.class);
        httpBody.setContentEncodings(asList(contentEncoding));
        String bodyData = "CBA";
        byte[] bodyBytes = bytes(bodyData);

        httpBody.setBody(bodyData);

        assertThat(httpBody.getBytes(), is(equalTo(bodyBytes)));
        assertThat(httpBody.getContent(), is(equalTo(bodyBytes)));
        assertThat(httpBody.toString(), is(equalTo(bodyData)));
        assertThat(httpBody.hasContentEncodingErrors(), is(equalTo(true)));
    }

    @Test
    void shouldNotBeEqualToNull() {

        HttpBody httpBody = new HttpBodyImpl();

        boolean equals = httpBody.equals(null);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldBeEqualToEqualHttpBody() {

        HttpBody httpBody = new HttpBodyImpl();
        HttpBody otherHttpBody = new HttpBodyImpl();

        assertThat(httpBody, is(equalTo(otherHttpBody)));
    }

    @Test
    void shouldBeEqualToEqualEncodings() {

        List<HttpEncoding> encodings = Arrays.asList(mock(HttpEncoding.class));
        HttpBody httpBody = new HttpBodyImpl();
        httpBody.setContentEncodings(encodings);
        HttpBody otherHttpBody = new HttpBodyImpl();
        otherHttpBody.setContentEncodings(encodings);

        assertThat(httpBody, is(equalTo(otherHttpBody)));
    }

    @Test
    void shouldBeEqualToEqualHttpBodyAndEncodings() {

        List<HttpEncoding> encodings = Arrays.asList(mock(HttpEncoding.class));
        HttpBody httpBody = new HttpBodyImpl("Body");
        httpBody.setContentEncodings(encodings);
        HttpBody otherHttpBody = new HttpBodyImpl("Body");
        otherHttpBody.setContentEncodings(encodings);

        assertThat(httpBody, is(equalTo(otherHttpBody)));
    }

    @Test
    void shouldBeEqualToSameInstance() {

        HttpBody httpBody = new HttpBodyImpl();

        assertThat(httpBody, is(equalTo(httpBody)));
    }

    @Test
    void shouldNotBeEqualToDifferentHttpBody() {

        HttpBody httpBody = new HttpBodyImpl();
        HttpBody otherDifferentHttpBody = new HttpBodyImpl("Different Contents");

        assertThat(httpBody, is(not(equalTo(otherDifferentHttpBody))));
    }

    @Test
    void shouldNotBeEqualToDifferentEncodings() {

        HttpBody httpBody = new HttpBodyImpl("Body");
        httpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));
        HttpBody otherDifferentHttpBody = new HttpBodyImpl("Body");
        otherDifferentHttpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));

        assertThat(httpBody, is(not(equalTo(otherDifferentHttpBody))));
    }

    @Test
    void shouldNotBeEqualToDifferentHttpBodyAndEncodings() {

        HttpBody httpBody = new HttpBodyImpl("Body");
        httpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));
        HttpBody otherDifferentHttpBody = new HttpBodyImpl("Different Contents");
        otherDifferentHttpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));

        assertThat(httpBody, is(not(equalTo(otherDifferentHttpBody))));
    }

    @Test
    void shouldNotBeEqualToDifferentHttpBodyImplementation() {

        HttpBody httpBody = new HttpBodyImpl();
        HttpBody otherHttpBodyImplementation = new HttpBody() {};

        assertThat(httpBody, is(not(equalTo(otherHttpBodyImplementation))));
    }

    @Test
    void shouldProduceSameHashCodeForEqualBody() {

        HttpBody httpBody = new HttpBodyImpl("X A");
        HttpBody otherHttpBody = new HttpBodyImpl("X A");

        assertThat(httpBody.hashCode(), is(equalTo(otherHttpBody.hashCode())));
    }

    @Test
    void shouldProduceSameHashCodeForEqualBodyAndEncodings() {

        List<HttpEncoding> encodings = Arrays.asList(mock(HttpEncoding.class));
        HttpBody httpBody = new HttpBodyImpl("X A");
        httpBody.setContentEncodings(encodings);
        HttpBody otherHttpBody = new HttpBodyImpl("X A");
        otherHttpBody.setContentEncodings(encodings);

        assertThat(httpBody.hashCode(), is(equalTo(otherHttpBody.hashCode())));
    }

    @Test
    void shouldProduceDifferentHashCodeFromDifferentBody() {

        HttpBody httpBody = new HttpBodyImpl("_ X A 1");
        HttpBody otherHttpBody = new HttpBodyImpl("X A 2");

        assertThat(httpBody.hashCode(), is(not(equalTo(otherHttpBody.hashCode()))));
    }

    @Test
    void shouldProduceDifferentHashCodeFromDifferentEncodings() {

        HttpBody httpBody = new HttpBodyImpl("X A");
        httpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));
        HttpBody otherHttpBody = new HttpBodyImpl("X A");
        otherHttpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));

        assertThat(httpBody.hashCode(), is(not(equalTo(otherHttpBody.hashCode()))));
    }

    @Test
    void shouldProduceDifferentHashCodeFromDifferentBodyAndEncodings() {

        HttpBody httpBody = new HttpBodyImpl("_ X A 1");
        httpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));
        HttpBody otherHttpBody = new HttpBodyImpl("X A 2");
        otherHttpBody.setContentEncodings(Arrays.asList(mock(HttpEncoding.class)));

        assertThat(httpBody.hashCode(), is(not(equalTo(otherHttpBody.hashCode()))));
    }

    private static byte[] bytes(String data) {
        return data.getBytes(StandardCharsets.US_ASCII);
    }

    private static class HttpBodyImpl extends HttpBody {

        private boolean determineCharsetCalled;

        HttpBodyImpl() {}

        HttpBodyImpl(int capacity) {
            super(capacity);
        }

        HttpBodyImpl(String data) {
            super(data);
        }

        HttpBodyImpl(byte[] data) {
            super(data);
        }

        @Override
        protected Charset determineCharset(String contents) {
            determineCharsetCalled = true;
            return super.determineCharset(contents);
        }

        boolean isDetermineCharsetCalled() {
            return determineCharsetCalled;
        }
    }
}
