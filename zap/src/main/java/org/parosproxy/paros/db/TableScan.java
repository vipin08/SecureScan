package org.parosproxy.paros.db;

public interface TableScan extends DatabaseListener {

    RecordScan getLatestScan() throws DatabaseException;

    RecordScan read(int scanId) throws DatabaseException;

    RecordScan insert(long sessionId, String scanName) throws DatabaseException;
}
