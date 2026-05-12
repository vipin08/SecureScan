package org.zaproxy.zap.view.messagecontainer.http;

import java.awt.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

public class DefaultSingleHistoryReferenceContainer extends DefaultSingleHttpMessageContainer
        implements SingleHistoryReferenceContainer {

    private static final Logger LOGGER =
            LogManager.getLogger(DefaultSingleHistoryReferenceContainer.class);

    private final HistoryReference historyReference;

    public DefaultSingleHistoryReferenceContainer(final String name, final Component component) {
        this(name, component, null);
    }

    public DefaultSingleHistoryReferenceContainer(
            final String name, final Component component, final HistoryReference historyReference) {
        super(name, component);
        this.historyReference = historyReference;
    }

    @Override
    public boolean isEmpty() {
        return historyReference == null;
    }

    @Override
    public HttpMessage getMessage() {
        if (historyReference != null) {
            try {
                return historyReference.getHttpMessage();
            } catch (HttpMalformedHeaderException | DatabaseException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return null;
    }

    @Override
    public HistoryReference getHistoryReference() {
        return historyReference;
    }
}
