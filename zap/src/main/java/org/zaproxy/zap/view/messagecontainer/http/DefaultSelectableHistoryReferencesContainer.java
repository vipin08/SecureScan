package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMessage;

public class DefaultSelectableHistoryReferencesContainer
        extends DefaultMultipleHistoryReferencesContainer
        implements SelectableHistoryReferencesContainer {

    private final List<HistoryReference> selectedHistoryReferences;
    private final List<HttpMessage> selectedHttpMessages;

    public DefaultSelectableHistoryReferencesContainer(String name, Component component) {
        this(name, component, null, null);
    }

    public DefaultSelectableHistoryReferencesContainer(
            String name, Component component, List<HistoryReference> historyReferences) {
        this(name, component, historyReferences, null);
    }

    public DefaultSelectableHistoryReferencesContainer(
            String name,
            Component component,
            List<HistoryReference> historyReferences,
            List<HistoryReference> selectedHistoryReferences) {
        super(name, component, historyReferences);

        if (selectedHistoryReferences == null || selectedHistoryReferences.isEmpty()) {
            this.selectedHistoryReferences = Collections.emptyList();
            this.selectedHttpMessages = Collections.emptyList();
        } else {
            this.selectedHistoryReferences =
                    Collections.unmodifiableList(new ArrayList<>(selectedHistoryReferences));
            this.selectedHttpMessages = new PersistedHttpMessagesList(selectedHistoryReferences);
        }
    }

    @Override
    public boolean hasSelectedMessages() {
        return (!selectedHttpMessages.isEmpty());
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

    @Override
    public HistoryReference getSelectedHistoryReference() {
        if (hasSelectedMessages()) {
            return selectedHistoryReferences.get(0);
        }
        return null;
    }

    @Override
    public List<HistoryReference> getSelectedHistoryReferences() {
        return selectedHistoryReferences;
    }
}
