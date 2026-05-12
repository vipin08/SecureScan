package org.zaproxy.zap.db.sql;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HsqldbDatabaseServer extends SqlDatabaseServer {

    public static final int DEFAULT_SERVER_PORT = 9001;

    private static final Logger LOGGER = LogManager.getLogger(HsqldbDatabaseServer.class);

    public HsqldbDatabaseServer(String dbname) throws ClassNotFoundException, Exception {
        super(dbname);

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

        this.setDbUrl("jdbc:hsqldb:file:" + dbname);
        this.setDbUser(DbSQL.getSingleton().getDbUser());
        this.setDbPassword(DbSQL.getSingleton().getDbPassword());

        if (doCompact) {
            shutdown(true);
        }
    }

    @Override
    void shutdown(boolean compact) throws SQLException {
        super.shutdown(compact);
        try (Connection conn = getNewConnection()) {
            String statement;

            if (compact) {

                statement = "SHUTDOWN COMPACT";

            } else {

                statement = "SHUTDOWN";
            }

            try (CallableStatement psCompact = conn.prepareCall(statement)) {
                psCompact.execute();
            }
        }
    }
}
