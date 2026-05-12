package org.zaproxy.zap.view.messagecontainer.http;

import java.util.List;
import org.parosproxy.paros.model.HistoryReference;

public interface MultipleHistoryReferencesContainer
        extends MultipleHttpMessagesContainer, SingleHistoryReferenceContainer {

    @Override
    HistoryReference getHistoryReference();

    List<HistoryReference> getHistoryReferences();
}
