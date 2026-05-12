package org.zaproxy.zap.network;

import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class HttpEncodingGzip extends AbstractStreamHttpEncoding {

    private static final HttpEncodingGzip SINGLETON = new HttpEncodingGzip();

    private HttpEncodingGzip() {
        super(GZIPOutputStream::new, GZIPInputStream::new);
    }

    public static HttpEncodingGzip getSingleton() {
        return SINGLETON;
    }
}
