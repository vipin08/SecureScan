package org.parosproxy.paros.core.proxy;

import org.parosproxy.paros.network.HttpMessage;

public interface OverrideMessageProxyListener extends ArrangeableProxyListener {

    boolean onHttpRequestSend(HttpMessage msg);

    boolean onHttpResponseReceived(HttpMessage msg);
}
