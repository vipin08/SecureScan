package org.zaproxy.zap.network;

import java.io.IOException;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.methods.DeleteMethod;
import org.apache.commons.httpclient.methods.EntityEnclosingMethod;

@Deprecated
public class ZapDeleteMethod extends EntityEnclosingMethod {

    public ZapDeleteMethod() {
        super();
    }

    public ZapDeleteMethod(String uri) {
        super(uri);
    }

    @Override
    public String getName() {
        return "DELETE";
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
