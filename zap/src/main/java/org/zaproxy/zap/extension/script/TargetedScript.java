package org.zaproxy.zap.extension.script;

import javax.script.ScriptException;
import org.parosproxy.paros.network.HttpMessage;

public interface TargetedScript {

    void invokeWith(HttpMessage msg) throws ScriptException;
}
