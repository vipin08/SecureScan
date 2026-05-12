package org.parosproxy.paros.db;

import java.util.List;
import java.util.Vector;

public interface TableAlert extends DatabaseListener {

    RecordAlert read(int alertId) throws DatabaseException;

    RecordAlert write(
            int scanId,
            int pluginId,
            String alert,
            int risk,
            int confidence,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String reference,
            String evidence,
            int cweId,
            int wascId,
            int historyId,
            int sourceHistoryId,
            int sourceId,
            String alertRef,
            String inputVector,
            String nodeName)
            throws DatabaseException;

    Vector<Integer> getAlertListBySession(long sessionId) throws DatabaseException;

    void deleteAlert(int alertId) throws DatabaseException;

    int deleteAllAlerts() throws DatabaseException;

    void update(
            int alertId,
            String alert,
            int risk,
            int confidence,
            String description,
            String uri,
            String param,
            String attack,
            String otherInfo,
            String solution,
            String reference,
            String evidence,
            int cweId,
            int wascId,
            int sourceHistoryId,
            String inputVector,
            String nodeName)
            throws DatabaseException;

    void updateHistoryIds(int alertId, int historyId, int sourceHistoryId) throws DatabaseException;

    List<RecordAlert> getAlertsBySourceHistoryId(int historyId) throws DatabaseException;

    Vector<Integer> getAlertList() throws DatabaseException;
}
