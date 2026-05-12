package org.zaproxy.zap.extension.brk.impl.http;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.zaproxy.zap.extension.brk.ExtensionBreak;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.popup.MenuWeights;
import org.zaproxy.zap.view.popup.PopupMenuItemHistoryReferenceContainer;

@SuppressWarnings("serial")
public class PopupMenuAddBreakHistory extends PopupMenuItemHistoryReferenceContainer {

    private static final long serialVersionUID = -1984801437717248474L;

    private static final Logger LOGGER = LogManager.getLogger(PopupMenuAddBreakHistory.class);

    private final ExtensionBreak extension;

    public PopupMenuAddBreakHistory(ExtensionBreak extension) {
        super(Constant.messages.getString("brk.add.popup"));

        this.extension = extension;
    }

    @Override
    public boolean isEnableForInvoker(Invoker invoker, HttpMessageContainer httpMessageContainer) {
        return (invoker == Invoker.HISTORY_PANEL);
    }

    @Override
    public void performAction(HistoryReference href) {
        try {
            extension.addUiBreakpoint(href.getHttpMessage());
        } catch (HttpMalformedHeaderException | DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
            extension
                    .getView()
                    .showWarningDialog(Constant.messages.getString("brk.add.error.history"));
        }
    }

    @Override
    public int getWeight() {
        return MenuWeights.MENU_BREAK_WEIGHT;
    }
}
