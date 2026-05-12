package org.zaproxy.zap.network;

import java.io.IOException;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.ProtocolException;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;
import org.apache.commons.httpclient.methods.HeadMethod;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

@Deprecated
public class ZapHeadMethod extends EntityEnclosingMethod {

    private static final Log LOG = LogFactory.getLog(HeadMethod.class);

    public ZapHeadMethod() {
        super();
    }

    public ZapHeadMethod(String uri) {
        super(uri);
    }

    @Override
    public String getName() {
        return "HEAD";
    }

    @Override
    protected void readResponseBody(
            HttpState state, org.apache.commons.httpclient.HttpConnection conn) throws IOException {
        LOG.trace("enter HeadMethod.readResponseBody(HttpState, HttpConnection)");

        int bodyCheckTimeout =
                getParams().getIntParameter(HttpMethodParams.HEAD_BODY_CHECK_TIMEOUT, -1);

        if (bodyCheckTimeout < 0) {
            responseBodyConsumed();
        } else {
            LOG.debug(
                    "Check for non-compliant response body. Timeout in "
                            + bodyCheckTimeout
                            + " ms");
            boolean responseAvailable = false;
            try {
                responseAvailable = conn.isResponseAvailable(bodyCheckTimeout);
            } catch (IOException e) {
                LOG.debug(
                        "An IOException occurred while testing if a response was available,"
                                + " we will assume one is not.",
                        e);
                responseAvailable = false;
            }
            if (responseAvailable) {
                if (getParams().isParameterTrue(HttpMethodParams.REJECT_HEAD_BODY)) {
                    throw new ProtocolException(
                            "Body content may not be sent in response to HTTP HEAD request");
                } else {
                    LOG.warn("Body content returned in response to HTTP HEAD");
                }
                super.readResponseBody(state, conn);
            }
        }
    }

    @Override
    protected void readResponseHeaders(
            HttpState state, org.apache.commons.httpclient.HttpConnection conn) throws IOException {
        getResponseHeaderGroup().clear();

        Header[] headers =
                ZapHttpParser.parseHeaders(
                        conn.getResponseInputStream(), getParams().getHttpElementCharset());

        getResponseHeaderGroup().setHeaders(headers);
    }
}
