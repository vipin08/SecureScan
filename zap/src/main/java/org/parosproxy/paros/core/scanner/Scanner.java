package org.parosproxy.paros.core.scanner;

import java.security.InvalidParameterException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.common.ThreadPool;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.ascan.ActiveScanEventPublisher;
import org.zaproxy.zap.extension.ascan.ScanPolicy;
import org.zaproxy.zap.extension.ascan.filters.ScanFilter;
import org.zaproxy.zap.extension.ruleconfig.RuleConfigParam;
import org.zaproxy.zap.extension.script.ScriptCollection;
import org.zaproxy.zap.model.ScanEventPublisher;
import org.zaproxy.zap.model.StructuralNode;
import org.zaproxy.zap.model.StructuralSiteNode;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.model.TechSet;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.Stats;

public class Scanner implements Runnable {

    public static final String ASCAN_SCAN_STARTED_STATS = "stats.ascan.started";
    public static final String ASCAN_SCAN_STARTED_USER_STATS = "stats.ascan.started.user";
    public static final String ASCAN_SCAN_STOPPED_STATS = "stats.ascan.stopped";
    public static final String ASCAN_SCAN_TIME_STATS = "stats.ascan.time";
    public static final String ASCAN_URLS_STATS = "stats.ascan.urls";
    public static final String ASCAN_RULE_PREFIX = "stats.ascan.";
    public static final String ALERTS_POSTFIX = ".alerts";
    public static final String SKIPPED_POSTFIX = ".skipped";
    public static final String STARTED_POSTFIX = ".started";
    public static final String TIME_POSTFIX = ".time";
    public static final String URLS_POSTFIX = ".urls";

    private static final Logger LOGGER = LogManager.getLogger(Scanner.class);
    private static DecimalFormat decimalFormat = new java.text.DecimalFormat("###0.###");

    private Vector<ScannerListener> listenerList = new Vector<>();

    private Vector<ScannerHook> hookList = new Vector<>();
    private ScannerParam scannerParam = null;
    private ScanPolicy scanPolicy;
    private RuleConfigParam ruleConfigParam;
    private boolean isStop = false;
    private ThreadPool pool = null;
    private Target target = null;
    private long startTimeMillis = 0;
    private List<Pattern> excludeUrls = null;
    private boolean justScanInScope = false;
    private boolean scanChildren = true;
    private User user = null;
    private TechSet techSet;
    private Set<ScriptCollection> scriptCollections = new HashSet<>();
    private List<ScanFilter> scanFilters = new ArrayList<>();
    private int id;

    private boolean pause = false;

    private List<HostProcess> hostProcesses = new ArrayList<>();

    @Deprecated
    public Scanner(
            ScannerParam scannerParam,
            org.parosproxy.paros.network.ConnectionParam param,
            ScanPolicy scanPolicy) {
        this(scannerParam, param, scanPolicy, null);
    }

    @Deprecated
    public Scanner(
            ScannerParam scannerParam,
            org.parosproxy.paros.network.ConnectionParam param,
            ScanPolicy scanPolicy,
            RuleConfigParam ruleConfigParam) {
        this(scannerParam, scanPolicy, ruleConfigParam);
    }

    public Scanner(
            ScannerParam scannerParam, ScanPolicy scanPolicy, RuleConfigParam ruleConfigParam) {
        this.scannerParam = scannerParam;
        this.scanPolicy = scanPolicy;
        this.ruleConfigParam = ruleConfigParam;
        pool = new ThreadPool(scannerParam.getHostPerScan(), "ZAP-Scanner-");

        Control.getSingleton().getExtensionLoader().hookScannerHook(this);

        techSet = TechSet.getAllTech();
    }

    public void start(SiteNode startNode) {
        this.start(new Target(startNode));
    }

    public void start(Target target) {
        isStop = false;
        LOGGER.info("scanner with ID {} started", id);
        startTimeMillis = System.currentTimeMillis();
        this.target = target;
        Thread thread = new Thread(this);
        thread.setPriority(Thread.NORM_PRIORITY - 2);
        thread.start();
        ActiveScanEventPublisher.publishScanEvent(
                ScanEventPublisher.SCAN_STARTED_EVENT, this.getId(), target, this.user);
        Stats.incCounter(ASCAN_SCAN_STARTED_STATS);
        if (this.user != null) {
            Stats.incCounter(ASCAN_SCAN_STARTED_USER_STATS);
        }
        Stats.incCounter(
                "stats.ascan.started.policy."
                        + (this.scanPolicy.getStatsId() != null
                                ? this.scanPolicy.getStatsId()
                                : "user"));
    }

    public void stop() {
        if (!isStop) {
            LOGGER.info("scanner with ID {} stopped", id);

            isStop = true;
            hostProcesses.stream().forEach(HostProcess::stop);

            ActiveScanEventPublisher.publishScanEvent(
                    ScanEventPublisher.SCAN_STOPPED_EVENT, this.getId());
            Stats.incCounter(ASCAN_SCAN_STOPPED_STATS);
        }
    }

