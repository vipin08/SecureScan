package org.zaproxy.zap.control;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.extension.history.ProxyListenerLogEventPublisher;
import org.parosproxy.paros.model.HistoryReferenceEventPublisher;
import org.parosproxy.paros.model.SiteMapEventPublisher;
import org.zaproxy.zap.extension.alert.AlertEventPublisher;
import org.zaproxy.zap.extension.ascan.ActiveScanEventPublisher;
import org.zaproxy.zap.extension.brk.BreakEventPublisher;

public final class CoreFunctionality {

    private static List<Extension> builtInExtensions;

    static {

        ActiveScanEventPublisher.getPublisher();
        AlertEventPublisher.getPublisher();
        BreakEventPublisher.getPublisher();
        HistoryReferenceEventPublisher.getPublisher();
        ProxyListenerLogEventPublisher.getPublisher();
        SiteMapEventPublisher.getPublisher();
    }

    public static List<Extension> getBuiltInExtensions() {
        if (builtInExtensions == null) {
            createExtensions();
        }
        return builtInExtensions;
    }

    private static synchronized void createExtensions() {
        if (builtInExtensions == null) {
            ArrayList<Extension> extensions = new ArrayList<>();
            extensions.add(new org.parosproxy.paros.extension.edit.ExtensionEdit());
            extensions.add(new org.parosproxy.paros.extension.history.ExtensionHistory());
            extensions.add(new org.parosproxy.paros.extension.option.ExtensionOption());
            extensions.add(new org.zaproxy.zap.extension.alert.ExtensionAlert());
            extensions.add(new org.zaproxy.zap.extension.anticsrf.ExtensionAntiCSRF());
            extensions.add(new org.zaproxy.zap.extension.api.ExtensionAPI());
            extensions.add(new org.zaproxy.zap.extension.ascan.ExtensionActiveScan());
            extensions.add(new org.zaproxy.zap.extension.authentication.ExtensionAuthentication());
            extensions.add(new org.zaproxy.zap.extension.authorization.ExtensionAuthorization());
            extensions.add(new org.zaproxy.zap.extension.autoupdate.ExtensionAutoUpdate());
            extensions.add(new org.zaproxy.zap.extension.brk.ExtensionBreak());
            extensions.add(new org.zaproxy.zap.extension.compare.ExtensionCompare());
            extensions.add(new org.zaproxy.zap.extension.ext.ExtensionExtension());
            extensions.add(new org.zaproxy.zap.extension.forceduser.ExtensionForcedUser());
            extensions.add(new org.zaproxy.zap.extension.help.ExtensionHelp());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.component.all
                            .ExtensionHttpPanelComponentAll());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.view.hex.ExtensionHttpPanelHexView());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.view.image
                            .ExtensionHttpPanelImageView());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.view.paramtable
                            .ExtensionHttpPanelRequestFormTableView());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.view.paramtable
                            .ExtensionHttpPanelRequestQueryCookieTableView());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.view.posttable
                            .ExtensionRequestPostTableView());
            extensions.add(
                    new org.zaproxy.zap.extension.httppanel.view.syntaxhighlight
                            .ExtensionHttpPanelSyntaxHighlightTextView());
            extensions.add(new org.zaproxy.zap.extension.httpsessions.ExtensionHttpSessions());
            extensions.add(new org.zaproxy.zap.extension.keyboard.ExtensionKeyboard());
            extensions.add(new org.zaproxy.zap.extension.params.ExtensionParams());
            extensions.add(new org.zaproxy.zap.extension.pscan.ExtensionPassiveScan());
            extensions.add(new org.zaproxy.zap.extension.ruleconfig.ExtensionRuleConfig());
            extensions.add(new org.zaproxy.zap.extension.script.ExtensionScript());
            extensions.add(new org.zaproxy.zap.extension.search.ExtensionSearch());
            extensions.add(new org.zaproxy.zap.extension.sessions.ExtensionSessionManagement());
            extensions.add(new org.zaproxy.zap.extension.siterefresh.ExtensionSitesRefresh());
            extensions.add(new org.zaproxy.zap.extension.stats.ExtensionStats());
            extensions.add(new org.zaproxy.zap.extension.stdmenus.ExtensionStdMenus());
            extensions.add(new org.zaproxy.zap.extension.uiutils.ExtensionUiUtils());
            extensions.add(new org.zaproxy.zap.extension.users.ExtensionUserManagement());
            extensions.add(new org.zaproxy.zap.extension.custompages.ExtensionCustomPages());
            extensions.trimToSize();

            builtInExtensions = Collections.unmodifiableList(extensions);
        }
    }

    @Deprecated(since = "2.15.0", forRemoval = true)
    public static List<org.zaproxy.zap.extension.pscan.PluginPassiveScanner>
            getBuiltInPassiveScanRules() {
        return List.of();
    }
}
