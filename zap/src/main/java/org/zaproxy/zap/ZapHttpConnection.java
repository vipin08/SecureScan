package org.zaproxy.zap;

import java.net.Socket;
import org.apache.commons.httpclient.HostConfiguration;

@Deprecated
public class ZapHttpConnection extends org.apache.commons.httpclient.HttpConnection {

    public ZapHttpConnection(HostConfiguration hostConfiguration) {
        super(hostConfiguration);
    }

    @Override
    public Socket getSocket() {
        return super.getSocket();
    }

    @Override
    protected void closeSocketAndStreams() {

    }
}
