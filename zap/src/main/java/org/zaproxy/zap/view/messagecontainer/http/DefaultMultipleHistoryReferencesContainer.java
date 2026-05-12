package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.model.HistoryReference;

public class DefaultMultipleHistoryReferencesContainer extends DefaultMultipleHttpMessagesContainer
        implements MultipleHistoryReferencesContainer {

    private final List<HistoryReference> historyReferences;

    public DefaultMultipleHistoryReferencesContainer(String name, Component component) {
        this(name, component, null);
    }

    public DefaultMultipleHistoryReferencesContainer(
            String name, Component component, List<HistoryReference> historyReferences) {
        super(name, component, new PersistedHttpMessagesList(historyReferences));

        if (historyReferences == null || historyReferences.isEmpty()) {
            this.historyReferences = Collections.emptyList();
        } else {
            this.historyReferences =
                    Collections.unmodifiableList(new ArrayList<>(historyReferences));
        }
    }

    @Override
    public HistoryReference getHistoryReference() {
        if (!isEmpty()) {
            return historyReferences.get(0);
        }
        return null;
    }

    @Override
    public List<HistoryReference> getHistoryReferences() {
        return historyReferences;
    }
}
