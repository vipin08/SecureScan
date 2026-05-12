package org.zaproxy.zap.network;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpBody;

public class HttpResponseBody extends HttpBody {

    private static final Logger LOGGER = LogManager.getLogger(HttpResponseBody.class);

    private static final Pattern patternCharset =
            Pattern.compile(
                    "<META +[^>]+charset *= *['\\x22]?([^>'\\x22;]+)['\\x22]? *[/]?>",
                    Pattern.CASE_INSENSITIVE);

    public HttpResponseBody() {
        super();
    }

    public HttpResponseBody(int capacity) {
        super(capacity);
    }

    public HttpResponseBody(String contents) {
        super(contents);
    }

    public HttpResponseBody(byte[] contents) {
        super(contents);
    }

    @Override
    protected Charset determineCharset(String contents) {
        Matcher matcher = patternCharset.matcher(contents);
        if (matcher.find()) {
            try {
                return Charset.forName(matcher.group(1));
            } catch (IllegalArgumentException e) {
                LOGGER.warn(
                        "Unable to determine (valid) charset with the (X)HTML meta charset: {}",
                        e.getMessage());
            }
        } else if (isUtf8String(contents)) {
            return StandardCharsets.UTF_8;
        }
        return null;
    }

    private static boolean isUtf8String(String string) {
        return new String(string.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8).length()
                == string.length();
    }

    @Override
    protected String createString(Charset currentCharset) {
        if (currentCharset != null) {
            return super.createString(currentCharset);
        }
        return createStringWithMetaCharset();
    }

    private String createStringWithMetaCharset() {
        String result = null;
        String resultDefaultCharset = null;

        try {
            byte[] value = decode();
            resultDefaultCharset = new String(value, StandardCharsets.ISO_8859_1);
            Matcher matcher = patternCharset.matcher(resultDefaultCharset);
            if (matcher.find()) {
                final String charset = matcher.group(1);
                result = new String(value, charset);
                setCharset(charset);
            } else {
                String utf8 = toUtf8(value);
                if (utf8 != null) {

                    setCharset(StandardCharsets.UTF_8.name());
                    result = utf8;
                } else {
                    result = resultDefaultCharset;
                }
            }
        } catch (UnsupportedEncodingException e) {
            LOGGER.error("Unable to encode with the (X)HTML meta charset: {}", e.getMessage());
            LOGGER.warn("Using default charset: {}", DEFAULT_CHARSET);

            result = resultDefaultCharset;
        }

        return result;
    }

    private String toUtf8(byte[] value) {
        String utf8 = new String(value, StandardCharsets.UTF_8);
        int length2 = utf8.getBytes(StandardCharsets.UTF_8).length;

        if (value.length != length2) {
            return null;
        }

        return utf8;
    }
}
