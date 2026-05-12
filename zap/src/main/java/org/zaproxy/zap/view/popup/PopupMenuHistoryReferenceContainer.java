package org.zaproxy.zap.view.popup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.SelectableHistoryReferencesContainer;
import org.zaproxy.zap.view.messagecontainer.http.SingleHistoryReferenceContainer;

public class PopupMenuHistoryReferenceContainer extends PopupMenuHttpMessageContainer {

    private static final long serialVersionUID = 1L;

    public PopupMenuHistoryReferenceContainer(String label) {
        this(label, false);
    }

    public PopupMenuHistoryReferenceContainer(String label, boolean multiSelect) {
        super(label, multiSelect);
    }

    @Override
    protected boolean isEnable(HttpMessageContainer httpMessageContainer) {
        if (httpMessageContainer instanceof SelectableHistoryReferencesContainer
                || httpMessageContainer instanceof SingleHistoryReferenceContainer) {
            return true;
        }

        return false;
    }

    @Override
    protected boolean isButtonEnabledForSelectedMessages(
            HttpMessageContainer httpMessageContainer) {
        return isButtonEnabledForSelectedHistoryReferences(
                getSelectedHistoryReferences(httpMessageContainer));
    }

    @Override
    protected boolean isSelectedMessagesInSessionScope(HttpMessageContainer httpMessageContainer) {
        final Session session = Model.getSingleton().getSession();
        for (HistoryReference historyReference :
                getSelectedHistoryReferences(httpMessageContainer)) {
            if (!session.isInScope(historyReference)) {
                return false;
            }
        }

        return true;
    }

    protected List<HistoryReference> getSelectedHistoryReferences(
            HttpMessageContainer httpMessageContainer) {
        if (httpMessageContainer instanceof SelectableHistoryReferencesContainer) {
            return ((SelectableHistoryReferencesContainer) httpMessageContainer)
                    .getSelectedHistoryReferences();
        } else if (httpMessageContainer instanceof SingleHistoryReferenceContainer) {
            SingleHistoryReferenceContainer singleContainer =
                    (SingleHistoryReferenceContainer) httpMessageContainer;
            if (!singleContainer.isEmpty()) {
                List<HistoryReference> selectedHistoryReferences = new ArrayList<>(1);
                selectedHistoryReferences.add(singleContainer.getHistoryReference());
                return selectedHistoryReferences;
            }
        }

        return Collections.emptyList();
    }

    protected boolean isButtonEnabledForSelectedHistoryReferences(
            List<HistoryReference> historyReferences) {
        for (HistoryReference historyReference : historyReferences) {
            if (historyReference != null && !isButtonEnabledForHistoryReference(historyReference)) {
                return false;
            }
        }
        return true;
    }

    protected boolean isButtonEnabledForHistoryReference(HistoryReference historyReference) {
        return historyReference.getHistoryType() != HistoryReference.TYPE_TEMPORARY;
    }
}
