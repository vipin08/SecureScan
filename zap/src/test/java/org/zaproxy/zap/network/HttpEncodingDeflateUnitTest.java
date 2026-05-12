package org.zaproxy.zap.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.DeflaterOutputStream;
import org.junit.jupiter.api.Test;

class HttpEncodingDeflateUnitTest {

    private static final byte[] CONTENT = "Content 123 ABC".getBytes(StandardCharsets.UTF_8);
    private static final byte[] CONTENT_ENCODED = deflate(CONTENT);

    private static final byte[] EMPTY_CONTENT = {};
    private static final byte[] EMPTY_CONTENT_ENCODED = deflate(EMPTY_CONTENT);

    private HttpEncodingDeflate encoding = HttpEncodingDeflate.getSingleton();

    @Test
    void shouldEncodeContent() throws IOException {

        byte[] encodedContent = encoding.encode(CONTENT);

        assertThat(encodedContent, is(equalTo(CONTENT_ENCODED)));
    }

    @Test
    void shouldDecodeContent() throws IOException {

        byte[] decodedContent = encoding.decode(CONTENT_ENCODED);

        assertThat(decodedContent, is(equalTo(CONTENT)));
    }

    @Test
    void shouldEncodeEmptyContent() throws IOException {

        byte[] encodedContent = encoding.encode(EMPTY_CONTENT);

        assertThat(encodedContent, is(equalTo(EMPTY_CONTENT_ENCODED)));
    }

    @Test
    void shouldDecodeEmptyContent() throws IOException {

        byte[] decodedContent = encoding.decode(EMPTY_CONTENT_ENCODED);

        assertThat(decodedContent, is(equalTo(EMPTY_CONTENT)));
    }

    @Test
    void shouldSkipDecodePlainEmptyContent() throws IOException {

        byte[] decodedContent = encoding.decode(EMPTY_CONTENT);

        assertThat(decodedContent, is(equalTo(EMPTY_CONTENT)));
    }

    @Test
    void shouldThrowExceptionWhenDecodingIfNotProperlyEncoded() {

        byte[] invalidContent = new byte[] {'I', 'n', 'v', 'a', 'l', 'i', 'd'};

        assertThrows(IOException.class, () -> encoding.decode(invalidContent));
    }

    private static byte[] deflate(byte[] value) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (OutputStream os = new DeflaterOutputStream(baos)) {
            os.write(value);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return baos.toByteArray();
    }
}
