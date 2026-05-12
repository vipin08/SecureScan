package org.zaproxy.zap.view.popup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.ascan.ActiveScanPanel;
import org.zaproxy.zap.extension.search.SearchPanel;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.SelectableHttpMessagesContainer;
import org.zaproxy.zap.view.messagecontainer.http.SingleHttpMessageContainer;

public class PopupMenuHttpMessageContainer extends ExtensionPopupMenuMessageContainer {

    private static final long serialVersionUID = -5266647403287261225L;

    protected static enum Invoker {
        SITES_PANEL,
        HISTORY_PANEL,
        ALERTS_PANEL,
        ACTIVE_SCANNER_PANEL,
        SEARCH_PANEL,

        SPIDER_PANEL,
        FUZZER_PANEL,
        FORCED_BROWSE_PANEL,
        UNKNOWN
    }

    private Invoker invoker;

    private boolean buttonEnabledForEnableChildren;

    private boolean processExtensionPopupChildren;

    private final boolean multiSelect;

    public PopupMenuHttpMessageContainer(String label) {
        this(label, false);
    }

    public PopupMenuHttpMessageContainer(String label, boolean multiSelect) {
        super(label);
        invoker = null;
        buttonEnabledForEnableChildren = true;
        processExtensionPopupChildren = true;

        this.multiSelect = multiSelect;
    }

    public final void setButtonStateOverriddenByChildren(boolean buttonEnabledForEnableChildren) {
        this.buttonEnabledForEnableChildren = buttonEnabledForEnableChildren;
    }

    public final boolean isButtonStateOverriddenByChildren() {
        return buttonEnabledForEnableChildren;
    }

    public final void setProcessExtensionPopupChildren(boolean processExtensionPopupChildren) {
        this.processExtensionPopupChildren = processExtensionPopupChildren;
    }

    public final boolean isProcessExtensionPopupChildren() {
        return processExtensionPopupChildren;
    }

    public final boolean isMultiSelect() {
        return multiSelect;
    }

    protected final Invoker getInvoker() {
        return invoker;
    }

    @Override
    public boolean isEnableForMessageContainer(MessageContainer<?> messageContainer) {
        invoker = null;

        if (!(messageContainer instanceof HttpMessageContainer)) {
            return false;
        }

        HttpMessageContainer httpMessageContainer = (HttpMessageContainer) messageContainer;

        if (!isEnable(httpMessageContainer)) {
            return false;
        }

        invoker = getInvoker(httpMessageContainer);

        if (!isEnableForInvoker(invoker, httpMessageContainer)) {
            invoker = null;
            return false;
        }

        boolean enabled = false;
        if (isProcessExtensionPopupChildren()) {
            boolean childrenEnable =
                    processExtensionPopupChildren(
                            PopupMenuUtils.getPopupMenuInvokerWrapper(httpMessageContainer));
            if (isButtonStateOverriddenByChildren()) {
                enabled = childrenEnable;
            }
        }

        if (!isProcessExtensionPopupChildren()
                || (isProcessExtensionPopupChildren() && !isButtonStateOverriddenByChildren())) {
            enabled = isButtonEnabledForHttpMessageContainerState(httpMessageContainer);
        }

        if (enabled && !isSafe()) {
            Mode mode = Control.getSingleton().getMode();
            if (mode.equals(Mode.protect)) {
                enabled = isSelectedMessagesInSessionScope(httpMessageContainer);
            } else if (mode.equals(Mode.safe)) {
                enabled = false;
            }
        }

        setEnabled(enabled);

        return true;
    }

    protected boolean isEnable(HttpMessageContainer httpMessageContainer) {
        if (httpMessageContainer instanceof SelectableHttpMessagesContainer
                || httpMessageContainer instanceof SingleHttpMessageContainer) {
            return true;
        }
        return false;
    }

