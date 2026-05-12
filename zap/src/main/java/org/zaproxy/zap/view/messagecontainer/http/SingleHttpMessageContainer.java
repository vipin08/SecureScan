package org.zaproxy.zap.view.messagecontainer.http;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.messagecontainer.SingleMessageContainer;

public interface SingleHttpMessageContainer
        extends SingleMessageContainer<HttpMessage>, HttpMessageContainer {}
