package org.zaproxy.zap.view.messagecontainer.http;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.messagecontainer.SelectableMessagesContainer;

public interface SelectableHttpMessagesContainer
        extends SelectableMessagesContainer<HttpMessage>, MultipleHttpMessagesContainer {}
