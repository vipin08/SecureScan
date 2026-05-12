package org.zaproxy.zap.view.messagecontainer.http;

import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.messagecontainer.SelectableContentMessageContainer;

public interface SelectableContentHttpMessageContainer
        extends SingleHttpMessageContainer, SelectableContentMessageContainer<HttpMessage> {}
