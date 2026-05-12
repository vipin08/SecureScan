package org.parosproxy.paros.network;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.zaproxy.zap.network.HttpEncoding;

public abstract class HttpBody {

    private static final Logger LOGGER = LogManager.getLogger(HttpBody.class);

    public static final String DEFAULT_CHARSET = StandardCharsets.ISO_8859_1.name();

    public static final int LIMIT_INITIAL_CAPACITY = 128000;

    private byte[] body;
    private int pos;
    private byte[] bodyDecoded;
    private String cachedString;
    private Charset charset;
    private boolean determineCharset = true;
    private boolean contentEncodingErrors;

    private List<HttpEncoding> encodings = List.of();

    public HttpBody() {
        this(0);
    }

    public HttpBody(int capacity) {
        body = new byte[Math.max(Math.min(capacity, LIMIT_INITIAL_CAPACITY), 0)];
    }

    public HttpBody(byte[] contents) {
        if (contents != null) {
            setBody(contents);
        } else {
            body = new byte[0];
        }
    }

    public HttpBody(String contents) {
        if (contents != null) {
            setBody(contents);
        } else {
            body = new byte[0];
        }
    }

    public void setBody(byte[] contents) {
        if (contents == null) {
            return;
        }
        resetCachedValues();

        body = new byte[contents.length];
        System.arraycopy(contents, 0, body, 0, contents.length);

        pos = body.length;
    }

    public void setBody(String contents) {
        if (contents == null) {
            return;
        }

        cachedString = null;
        if (charset == null && isDetermineCharset()) {

            charset = determineCharset(contents);
        }

        bodyDecoded = contents.getBytes(getCharsetImpl());
        body = encode(bodyDecoded);

        pos = body.length;
    }

    protected byte[] encode(byte[] data) {
        if (encodings.isEmpty()) {
            return data;
        }

        byte[] value = data;
        try {
            byte[] decoded = value;
            for (HttpEncoding encoding : encodings) {
                decoded = encoding.encode(decoded);
            }
            contentEncodingErrors = false;
            return decoded;
        } catch (IOException e) {
            LOGGER.warn("An error occurred while encoding the body: {}", e.getMessage());
        }
        contentEncodingErrors = true;
        return value;
    }

    protected Charset determineCharset(String contents) {
        return null;
    }

    public void setDetermineCharset(boolean determine) {
        determineCharset = determine;
    }

    public boolean isDetermineCharset() {
        return determineCharset;
    }

    private Charset getCharsetImpl() {
        if (charset != null) {
            return charset;
        }
        return StandardCharsets.ISO_8859_1;
    }

    public void append(byte[] contents, int length) {
        if (contents == null || length <= 0) {
            return;
        }

        int len = Math.min(contents.length, length);
        if (pos + len > body.length) {
            byte[] newBody = new byte[pos + len];
            System.arraycopy(body, 0, newBody, 0, pos);
            body = newBody;
        }
        System.arraycopy(contents, 0, body, pos, len);
        pos += len;

        resetCachedValues();
    }

    private void resetCachedValues() {
        cachedString = null;
        bodyDecoded = null;
        contentEncodingErrors = false;
    }

    public void append(byte[] contents) {
        if (contents == null) {
            return;
        }
        append(contents, contents.length);
    }

    public void append(String contents) {
        if (contents == null) {
            return;
        }

        byte[] decoded = decode();
        byte[] contentsBytes = contents.getBytes(getCharsetImpl());
        byte[] data = new byte[decoded.length + contentsBytes.length];
        System.arraycopy(decoded, 0, data, 0, decoded.length);
        System.arraycopy(contentsBytes, 0, data, decoded.length, contentsBytes.length);
        bodyDecoded = data;
        setBody(encode(bodyDecoded));
    }

    @Override
    public String toString() {
        if (cachedString != null) {
            return cachedString;
        }

        cachedString = createString(charset);
        return cachedString;
    }

    protected String createString(Charset charset) {
        return new String(decode(), charset != null ? charset : getCharsetImpl());
    }

    protected byte[] decode() {
        if (bodyDecoded != null) {
            return bodyDecoded;
        }

        bodyDecoded = decodeImpl();
        return bodyDecoded;
    }

    private byte[] decodeImpl() {
        byte[] value = pos != body.length ? Arrays.copyOf(body, pos) : body;
        try {
            byte[] decoded = value;
            for (HttpEncoding encoding : encodings) {
                decoded = encoding.decode(decoded);
            }
            contentEncodingErrors = false;
            return decoded;
        } catch (IOException e) {
            LOGGER.warn("An error occurred while decoding the body: {}", e.getMessage());
        }
        contentEncodingErrors = true;
        return value;
    }

    protected final int getPos() {
        return pos;
    }

    public byte[] getBytes() {
        return body;
    }

    public byte[] getContent() {
        if (encodings.isEmpty()) {
            return body;
        }
        return decode();
    }

    public boolean hasContentEncodingErrors() {
        return contentEncodingErrors;
    }

    public void setContent(byte[] content) {
        if (content == null) {
            return;
        }
        bodyDecoded = content;
        body = encode(bodyDecoded);
        pos = body.length;
        cachedString = null;
    }

    public int length() {
        return body.length;
    }

    public void setLength(int length) {
        if (length < 0 || body.length == length) {
            return;
        }

        int oldPos = pos;
        pos = Math.min(pos, length);

        byte[] newBody = new byte[length];
        System.arraycopy(body, 0, newBody, 0, pos);
        body = newBody;

        if (oldPos > pos) {
            resetCachedValues();
        }
    }

    public String getCharset() {
        if (charset != null) {
            return charset.name();
        }
        return DEFAULT_CHARSET;
    }

    public void setCharset(String charsetName) {
        if (StringUtils.isEmpty(charsetName)) {
            setCharsetImpl(null);
            return;
        }

        Charset newCharset = null;
        try {
            newCharset = Charset.forName(charsetName);
            if (newCharset != charset) {
                setCharsetImpl(newCharset);
            }
        } catch (IllegalCharsetNameException | UnsupportedCharsetException e) {
            LOGGER.debug("Failed to set charset: {}", charsetName, e);
        }
    }

    private void setCharsetImpl(Charset newCharset) {
        this.charset = newCharset;
        this.cachedString = null;
    }

    public void setContentEncodings(List<HttpEncoding> encodings) {
        Objects.requireNonNull(encodings);
        encodings.forEach(Objects::requireNonNull);

        this.encodings = List.copyOf(encodings);
        resetCachedValues();
    }

    public List<HttpEncoding> getContentEncodings() {
        return encodings;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = prime + Arrays.hashCode(body);
        result = prime * result + Objects.hash(encodings);
        return result;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null) {
            return false;
        }
        if (getClass() != object.getClass()) {
            return false;
        }
        HttpBody otherBody = (HttpBody) object;
        if (!Arrays.equals(body, otherBody.body)) {
            return false;
        }
        return Objects.equals(encodings, otherBody.encodings);
    }
}
