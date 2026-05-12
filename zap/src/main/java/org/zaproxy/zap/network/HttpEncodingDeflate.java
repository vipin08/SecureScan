package org.zaproxy.zap.network;

import java.io.IOException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

public class HttpEncodingDeflate extends AbstractStreamHttpEncoding {

    private static final HttpEncodingDeflate SINGLETON = new HttpEncodingDeflate();

    private HttpEncodingDeflate() {
        super(
                DeflaterOutputStream::new,
                is -> {
                    if (is.available() < 2) {
                        throw new IOException("Content malformed");
                    }

                    is.mark(0);
                    Inflater inflater = new Inflater(isNoWrap(is.read(), is.read()));
                    is.reset();
                    return new InflaterInputStream(is, inflater);
                });
    }

    private static boolean isNoWrap(int i1, int i2) {
        int b1 = i1 & 0xFF;
        int compressionMethod = b1 & 0xF;
        int compressionInfo = b1 >> 4 & 0xF;
        int b2 = i2 & 0xFF;
        if (compressionMethod == 8 && compressionInfo <= 7 && ((b1 << 8) | b2) % 31 == 0) {
            return false;
        }
        return true;
    }

    public static HttpEncodingDeflate getSingleton() {
        return SINGLETON;
    }
}
