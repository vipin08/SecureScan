package org.zaproxy.zap.view.messagecontainer.http;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.messagecontainer.MultipleMessagesContainer;

public interface MultipleHttpMessagesContainer
        extends MultipleMessagesContainer<HttpMessage>, HttpMessageContainer {}
