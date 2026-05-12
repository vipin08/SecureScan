package org.zaproxy.zap.control;

import org.apache.commons.configuration.HierarchicalConfiguration;

public class ZapVersionsAddOnEntry extends BaseZapAddOnXmlData {

    private static final String FILE = "file";
    private static final String SIZE = "size";
    private static final String INFO = "info";
    private static final String DATE = "date";
    private static final String HASH = "hash";

    private String file;
    private long size;
    private String info;
    private String date;
    private String hash;

    public ZapVersionsAddOnEntry(HierarchicalConfiguration node) {
        super(node);
    }

    @Override
    protected void readAdditionalData(HierarchicalConfiguration zapAddOnData) {
        file = zapAddOnData.getString(FILE);
        size = zapAddOnData.getLong(SIZE);
        info = zapAddOnData.getString(INFO);
        date = zapAddOnData.getString(DATE, null);
        hash = zapAddOnData.getString(HASH, null);
    }

    public String getFile() {
        return file;
    }

    public long getSize() {
        return size;
    }

    public String getInfo() {
        return info;
    }

    public String getDate() {
        return date;
    }

    public String getHash() {
        return hash;
    }
}
