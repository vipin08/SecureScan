package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.network.HttpMessage;

public class DefaultMultipleHttpMessagesContainer extends AbstractHttpMessageContainer
        implements MultipleHttpMessagesContainer {

    private final List<HttpMessage> httpMessages;

    public DefaultMultipleHttpMessagesContainer(String name, Component component) {
        this(name, component, null);
    }

    public DefaultMultipleHttpMessagesContainer(
            String name, Component component, List<HttpMessage> httpMessages) {
        super(name, component);

        if (httpMessages == null || httpMessages.isEmpty()) {
            this.httpMessages = Collections.emptyList();
        } else {
            this.httpMessages = Collections.unmodifiableList(new ArrayList<>(httpMessages));
        }
    }

    @Override
    public boolean isEmpty() {
        return httpMessages.isEmpty();
    }

    @Override
    public HttpMessage getMessage() {
        if (!isEmpty()) {
            return httpMessages.get(0);
        }
        return null;
    }

    @Override
    public int getNumberOfMessages() {
        return httpMessages.size();
    }

    @Override
    public List<HttpMessage> getMessages() {
        return httpMessages;
    }
}
