package org.parosproxy.paros.core.scanner;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.apache.commons.httpclient.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.ThreadPool;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.extension.alert.ExtensionAlert;
import org.zaproxy.zap.extension.ascan.ScanPolicy;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.extension.ascan.filters.ScanFilter;
import org.zaproxy.zap.extension.custompages.CustomPage;
import org.zaproxy.zap.extension.ruleconfig.RuleConfig;
import org.zaproxy.zap.extension.ruleconfig.RuleConfigParam;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.model.StructuralNode;
import org.zaproxy.zap.model.TechSet;
import org.zaproxy.zap.network.HttpRedirectionValidator;
import org.zaproxy.zap.network.HttpRequestConfig;
import org.zaproxy.zap.users.User;

public class HostProcess implements Runnable {

    private static final Logger LOGGER = LogManager.getLogger(HostProcess.class);
    private static final DecimalFormat decimalFormat = new java.text.DecimalFormat("###0.###");

    private List<StructuralNode> startNodes;
    private boolean isStop = false;
    private PluginFactory pluginFactory;
    private ScannerParam scannerParam = null;
    private HttpSender httpSender = null;
    private ThreadPool threadPool = null;
    private Scanner parentScanner = null;
    private String hostAndPort = "";
    private Analyser analyser = null;
    private Kb kb = null;
    private User user = null;
    private TechSet techSet;
    private RuleConfigParam ruleConfigParam;
    private String stopReason = null;
    private Context context;

    private final Map<Integer, PluginStats> mapPluginStats = new HashMap<>();

    private long hostProcessStartTime = 0;

    private int nodeInScopeCount = 0;
    private int percentage = 0;

    private int requestCount;

    private int alertCount;

    private int newAlertCount = 0;

    private int messageIdToHostScan;

    private List<Integer> messagesIdsToAppScan;

    private HttpRequestConfig redirectRequestConfig;

    private HttpRedirectionValidator redirectionValidator;

    @Deprecated
    public HostProcess(
            String hostAndPort,
            Scanner parentScanner,
            ScannerParam scannerParam,
            org.parosproxy.paros.network.ConnectionParam connectionParam,
            ScanPolicy scanPolicy) {
        this(hostAndPort, parentScanner, scannerParam, connectionParam, scanPolicy, null);
    }

    @Deprecated
    public HostProcess(
            String hostAndPort,
            Scanner parentScanner,
            ScannerParam scannerParam,
            org.parosproxy.paros.network.ConnectionParam connectionParam,
            ScanPolicy scanPolicy,
            RuleConfigParam ruleConfigParam) {
        this(hostAndPort, parentScanner, scannerParam, scanPolicy, ruleConfigParam);
    }

    public HostProcess(
            String hostAndPort,
            Scanner parentScanner,
            ScannerParam scannerParam,
            ScanPolicy scanPolicy,
            RuleConfigParam ruleConfigParam) {

        super();
        this.hostAndPort = hostAndPort;
        this.parentScanner = parentScanner;
        this.scannerParam = scannerParam;
        this.pluginFactory = scanPolicy.getPluginFactory().clone();
        this.ruleConfigParam = ruleConfigParam;
        this.messageIdToHostScan = -1;
        this.messagesIdsToAppScan = new ArrayList<>();
        this.startNodes = new ArrayList<>();

        httpSender = new HttpSender(HttpSender.ACTIVE_SCANNER_INITIATOR);
        httpSender.setUser(this.user);
        httpSender.setRemoveUserDefinedAuthHeaders(true);

        threadPool = new ThreadPool(scannerParam.getThreadPerHost(), "ZAP-ActiveScanner-");
        this.techSet = TechSet.getAllTech();
    }

    public void setStartNode(StructuralNode startNode) {
        this.startNodes.clear();
        this.startNodes.add(startNode);
    }

    public void addStartNode(StructuralNode startNode) {
        this.startNodes.add(startNode);
    }

    public void stop() {
        isStop = true;
        getAnalyser().stop();
    }

