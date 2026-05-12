package org.zaproxy.zap.view.popup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.SelectableHistoryReferencesContainer;
import org.zaproxy.zap.view.messagecontainer.http.SingleHistoryReferenceContainer;

public abstract class PopupMenuItemHistoryReferenceContainer
        extends PopupMenuItemHttpMessageContainer {

    private static final long serialVersionUID = -7860130362424758504L;

    public PopupMenuItemHistoryReferenceContainer(String label) {
        this(label, false);
    }

    public PopupMenuItemHistoryReferenceContainer(String label, boolean multiSelect) {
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
    protected boolean isButtonEnabledForSelectedMessages(HttpMessageContainer messageContainer) {
        return isButtonEnabledForSelectedHistoryReferences(
                getSelectedHistoryReferences(messageContainer));
    }

    @Override
    protected boolean isSelectedMessagesInSessionScope(HttpMessageContainer messageContainer) {
        final Session session = Model.getSingleton().getSession();
        for (HistoryReference historyReference : getSelectedHistoryReferences(messageContainer)) {
            if (historyReference != null && !session.isInScope(historyReference)) {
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

    @Override
    protected final void performActions(HttpMessageContainer httpMessageContainer) {
        performHistoryReferenceActions(getSelectedHistoryReferences(httpMessageContainer));
    }

    @Override
    protected final void performActions(List<HttpMessage> httpMessages) {}

    @Override
    protected final void performAction(HttpMessage httpMessage) {}

    protected void performHistoryReferenceActions(List<HistoryReference> historyReferences) {
        for (HistoryReference historyReference : historyReferences) {
            if (historyReference != null) {
                this.performAction(historyReference);
            }
        }
    }

    protected abstract void performAction(HistoryReference historyReference);
}