    public void addScannerListener(ScannerListener listener) {
        listenerList.add(listener);
    }

    public void removeScannerListener(ScannerListener listener) {
        listenerList.remove(listener);
    }

    public void addScannerHook(ScannerHook scannerHook) {
        hookList.add(scannerHook);
    }

    public void removerScannerHook(ScannerHook scannerHook) {
        hookList.remove(scannerHook);
    }

    protected Vector<ScannerHook> getScannerHooks() {
        return hookList;
    }

    @Override
    public void run() {
        try {
            scan(target);

            pool.waitAllThreadComplete(0);
        } catch (Exception e) {
            LOGGER.error("An error occurred while active scanning:", e);
        } finally {
            notifyScannerComplete();
        }
    }

    public void scan(Target target) {

        Thread thread = null;

        this.setScanChildren(target.isRecurse());
        this.setJustScanInScope(target.isInScopeOnly());

        if (target.getStartNodes() != null) {
            HostProcess hostProcess = null;
            List<StructuralNode> nodes = target.getStartNodes();
            if (nodes.size() == 1 && nodes.get(0).isRoot()) {
                Iterator<StructuralNode> iter = nodes.get(0).getChildIterator();
                while (iter.hasNext()) {
                    StructuralNode child = iter.next();
                    String hostAndPort = getHostAndPort(child);
                    hostProcess = createHostProcess(hostAndPort, child);
                    this.hostProcesses.add(hostProcess);
                    do {
                        thread = pool.getFreeThreadAndRun(hostProcess);
                        if (thread == null) Util.sleep(500);
                    } while (thread == null && !isStop());
                    if (thread != null) {
                        notifyHostNewScan(hostAndPort, hostProcess);
                    }
                }
            } else {
                Map<String, HostProcess> processMap = new HashMap<>();
                for (StructuralNode node : nodes) {

                    String hostAndPort = getHostAndPort(node);
                    hostProcess = processMap.get(hostAndPort);
                    if (hostProcess == null) {
                        hostProcess = createHostProcess(hostAndPort, node);
                        processMap.put(hostAndPort, hostProcess);
                    } else {
                        hostProcess.addStartNode(node);
                    }
                }

                for (Entry<String, HostProcess> pmSet : processMap.entrySet()) {
                    this.hostProcesses.add(pmSet.getValue());
                    thread = pool.getFreeThreadAndRun(pmSet.getValue());
                    notifyHostNewScan(pmSet.getKey(), pmSet.getValue());
                }
            }
        } else if (target.getContext() != null || target.isInScopeOnly()) {

            if (Constant.isLowMemoryOptionSet()) {
                throw new InvalidParameterException(
                        "Not yet supported for the low memory option :(");
            }

            List<SiteNode> nodes = Collections.emptyList();
            if (target.isInScopeOnly()) {
                this.justScanInScope = true;
                nodes = Model.getSingleton().getSession().getTopNodesInScopeFromSiteTree();
            } else if (target.getContext() != null) {
                nodes = target.getContext().getTopNodesInContextFromSiteTree();
            }

            for (SiteNode node : nodes) {
                String hostAndPort = getHostAndPort(node);
                HostProcess hostProcess =
                        createHostProcess(hostAndPort, new StructuralSiteNode(node));
                this.hostProcesses.add(hostProcess);
                do {
                    thread = pool.getFreeThreadAndRun(hostProcess);
                    if (thread == null) Util.sleep(500);
                } while (thread == null && !isStop());
                if (thread != null) {
                    notifyHostNewScan(hostAndPort, hostProcess);
                }
            }
        }
    }

    private HostProcess createHostProcess(String hostAndPort, StructuralNode node) {
        HostProcess hostProcess =
                new HostProcess(hostAndPort, this, scannerParam, scanPolicy, ruleConfigParam);
        hostProcess.setStartNode(node);
        hostProcess.setUser(this.user);
        hostProcess.setTechSet(this.techSet);
        hostProcess.setContext(target.getContext());
        return hostProcess;
    }

    public boolean isStop() {

        return isStop;
    }

    private String getHostAndPort(SiteNode node) {
        String result = "";
        SiteNode parent = null;
        if (node == null || node.isRoot()) {
            result = "";
        } else {
            SiteNode curNode = node;
            parent = node.getParent();
            while (!parent.isRoot()) {
                curNode = parent;
                parent = curNode.getParent();
            }
            result = curNode.getNodeName();
        }
        return result;
    }