    @Override
    public void run() {
        LOGGER.debug("HostProcess.run");

        try {
            hostProcessStartTime = System.currentTimeMillis();

            pluginFactory.reset();
            synchronized (mapPluginStats) {
                for (Plugin plugin : pluginFactory.getPending()) {
                    mapPluginStats.put(plugin.getId(), new PluginStats(plugin));
                }
            }

            for (StructuralNode startNode : startNodes) {
                Map<String, NodeToScan> getNodesToScan = new LinkedHashMap<>();
                traverse(
                        startNode,
                        true,
                        node -> {
                            if (canScanNode(node)) {
                                int nodeHistoryId = node.getHistoryReference().getHistoryId();
                                if (node.getMethod().equals(HttpRequestHeader.GET)) {
                                    URI uri = node.getURI();
                                    String key = uri.getEscapedURI();
                                    boolean nodeSeen = getNodesToScan.containsKey(key);
                                    if (!nodeSeen || !isTemporary(node)) {
                                        getNodesToScan.put(
                                                key,
                                                new NodeToScan(
                                                        nodeHistoryId, uri.getEscapedPath()));
                                    }
                                } else {
                                    messagesIdsToAppScan.add(nodeHistoryId);
                                }
                            }
                        });

                addGetNodesInPreferredOrder(messagesIdsToAppScan, getNodesToScan);
                getAnalyser().start(startNode);
            }
            nodeInScopeCount = messagesIdsToAppScan.size();

            if (!messagesIdsToAppScan.isEmpty()) {
                messageIdToHostScan = messagesIdsToAppScan.get(0);
            }

            logScanInfo();

            Plugin plugin;

            while (!isStop() && pluginFactory.existPluginToRun()) {
                checkPause();
                if (isStop()) {
                    break;
                }

                plugin = pluginFactory.nextPlugin();

                if (plugin != null) {
                    applyDeprecatedProperties(scannerParam, plugin);
                    plugin.setTechSet(this.techSet);
                    processPlugin(plugin);

                } else {

                    Util.sleep(1000);
                }
            }
            threadPool.waitAllThreadComplete(300000);
        } catch (Exception e) {
            LOGGER.error("An error occurred while active scanning:", e);
            stop();
        } finally {
            notifyHostProgress(null);
            notifyHostComplete();
        }
    }

    static void addGetNodesInPreferredOrder(List<Integer> ids, Map<String, NodeToScan> nodes) {
        for (NodeToScan node : nodes.values()) {
            if (node.isLowOrderPath()) {
                ids.add(node.getHistoryId());
            } else {
                ids.add(0, node.getHistoryId());
            }
        }
    }

    static class NodeToScan {

        private final int historyId;
        private final String path;

        NodeToScan(int historyId, String path) {
            this.historyId = historyId;
            this.path = path;
        }

        boolean isLowOrderPath() {
            return path == null || path.isEmpty() || path.charAt(path.length() - 1) != '/';
        }

        int getHistoryId() {
            return historyId;
        }
    }

    private boolean isTemporary(StructuralNode node) {
        return node.getHistoryReference().getHistoryType() == HistoryReference.TYPE_TEMPORARY;
    }

    private void logScanInfo() {
        StringBuilder strBuilder = new StringBuilder(150);
        if (nodeInScopeCount != 0) {
            strBuilder.append("Scanning ");
            strBuilder.append(nodeInScopeCount);
            strBuilder.append(" node(s) ");
        } else {
            strBuilder.append("No nodes to scan ");
        }
        if (parentScanner.getJustScanInScope()) {
            strBuilder.append("[just in scope] ");
        }
        strBuilder.append("from ").append(hostAndPort);
        if (user != null) {
            strBuilder.append(" as ");
            strBuilder.append(user.getName());
        }
        if (nodeInScopeCount == 0) {
            strBuilder.append(", skipping all plugins.");
        }
        LOGGER.info(strBuilder.toString());
    }

    private void processPlugin(final Plugin plugin) {
        mapPluginStats.get(plugin.getId()).start();

        if (nodeInScopeCount == 0) {
            pluginSkipped(
                    plugin,
                    Constant.messages.getString("ascan.progress.label.skipped.reason.nonodes"));
            pluginCompleted(plugin);
            return;
        } else if (!plugin.targets(techSet)) {
            pluginSkipped(
                    plugin,
                    Constant.messages.getString("ascan.progress.label.skipped.reason.techs"));
            pluginCompleted(plugin);
            return;
        }

        LOGGER.info(
                "start host {} | {} strength {} threshold {}",
                hostAndPort,
                plugin.getCodeName(),
                plugin.getAttackStrength(),
                plugin.getAlertThreshold());

        if (plugin instanceof AbstractHostPlugin) {
            checkPause();

            if (isStop() || isSkipped(plugin) || !scanMessage(plugin, messageIdToHostScan)) {

                pluginCompleted(plugin);
            }

        } else if (plugin instanceof AbstractAppPlugin) {
            try {
                for (int messageId : messagesIdsToAppScan) {
                    checkPause();

                    if (isStop() || isSkipped(plugin)) {
                        return;
                    }

                    scanMessage(plugin, messageId);
                }
                threadPool.waitAllThreadComplete(600000);
            } finally {
                pluginCompleted(plugin);
            }
        }
    }

