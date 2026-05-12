package org.parosproxy.paros.db.paros;

import java.nio.charset.StandardCharsets;
import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Vector;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hsqldb.types.Types;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.DbUtils;
import org.parosproxy.paros.db.RecordHistory;
import org.parosproxy.paros.db.TableHistory;
import org.parosproxy.paros.extension.option.DatabaseParam;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpStatusCode;

public class ParosTableHistory extends ParosAbstractTable implements TableHistory {

    private static final String TABLE_NAME = "HISTORY";

    private static final String HISTORYID = "HISTORYID";
    private static final String SESSIONID = "SESSIONID";
    private static final String HISTTYPE = "HISTTYPE";
    private static final String METHOD = "METHOD";
    private static final String URI = "URI";
    private static final String STATUSCODE = "STATUSCODE";
    private static final String TIMESENTMILLIS = "TIMESENTMILLIS";
    private static final String TIMEELAPSEDMILLIS = "TIMEELAPSEDMILLIS";
    private static final String REQHEADER = "REQHEADER";
    private static final String REQBODY = "REQBODY";
    private static final String RESHEADER = "RESHEADER";
    private static final String RESBODY = "RESBODY";
    private static final String TAG = "TAG";

    private static final String NOTE = "NOTE";
    private static final String RESPONSE_FROM_TARGET_HOST = "RESPONSEFROMTARGETHOST";

    private PreparedStatement psRead = null;
    private PreparedStatement psInsert = null;
    private CallableStatement psGetIdLastInsert = null;
    private PreparedStatement psDelete = null;
    private PreparedStatement psDeleteTemp = null;
    private PreparedStatement psContainsURI = null;

    private PreparedStatement psUpdateNote = null;

    private int lastInsertedIndex;

    private static boolean isExistStatusCode = false;

    private static final Logger LOGGER = LogManager.getLogger(ParosTableHistory.class);

    private DatabaseParam options;

    private boolean bodiesAsBytes;
    private int configuredrequestbodysize = -1;
    private int configuredresponsebodysize = -1;

    public ParosTableHistory() {}

    @Override
    public void setDatabaseOptions(DatabaseParam options) {
        this.options = Objects.requireNonNull(options);
    }

    @Override
    protected void reconnect(Connection conn) throws DatabaseException {
        try {
            configuredrequestbodysize = getBodySizeOption(DatabaseParam::getRequestBodySize);
            configuredresponsebodysize = getBodySizeOption(DatabaseParam::getResponseBodySize);

            bodiesAsBytes = true;

            updateTable(conn);

            isExistStatusCode = DbUtils.hasColumn(conn, TABLE_NAME, STATUSCODE);

            psRead =
                    conn.prepareStatement(
                            "SELECT TOP 1 * FROM HISTORY WHERE " + HISTORYID + " = ?");

            psDelete = conn.prepareStatement("DELETE FROM HISTORY WHERE " + HISTORYID + " = ?");
            psDeleteTemp =
                    conn.prepareStatement(
                            "DELETE FROM HISTORY WHERE " + HISTTYPE + " IN (?) LIMIT 1000");
            psContainsURI =
                    conn.prepareStatement(
                            "SELECT TOP 1 HISTORYID FROM HISTORY WHERE URI = ? AND  METHOD = ? AND REQBODY = ? AND SESSIONID = ? AND HISTTYPE = ?");

            if (isExistStatusCode) {
                psInsert =
                        conn.prepareStatement(
                                "INSERT INTO HISTORY ("
                                        + SESSIONID
                                        + ","
                                        + HISTTYPE
                                        + ","
                                        + TIMESENTMILLIS
                                        + ","
                                        + TIMEELAPSEDMILLIS
                                        + ","
                                        + METHOD
                                        + ","
                                        + URI
                                        + ","
                                        + REQHEADER
                                        + ","
                                        + REQBODY
                                        + ","
                                        + RESHEADER
                                        + ","
                                        + RESBODY
                                        + ","
                                        + TAG
                                        + ", "
                                        + STATUSCODE
                                        + ","
                                        + NOTE
                                        + ", "
                                        + RESPONSE_FROM_TARGET_HOST
                                        + ") VALUES (?, ? ,?, ?, ?, ?, ?, ? ,? , ?, ?, ?, ?, ?)");
            } else {
                psInsert =
                        conn.prepareStatement(
                                "INSERT INTO HISTORY ("
                                        + SESSIONID
                                        + ","
                                        + HISTTYPE
                                        + ","
                                        + TIMESENTMILLIS
                                        + ","
                                        + TIMEELAPSEDMILLIS
                                        + ","
                                        + METHOD
                                        + ","
                                        + URI
                                        + ","
                                        + REQHEADER
                                        + ","
                                        + REQBODY
                                        + ","
                                        + RESHEADER
                                        + ","
                                        + RESBODY
                                        + ","
                                        + TAG
                                        + ","
                                        + NOTE
                                        + ", "
                                        + RESPONSE_FROM_TARGET_HOST
                                        + ") VALUES (?, ? ,?, ?, ?, ?, ?, ? ,? , ? , ?, ?, ?)");
            }
            psGetIdLastInsert = conn.prepareCall("CALL IDENTITY();");

            psUpdateNote = conn.prepareStatement("UPDATE HISTORY SET NOTE = ? WHERE HISTORYID = ?");

            int currentIndex = 0;
            PreparedStatement stmt = null;
            try {
                stmt =
                        conn.prepareStatement(
                                "SELECT TOP 1 HISTORYID FROM HISTORY ORDER BY HISTORYID DESC");
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        currentIndex = rs.getInt(1);
                    }
                }
            } finally {
                if (stmt != null) {
                    try {
                        stmt.close();
                    } catch (SQLException e) {
                        LOGGER.debug(e.getMessage(), e);
                    }
                }
            }
            lastInsertedIndex = currentIndex;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    private int getBodySizeOption(ToIntFunction<DatabaseParam> function) {
        return options != null ? function.applyAsInt(options) : DatabaseParam.DEFAULT_BODY_SIZE;
    }