    private String getHostAndPort(StructuralNode node) {
        String result = "";
        if (node == null || node.isRoot()) {
            result = "";
        } else {
            String url = node.getName();
            int idx = url.indexOf("/", url.indexOf("
            if (idx > 0) {
                result = url.substring(0, idx);
            } else {
                result = url;
            }
        }
        return result;
    }

    void notifyHostComplete(String hostAndPort) {
        for (int i = 0; i < listenerList.size(); i++) {

            ScannerListener listener = listenerList.get(i);
            listener.hostComplete(this.id, hostAndPort);
        }
    }

    void notifyHostProgress(String hostAndPort, String msg, int percentage) {
        for (int i = 0; i < listenerList.size(); i++) {

            ScannerListener listener = listenerList.get(i);
            listener.hostProgress(id, hostAndPort, msg, percentage);
        }
    }

    void notifyScannerComplete() {
        long diffTimeMillis = System.currentTimeMillis() - startTimeMillis;
        String diffTimeString = decimalFormat.format(diffTimeMillis / 1000.0) + "s";
        LOGGER.info("scanner with ID {} completed in {}", id, diffTimeString);
        isStop = true;

        ActiveScanEventPublisher.publishScanEvent(
                ScanEventPublisher.SCAN_COMPLETED_EVENT, this.getId());
        Stats.incCounter(ASCAN_SCAN_TIME_STATS, diffTimeMillis);

        for (int i = 0; i < listenerList.size(); i++) {

            ScannerListener listener = listenerList.get(i);
            listener.scannerComplete(this.id);
        }

        for (int i = 0; i < hookList.size(); i++) {
            try {
                ScannerHook hook = hookList.get(i);
                hook.scannerComplete();
            } catch (Exception e) {
                LOGGER.info(
                        "An exception occurred while notifying a ScannerHook about scanner completion: {}",
                        e.getMessage(),
                        e);
            }
        }
    }

    void notifyFilteredMessage(HttpMessage msg, String reason) {
        for (int i = 0; i < listenerList.size(); i++) {
            ScannerListener listener = listenerList.get(i);
            listener.filteredMessage(msg, reason);
        }
    }

    void notifyAlertFound(Alert alert) {
        for (int i = 0; i < listenerList.size(); i++) {

            ScannerListener listener = listenerList.get(i);
            listener.alertFound(alert);
        }
    }

    void notifyHostNewScan(String hostAndPort, HostProcess hostThread) {
        for (int i = 0; i < listenerList.size(); i++) {

            ScannerListener listener = listenerList.get(i);
            listener.hostNewScan(this.id, hostAndPort, hostThread);
        }
    }

    public void pause() {
        this.pause = true;
        ActiveScanEventPublisher.publishScanEvent(
                ScanEventPublisher.SCAN_PAUSED_EVENT, this.getId());
    }

    public void resume() {
        this.pause = false;
        ActiveScanEventPublisher.publishScanEvent(
                ScanEventPublisher.SCAN_RESUMED_EVENT, this.getId());
    }

    public boolean isPaused() {
        return pause;
    }

    public void notifyNewMessage(HttpMessage msg) {
        for (int i = 0; i < listenerList.size(); i++) {
            ScannerListener listener = listenerList.get(i);
            listener.notifyNewMessage(msg);
        }
    }

    public void setExcludeList(List<String> urls) {
        if (urls != null) {
            excludeUrls = new ArrayList<>(urls.size());
            for (String url : urls) {
                Pattern p = Pattern.compile(url, Pattern.CASE_INSENSITIVE);
                excludeUrls.add(p);
            }
        } else {
            excludeUrls = new ArrayList<>(0);
        }
    }

    public boolean isInScope(String nodeName) {
        if (this.justScanInScope && !Model.getSingleton().getSession().isInScope(nodeName)) {

            return false;
        }
        if (this.target.getContext() != null) {
            if (!target.getContext().isInContext(nodeName)) {

                return false;
            }
        }

        if (excludeUrls != null) {
            for (Pattern p : excludeUrls) {
                if (p.matcher(nodeName).matches()) {
                    LOGGER.debug("URL excluded: {} Regex: {}", nodeName, p.pattern());

                    return false;
                }
            }
        }
        return true;
    }

    public void setStartNode(SiteNode startNode) {
        this.target = new Target(startNode);
    }

    public SiteNode getStartNode() {
        if (target != null) {
            return target.getStartNode();
        }
        return null;
    }

    public void setJustScanInScope(boolean scanInScope) {
        justScanInScope = scanInScope;
    }

    public boolean getJustScanInScope() {
        return justScanInScope;
    }

    public void setScanChildren(boolean scanChildren) {
        this.scanChildren = scanChildren;
    }

    public boolean scanChildren() {
        return this.scanChildren;
    }

    public List<HostProcess> getHostProcesses() {
        return this.hostProcesses;
    }

    public void setScannerParam(ScannerParam scannerParam) {
        this.scannerParam = scannerParam;
    }

    public void setScanPolicy(ScanPolicy scanPolicy) {
        this.scanPolicy = scanPolicy;
    }

    public void setUser(User user) {
        this.user = user;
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

    public void addScriptCollection(ScriptCollection sc) {
        this.scriptCollections.add(sc);
    }

    public Set<ScriptCollection> getScriptCollections() {
        return this.scriptCollections;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    List<ScanFilter> getScanFilters() {
        return scanFilters;
    }

    public void addScanFilter(ScanFilter scanFilter) {
        this.scanFilters.add(Objects.requireNonNull(scanFilter));
    }
}
