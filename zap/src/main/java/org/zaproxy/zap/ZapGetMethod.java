package org.zaproxy.zap;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.util.Locale;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

@Deprecated
public class ZapGetMethod extends EntityEnclosingMethod {
    private static final Log LOG = LogFactory.getLog(ZapGetMethod.class);

    private Socket upgradedSocket;

    private InputStream inputStream;

    private boolean followRedirects = true;

    public ZapGetMethod() {
        super();
    }

    public ZapGetMethod(String uri) {
        super(uri);
    }

    @Override
    public String getName() {
        return "GET";
    }

    @Override
    public void setFollowRedirects(boolean followRedirects) {
        this.followRedirects = followRedirects;
    }

    @Override
    public boolean getFollowRedirects() {
        return followRedirects;
    }

    @Override
    protected void addContentLengthRequestHeader(
            HttpState state, org.apache.commons.httpclient.HttpConnection conn) throws IOException {
        if (getRequestContentLength() == 0) {

            return;
        }
        super.addContentLengthRequestHeader(state, conn);
    }

    @Override
    protected void readResponse(HttpState state, org.apache.commons.httpclient.HttpConnection conn)
            throws IOException {
        LOG.trace("enter HttpMethodBase.readResponse(HttpState, HttpConnection)");

        boolean isUpgrade = false;

        while (getStatusLine() == null) {
            readStatusLine(state, conn);
            processStatusLine(state, conn);
            readResponseHeaders(state, conn);
            processResponseHeaders(state, conn);

            int status = this.statusLine.getStatusCode();
            if (status == 101) {
                LOG.debug(
                        "Retrieved HTTP status code '101 Switching Protocols'. Keep connection open!");

                if (conn instanceof ZapHttpConnection) {
                    isUpgrade = true;

                    conn.setHttpConnectionManager(null);
                }
            } else if ((status >= 100) && (status < 200)) {
                if (LOG.isInfoEnabled()) {
                    LOG.info("Discarding unexpected response: " + this.statusLine.toString());
                }
                this.statusLine = null;
            }
        }

        if (conn instanceof ZapHttpConnection) {
            ZapHttpConnection zapConn = (ZapHttpConnection) conn;
            upgradedSocket = zapConn.getSocket();
            inputStream = zapConn.getResponseInputStream();
        }

        if (!isUpgrade) {

            readResponseBody(state, conn);
            processResponseBody(state, conn);
        }
    }

    public void setUpgradedSocket(Socket upgradedSocket) {
        this.upgradedSocket = upgradedSocket;
    }

    public void setUpgradedInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    public Socket getUpgradedConnection() {
        return upgradedSocket;
    }

    public InputStream getUpgradedInputStream() {
        return inputStream;
    }

    @Override
    public void releaseConnection() {
        Header header = getResponseHeader("content-type");
        if (header != null) {
            String contentTypeHeader = header.getValue();
            if (contentTypeHeader != null
                    && contentTypeHeader.toLowerCase(Locale.ROOT).contains("text/event-stream")) {
                return;
            }
        }

        super.releaseConnection();
    }

    @Override
    protected void readResponseHeaders(
            HttpState state, org.apache.commons.httpclient.HttpConnection conn) throws IOException {
        getResponseHeaderGroup().clear();

        Header[] headers =
                org.zaproxy.zap.network.ZapHttpParser.parseHeaders(
                        conn.getResponseInputStream(), getParams().getHttpElementCharset());

        getResponseHeaderGroup().setHeaders(headers);
    }
}
