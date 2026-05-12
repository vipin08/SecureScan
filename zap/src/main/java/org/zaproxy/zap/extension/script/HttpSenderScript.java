package org.zaproxy.zap.extension.script;

import javax.script.ScriptException;
import org.parosproxy.paros.network.HttpMessage;

public interface HttpSenderScript {

    void sendingRequest(HttpMessage msg, int initiator, HttpSenderScriptHelper helper)
            throws ScriptException;

    void responseReceived(HttpMessage msg, int initiator, HttpSenderScriptHelper helper)
            throws ScriptException;
}
