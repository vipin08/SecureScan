package org.zaproxy.zap.network;

import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;

public interface HttpSenderListener {

    int getListenerOrder();

    void onHttpRequestSend(HttpMessage msg, int initiator, HttpSender sender);

    void onHttpResponseReceive(HttpMessage msg, int initiator, HttpSender sender);
}
