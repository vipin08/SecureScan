package org.zaproxy.zap.extension.search;

import org.parosproxy.paros.network.HttpMessage;

public class SearchMatch {

    public enum Location {
        REQUEST_HEAD,
        REQUEST_BODY,
        RESPONSE_HEAD,
        RESPONSE_BODY
    }

    private Location location;
    private int start;
    private int end;
    private HttpMessage message;

    public SearchMatch(HttpMessage message, Location location, int start, int end) {
        this(location, start, end);
        this.message = message;
    }

    public SearchMatch(Location location, int start, int end) {
        super();
        this.location = location;
        this.start = start;
        this.end = end;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public HttpMessage getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "SearchMatch " + location.name() + " " + start + " " + end;
    }
}
