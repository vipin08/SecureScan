package org.zaproxy.zap.view.messagecontainer.http;

import org.parosproxy.paros.model.HistoryReference;

public interface SingleHistoryReferenceContainer extends SingleHttpMessageContainer {

    HistoryReference getHistoryReference();
}
