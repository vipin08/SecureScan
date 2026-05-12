package org.parosproxy.paros.db;

public class RecordTag {

    private long tagId = 0;
    private long historyId = 0;
    private String tag = "";

    public RecordTag(long tagId, long historyId, String tag) {
        super();
        setTagId(tagId);
        setHistoryId(historyId);
        setTag(tag);
    }

    public long getTagId() {
        return tagId;
    }

    public void setTagId(long tagId) {
        this.tagId = tagId;
    }

    public long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(long historyId) {
        this.historyId = historyId;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }
}
