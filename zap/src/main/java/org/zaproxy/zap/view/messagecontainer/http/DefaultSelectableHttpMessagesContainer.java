package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.network.HttpMessage;

public class DefaultSelectableHttpMessagesContainer extends DefaultMultipleHttpMessagesContainer
        implements SelectableHttpMessagesContainer {

    private final List<HttpMessage> selectedHttpMessages;

    public DefaultSelectableHttpMessagesContainer(String name, Component component) {
        this(name, component, null, null);
    }

    public DefaultSelectableHttpMessagesContainer(
            String name, Component component, List<HttpMessage> httpMessages) {
        this(name, component, httpMessages, null);
    }

    public DefaultSelectableHttpMessagesContainer(
            String name,
            Component component,
            List<HttpMessage> httpMessages,
            List<HttpMessage> selectedHttpMessages) {
        super(name, component, httpMessages);

        if (selectedHttpMessages == null || selectedHttpMessages.isEmpty()) {
            this.selectedHttpMessages = Collections.emptyList();
        } else {
            this.selectedHttpMessages =
                    Collections.unmodifiableList(new ArrayList<>(selectedHttpMessages));
        }
    }

    @Override
    public boolean hasSelectedMessages() {
        return !selectedHttpMessages.isEmpty();
    }

    @Override
    public boolean isOnlyOneMessageSelected() {
        return (selectedHttpMessages.size() == 1);
    }

    @Override
    public HttpMessage getSelectedMessage() {
        if (hasSelectedMessages()) {
            return selectedHttpMessages.get(0);
        }
        return null;
    }

    @Override
    public int getNumberOfSelectedMessages() {
        return selectedHttpMessages.size();
    }

    @Override
    public List<HttpMessage> getSelectedMessages() {
        return selectedHttpMessages;
    }
}
