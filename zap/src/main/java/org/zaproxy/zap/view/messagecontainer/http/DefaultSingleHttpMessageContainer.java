package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import org.parosproxy.paros.network.HttpMessage;

public class DefaultSingleHttpMessageContainer extends AbstractHttpMessageContainer
        implements SingleHttpMessageContainer {

    private final HttpMessage httpMessage;

    public DefaultSingleHttpMessageContainer(String name, Component component) {
        this(name, component, null);
    }

    public DefaultSingleHttpMessageContainer(
            String name, Component component, HttpMessage httpMessage) {
        super(name, component);
        this.httpMessage = httpMessage;
    }

    @Override
    public boolean isEmpty() {
        return httpMessage == null;
    }

    @Override
    public HttpMessage getMessage() {
        return httpMessage;
    }
}
