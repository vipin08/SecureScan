package org.parosproxy.paros.core.proxy;

import java.net.Socket;

@Deprecated
public class ProxyThreadSSL extends ProxyThread {
    ProxyThreadSSL(ProxyServerSSL server, Socket socket) {
        super(server, socket);

    }

    @Override
    protected void disconnect() {

        super.disconnect();
    }
}
