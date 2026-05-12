package org.zaproxy.zap.db;

public class RecordAlertTag {

    private long tagId = 0;
    private long alertId = 0;
    private String key = "";
    private String value = "";

    public RecordAlertTag(long tagId, long alertId, String key, String value) {
        setTagId(tagId);
        setAlertId(alertId);
        setKey(key);
        setValue(value);
    }

    public long getTagId() {
        return tagId;
    }

    public void setTagId(long tagId) {
        this.tagId = tagId;
    }

    public long getAlertId() {
        return alertId;
    }

    public void setAlertId(long alertId) {
        this.alertId = alertId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
