package org.zaproxy.zap.db;

import java.util.List;
import java.util.Map;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.DatabaseListener;

public interface TableAlertTag extends DatabaseListener {

    RecordAlertTag read(long tagId) throws DatabaseException;

    RecordAlertTag read(long alertId, String key) throws DatabaseException;

    RecordAlertTag insertOrUpdate(long alertId, String key, String value) throws DatabaseException;

    Map<String, String> getTagsByAlertId(long alertId) throws DatabaseException;

    Map<String, String> getAllTags() throws DatabaseException;

    List<RecordAlertTag> getAllRecords() throws DatabaseException;

    void delete(long tagId) throws DatabaseException;

    void delete(long alertId, String key) throws DatabaseException;

    void deleteAllTagsForAlert(long alertId) throws DatabaseException;

    int deleteAllTags() throws DatabaseException;
}
