package org.zaproxy.zap.db.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hsqldb.Server;
import org.parosproxy.paros.db.DatabaseServer;

public class SqlDatabaseServer implements DatabaseServer {

    public static final int DEFAULT_SERVER_PORT = 9001;

    private static final Logger LOGGER = LogManager.getLogger(SqlDatabaseServer.class);

    private String dbUrl = null;
    private String dbUser = null;
    private String dbPassword = null;
    private Server dbServer = null;
    private Connection dbConn = null;

    SqlDatabaseServer(String dbname) throws ClassNotFoundException, Exception {
        start(dbname);
    }

    @Override
    public String getUrl() {
        return dbUrl;
    }

    @Override
    public String getUser() {
        return dbUser;
    }

    @Override
    public String getPassword() {
        return dbPassword;
    }

    private void start(String dbname) throws ClassNotFoundException, Exception {
        this.setDbUrl(DbSQL.getSingleton().getDbUrl());
        this.setDbUser(DbSQL.getSingleton().getDbUser());
        this.setDbPassword(DbSQL.getSingleton().getDbPassword());
    }

    void shutdown(boolean compact) throws SQLException {
        if (dbConn != null) {
            dbConn.close();
            dbConn = null;
        }
    }

    public Connection getNewConnection() throws SQLException {
        Connection conn = null;
        for (int i = 0; i < 5; i++) {
            try {
                conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                return conn;
            } catch (SQLException e) {
                LOGGER.warn(e.getMessage(), e);
                if (i == 4) {
                    throw e;
                }
                LOGGER.warn("Recovering {} times", i);
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }
        return conn;
    }

    public Connection getSingletonConnection() throws SQLException {
        if (dbConn == null) {
            dbConn = getNewConnection();
        }

        return dbConn;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public Server getDbServer() {
        return dbServer;
    }

    public void setDbUrl(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void setDbUser(String dbUser) {
        this.dbUser = dbUser;
    }

    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    public void setDbServer(Server dbServer) {
        this.dbServer = dbServer;
    }
}
