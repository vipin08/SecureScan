package org.zaproxy.zap.view.messagecontainer.http;

import java.util.List;
import org.parosproxy.paros.model.HistoryReference;

public interface SelectableHistoryReferencesContainer
        extends SelectableHttpMessagesContainer, MultipleHistoryReferencesContainer {

    HistoryReference getSelectedHistoryReference();

    List<HistoryReference> getSelectedHistoryReferences();
}
