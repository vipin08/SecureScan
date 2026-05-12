package org.parosproxy.paros.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DbUtils {

    private static final Logger LOGGER = LogManager.getLogger(DbUtils.class);

    private DbUtils() {}

    public static boolean hasTable(final Connection connection, final String tableName)
            throws SQLException {
        boolean hasTable = false;

        ResultSet rs = null;
        try {
            rs = connection.getMetaData().getTables(null, null, tableName, null);
            if (rs.next()) {
                hasTable = true;
            }
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }

        return hasTable;
    }

    public static boolean hasColumn(
            final Connection connection, final String tableName, final String columnName)
            throws SQLException {
        boolean hasColumn = false;

        ResultSet rs = null;
        try {
            rs = connection.getMetaData().getColumns(null, null, tableName, columnName);
            if (rs.next()) {
                hasColumn = true;
            }
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }

        return hasColumn;
    }

    public static boolean hasIndex(
            final Connection connection, final String tableName, final String indexName)
            throws SQLException {
        boolean hasIndex = false;

        ResultSet rs = null;
        try {
            rs = connection.getMetaData().getIndexInfo(null, null, tableName, false, false);
            while (rs.next()) {
                if (indexName.equals(rs.getString("INDEX_NAME"))) {
                    hasIndex = true;
                    break;
                }
            }
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }

        return hasIndex;
    }

    public static int getColumnType(
            final Connection connection, final String tableName, final String columnName)
            throws SQLException {
        int columnType = -1;

        ResultSet rs = null;
        try {
            rs = connection.getMetaData().getColumns(null, null, tableName, columnName);
            if (rs.next()) {
                columnType = rs.getInt("SQL_DATA_TYPE");
            }
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }

        return columnType;
    }

    public static int getColumnSize(
            final Connection connection, final String tableName, final String columnName)
            throws SQLException {
        int columnSize = -1;

        ResultSet rs = null;
        try {
            rs = connection.getMetaData().getColumns(null, null, tableName, columnName);
            if (rs.next()) {
                columnSize = rs.getInt("COLUMN_SIZE");
            }
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }

        return columnSize;
    }

    @Deprecated
    public static void executeAndClose(final PreparedStatement preparedStatement)
            throws SQLException {
        try {
            preparedStatement.execute();
        } finally {
            try {
                preparedStatement.close();
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }
    }

    public static void execute(final Connection connection, final String sql) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.execute();
        }
    }

    @Deprecated
    public static void executeUpdateAndClose(PreparedStatement preparedStatement)
            throws SQLException {
        try {
            preparedStatement.executeUpdate();
        } finally {
            try {
                preparedStatement.close();
            } catch (SQLException e) {
                LOGGER.debug(e.getMessage(), e);
            }
        }
    }

    public static void executeUpdate(final Connection connection, final String sql)
            throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.executeUpdate();
        }
    }
}
