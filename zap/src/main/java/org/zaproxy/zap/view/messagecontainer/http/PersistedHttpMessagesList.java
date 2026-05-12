package org.zaproxy.zap.view.messagecontainer.http;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

public class PersistedHttpMessagesList extends AbstractList<HttpMessage> {

    private static final Logger LOGGER = LogManager.getLogger(PersistedHttpMessagesList.class);

    private final List<HistoryReference> historyReferences;

    public PersistedHttpMessagesList(List<HistoryReference> historyReferences) {
        super();

        if (historyReferences == null || historyReferences.isEmpty()) {
            this.historyReferences = Collections.emptyList();
        } else {
            this.historyReferences =
                    Collections.unmodifiableList(new ArrayList<>(historyReferences));
        }
    }

    @Override
    public HttpMessage get(int index) {
        try {
            return historyReferences.get(index).getHttpMessage();
        } catch (HttpMalformedHeaderException | DatabaseException e) {
            LOGGER.debug("Failed to get the message from DB: {}", e.getMessage(), e);
        }
        return null;
    }

    @Override
    public int size() {
        return historyReferences.size();
    }
}
