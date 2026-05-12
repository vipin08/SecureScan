package org.zaproxy.zap;

import java.net.Socket;
import org.parosproxy.paros.core.proxy.ArrangeableProxyListener;
import org.parosproxy.paros.network.HttpMessage;

public interface PersistentConnectionListener extends ArrangeableProxyListener {

    boolean onHandshakeResponse(
            HttpMessage httpMessage,
            Socket inSocket,
            @SuppressWarnings("deprecation") ZapGetMethod method);
}
