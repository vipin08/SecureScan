package org.zaproxy.zap.network;

import java.io.IOException;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;
import org.apache.commons.httpclient.methods.OptionsMethod;

@Deprecated
public class ZapOptionsMethod extends EntityEnclosingMethod {

    public ZapOptionsMethod() {
        super();
    }

    public ZapOptionsMethod(String uri) {
        super(uri);
    }

    @Override
    public String getName() {
        return "OPTIONS";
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
