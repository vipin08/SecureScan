package org.zaproxy.zap.session;

import org.apache.commons.httpclient.HttpState;

public abstract class WebSession {

    private String name;
    private HttpState state;

    public WebSession(String name, HttpState state) {
        this.name = name;
        this.state = state;
    }

    public HttpState getHttpState() {
        return state;
    }

    public String getName() {
        return name;
    }
}
