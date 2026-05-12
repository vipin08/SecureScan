package org.zaproxy.zap.network;

import java.io.IOException;

public interface HttpEncoding {

    byte[] encode(byte[] content) throws IOException;

    byte[] decode(byte[] content) throws IOException;
}