    private void updateTable(Connection connection) throws DatabaseException {
        try {
            if (!DbUtils.hasColumn(connection, TABLE_NAME, TAG)) {
                DbUtils.execute(
                        connection,
                        "ALTER TABLE "
                                + TABLE_NAME
                                + " ADD COLUMN "
                                + TAG
                                + " VARCHAR(32768) DEFAULT ''");
            }

            if (!DbUtils.hasColumn(connection, TABLE_NAME, NOTE)) {
                DbUtils.execute(
                        connection,
                        "ALTER TABLE "
                                + TABLE_NAME
                                + " ADD COLUMN "
                                + NOTE
                                + " VARCHAR(1048576) DEFAULT ''");
            }

            if (DbUtils.getColumnType(connection, TABLE_NAME, REQBODY) != Types.SQL_VARBINARY) {
                bodiesAsBytes = false;
            } else {

            }

            if (!DbUtils.hasColumn(connection, TABLE_NAME, RESPONSE_FROM_TARGET_HOST)) {
                DbUtils.execute(
                        connection,
                        "ALTER TABLE "
                                + TABLE_NAME
                                + " ADD COLUMN "
                                + RESPONSE_FROM_TARGET_HOST
                                + " BOOLEAN DEFAULT FALSE");
                DbUtils.executeUpdate(
                        connection,
                        "UPDATE " + TABLE_NAME + " SET " + RESPONSE_FROM_TARGET_HOST + " = TRUE ");
            }

            int requestbodysizeindb = DbUtils.getColumnSize(connection, TABLE_NAME, REQBODY);
            int responsebodysizeindb = DbUtils.getColumnSize(connection, TABLE_NAME, RESBODY);
            try {
                if (requestbodysizeindb != this.configuredrequestbodysize
                        && this.configuredrequestbodysize > 0) {
                    LOGGER.debug(
                            "Extending table {} request body length from {} to {}",
                            TABLE_NAME,
                            requestbodysizeindb,
                            this.configuredrequestbodysize);
                    DbUtils.execute(
                            connection,
                            "ALTER TABLE "
                                    + TABLE_NAME
                                    + " ALTER COLUMN "
                                    + REQBODY
                                    + " VARBINARY("
                                    + this.configuredrequestbodysize
                                    + ")");
                    LOGGER.debug(
                            "Completed extending table {} request body length from {} to {}",
                            TABLE_NAME,
                            requestbodysizeindb,
                            this.configuredrequestbodysize);
                }

                if (responsebodysizeindb != this.configuredresponsebodysize
                        && this.configuredresponsebodysize > 0) {
                    LOGGER.debug(
                            "Extending table {} response body length from {} to {}",
                            TABLE_NAME,
                            responsebodysizeindb,
                            this.configuredresponsebodysize);
                    DbUtils.execute(
                            connection,
                            "ALTER TABLE "
                                    + TABLE_NAME
                                    + " ALTER COLUMN "
                                    + RESBODY
                                    + " VARBINARY("
                                    + this.configuredresponsebodysize
                                    + ")");
                    LOGGER.debug(
                            "Completed extending table {} response body length from {} to {}",
                            TABLE_NAME,
                            responsebodysizeindb,
                            this.configuredresponsebodysize);
                }
            } catch (SQLException e) {
                LOGGER.error("An error occurred while modifying a column length on {}", TABLE_NAME);
                LOGGER.error(
                        "The 'Maximum Request Body Size' value in the Database Options needs to be set to at least {} to avoid this error",
                        requestbodysizeindb);
                LOGGER.error(
                        "The 'Maximum Response Body Size' value in the Database Options needs to be set to at least {} to avoid this error",
                        responsebodysizeindb);
                LOGGER.error("The SQL Exception was:", e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized RecordHistory read(int historyId)
            throws HttpMalformedHeaderException, DatabaseException {
        try {
            psRead.setInt(1, historyId);
            psRead.execute();
            RecordHistory result = null;
            try (ResultSet rs = psRead.getResultSet()) {
                result = build(rs);
            }

            return result;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized RecordHistory write(long sessionId, int histType, HttpMessage msg)
            throws HttpMalformedHeaderException, DatabaseException {

        try {
            String reqHeader = "";
            byte[] reqBody = new byte[0];
            String resHeader = "";
            byte[] resBody = reqBody;
            String method = "";
            String uri = "";
            int statusCode = 0;
            String note = msg.getNote();

            if (!msg.getRequestHeader().isEmpty()) {
                reqHeader = msg.getRequestHeader().toString();
                reqBody = msg.getRequestBody().getBytes();
                method = msg.getRequestHeader().getMethod();
                uri = msg.getRequestHeader().getURI().toString();
            }

            if (!msg.getResponseHeader().isEmpty()) {
                resHeader = msg.getResponseHeader().toString();
                resBody = msg.getResponseBody().getBytes();
                statusCode = msg.getResponseHeader().getStatusCode();
            }

            return write(
                    sessionId,
                    histType,
                    msg.getTimeSentMillis(),
                    msg.getTimeElapsedMillis(),
                    method,
                    uri,
                    statusCode,
                    reqHeader,
                    reqBody,
                    resHeader,
                    resBody,
                    null,
                    note,
                    msg.isResponseFromTargetHost());
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    private synchronized RecordHistory write(
            long sessionId,
            int histType,
            long timeSentMillis,
            int timeElapsedMillis,
            String method,
            String uri,
            int statusCode,
            String reqHeader,
            byte[] reqBody,
            String resHeader,
            byte[] resBody,
            String tag,
            String note,
            boolean responseFromTargetHost)
            throws HttpMalformedHeaderException, SQLException, DatabaseException {

        if (reqBody.length > this.configuredrequestbodysize) {
            throw new SQLException(
                    "The actual Request Body length "
                            + reqBody.length
                            + " is greater than the configured request body length "
                            + this.configuredrequestbodysize
                            + " for "
                            + method
                            + " "
                            + uri);
        }
        if (resBody.length > this.configuredresponsebodysize) {
            throw new SQLException(
                    "The actual Response Body length "
                            + resBody.length
                            + " is greater than the configured response body length "
                            + this.configuredresponsebodysize
                            + " for "
                            + method
                            + " "
                            + uri);
        }

        psInsert.setLong(1, sessionId);
        psInsert.setInt(2, histType);
        psInsert.setLong(3, timeSentMillis);
        psInsert.setInt(4, timeElapsedMillis);
        psInsert.setString(5, method);
        psInsert.setString(6, uri);
        psInsert.setString(7, reqHeader);
        if (bodiesAsBytes) {
            psInsert.setBytes(8, reqBody);
        } else {
            psInsert.setString(8, new String(reqBody, StandardCharsets.US_ASCII));
        }
        psInsert.setString(9, resHeader);
        if (bodiesAsBytes) {
            psInsert.setBytes(10, resBody);
        } else {
            psInsert.setString(10, new String(resBody, StandardCharsets.US_ASCII));
        }
        psInsert.setString(11, tag);

        int currentIdx = 12;

        if (isExistStatusCode) {
            psInsert.setInt(currentIdx, statusCode);

            ++currentIdx;
        }

        psInsert.setString(currentIdx, note);
        ++currentIdx;

        psInsert.setBoolean(currentIdx, responseFromTargetHost);

        psInsert.executeUpdate();

        try (ResultSet rs = psGetIdLastInsert.executeQuery()) {
            rs.next();
            int id = rs.getInt(1);
            lastInsertedIndex = id;
            return read(id);
        }
    }

    private RecordHistory build(ResultSet rs) throws HttpMalformedHeaderException, SQLException {
        RecordHistory history = null;
        try {
            if (rs.next()) {
                byte[] reqBody;
                byte[] resBody;

                if (bodiesAsBytes) {
                    reqBody = rs.getBytes(REQBODY);
                    resBody = rs.getBytes(RESBODY);
                } else {
                    reqBody = rs.getString(REQBODY).getBytes();
                    resBody = rs.getString(RESBODY).getBytes();
                }

                history =
                        new RecordHistory(
                                rs.getInt(HISTORYID),
                                rs.getInt(HISTTYPE),
                                rs.getLong(SESSIONID),
                                rs.getLong(TIMESENTMILLIS),
                                rs.getInt(TIMEELAPSEDMILLIS),
                                rs.getString(REQHEADER),
                                reqBody,
                                rs.getString(RESHEADER),
                                resBody,
                                rs.getString(TAG),
                                rs.getString(NOTE), 
                                rs.getBoolean(RESPONSE_FROM_TARGET_HOST));
            }
        } finally {
            rs.close();
        }
        return history;
    }

    @Override
    public List<Integer> getHistoryIds(long sessionId) throws DatabaseException {
        return getHistoryIdsOfHistType(sessionId, null);
    }

    @Override
    public List<Integer> getHistoryIdsStartingAt(long sessionId, int startAtHistoryId)
            throws DatabaseException {
        return getHistoryIdsByParams(sessionId, startAtHistoryId, true, null);
    }

    @Override
    public List<Integer> getHistoryIdsOfHistType(long sessionId, int... histTypes)
            throws DatabaseException {
        return getHistoryIdsByParams(sessionId, 0, true, histTypes);
    }

    @Override
    public List<Integer> getHistoryIdsOfHistTypeStartingAt(
            long sessionId, int startAtHistoryId, int... histTypes) throws DatabaseException {
        return getHistoryIdsByParams(sessionId, startAtHistoryId, true, histTypes);
    }

    private List<Integer> getHistoryIdsByParams(
            long sessionId, int startAtHistoryId, boolean includeHistTypes, int... histTypes)
            throws DatabaseException {
        try {
            boolean hasHistTypes = histTypes != null && histTypes.length > 0;
            final int strLength = 121;
            StringBuilder strBuilder = new StringBuilder(strLength);
            strBuilder.append("SELECT ").append(HISTORYID);
            strBuilder
                    .append(" FROM ")
                    .append(TABLE_NAME)
                    .append(" WHERE ")
                    .append(SESSIONID)
                    .append(" = ?");
            if (hasHistTypes) {
                strBuilder.append(" AND ").append(HISTTYPE);
                if (!includeHistTypes) {
                    strBuilder.append(" NOT");
                }
                strBuilder.append(" IN ( UNNEST(?) )");
            }

            if (startAtHistoryId > 0) {
                strBuilder.append(" AND ").append(HISTORYID).append(" >= ?");
            }

            strBuilder.append(" ORDER BY ").append(HISTORYID);

            try (PreparedStatement psReadSession =
                    getConnection().prepareStatement(strBuilder.toString())) {

                psReadSession.setLong(1, sessionId);
                int parameterIndex = 2;
                if (hasHistTypes) {
                    Array arrayHistTypes =
                            getConnection()
                                    .createArrayOf("INTEGER", ArrayUtils.toObject(histTypes));
                    psReadSession.setArray(parameterIndex++, arrayHistTypes);
                }
                if (startAtHistoryId > 0) {
                    psReadSession.setInt(parameterIndex++, startAtHistoryId);
                }

                try (ResultSet rs = psReadSession.executeQuery()) {
                    ArrayList<Integer> ids = new ArrayList<>();
                    while (rs.next()) {
                        ids.add(rs.getInt(HISTORYID));
                    }
                    ids.trimToSize();

                    return ids;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public List<Integer> getHistoryIdsExceptOfHistType(long sessionId, int... histTypes)
            throws DatabaseException {
        return getHistoryIdsByParams(sessionId, 0, false, histTypes);
    }

    @Override
    public List<Integer> getHistoryIdsExceptOfHistTypeStartingAt(
            long sessionId, int startAtHistoryId, int... histTypes) throws DatabaseException {
        return getHistoryIdsByParams(sessionId, startAtHistoryId, false, histTypes);
    }

    @Override
    public List<Integer> getHistoryList(
            long sessionId, int histType, String filter, boolean isRequest)
            throws DatabaseException {
        try {
            PreparedStatement psReadSearch =
                    getConnection()
                            .prepareStatement(
                                    "SELECT * FROM HISTORY WHERE "
                                            + SESSIONID
                                            + " = ? AND "
                                            + HISTTYPE
                                            + " = ? ORDER BY "
                                            + HISTORYID);
            ResultSet rs = null;
            Vector<Integer> v = new Vector<>();
            try {

                Pattern pattern =
                        Pattern.compile(filter, Pattern.MULTILINE | Pattern.CASE_INSENSITIVE);
                Matcher matcher = null;

                psReadSearch.setLong(1, sessionId);
                psReadSearch.setInt(2, histType);
                rs = psReadSearch.executeQuery();
                while (rs.next()) {
                    if (isRequest) {
                        matcher = pattern.matcher(rs.getString(REQHEADER));
                        if (matcher.find()) {

                            v.add(rs.getInt(HISTORYID));
                            continue;
                        }
                        matcher = pattern.matcher(rs.getString(REQBODY));
                        if (matcher.find()) {

                            v.add(rs.getInt(HISTORYID));
                            continue;
                        }
                    } else {
                        matcher = pattern.matcher(rs.getString(RESHEADER));
                        if (matcher.find()) {

                            v.add(rs.getInt(HISTORYID));
                            continue;
                        }
                        matcher = pattern.matcher(rs.getString(RESBODY));
                        if (matcher.find()) {

                            v.add(rs.getInt(HISTORYID));
                            continue;
                        }
                    }
                }
            } finally {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (Exception e) {

                    }
                }
                psReadSearch.close();
            }

            return v;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public void deleteHistorySession(long sessionId) throws DatabaseException {
        try {
            try (Statement stmt = getConnection().createStatement()) {
                stmt.executeUpdate("DELETE FROM HISTORY WHERE " + SESSIONID + " = " + sessionId);
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public void deleteHistoryType(long sessionId, int historyType) throws DatabaseException {
        try {
            try (Statement stmt = getConnection().createStatement()) {
                stmt.executeUpdate(
                        "DELETE FROM HISTORY WHERE "
                                + SESSIONID
                                + " = "
                                + sessionId
                                + " AND "
                                + HISTTYPE
                                + " = "
                                + historyType);
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized void delete(int historyId) throws DatabaseException {
        try {
            psDelete.setInt(1, historyId);
            psDelete.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public void delete(List<Integer> ids) throws DatabaseException {
        delete(ids, 1000);
    }

    @Override
    public synchronized void delete(List<Integer> ids, int batchSize) throws DatabaseException {
        try {
            if (ids == null) {
                throw new IllegalArgumentException("Parameter ids must not be null.");
            }
            if (batchSize <= 0) {
                throw new IllegalArgumentException(
                        "Parameter batchSize must be greater than zero.");
            }

            int count = 0;
            for (Integer id : ids) {
                psDelete.setInt(1, id);
                psDelete.addBatch();
                count++;

                if (count % batchSize == 0) {
                    psDelete.executeBatch();
                    count = 0;
                }
            }
            if (count % batchSize != 0) {
                psDelete.executeBatch();
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public void deleteTemporary() throws DatabaseException {
        try {
            for (Integer type : HistoryReference.getTemporaryTypes()) {
                while (true) {
                    psDeleteTemp.setInt(1, type);
                    int result = psDeleteTemp.executeUpdate();
                    if (result == 0) {
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized boolean containsURI(
            long sessionId, int historyType, String method, String uri, byte[] body)
            throws DatabaseException {
        try {
            psContainsURI.setString(1, uri);
            psContainsURI.setString(2, method);

            if (bodiesAsBytes) {
                psContainsURI.setBytes(3, body);
            } else {
                psContainsURI.setString(3, new String(body));
            }

            psContainsURI.setLong(4, sessionId);
            psContainsURI.setInt(5, historyType);
            try (ResultSet rs = psContainsURI.executeQuery()) {
                if (rs.next()) {
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public RecordHistory getHistoryCache(HistoryReference ref, HttpMessage reqMsg)
            throws DatabaseException, HttpMalformedHeaderException {
        try {

            PreparedStatement psReadCache = null;

            if (isExistStatusCode) {

                psReadCache =
                        getConnection()
                                .prepareStatement(
                                        "SELECT TOP 1 * FROM HISTORY WHERE URI = ? AND METHOD = ? AND REQBODY = ? AND "
                                                + HISTORYID
                                                + " >= ? AND "
                                                + HISTORYID
                                                + " <= ? AND SESSIONID = ? AND STATUSCODE != 304");

            } else {

                psReadCache =
                        getConnection()
                                .prepareStatement(
                                        "SELECT * FROM HISTORY WHERE URI = ? AND METHOD = ? AND REQBODY = ? AND "
                                                + HISTORYID
                                                + " >= ? AND "
                                                + HISTORYID
                                                + " <= ? AND SESSIONID = ?)");
            }
            psReadCache.setString(1, reqMsg.getRequestHeader().getURI().toString());
            psReadCache.setString(2, reqMsg.getRequestHeader().getMethod());

            if (bodiesAsBytes) {
                psReadCache.setBytes(3, reqMsg.getRequestBody().getBytes());
            } else {
                psReadCache.setString(3, new String(reqMsg.getRequestBody().getBytes()));
            }

            psReadCache.setInt(4, ref.getHistoryId());
            psReadCache.setInt(5, ref.getHistoryId() + 200);
            psReadCache.setLong(6, ref.getSessionId());

            ResultSet rs = psReadCache.executeQuery();
            RecordHistory rec = null;

            try {
                do {
                    rec = build(rs);

                    if (rec != null
                            && rec.getHttpMessage().equals(reqMsg)
                            && rec.getHttpMessage().getResponseHeader().getStatusCode()
                                    != HttpStatusCode.NOT_MODIFIED) {
                        return rec;
                    }

                } while (rec != null);

            } finally {
                try {
                    rs.close();
                    psReadCache.close();
                } catch (Exception e) {

                    LOGGER.warn(e.getMessage(), e);
                }
            }

            if (isExistStatusCode) {

                psReadCache =
                        getConnection()
                                .prepareStatement(
                                        "SELECT TOP 1 * FROM HISTORY WHERE URI = ? AND METHOD = ? AND REQBODY = ? AND SESSIONID = ? AND STATUSCODE != 304");

            } else {

                psReadCache =
                        getConnection()
                                .prepareStatement(
                                        "SELECT * FROM HISTORY WHERE URI = ? AND METHOD = ? AND REQBODY = ? AND SESSIONID = ?");
            }
            psReadCache.setString(1, reqMsg.getRequestHeader().getURI().toString());
            psReadCache.setString(2, reqMsg.getRequestHeader().getMethod());

            if (bodiesAsBytes) {
                psReadCache.setBytes(3, reqMsg.getRequestBody().getBytes());
            } else {
                psReadCache.setString(3, new String(reqMsg.getRequestBody().getBytes()));
            }

            psReadCache.setLong(4, ref.getSessionId());

            rs = psReadCache.executeQuery();
            rec = null;

            try {
                do {
                    rec = build(rs);
                    if (rec != null
                            && rec.getHttpMessage().equals(reqMsg)
                            && rec.getHttpMessage().getResponseHeader().getStatusCode()
                                    != HttpStatusCode.NOT_MODIFIED) {
                        return rec;
                    }

                } while (rec != null);

            } finally {
                try {
                    rs.close();
                    psReadCache.close();
                } catch (Exception e) {

                    LOGGER.warn(e.getMessage(), e);
                }
            }

            return null;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized void updateNote(int historyId, String note) throws DatabaseException {
        try {
            psUpdateNote.setString(1, note);
            psUpdateNote.setInt(2, historyId);
            psUpdateNote.execute();
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public int lastIndex() {
        return lastInsertedIndex;
    }
}
