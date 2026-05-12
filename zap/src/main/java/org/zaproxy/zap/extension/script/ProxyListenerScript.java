package org.zaproxy.zap.extension.script;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.proxy.ProxyListener;
import org.parosproxy.paros.extension.history.ProxyListenerLog;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.script.ScriptsCache.CachedScript;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;

public class ProxyListenerScript implements ProxyListener {

    public static final int PROXY_LISTENER_ORDER = ProxyListenerLog.PROXY_LISTENER_ORDER - 2;

    private final ExtensionScript extension;
    private final ScriptsCache<ProxyScript> scripts;

    public ProxyListenerScript(ExtensionScript extension) {
        this.extension = extension;
        this.scripts =
                extension.createScriptsCache(
                        Configuration.<ProxyScript>builder()
                                .setScriptType(ExtensionScript.TYPE_PROXY)
                                .setTargetInterface(ProxyScript.class)
                                .setInterfaceErrorMessageProvider(
                                        sw ->
                                                Constant.messages.getString(
                                                        "script.interface.proxy.error"))
                                .build());
    }

    @Override
    public int getArrangeableListenerOrder() {
        return PROXY_LISTENER_ORDER;
    }

    @Override
    public boolean onHttpRequestSend(HttpMessage msg) {
        scripts.refresh();

        return invokeProxyScripts(msg, true);
    }

    private boolean invokeProxyScripts(HttpMessage msg, boolean request) {
        for (CachedScript<ProxyScript> cachedScript : scripts.getCachedScripts()) {
            ProxyScript script = cachedScript.getScript();
            try {
                boolean forwardMessage =
                        cachedScript.execute(
                                () ->
                                        request
                                                ? script.proxyRequest(msg)
                                                : script.proxyResponse(msg));
                if (!forwardMessage) {
                    return false;
                }
            } catch (Exception e) {
                extension.handleScriptException(cachedScript.getScriptWrapper(), e);
            }
        }

        return true;
    }

    @Override
    public boolean onHttpResponseReceive(HttpMessage msg) {
        return invokeProxyScripts(msg, false);
    }
}
