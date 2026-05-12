package org.parosproxy.paros.db.paros;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hsqldb.Server;
import org.parosproxy.paros.db.DatabaseServer;
import org.parosproxy.paros.extension.option.DatabaseParam;

public class ParosDatabaseServer implements DatabaseServer {

    public static final int DEFAULT_SERVER_PORT = 9001;

    private static final Logger LOGGER = LogManager.getLogger(ParosDatabaseServer.class);

    String mUrl;
    String mUser = "sa";
    String mPassword = "";
    Server mServer = null;
    Connection mConn = null;

    private final DatabaseParam databaseOptions;

    ParosDatabaseServer(String dbname, DatabaseParam databaseOptions)
            throws ClassNotFoundException, Exception {
        if (databaseOptions == null) {
            throw new IllegalArgumentException("Parameter databaseOptions must not be null.");
        }
        this.databaseOptions = databaseOptions;
        start(dbname);
    }

    @Override
    public String getUrl() {
        return mUrl;
    }

    @Override
    public String getUser() {
        return mUser;
    }

    @Override
    public String getPassword() {
        return mPassword;
    }

    private void start(String dbname) throws ClassNotFoundException, Exception {

        dbname = dbname.replaceAll("\\\\", "/");

        boolean doCompact = false;
        File propsFile = new File(dbname + ".properties");
        if (propsFile.exists()) {
            Properties dbProps = new Properties();
            InputStream propsStream = null;
            try {
                propsStream = new FileInputStream(propsFile);
                dbProps.load(propsStream);
            } finally {
                try {
                    if (propsStream != null) {
                        propsStream.close();
                    }
                } catch (IOException e) {
                    LOGGER.debug(e.getMessage(), e);
                }
            }
            String version = (String) dbProps.get("version");
            if (version.charAt(0) < '2') {

                doCompact = true;
            }
        }

        mUrl = "jdbc:hsqldb:file:" + dbname;

        Class.forName("org.hsqldb.jdbcDriver");

        mConn = DriverManager.getConnection(mUrl, mUser, mPassword);

        if (doCompact) {
            shutdown(true);
            mConn = DriverManager.getConnection(mUrl, mUser, mPassword);
        }

        String query =
                "SET FILES LOG " + (databaseOptions.isRecoveryLogEnabled() ? "TRUE" : "FALSE");
        try (Statement stmt = getSingletonConnection().createStatement()) {
            stmt.executeUpdate(query);
        }
    }

    void shutdown(boolean compact) throws SQLException {
        Connection conn = getSingletonConnection();

        CallableStatement psCompact = null;

        if (compact) {

            psCompact = conn.prepareCall("SHUTDOWN COMPACT");

        } else {

            psCompact = conn.prepareCall("SHUTDOWN");
        }

        psCompact.execute();
        psCompact.close();
        mConn.close();
        mConn = null;
    }

    public Connection getNewConnection() throws SQLException {

        Connection conn = null;
        for (int i = 0; i < 5; i++) {
            try {
                conn = DriverManager.getConnection(mUrl, mUser, mPassword);
                return conn;
            } catch (SQLException e) {

                LOGGER.warn(e.getMessage(), e);
                if (i == 4) {
                    throw e;
                }

                LOGGER.warn("Recovering {} times.", i);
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
        if (mConn == null) {
            mConn = getNewConnection();
        }

        return mConn;
    }
}
