package org.parosproxy.paros.extension.manualrequest;

import org.zaproxy.zap.extension.httppanel.Message;

@Deprecated
public interface MessageSender {

    void handleSendMessage(Message aMessage) throws Exception;

    void cleanup();
}
