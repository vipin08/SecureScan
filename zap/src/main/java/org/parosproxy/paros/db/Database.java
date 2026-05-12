package org.parosproxy.paros.db;

import org.parosproxy.paros.extension.option.DatabaseParam;
import org.zaproxy.zap.db.TableAlertTag;

public interface Database {

    public static final String DB_TYPE_HSQLDB = "hsqldb";

    default void setDatabaseOptions(DatabaseParam options) {}

    DatabaseServer getDatabaseServer();

    TableHistory getTableHistory();

    TableSession getTableSession();

    void addDatabaseListener(DatabaseListener listener);

    void removeDatabaseListener(DatabaseListener listener);

    void open(String path) throws ClassNotFoundException, Exception;

    void close(boolean compact);

    void deleteSession(String sessionName);

    void close(boolean compact, boolean cleanup);

    TableAlert getTableAlert();

    void setTableAlert(TableAlert tableAlert);

    TableAlertTag getTableAlertTag();

    void setTableAlertTag(TableAlertTag tableAlertTag);

    TableScan getTableScan();

    void setTableScan(TableScan tableScan);

    TableTag getTableTag();

    void setTableTag(TableTag tableTag);

    TableSessionUrl getTableSessionUrl();

    void setTableSessionUrl(TableSessionUrl tableSessionUrl);

    TableParam getTableParam();

    TableContext getTableContext();

    TableStructure getTableStructure();

    String getType();

    void discardSession(long sessionId) throws DatabaseException;
}
