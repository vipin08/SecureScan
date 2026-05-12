package org.zaproxy.zap.extension.params;

import net.htmlparser.jericho.Source;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.pscan.PassiveScanner;
import org.zaproxy.zap.extension.pscan.PluginPassiveScanner;

public class ParamScanner implements PassiveScanner {

    private final ExtensionParams extParams;

    public ParamScanner(ExtensionParams extParams) {
        this.extParams = extParams;
    }

    @Override
    public void scanHttpRequestSend(HttpMessage msg, int id) {
        extParams.onHttpRequestSend(msg);
    }

    @Override
    public void scanHttpResponseReceive(HttpMessage msg, int id, Source source) {
        extParams.onHttpResponseReceive(msg);
    }

    @Override
    public String getName() {
        return "Parameter Scanner";
    }

    @Override
    public boolean isEnabled() {

        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {

    }

    @Override
    public boolean appliesToHistoryType(int historyType) {
        return PluginPassiveScanner.getDefaultHistoryTypes().contains(historyType);
    }
}
