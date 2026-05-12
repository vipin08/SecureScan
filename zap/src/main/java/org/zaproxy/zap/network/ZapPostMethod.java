package org.zaproxy.zap.network;

import java.io.IOException;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.methods.PostMethod;

@Deprecated
public class ZapPostMethod extends PostMethod {

    public ZapPostMethod() {
        super();
    }

    public ZapPostMethod(String uri) {
        super(uri);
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
