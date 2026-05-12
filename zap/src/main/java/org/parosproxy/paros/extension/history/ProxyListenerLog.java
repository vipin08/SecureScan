package org.parosproxy.paros.extension.history;

import java.awt.EventQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.proxy.ConnectRequestProxyListener;
import org.parosproxy.paros.core.proxy.ProxyListener;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.extension.ViewDelegate;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpStatusCode;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.utils.ErrorUtils;

public class ProxyListenerLog implements ProxyListener, ConnectRequestProxyListener {

    private static final Logger LOGGER = LogManager.getLogger(ProxyListenerLog.class);

    public static final int PROXY_LISTENER_ORDER = 5000;

    private ViewDelegate view = null;
    private Model model = null;
    private boolean isFirstAccess = true;
    private ExtensionHistory extension = null;

    public ProxyListenerLog(Model model, ViewDelegate view, ExtensionHistory extension) {
        this.model = model;
        this.view = view;
        this.extension = extension;
    }

    @Override
    public int getArrangeableListenerOrder() {
        return PROXY_LISTENER_ORDER;
    }

    @Override
    public boolean onHttpRequestSend(HttpMessage msg) {
        return true;
    }

    @Override
    public boolean onHttpResponseReceive(final HttpMessage msg) {

        int type = HistoryReference.TYPE_PROXIED;
        if (isSkipImage(msg.getRequestHeader()) || isSkipImage(msg.getResponseHeader())) {
            if (msg.getResponseHeader().getStatusCode() == HttpStatusCode.OK) {
                type = HistoryReference.TYPE_HIDDEN;
            } else {
                return true;
            }
        }
        final int finalType = type;
        final HistoryReference href = createHistoryReference(msg, type);
        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                createAndAddMessage(href, finalType);
                            }
                        });
        t.start();

        return true;
    }

    public boolean isSkipImage(HttpHeader header) {
        if (header.isImage() && !model.getOptionsParam().getViewParam().isProcessImages()) {
            return true;
        }

        return false;
    }

    private void createAndAddMessage(HistoryReference historyRef, int type) {
        if (historyRef == null
                || (type != HistoryReference.TYPE_PROXIED
                        && type != HistoryReference.TYPE_HIDDEN)) {
            return;
        }

        extension.addHistory(historyRef);

        try {
            addToSiteMap(historyRef, historyRef.getHttpMessage());
        } catch (HttpMalformedHeaderException | DatabaseException e) {
            LOGGER.warn("Failed to add the message to Sites tree:", e);
        }

        ProxyListenerLogEventPublisher.getPublisher().publishHrefAddedEvent(historyRef);
    }

    private HistoryReference createHistoryReference(HttpMessage message, int type) {
        try {
            return new HistoryReference(model.getSession(), type, message);
        } catch (Exception e) {
            if (!ErrorUtils.handleDiskSpaceException(e)) {
                LOGGER.warn(e.getMessage(), e);
            }
        }
        return null;
    }

    private void addToSiteMap(final HistoryReference ref, final HttpMessage msg) {
        if (hasView() && !EventQueue.isDispatchThread()) {
            try {
                EventQueue.invokeAndWait(
                        new Runnable() {
                            @Override
                            public void run() {
                                addToSiteMap(ref, msg);
                            }
                        });
            } catch (Exception e) {

                LOGGER.warn(e.getMessage(), e);
            }
            return;
        }

        SessionStructure.addPath(model, ref, msg);
        if (isFirstAccess && !Constant.isLowMemoryOptionSet()) {
            isFirstAccess = false;
            if (hasView()) {
                view.getSiteTreePanel().expandRoot();
            }
        }
    }

    private boolean hasView() {
        return view != null;
    }

    @Override
    public void receivedConnectRequest(final HttpMessage connectMessage) {
        if (!model.getOptionsParam().getViewParam().isShowLocalConnectRequests()) {
            return;
        }

        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                HistoryReference historyRef =
                                        createHistoryReference(
                                                connectMessage,
                                                HistoryReference.TYPE_PROXY_CONNECT);
                                if (historyRef != null) {
                                    extension.addHistory(historyRef);
                                }
                            }
                        });
        t.start();
    }
}
