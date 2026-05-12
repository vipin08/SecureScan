package org.zaproxy.zap.model;

public interface HttpMessageLocation extends MessageLocation {

    public enum Location {
        REQUEST_HEADER,
        REQUEST_BODY,
        RESPONSE_HEADER,
        RESPONSE_BODY
    }

    Location getLocation();
}
