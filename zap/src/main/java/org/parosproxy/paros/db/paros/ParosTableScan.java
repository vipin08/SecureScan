package org.parosproxy.paros.db.paros;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordScan;
import org.parosproxy.paros.db.TableScan;

public class ParosTableScan extends ParosAbstractTable implements TableScan {

    private static final String TABLE_NAME = "SCAN";

    private static final String SCANID = "SCANID";
    private static final String SESSIONID = "SESSIONID";
    private static final String SCANNAME = "SCANNAME";
    private static final String SCANTIME = "SCANTIME";

    private PreparedStatement psRead = null;
    private PreparedStatement psInsert = null;
    private CallableStatement psGetIdLastInsert = null;

    public ParosTableScan() {}

    @Override
    protected void reconnect(Connection conn) throws DatabaseException {
        try {
            psRead =
                    conn.prepareStatement(
                            "SELECT * FROM " + TABLE_NAME + " WHERE " + SCANID + " = ?");
            psInsert =
                    conn.prepareStatement(
                            "INSERT INTO SCAN (" + SESSIONID + "," + SCANNAME + ") VALUES (?, ?)");
            psGetIdLastInsert = conn.prepareCall("CALL IDENTITY();");
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized RecordScan getLatestScan() throws DatabaseException {
        try {
            try (PreparedStatement psLatest =
                    getConnection()
                            .prepareStatement(
                                    "SELECT * FROM SCAN WHERE SCANID = (SELECT MAX(B.SCANID) FROM SCAN AS B)")) {
                try (ResultSet rs = psLatest.executeQuery()) {
                    RecordScan result = build(rs);
                    return result;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized RecordScan read(int scanId) throws DatabaseException {
        try {
            psRead.setInt(1, scanId);

            try (ResultSet rs = psRead.executeQuery()) {
                RecordScan result = build(rs);
                return result;
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    @Override
    public synchronized RecordScan insert(long sessionId, String scanName)
            throws DatabaseException {
        try {
            psInsert.setLong(1, sessionId);
            psInsert.setString(2, scanName);
            psInsert.executeUpdate();

            int id;
            try (ResultSet rs = psGetIdLastInsert.executeQuery()) {
                rs.next();
                id = rs.getInt(1);
            }
            return read(id);
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    private RecordScan build(ResultSet rs) throws DatabaseException {
        try {
            RecordScan scan = null;
            if (rs.next()) {
                scan =
                        new RecordScan(
                                rs.getInt(SCANID), rs.getString(SCANNAME), rs.getDate(SCANTIME));
            }
            rs.close();
            return scan;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }
}