    private void traverse(StructuralNode node, boolean incRelatedSiblings, TraverseAction action) {
        if (node == null || isStop()) {
            return;
        }

        Set<StructuralNode> parentNodes = new HashSet<>();
        parentNodes.add(node);

        action.apply(node);

        if (parentScanner.scanChildren()) {
            if (incRelatedSiblings) {

                try {
                    Iterator<StructuralNode> iter = node.getParent().getChildIterator();
                    String nodeName = SessionStructure.getCleanRelativeName(node, false);
                    while (iter.hasNext()) {
                        StructuralNode sibling = iter.next();
                        if (!node.isSameAs(sibling)
                                && nodeName.equals(
                                        SessionStructure.getCleanRelativeName(sibling, false))) {
                            LOGGER.debug(
                                    "traverse: including related sibling {}", sibling.getName());
                            parentNodes.add(sibling);
                        }
                    }
                } catch (DatabaseException e) {

                }
            }

            for (StructuralNode pNode : parentNodes) {
                Iterator<StructuralNode> iter = pNode.getChildIterator();
                while (iter.hasNext() && !isStop()) {
                    checkPause();

                    try {
                        traverse(iter.next(), false, action);

                    } catch (Exception e) {
                        LOGGER.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    protected boolean nodeInScope(String nodeName) {
        return parentScanner.isInScope(nodeName);
    }

    private boolean filterNode(StructuralNode node) {
        for (ScanFilter scanFilter : parentScanner.getScanFilters()) {
            try {
                FilterResult filterResult = scanFilter.isFiltered(node);
                if (filterResult.isFiltered()) {
                    try {
                        HttpMessage msg = node.getHistoryReference().getHttpMessage();
                        parentScanner.notifyFilteredMessage(msg, filterResult.getReason());
                    } catch (HttpMalformedHeaderException | DatabaseException e) {
                        LOGGER.warn(
                                "Error while getting httpmessage from history reference: {}",
                                e.getMessage(),
                                e);
                    }

                    LOGGER.debug(
                            "Ignoring filtered node: {} Reason: {}",
                            node.getName(),
                            filterResult.getReason());
                    return true;
                }
            } catch (Exception ex) {
                LOGGER.error(ex.getMessage(), ex);
            }
        }
        return false;
    }

    private boolean scanMessage(Plugin plugin, int messageId) {
        Plugin test;
        HistoryReference historyReference;
        HttpMessage msg;

        try {
            historyReference = new HistoryReference(messageId, true);
            msg = historyReference.getHttpMessage();
        } catch (HttpMalformedHeaderException | DatabaseException e) {
            LOGGER.warn(
                    "Failed to read message with ID [{}], cause: {}", messageId, e.getMessage());
            return false;
        }

        try {

            if (msg.getResponseHeader().isEmpty()) {
                msg = msg.cloneRequest();
                if (!obtainResponse(historyReference, msg)) {
                    return false;
                }
            }

            LOGGER.debug(
                    "scanSingleNode node plugin={} node={}",
                    plugin.getName(),
                    historyReference.getURI());

            test = plugin.getClass().getDeclaredConstructor().newInstance();
            test.setConfig(plugin.getConfig());
            if (this.ruleConfigParam != null) {

                for (RuleConfig rc : this.ruleConfigParam.getAllRuleConfigs()) {
                    test.getConfig().setProperty(rc.getKey(), rc.getValue());
                }
            }
            applyDeprecatedProperties(plugin, test);
            test.setDefaultAlertThreshold(plugin.getAlertThreshold());
            test.setDefaultAttackStrength(plugin.getAttackStrength());
            test.setTechSet(getTechSet());
            test.init(msg, this);
            notifyHostProgress(
                    plugin.getName() + ": " + msg.getRequestHeader().getURI().toString());

        } catch (Exception e) {
            LOGGER.error("{} {}", e.getMessage(), historyReference.getURI(), e);
            return false;
        }

        Thread thread;
        do {
            if (this.isStop()) {
                return false;
            }
            thread = threadPool.getFreeThreadAndRun(test);
            if (thread == null) {
                Util.sleep(200);
            }

        } while (thread == null);

        mapPluginStats.get(plugin.getId()).incProgress();
        return true;
    }

    @SuppressWarnings("removal")
    private static void applyDeprecatedProperties(ScannerParam source, Plugin dest) {
        dest.setDelayInMs(source.getDelayInMs());
    }

    @SuppressWarnings("removal")
    private static void applyDeprecatedProperties(Plugin source, Plugin dest) {
        dest.setDelayInMs(source.getDelayInMs());
    }

    private boolean obtainResponse(HistoryReference hRef, HttpMessage message) {
        try {
            getHttpSender().sendAndReceive(message);
            notifyNewMessage(message);
            requestCount++;
            return true;
        } catch (IOException e) {
            LOGGER.warn(
                    "Failed to obtain the HTTP response for href [id={}, type={}, URL={}]: {}",
                    hRef.getHistoryId(),
                    hRef.getHistoryType(),
                    hRef.getURI(),
                    e.getMessage());
            return false;
        }
    }

    private boolean canScanNode(StructuralNode node) {
        if (node == null) {
            LOGGER.debug("Ignoring null node");
            return false;
        }

        HistoryReference hRef = node.getHistoryReference();
        if (hRef == null) {
            LOGGER.debug("Ignoring null history reference for node: {}", node.getName());
            return false;
        }

        if (HistoryReference.TYPE_SCANNER == hRef.getHistoryType()) {
            LOGGER.debug(
                    "Ignoring \"scanner\" type href [id={}, URL={}]",
                    hRef.getHistoryId(),
                    hRef.getURI());
            return false;
        }

        if (!nodeInScope(node.getName())) {
            LOGGER.debug("Ignoring node not in scope: {}", node.getName());
            return false;
        }

        if (filterNode(node)) {
            return false;
        }

        return true;
    }

    public int getTestTotalCount() {
        return nodeInScopeCount;
    }

    public int getTestCurrentCount(Plugin plugin) {
        PluginStats pluginStats = mapPluginStats.get(plugin.getId());
        if (pluginStats == null) {
            return 0;
        }
        return pluginStats.getProgress();
    }

    public HttpSender getHttpSender() {
        return httpSender;
    }

    public boolean isStop() {
        if (this.scannerParam.getMaxScanDurationInMins() > 0) {
            if (System.currentTimeMillis() - this.hostProcessStartTime
                    > TimeUnit.MINUTES.toMillis(this.scannerParam.getMaxScanDurationInMins())) {
                this.stopReason =
                        Constant.messages.getString("ascan.progress.label.skipped.reason.maxScan");
                this.stop();
            }
        }
        return (isStop || parentScanner.isStop());
    }

    public boolean isPaused() {
        return parentScanner.isPaused();
    }

    private void checkPause() {
        while (parentScanner.isPaused() && !isStop()) {
            Util.sleep(500);
        }
    }

    public int getPercentageComplete() {
        return this.percentage;
    }

    private void notifyHostProgress(String msg) {
        if (pluginFactory.totalPluginToRun() == 0) {
            percentage = 100;
        } else {
            int numberRunning = 0;
            double progressRunning = 0;
            for (Plugin plugin : pluginFactory.getRunning()) {
                int scannedNodes = getTestCurrentCount(plugin);
                double pluginPercentage = (scannedNodes * 100.0) / getTestTotalCount();
                if (pluginPercentage >= 100) {

                    nodeInScopeCount = scannedNodes;

                    pluginPercentage = 99;
                }
                progressRunning += pluginPercentage;
                numberRunning++;
            }

            int avgRunning = (int) (progressRunning / numberRunning);
            percentage =
                    ((100 * pluginFactory.totalPluginCompleted()) + avgRunning)
                            / pluginFactory.totalPluginToRun();
        }

        parentScanner.notifyHostProgress(hostAndPort, msg, percentage);
    }

    private void notifyHostComplete() {
        long diffTimeMillis = System.currentTimeMillis() - hostProcessStartTime;
        String diffTimeString = decimalFormat.format(diffTimeMillis / 1000.0) + "s";
        LOGGER.info(
                "completed host {} in {} with {} alert(s) raised.",
                hostAndPort,
                diffTimeString,
                getAlertCount());
        parentScanner.notifyHostComplete(hostAndPort);
    }

    public void notifyNewMessage(HttpMessage msg) {
        parentScanner.notifyNewMessage(msg);
    }

    public void notifyNewMessage(Plugin plugin, HttpMessage message) {
        parentScanner.notifyNewMessage(message);
        notifyNewMessage(plugin);
    }

    public void notifyNewMessage(Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Parameter plugin must not be null.");
        }

        PluginStats pluginStats = mapPluginStats.get(plugin.getId());
        if (pluginStats != null) {
            pluginStats.incMessageCount();
        }
    }

    public void alertFound(Alert alert) {
        ExtensionAlert extensionAlertRef =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionAlert.class);
        if (extensionAlertRef.isNewAlert(alert)) {
            newAlertCount++;
        }

        parentScanner.notifyAlertFound(alert);

        PluginStats pluginStats = mapPluginStats.get(alert.getPluginId());
        if (pluginStats != null) {
            pluginStats.incAlertCount();

            int maxAlertsPerRule = scannerParam.getMaxAlertsPerRule();
            if (maxAlertsPerRule > 0 && pluginStats.getAlertCount() >= maxAlertsPerRule) {
                pluginSkipped(
                        alert.getPluginId(),
                        Constant.messages.getString(
                                "ascan.progress.label.skipped.reason.maxAlertsPerRule"));
            }
        }
        alertCount++;
    }

    public int getNewAlertCount() {
        return newAlertCount;
    }

    public int getAlertCount() {
        return alertCount;
    }

    public Analyser getAnalyser() {
        if (analyser == null) {
            analyser = new Analyser(getHttpSender(), this);
        }

        return analyser;
    }

    HttpRequestConfig getRedirectRequestConfig() {
        if (redirectRequestConfig == null) {
            redirectRequestConfig =
                    HttpRequestConfig.builder()
                            .setRedirectionValidator(getRedirectionValidator())
                            .build();
        }
        return redirectRequestConfig;
    }

    HttpRedirectionValidator getRedirectionValidator() {
        if (redirectionValidator == null) {
            redirectionValidator =
                    redirection -> {
                        if (!nodeInScope(redirection.getEscapedURI())) {
                            LOGGER.debug(
                                    "Skipping redirection out of scan's scope: {}", redirection);
                            return false;
                        }
                        return true;
                    };
        }
        return redirectionValidator;
    }

    public boolean handleAntiCsrfTokens() {
        return this.scannerParam.getHandleAntiCSRFTokens();
    }

    public void pluginSkipped(Plugin plugin) {
        pluginSkipped(plugin, null);
    }

    public void pluginSkipped(int pluginId, String reason) {
        Plugin plugin = pluginFactory.getPlugin(pluginId);
        if (plugin == null) {
            return;
        }

        pluginSkipped(plugin, reason);
    }

    public void pluginSkipped(Plugin plugin, String reason) {
        if (isStop()) {
            return;
        }

        PluginStats pluginStats = mapPluginStats.get(plugin.getId());
        if (pluginStats == null
                || pluginStats.isSkipped()
                || pluginFactory.getCompleted().contains(plugin)) {
            return;
        }

        pluginStats.skip();
        pluginStats.setSkippedReason(reason);

        for (Plugin dependent : pluginFactory.getDependentPlugins(plugin)) {
            pluginStats = mapPluginStats.get(dependent.getId());
            if (pluginStats != null
                    && !pluginStats.isSkipped()
                    && !pluginFactory.getCompleted().contains(dependent)) {
                pluginStats.skip();
                pluginStats.setSkippedReason(
                        Constant.messages.getString(
                                "ascan.progress.label.skipped.reason.dependency"));
            }
        }
    }

    public boolean isSkipped(Plugin plugin) {
        PluginStats pluginStats = mapPluginStats.get(plugin.getId());

        if (pluginStats != null && pluginStats.isSkipped()) {
            return true;
        }

        if (plugin.getTimeFinished() == null && stopReason != null) {
            this.pluginSkipped(plugin, stopReason);
            return true;

        } else if (this.scannerParam.getMaxRuleDurationInMins() > 0
                && plugin.getTimeStarted() != null) {
            long endtime = System.currentTimeMillis();
            if (plugin.getTimeFinished() != null) {
                endtime = plugin.getTimeFinished().getTime();
            }
            if (endtime - plugin.getTimeStarted().getTime()
                    > TimeUnit.MINUTES.toMillis(this.scannerParam.getMaxRuleDurationInMins())) {
                this.pluginSkipped(
                        plugin,
                        Constant.messages.getString("ascan.progress.label.skipped.reason.maxRule"));
                return true;
            }
        }
        return false;
    }

    public String getSkippedReason(Plugin plugin) {
        PluginStats pluginStats = mapPluginStats.get(plugin.getId());
        if (pluginStats == null) {
            return stopReason;
        }
        return pluginStats.getSkippedReason();
    }

    void pluginCompleted(Plugin plugin) {
        PluginStats pluginStats = mapPluginStats.get(plugin.getId());
        if (pluginStats == null) {

            return;
        }
        pluginStats.stopped();

        StringBuilder sb = new StringBuilder();
        if (isStop()) {
            sb.append("stopped host/plugin ");

        } else if (pluginStats.isSkipped()) {
            sb.append("skipped plugin ");
            String reason = pluginStats.getSkippedReason();
            if (reason != null) {
                sb.append('[').append(reason).append("] ");
            }
        } else {
            sb.append("completed host/plugin ");
        }

        sb.append(hostAndPort).append(" | ").append(plugin.getCodeName());
        String diffTimeString = decimalFormat.format(pluginStats.getTotalTime() / 1000.0);
        sb.append(" in ").append(diffTimeString).append('s');
        sb.append(" with ").append(pluginStats.getMessageCount()).append(" message(s) sent");
        sb.append(" and ").append(pluginStats.getAlertCount()).append(" alert(s) raised.");

        LOGGER.info(sb.toString());

        pluginFactory.setRunningPluginCompleted(plugin);
        notifyHostProgress(null);

        pluginStats.setProgress(nodeInScopeCount);
    }

    Kb getKb() {
        if (kb == null) {
            kb = new Kb();
        }

        return kb;
    }

    public ScannerParam getScannerParam() {
        return scannerParam;
    }

    public List<Plugin> getPending() {
        return this.pluginFactory.getPending();
    }

    public List<Plugin> getRunning() {
        return this.pluginFactory.getRunning();
    }

    public List<Plugin> getCompleted() {
        return this.pluginFactory.getCompleted();
    }

    public void setUser(User user) {
        this.user = user;
        if (httpSender != null) {
            httpSender.setUser(user);
        }
    }

    public TechSet getTechSet() {
        return techSet;
    }

    public void setTechSet(TechSet techSet) {
        if (techSet == null) {
            throw new IllegalArgumentException("Parameter techSet must not be null.");
        }
        this.techSet = techSet;
    }

    protected synchronized void performScannerHookBeforeScan(
            HttpMessage msg, AbstractPlugin plugin) {
        Iterator<ScannerHook> iter = this.parentScanner.getScannerHooks().iterator();
        while (iter.hasNext()) {
            ScannerHook hook = iter.next();
            if (hook != null) {
                try {
                    hook.beforeScan(msg, plugin, this.parentScanner);
                } catch (Exception e) {
                    LOGGER.info(
                            "An exception occurred while trying to call beforeScan(msg, plugin) for one of the ScannerHooks: {}",
                            e.getMessage(),
                            e);
                }
            }
        }
    }

    protected synchronized void performScannerHookAfterScan(
            HttpMessage msg, AbstractPlugin plugin) {
        Iterator<ScannerHook> iter = this.parentScanner.getScannerHooks().iterator();
        while (iter.hasNext()) {
            ScannerHook hook = iter.next();
            if (hook != null) {
                try {
                    hook.afterScan(msg, plugin, this.parentScanner);
                } catch (Exception e) {
                    LOGGER.info(
                            "An exception occurred while trying to call afterScan(msg, plugin) for one of the ScannerHooks: {}",
                            e.getMessage(),
                            e);
                }
            }
        }
    }

    public String getHostAndPort() {
        return this.hostAndPort;
    }

    public int getPluginRequestCount(int pluginId) {
        PluginStats pluginStats = mapPluginStats.get(pluginId);
        if (pluginStats != null) {
            return pluginStats.getMessageCount();
        }
        return 0;
    }

    public int getRequestCount() {
        synchronized (mapPluginStats) {
            int count = requestCount + getAnalyser().getRequestCount();
            for (PluginStats stats : mapPluginStats.values()) {
                count += stats.getMessageCount();
            }
            return count;
        }
    }

    public PluginStats getPluginStats(int pluginId) {
        synchronized (mapPluginStats) {
            return mapPluginStats.get(pluginId);
        }
    }

    protected boolean isCustomPage(HttpMessage msg, CustomPage.Type cpType) {
        if (getContext() != null) {
            return getContext().isCustomPage(msg, cpType);
        }
        return false;
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    @FunctionalInterface
    private interface TraverseAction {

        void apply(StructuralNode node);
    }
}
