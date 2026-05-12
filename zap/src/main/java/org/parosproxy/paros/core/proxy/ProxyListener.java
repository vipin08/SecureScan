package org.parosproxy.paros.core.proxy;

import org.parosproxy.paros.network.HttpMessage;

public interface ProxyListener extends ArrangeableProxyListener {

    boolean onHttpRequestSend(HttpMessage msg);

    boolean onHttpResponseReceive(HttpMessage msg);
}
