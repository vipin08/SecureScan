package org.parosproxy.paros.db;

import java.util.List;

public interface TableParam extends DatabaseListener {

    RecordParam read(long urlId) throws DatabaseException;

    List<RecordParam> getAll() throws DatabaseException;

    RecordParam insert(String site, String type, String name, int used, String flags, String values)
            throws DatabaseException;

    void update(long paramId, int used, String flags, String values) throws DatabaseException;
}
