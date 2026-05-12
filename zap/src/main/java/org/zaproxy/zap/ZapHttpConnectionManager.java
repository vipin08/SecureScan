package org.zaproxy.zap;

import org.apache.commons.httpclient.HostConfiguration;
import org.apache.commons.httpclient.SimpleHttpConnectionManager;

@Deprecated
public class ZapHttpConnectionManager extends SimpleHttpConnectionManager {

    @Override
    public org.apache.commons.httpclient.HttpConnection getConnectionWithTimeout(
            HostConfiguration hostConfiguration, long timeout) {

        if (httpConnection == null) {
            httpConnection = new ZapHttpConnection(hostConfiguration);
            httpConnection.setHttpConnectionManager(this);
            httpConnection.getParams().setDefaults(this.getParams());
        }

        return super.getConnectionWithTimeout(hostConfiguration, timeout);
    }
}
