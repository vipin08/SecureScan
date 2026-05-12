package org.parosproxy.paros.core.proxy;

import org.parosproxy.paros.network.HttpMessage;

public interface ConnectRequestProxyListener {

    void receivedConnectRequest(HttpMessage connectMessage);
}
