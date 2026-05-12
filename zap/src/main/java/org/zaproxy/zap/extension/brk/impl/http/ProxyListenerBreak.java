package org.zaproxy.zap.extension.brk.impl.http;

import org.parosproxy.paros.core.proxy.ProxyListener;
import org.parosproxy.paros.extension.history.ProxyListenerLog;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.brk.ExtensionBreak;

public class ProxyListenerBreak implements ProxyListener {

    public static final int PROXY_LISTENER_ORDER = ProxyListenerLog.PROXY_LISTENER_ORDER - 1;

    private Model model = null;
    private ExtensionBreak extension = null;

    public ProxyListenerBreak(Model model, ExtensionBreak extension) {
        this.model = model;
        this.extension = extension;
    }

    @Override
    public int getArrangeableListenerOrder() {
        return PROXY_LISTENER_ORDER;
    }

    @Override
    public boolean onHttpRequestSend(HttpMessage msg) {
        if (isSkipImage(msg.getRequestHeader())) {
            return true;
        }

        if (extension.isInScopeOnly()) {

            Session session = Model.getSingleton().getSession();
            if (!session.isInScope(msg.getRequestHeader().getURI().toString())) {
                return true;
            }
        }

        if (extension.messageReceivedFromClient(msg)) {
            return true;
        }

        return false;
    }

    @Override
    public boolean onHttpResponseReceive(HttpMessage msg) {
        if (isSkipImage(msg.getRequestHeader()) || isSkipImage(msg.getResponseHeader())) {
            return true;
        }

        if (extension.isInScopeOnly()) {

            Session session = Model.getSingleton().getSession();
            if (!session.isInScope(msg.getRequestHeader().getURI().toString())) {
                return true;
            }
        }

        if (extension.messageReceivedFromServer(msg)) {
            return true;
        }

        return false;
    }

    private boolean isSkipImage(HttpHeader header) {
        if (header.isImage() && !model.getOptionsParam().getViewParam().isProcessImages()) {
            return true;
        }

        return false;
    }
}
