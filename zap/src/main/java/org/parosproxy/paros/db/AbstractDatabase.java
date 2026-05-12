package org.parosproxy.paros.db;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractDatabase implements Database {

    @Deprecated
    protected final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(getClass());

    private final Logger logger2 = LogManager.getLogger(getClass());

    private final List<DatabaseListener> databaseListeners;

    public AbstractDatabase() {
        databaseListeners = new ArrayList<>();
    }

    protected Logger getLogger() {
        return logger2;
    }

    protected List<DatabaseListener> getDatabaseListeners() {
        return databaseListeners;
    }

    @Override
    public void addDatabaseListener(DatabaseListener listener) {
        databaseListeners.add(listener);
    }

    @Override
    public void removeDatabaseListener(DatabaseListener listener) {
        notifyClosing(listener);
        databaseListeners.remove(listener);
    }

    private void notifyClosing(DatabaseListener listener) {
        try {
            listener.closing(getDatabaseServer());
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
        }
    }

    @Override
    public void close(boolean compact) {
        close(compact, true);
    }

    @Override
    public void close(boolean compact, boolean cleanup) {
        for (DatabaseListener listener : databaseListeners) {
            notifyClosing(listener);
        }
        removeDatabaseListeners();
    }

    protected void removeDatabaseListeners() {
        databaseListeners.clear();
    }

    protected void notifyListenersDatabaseOpen(
            Collection<DatabaseListener> listeners, DatabaseServer databaseServer)
            throws DatabaseException {
        for (DatabaseListener databaseListener : listeners) {
            try {
                databaseListener.databaseOpen(databaseServer);
            } catch (DatabaseUnsupportedException e) {
                getLogger().error(e.getMessage(), e);
            }
        }
    }

    protected void notifyListenersDatabaseOpen(DatabaseServer databaseServer)
            throws DatabaseException {
        notifyListenersDatabaseOpen(databaseListeners, databaseServer);
    }
}
