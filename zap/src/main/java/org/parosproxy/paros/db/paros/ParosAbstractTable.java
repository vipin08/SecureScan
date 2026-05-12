package org.parosproxy.paros.db.paros;

import java.sql.Connection;
import java.sql.SQLException;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.DatabaseListener;
import org.parosproxy.paros.db.DatabaseServer;
import org.parosproxy.paros.db.DatabaseUnsupportedException;

public abstract class ParosAbstractTable implements DatabaseListener {

    private Connection connection = null;
    private ParosDatabaseServer server = null;

    public ParosAbstractTable() {}

    @Override
    public void databaseOpen(DatabaseServer server)
            throws DatabaseException, DatabaseUnsupportedException {
        if (!(server instanceof ParosDatabaseServer)) {
            throw new DatabaseUnsupportedException();
        }
        this.server = (ParosDatabaseServer) server;
        connection = null;
        reconnect(getConnection());
    }

    protected Connection getConnection() throws DatabaseException {
        try {
            if (connection == null) {
                connection = server.getNewConnection();
            }
            return connection;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    protected abstract void reconnect(Connection connection) throws DatabaseException;
}
