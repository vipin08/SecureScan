package org.parosproxy.paros.db;

import java.util.List;
import org.parosproxy.paros.extension.option.DatabaseParam;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;

public interface TableHistory extends DatabaseListener {

    default void setDatabaseOptions(DatabaseParam options) {}

    RecordHistory read(int historyId) throws HttpMalformedHeaderException, DatabaseException;

    RecordHistory write(long sessionId, int histType, HttpMessage msg)
            throws HttpMalformedHeaderException, DatabaseException;

    List<Integer> getHistoryIds(long sessionId) throws DatabaseException;

    List<Integer> getHistoryIdsStartingAt(long sessionId, int startAtHistoryId)
            throws DatabaseException;

    List<Integer> getHistoryIdsOfHistType(long sessionId, int... histTypes)
            throws DatabaseException;

    List<Integer> getHistoryIdsOfHistTypeStartingAt(
            long sessionId, int startAtHistoryId, int... histTypes) throws DatabaseException;

    List<Integer> getHistoryIdsExceptOfHistType(long sessionId, int... histTypes)
            throws DatabaseException;

    List<Integer> getHistoryIdsExceptOfHistTypeStartingAt(
            long sessionId, int startAtHistoryId, int... histTypes) throws DatabaseException;

    List<Integer> getHistoryList(long sessionId, int histType, String filter, boolean isRequest)
            throws DatabaseException;

    void deleteHistorySession(long sessionId) throws DatabaseException;

    void deleteHistoryType(long sessionId, int historyType) throws DatabaseException;

    void delete(int historyId) throws DatabaseException;

    void delete(List<Integer> ids) throws DatabaseException;

    void delete(List<Integer> ids, int batchSize) throws DatabaseException;

    void deleteTemporary() throws DatabaseException;

    boolean containsURI(long sessionId, int historyType, String method, String uri, byte[] body)
            throws DatabaseException;

    RecordHistory getHistoryCache(HistoryReference ref, HttpMessage reqMsg)
            throws DatabaseException, HttpMalformedHeaderException;

    void updateNote(int historyId, String note) throws DatabaseException;

    int lastIndex();
}
