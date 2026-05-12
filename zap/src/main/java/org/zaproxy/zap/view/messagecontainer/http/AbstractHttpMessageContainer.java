package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.messagecontainer.AbstractMessageContainer;

public abstract class AbstractHttpMessageContainer extends AbstractMessageContainer<HttpMessage>
        implements HttpMessageContainer {

    public AbstractHttpMessageContainer(String name, Component component) {
        super(name, component);
    }

    @Override
    public Class<HttpMessage> getMessageClass() {
        return HttpMessage.class;
    }
}
