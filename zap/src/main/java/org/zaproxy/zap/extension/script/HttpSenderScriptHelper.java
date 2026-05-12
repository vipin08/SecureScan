package org.zaproxy.zap.extension.script;

import org.parosproxy.paros.network.HttpSender;

public class HttpSenderScriptHelper {

    private HttpSender httpSender;

    public HttpSenderScriptHelper(HttpSender httpSender) {
        super();
        this.httpSender = httpSender;
    }

    public HttpSender getHttpSender() {
        return httpSender;
    }
}
