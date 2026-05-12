package org.zaproxy.zap.extension.anticsrf;

import java.util.List;
import net.htmlparser.jericho.Source;
import org.apache.commons.httpclient.URIException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.pscan.PassiveScanActions;
import org.zaproxy.zap.extension.pscan.PassiveScanner;
import org.zaproxy.zap.extension.pscan.PluginPassiveScanner;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.utils.Stats;

public class AntiCsrfDetectScanner implements PassiveScanner {

    public static final String ACSRF_STATS_PREFIX = "stats.acsrf.";

    private final ExtensionAntiCSRF extAntiCSRF;
    private PassiveScanActions actions;

    public AntiCsrfDetectScanner(ExtensionAntiCSRF extAntiCSRF) {
        this.extAntiCSRF = extAntiCSRF;
    }

    @Override
    public void setPassiveScanActions(PassiveScanActions actions) {
        this.actions = actions;
    }

    @Override
    public void scanHttpRequestSend(HttpMessage msg, int id) {

    }

    @Override
    public void scanHttpResponseReceive(HttpMessage msg, int id, Source source) {
        List<AntiCsrfToken> list = extAntiCSRF.getTokensFromResponse(msg, source);
        for (AntiCsrfToken token : list) {
            if (this.registerToken(msg.getHistoryRef().getHistoryType())) {
                if (actions != null) {
                    actions.addHistoryTag(msg.getHistoryRef(), ExtensionAntiCSRF.TAG);
                }
                extAntiCSRF.registerAntiCsrfToken(token);
            }

            try {
                Stats.incCounter(
                        SessionStructure.getHostName(msg), ACSRF_STATS_PREFIX + token.getName());
            } catch (URIException e) {

            }
        }
    }

    @Override
    public String getName() {
        return "Anti CSRF Token Detection";
    }

    @Override
    public boolean isEnabled() {

        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {

    }

    private boolean registerToken(int historyType) {
        return PluginPassiveScanner.getDefaultHistoryTypes().contains(historyType);
    }

    @Override
    public boolean appliesToHistoryType(int historyType) {
        return true;
    }
}
