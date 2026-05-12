package org.zaproxy.zap.db.sql;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.parosproxy.paros.db.AbstractDatabase;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.DatabaseListener;
import org.parosproxy.paros.db.DatabaseServer;
import org.parosproxy.paros.db.TableAlert;
import org.parosproxy.paros.db.TableContext;
import org.parosproxy.paros.db.TableHistory;
import org.parosproxy.paros.db.TableParam;
import org.parosproxy.paros.db.TableScan;
import org.parosproxy.paros.db.TableSession;
import org.parosproxy.paros.db.TableSessionUrl;
import org.parosproxy.paros.db.TableStructure;
import org.parosproxy.paros.db.TableTag;
import org.parosproxy.paros.extension.option.DatabaseParam;
import org.zaproxy.zap.db.TableAlertTag;

public class SqlDatabase extends AbstractDatabase {

    private SqlDatabaseServer databaseServer = null;
    private TableHistory tableHistory = null;
    private TableSession tableSession = null;
    private TableAlert tableAlert = null;
    private TableAlertTag tableAlertTag = null;
    private TableScan tableScan = null;
    private TableTag tableTag = null;
    private TableSessionUrl tableSessionUrl = null;
    private TableParam tableParam = null;
    private TableContext tableContext = null;
    private TableStructure tableStructure = null;

    private final List<DatabaseListener> internalDatabaseListeners = new ArrayList<>();

    public SqlDatabase() {

        tableAlert = new SqlTableAlert();
        tableAlertTag = new SqlTableAlertTag();
        tableContext = new SqlTableContext();
        tableHistory = new SqlTableHistory();
        tableParam = new SqlTableParam();
        tableScan = new SqlTableScan();
        tableSession = new SqlTableSession();
        tableSessionUrl = new SqlTableSessionUrl();
        tableTag = new SqlTableTag();
        tableStructure = new SqlTableStructure();

        internalDatabaseListeners.add(DbSQL.getSingleton());
        internalDatabaseListeners.add(tableHistory);
        internalDatabaseListeners.add(tableSession);
        internalDatabaseListeners.add(tableAlert);
        internalDatabaseListeners.add(tableAlertTag);
        internalDatabaseListeners.add(tableScan);
        internalDatabaseListeners.add(tableTag);
        internalDatabaseListeners.add(tableSessionUrl);
        internalDatabaseListeners.add(tableParam);
        internalDatabaseListeners.add(tableContext);
        internalDatabaseListeners.add(tableStructure);
    }

    @Override
    public void setDatabaseOptions(DatabaseParam options) {
        Objects.requireNonNull(options);
        tableHistory.setDatabaseOptions(options);
    }

    @Override
    public DatabaseServer getDatabaseServer() {
        return databaseServer;
    }

    protected void setDatabaseServer(SqlDatabaseServer databaseServer) {
        this.databaseServer = databaseServer;
    }

    @Override
    public TableHistory getTableHistory() {
        return tableHistory;
    }

    @Override
    public TableSession getTableSession() {
        return tableSession;
    }

    @Override
    public final void open(String path) throws Exception {

        getLogger().debug("open {}", path);
        setDatabaseServer(createDatabaseServer(path));
        notifyListenersDatabaseOpen(internalDatabaseListeners, getDatabaseServer());
        notifyListenersDatabaseOpen(getDatabaseServer());
    }

    protected SqlDatabaseServer createDatabaseServer(String path) throws Exception {
        return new SqlDatabaseServer(path);
    }

    @Override
    public void deleteSession(String sessionName) {
        getLogger().debug("deleteSession {}", sessionName);
        if (databaseServer == null) {
            return;
        }
        databaseServer = null;
    }

    @Override
    public void close(boolean compact, boolean cleanup) {

        getLogger().debug("close");
        if (databaseServer == null) {
            return;
        }

        super.close(compact, cleanup);

        try {

            if (cleanup) {

                getTableHistory().deleteTemporary();
            }
        } catch (Exception e) {

            getLogger().error(e.getMessage(), e);
        }
    }

    public boolean isFileBased() {
        return false;
    }

    @Override
    public TableAlert getTableAlert() {
        return tableAlert;
    }

    @Override
    public void setTableAlert(TableAlert tableAlert) {
        this.tableAlert = tableAlert;
    }

    @Override
    public TableAlertTag getTableAlertTag() {
        return tableAlertTag;
    }

    @Override
    public void setTableAlertTag(TableAlertTag tableAlertTag) {
        this.tableAlertTag = tableAlertTag;
    }

    @Override
    public TableScan getTableScan() {
        return tableScan;
    }

    @Override
    public void setTableScan(TableScan tableScan) {
        this.tableScan = tableScan;
    }

    @Override
    public TableTag getTableTag() {
        return tableTag;
    }

    @Override
    public void setTableTag(TableTag tableTag) {
        this.tableTag = tableTag;
    }

    @Override
    public TableSessionUrl getTableSessionUrl() {
        return tableSessionUrl;
    }

    @Override
    public void setTableSessionUrl(TableSessionUrl tableSessionUrl) {
        this.tableSessionUrl = tableSessionUrl;
    }

    @Override
    public TableParam getTableParam() {
        return tableParam;
    }

    @Override
    public TableContext getTableContext() {
        return tableContext;
    }

    @Override
    public TableStructure getTableStructure() {
        return tableStructure;
    }

    @Override
    public String getType() {
        return DbSQL.getDbType();
    }

    @Override
    public void discardSession(long sessionId) throws DatabaseException {
        if (!isFileBased()) {
            getTableHistory().deleteHistorySession(sessionId);
        }
    }
}
