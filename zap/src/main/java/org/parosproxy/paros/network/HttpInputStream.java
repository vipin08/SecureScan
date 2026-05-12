package org.parosproxy.paros.network;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import javax.net.ssl.SSLSocket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.zaproxy.zap.network.HttpRequestBody;
import org.zaproxy.zap.network.HttpResponseBody;

public class HttpInputStream extends BufferedInputStream {
    private static final Logger LOGGER = LogManager.getLogger(HttpInputStream.class);

    static final int BUFFER_SIZE = 4096;
    private static final String CRLF = "\r\n";
    private static final String CRLF2 = CRLF + CRLF;
    private static final String LF = "\n";
    private static final String LF2 = LF + LF;

    private byte[] mBuffer = new byte[BUFFER_SIZE];
    private Socket mSocket = null;

    public HttpInputStream(Socket socket) throws IOException {
        super(socket.getInputStream(), BUFFER_SIZE);
        setSocket(socket);

    }

    public HttpRequestHeader readRequestHeader(boolean isSecure)
            throws HttpMalformedHeaderException, IOException {
        String msg = "";
        HttpRequestHeader httpRequestHeader = null;

        msg = readHeader();
        if (msg.length() == 0) {
            LOGGER.debug("Read 0 bytes from upstream. Could not read header!");
            throw new IOException();
        }

        httpRequestHeader = new HttpRequestHeader(msg, isSecure);

        return httpRequestHeader;
    }

    public synchronized String readHeader() throws IOException {
        String msg = "";
        int oneByte = -1;
        boolean eoh = false;
        StringBuilder sb = new StringBuilder(200);

        do {
            oneByte = super.read();

            if (oneByte == -1) {
                eoh = true;
                break;
            }
            sb.append((char) oneByte);

            if (((char) oneByte) == '\n' && isHeaderEnd(sb)) {
                eoh = true;
                msg = sb.toString();
            }
        } while (!eoh);

        return msg;
    }

    private static final boolean isHeaderEnd(StringBuilder sb) {
        int len = sb.length();
        if (len > 2) {
            if (LF2.equals(sb.substring(len - 2))) {
                return true;
            }
        }

        if (len > 4) {
            if (CRLF2.equals(sb.substring(len - 4))) {
                return true;
            }
        }

        return false;
    }

    public synchronized HttpRequestBody readRequestBody(HttpHeader httpHeader) {

        int contentLength =
                httpHeader.getContentLength(); 

        HttpRequestBody body =
                (contentLength > 0) ? new HttpRequestBody(contentLength) : new HttpRequestBody();

        readBody(contentLength, body);

        HttpMessage.setContentEncodings(httpHeader, body);

        return body;
    }

    public synchronized HttpResponseBody readResponseBody(HttpHeader httpHeader) {

        int contentLength =
                httpHeader.getContentLength(); 

        HttpResponseBody body =
                (contentLength > 0) ? new HttpResponseBody(contentLength) : new HttpResponseBody();

        readBody(contentLength, body);

        return body;
    }

    private void readBody(int contentLength, HttpBody body) {

        int readBodyLength = 0;
        int len = 0;

        try {
            while (contentLength == -1 || readBodyLength < contentLength) {
                len =
                        readBody(
                                contentLength,
                                readBodyLength,
                                mBuffer); 

                if (len > 0) {
                    readBodyLength += len;
                } else if (len < 0) {

                    break;
                }
                body.append(mBuffer, len);
            }
        } catch (IOException e) {

        }
    }

    private int readBody(int contentLength, int readBodyLength, byte[] buffer) throws IOException {

        int len = 0;
        int remainingLen = 0;

        if (contentLength == -1) {

            len = super.read(buffer);

        } else {
            remainingLen = contentLength - readBodyLength;
            if (remainingLen <= buffer.length && remainingLen > 0) {

                len = super.read(buffer, 0, remainingLen);

            } else if (remainingLen > buffer.length) {

                len = super.read(buffer);
            }
        }

        return len;
    }

    public void setSocket(Socket socket) {
        mSocket = socket;
    }

    @Override
    public synchronized int available() throws IOException {
        int avail = 0;

        int timeout = 0;

        avail = super.available();

        if (avail == 0 && mSocket != null && mSocket instanceof SSLSocket) {
            try {
                timeout = mSocket.getSoTimeout();
                mSocket.setSoTimeout(1);
                super.mark(256);
                super.read();
                super.reset();
                avail = super.available();
            } catch (SocketTimeoutException e) {
                avail = 0;
            } finally {
                mSocket.setSoTimeout(timeout);
            }
        }

        return avail;
    }

    @Override
    public int read() throws IOException {

        return super.read();
    }

    @Override
    public int read(byte[] b) throws IOException {

        return super.read(b);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {

        return super.read(b, off, len);
    }

    @Override
    public void close() {
        try {

            super.close();
        } catch (Exception e) {

        }
    }
}
