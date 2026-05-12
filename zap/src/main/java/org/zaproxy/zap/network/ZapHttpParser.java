package org.zaproxy.zap.network;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Deprecated
public class ZapHttpParser {

    private static final Logger logger = LogManager.getLogger(ZapHttpParser.class);

    private ZapHttpParser() {}

    @SuppressWarnings({"rawtypes", "unchecked", "null"})
    public static Header[] parseHeaders(InputStream is, String charset) throws IOException {
        ArrayList headers = new ArrayList();
        String name = null;
        StringBuffer value = null;
        for (; ; ) {
            String line = HttpParser.readLine(is, charset);
            if ((line == null) || (line.trim().length() < 1)) {
                break;
            }

            if ((line.charAt(0) == ' ') || (line.charAt(0) == '\t')) {

                if (value != null) {
                    value.append(' ');
                    value.append(line.trim());
                }
            } else {

                if (name != null) {
                    headers.add(new Header(name, value.toString()));
                }

                int colon = line.indexOf(":");
                if (colon < 0) {

                    logger.warn("Ignoring malformed HTTP header line: \"{}\"", line);
                    name = null;
                    value = null;
                } else {
                    name = line.substring(0, colon).trim();
                    value = new StringBuffer(line.substring(colon + 1).trim());
                }
            }
        }

        if (name != null) {
            headers.add(new Header(name, value.toString()));
        }

        return (Header[]) headers.toArray(new Header[headers.size()]);
    }
}
