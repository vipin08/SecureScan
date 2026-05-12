package org.zaproxy.zap.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

abstract class AbstractStreamHttpEncoding implements HttpEncoding {

    private static final int BUFFER_SIZE = 2048;

    private static final byte[] EMPTY = {};

    private final OutputStreamSupplier outputStreamSupplier;
    private final InputStreamSupplier inputStreamSupplier;

    protected AbstractStreamHttpEncoding(
            OutputStreamSupplier outputStreamSupplier, InputStreamSupplier inputStreamSupplier) {
        this.outputStreamSupplier = outputStreamSupplier;
        this.inputStreamSupplier = inputStreamSupplier;
    }

    @Override
    public byte[] encode(byte[] content) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (OutputStream os = outputStreamSupplier.get(baos)) {
            os.write(content);
        }
        return baos.toByteArray();
    }

    @Override
    public byte[] decode(byte[] content) throws IOException {
        if (content.length == 0) {
            return EMPTY;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ByteArrayInputStream bais = new ByteArrayInputStream(content);
                InputStream is = inputStreamSupplier.get(bais)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int len;
            while ((len = is.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
        }
        return baos.toByteArray();
    }

    protected interface OutputStreamSupplier {
        OutputStream get(ByteArrayOutputStream os) throws IOException;
    }

    protected interface InputStreamSupplier {
        InputStream get(ByteArrayInputStream os) throws IOException;
    }
}