    protected static final Invoker getInvoker(HttpMessageContainer httpMessageContainer) {
        Invoker invoker;
        switch (httpMessageContainer.getName()) {
            case "History Table":
                invoker = Invoker.HISTORY_PANEL;
                break;
            case "treeSite":
                invoker = Invoker.SITES_PANEL;
                break;
            case "treeAlert":
                invoker = Invoker.ALERTS_PANEL;
                break;
            case SearchPanel.HTTP_MESSAGE_CONTAINER_NAME:
                invoker = Invoker.SEARCH_PANEL;
                break;
            case "SpiderHttpMessageContainer":
                invoker = Invoker.SPIDER_PANEL;
                break;
            case ActiveScanPanel.MESSAGE_CONTAINER_NAME:
                invoker = Invoker.ACTIVE_SCANNER_PANEL;
                break;
            case "fuzz.httpfuzzerResultsContentPanel":
                invoker = Invoker.FUZZER_PANEL;
                break;
            case "ForcedBrowseMessageContainer":
                invoker = Invoker.FORCED_BROWSE_PANEL;
                break;
            default:
                invoker = Invoker.UNKNOWN;
        }
        return invoker;
    }

    protected boolean isEnableForInvoker(
            Invoker invoker, HttpMessageContainer httpMessageContainer) {
        return true;
    }

    protected boolean isButtonEnabledForHttpMessageContainerState(
            HttpMessageContainer httpMessageContainer) {
        boolean enabled = isButtonEnabledForNumberOfSelectedMessages(httpMessageContainer);
        if (enabled) {
            enabled = isButtonEnabledForSelectedMessages(httpMessageContainer);
        }
        return enabled;
    }

    protected boolean isButtonEnabledForNumberOfSelectedMessages(
            HttpMessageContainer httpMessageContainer) {
        return isButtonEnabledForNumberOfSelectedMessages(
                getNumberOfSelectedMessages(httpMessageContainer));
    }

    protected boolean isButtonEnabledForSelectedMessages(
            HttpMessageContainer httpMessageContainer) {
        return isButtonEnabledForSelectedMessages(getSelectedMessages(httpMessageContainer));
    }

    protected int getNumberOfSelectedMessages(HttpMessageContainer httpMessageContainer) {
        if (httpMessageContainer instanceof SelectableHttpMessagesContainer) {
            return ((SelectableHttpMessagesContainer) httpMessageContainer)
                    .getNumberOfSelectedMessages();
        } else if (httpMessageContainer instanceof SingleHttpMessageContainer) {
            return ((SingleHttpMessageContainer) httpMessageContainer).isEmpty() ? 0 : 1;
        }

        return 0;
    }

    protected boolean isButtonEnabledForNumberOfSelectedMessages(int numberOfSelectedMessages) {
        if (numberOfSelectedMessages == 0) {
            return false;
        } else if (numberOfSelectedMessages > 1 && !isMultiSelect()) {
            return false;
        }
        return true;
    }

    protected List<HttpMessage> getSelectedMessages(HttpMessageContainer httpMessageContainer) {
        if (httpMessageContainer instanceof SelectableHttpMessagesContainer) {
            return ((SelectableHttpMessagesContainer) httpMessageContainer).getSelectedMessages();
        } else if (httpMessageContainer instanceof SingleHttpMessageContainer) {
            SingleHttpMessageContainer singleContainer =
                    (SingleHttpMessageContainer) httpMessageContainer;
            if (!singleContainer.isEmpty()) {
                List<HttpMessage> selectedHttpMessages = new ArrayList<>(1);
                selectedHttpMessages.add(singleContainer.getMessage());
                return selectedHttpMessages;
            }
        }

        return Collections.emptyList();
    }

    protected boolean isButtonEnabledForSelectedMessages(List<HttpMessage> httpMessages) {
        for (HttpMessage httpMessage : httpMessages) {
            if (httpMessage != null && !isButtonEnabledForSelectedHttpMessage(httpMessage)) {
                return false;
            }
        }
        return true;
    }

    protected boolean isButtonEnabledForSelectedHttpMessage(HttpMessage httpMessage) {
        return true;
    }

    protected boolean isSelectedMessagesInSessionScope(HttpMessageContainer httpMessageContainer) {
        for (HttpMessage httpMessage : getSelectedMessages(httpMessageContainer)) {
            if (httpMessage != null && !httpMessage.isInScope()) {
                return false;
            }
        }

        return true;
    }
}
