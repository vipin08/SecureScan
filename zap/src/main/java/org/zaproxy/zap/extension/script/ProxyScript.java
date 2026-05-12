package org.zaproxy.zap.extension.script;

import javax.script.ScriptException;
import org.parosproxy.paros.network.HttpMessage;

public interface ProxyScript {

    boolean proxyRequest(HttpMessage msg) throws ScriptException;

    boolean proxyResponse(HttpMessage msg) throws ScriptException;
}
