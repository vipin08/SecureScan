package org.parosproxy.paros.db;

import java.util.List;

public interface TableSessionUrl extends DatabaseListener {

    RecordSessionUrl read(long urlId) throws DatabaseException;

    RecordSessionUrl insert(int type, String url) throws DatabaseException;

    void delete(int type, String url) throws DatabaseException;

    void deleteAllUrlsForType(int type) throws DatabaseException;

    List<RecordSessionUrl> getUrlsForType(int type) throws DatabaseException;

    void setUrls(int type, List<String> urls) throws DatabaseException;
}
