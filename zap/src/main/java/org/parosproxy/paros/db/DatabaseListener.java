package org.parosproxy.paros.db;

public interface DatabaseListener {

    void databaseOpen(DatabaseServer dbServer)
            throws DatabaseException, DatabaseUnsupportedException;

    default void closing(DatabaseServer db) throws DatabaseException {}
}
