package org.zaproxy.zap.extension.script;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.extension.script.ScriptsCache.Configuration;
import org.zaproxy.zap.network.HttpSenderListener;

class HttpSenderScriptListener implements HttpSenderListener {

    private final ScriptsCache<HttpSenderScript> scriptsCache;

    public HttpSenderScriptListener(ExtensionScript extension) {
        this.scriptsCache =
                extension.createScriptsCache(
                        Configuration.<HttpSenderScript>builder()
                                .setScriptType(ExtensionScript.TYPE_HTTP_SENDER)
                                .setTargetInterface(HttpSenderScript.class)
                                .setInterfaceErrorMessageProvider(
                                        sw ->
                                                Constant.messages.getString(
                                                        "script.interface.httpsender.error"))
                                .build());
    }

    @Override
    public int getListenerOrder() {
        return Integer.MAX_VALUE;
    }

    @Override
    public void onHttpRequestSend(HttpMessage msg, int initiator, HttpSender sender) {
        scriptsCache.refresh();

        HttpSenderScriptHelper scriptHelper = new HttpSenderScriptHelper(sender);
        scriptsCache.execute(script -> script.sendingRequest(msg, initiator, scriptHelper));
    }

    @Override
    public void onHttpResponseReceive(HttpMessage msg, int initiator, HttpSender sender) {
        HttpSenderScriptHelper scriptHelper = new HttpSenderScriptHelper(sender);
        scriptsCache.execute(script -> script.responseReceived(msg, initiator, scriptHelper));
    }
}
