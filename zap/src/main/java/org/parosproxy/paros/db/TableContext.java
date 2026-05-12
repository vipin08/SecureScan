package org.parosproxy.paros.db;

import java.util.List;

public interface TableContext extends DatabaseListener {

    RecordContext read(long dataId) throws DatabaseException;

    RecordContext insert(int contextId, int type, String url) throws DatabaseException;

    void delete(int contextId, int type, String data) throws DatabaseException;

    void deleteAllDataForContextAndType(int contextId, int type) throws DatabaseException;

    void deleteAllDataForContext(int contextId) throws DatabaseException;

    List<RecordContext> getAllData() throws DatabaseException;

    List<RecordContext> getDataForContext(int contextId) throws DatabaseException;

    List<RecordContext> getDataForContextAndType(int contextId, int type) throws DatabaseException;

    void setData(int contextId, int type, List<String> dataList) throws DatabaseException;
}
