package org.parosproxy.paros.db;

import java.util.List;

public interface TableSession extends DatabaseListener {

    void insert(long sessionId, String sessionName) throws DatabaseException;

    void update(long sessionId, String sessionName) throws DatabaseException;

    List<RecordSession> listSessions() throws DatabaseException;
}
