package org.zaproxy.zap.tasks.internal;

public class MarketplaceAddOn {

    private final String id;
    private final String url;
    private final String hash;

    public MarketplaceAddOn(String id, String url, String hash) {
        this.id = id;
        this.url = url;
        this.hash = hash;
    }

    public String getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getHash() {
        return hash;
    }
}
