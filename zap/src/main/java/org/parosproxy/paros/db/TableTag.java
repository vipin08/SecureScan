package org.parosproxy.paros.db;

import java.util.List;

public interface TableTag extends DatabaseListener {

    RecordTag read(long tagId) throws DatabaseException;

    RecordTag insert(long historyId, String tag) throws DatabaseException;

    void delete(long historyId, String tag) throws DatabaseException;

    List<RecordTag> getTagsForHistoryID(long historyId) throws DatabaseException;

    List<String> getAllTags() throws DatabaseException;

    void deleteTagsForHistoryID(long historyId) throws DatabaseException;
}
