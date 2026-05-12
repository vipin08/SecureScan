package org.parosproxy.paros.model;

import java.awt.EventQueue;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.tree.TreeNode;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.db.Database;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordContext;
import org.parosproxy.paros.db.RecordSessionUrl;
import org.parosproxy.paros.network.HtmlParameter;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.IllegalContextNameException;
import org.zaproxy.zap.model.NameValuePair;
import org.zaproxy.zap.model.ParameterParser;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.model.StandardParameterParser;
import org.zaproxy.zap.model.StructuralNodeModifier;
import org.zaproxy.zap.model.Tech;
import org.zaproxy.zap.model.TechSet;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

public class Session {

    private static final Logger LOGGER = LogManager.getLogger(Session.class);

    private static final String ROOT = "session";

    private static final String SESSION_DESC = "sessionDesc";
    private static final String SESSION_ID = "sessionId";
    private static final String SESSION_NAME = "sessionName";

    private ZapXmlConfiguration configuration;

    private Model model = null;
    private String fileName = "";
    private String sessionDesc = "";
    private List<String> excludeFromProxyRegexs = new ArrayList<>();
    private List<String> excludeFromScanRegexs = new ArrayList<>();
    private List<String> excludeFromSpiderRegexs = new ArrayList<>();

    private List<Context> contexts = new ArrayList<>();
    private int nextContextId = 1;

    private long sessionId = 0;
    private String sessionName = "";
    private SiteMap siteTree = null;

    private ParameterParser defaultParamParser = new StandardParameterParser();

    private Supplier<List<String>> globalExcludedUrlsSupplier;

    public Session(Model model) {
        configuration = new ZapXmlConfiguration();
        configuration.setRootElementName(ROOT);

        setSessionId(System.currentTimeMillis());
        setSessionName(Constant.messages.getString("session.untitled"));
        setSessionDesc("");

        if (!Constant.isLowMemoryOptionSet()) {

            this.siteTree = SiteMap.createTree(model);
        }

        this.model = model;

        discardContexts();

        Stats.clearAll();
    }

    private void discardContexts() {
        this.contexts.clear();
        if (View.isInitialised()) {
            View.getSingleton().discardContexts();
        }
        for (OnContextsChangedListener l : contextsChangedListeners) l.contextsChanged();
        nextContextId = 1;
    }

    protected void discard() {
        try {
            model.getDb().discardSession(getSessionId());
        } catch (DatabaseException e) {

            LOGGER.warn(e.getMessage(), e);
        }
        discardContexts();
    }

    protected void close() {
        discardContexts();
    }

    public String getSessionDesc() {
        return sessionDesc;
    }

    public long getSessionId() {
        return sessionId;
    }

    public String getSessionName() {
        return sessionName;
    }

    public SiteMap getSiteTree() {
        return siteTree;
    }

    public boolean isNewState() {
        return fileName.equals("");
    }

    protected void open(final File file, final SessionListener callback) {
        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                Exception thrownException = null;
                                try {
                                    open(file.getAbsolutePath());
                                } catch (Exception e) {
                                    thrownException = e;
                                }
                                if (callback != null) {
                                    callback.sessionOpened(file, thrownException);
                                }
                            }
                        });
        t.setPriority(Thread.NORM_PRIORITY - 2);
        t.start();
    }

    protected void open(final String sessionFile, final SessionListener callback) {
        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                Exception thrownException = null;
                                try {
                                    open(sessionFile);
                                } catch (Exception e) {
                                    thrownException = e;
                                }
                                if (callback != null) {
                                    callback.sessionOpened(null, thrownException);
                                }
                            }
                        });
        t.setPriority(Thread.NORM_PRIORITY - 2);
        t.start();
    }

    protected void open(String fileName) throws DatabaseException, IOException, Exception {

        if (Database.DB_TYPE_HSQLDB.equals(model.getDb().getType())) {
            configuration = new ZapXmlConfiguration(new File(fileName));
            sessionId = configuration.getLong(SESSION_ID);
            sessionName = configuration.getString(SESSION_NAME, "");
            sessionDesc = configuration.getString(SESSION_DESC, "");
        } else {
            this.setSessionId(Long.parseLong(fileName));
        }
        model.getDb().close(false, isCleanUpRequired());
        model.getDb().open(fileName);
        this.fileName = fileName;

        if (View.isInitialised()) {

            View.getSingleton().getSiteTreePanel().getTreeSite().setModel(new SiteMap(null, null));
        }

        if (!Constant.isLowMemoryOptionSet()) {
            siteTree = SiteMap.createTree(model);
        }

        List<Integer> list =
                model.getDb()
                        .getTableHistory()
                        .getHistoryIdsOfHistType(
                                getSessionId(),
                                HistoryReference.TYPE_PROXIED,
                                HistoryReference.TYPE_ZAP_USER);

        HistoryReference historyRef = null;

        discardContexts();

        this.setExcludeFromProxyRegexs(
                sessionUrlListToStringList(
                        model.getDb()
                                .getTableSessionUrl()
                                .getUrlsForType(RecordSessionUrl.TYPE_EXCLUDE_FROM_PROXY)));

        this.setExcludeFromScanRegexs(
                sessionUrlListToStringList(
                        model.getDb()
                                .getTableSessionUrl()
                                .getUrlsForType(RecordSessionUrl.TYPE_EXCLUDE_FROM_SCAN)));

        this.setExcludeFromSpiderRegexs(
                sessionUrlListToStringList(
                        model.getDb()
                                .getTableSessionUrl()
                                .getUrlsForType(RecordSessionUrl.TYPE_EXCLUDE_FROM_SPIDER)));

        for (int i = 0; i < list.size(); i++) {

            int historyId = list.get(i);

            try {
                historyRef = new HistoryReference(historyId);

                if (View.isInitialised()) {
                    final HistoryReference hRef = historyRef;
                    final HttpMessage msg = historyRef.getHttpMessage();
                    EventQueue.invokeAndWait(
                            new Runnable() {

                                @Override
                                public void run() {
                                    SiteNode sn = getSiteTree().addPath(hRef, msg);
                                    if (sn != null) {
                                        sn.setIncludedInScope(isIncludedInScope(sn), false);
                                        sn.setExcludedFromScope(isExcludedFromScope(sn), false);
                                    }
                                }
                            });
                } else {
                    SiteNode sn = getSiteTree().addPath(historyRef);
                    if (sn != null) {
                        sn.setIncludedInScope(this.isIncludedInScope(sn), false);
                        sn.setExcludedFromScope(this.isExcludedFromScope(sn), false);
                    }
                }

                historyRef.loadAlerts();

                if (i % 100 == 99) Thread.yield();
            } catch (Exception e) {

                LOGGER.warn(e.getMessage(), e);
            }
        }

        list =
                model.getDb()
                        .getTableHistory()
                        .getHistoryIdsOfHistType(
                                getSessionId(),
                                HistoryReference.TYPE_SPIDER,
                                HistoryReference.TYPE_BRUTE_FORCE,
                                HistoryReference.TYPE_SPIDER_AJAX,
                                HistoryReference.TYPE_SCANNER,
                                HistoryReference.TYPE_CLIENT_SPIDER);

        for (int i = 0; i < list.size(); i++) {

            int historyId = list.get(i);

            try {
                historyRef = new HistoryReference(historyId);

                if (View.isInitialised()) {
                    final HistoryReference hRef = historyRef;
                    final HttpMessage msg = historyRef.getHttpMessage();
                    EventQueue.invokeAndWait(
                            new Runnable() {

                                @Override
                                public void run() {
                                    getSiteTree().addPath(hRef, msg);
                                }
                            });
                } else {
                    getSiteTree().addPath(historyRef);
                }

                historyRef.loadAlerts();

                if (i % 100 == 99) Thread.yield();

            } catch (Exception e) {

                LOGGER.warn(e.getMessage(), e);
            }
        }
        List<RecordContext> contextData = model.getDb().getTableContext().getAllData();
        for (RecordContext data : contextData) {
            Context ctx = this.getContext(data.getContextId());
            if (ctx == null) {
                ctx = new Context(this, data.getContextId());
                this.addContext(ctx);
                if (nextContextId <= data.getContextId()) {
                    nextContextId = data.getContextId() + 1;
                }
            }
            switch (data.getType()) {
                case RecordContext.TYPE_NAME:
                    ctx.setName(data.getData());
                    if (View.isInitialised()
                            && !ctx.getName().equals(String.valueOf(ctx.getId()))) {
                        View.getSingleton().renameContext(ctx);
                    }
                    break;
                case RecordContext.TYPE_DESCRIPTION:
                    ctx.setDescription(data.getData());
                    break;
                case RecordContext.TYPE_INCLUDE:
                    ctx.addIncludeInContextRegex(data.getData());
                    break;
                case RecordContext.TYPE_EXCLUDE:
                    ctx.addExcludeFromContextRegex(data.getData());
                    break;
                case RecordContext.TYPE_IN_SCOPE:
                    ctx.setInScope(Boolean.parseBoolean(data.getData()));
                    break;
                case RecordContext.TYPE_INCLUDE_TECH:
                    ctx.getTechSet().include(new Tech(data.getData()));
                    break;
                case RecordContext.TYPE_EXCLUDE_TECH:
                    ctx.getTechSet().exclude(new Tech(data.getData()));
                    break;
            }
        }
        for (Context ctx : contexts) {
            try {

                List<String> strs =
                        this.getContextDataStrings(
                                ctx.getId(), RecordContext.TYPE_URL_PARSER_CLASSNAME);
                if (strs.size() == 1) {
                    Class<?> c = ExtensionFactory.getAddOnLoader().loadClass(strs.get(0));
                    if (c == null) {
                        LOGGER.error(
                                "Failed to load URL parser for context {} : {}",
                                ctx.getId(),
                                strs.get(0));
                    } else {
                        ParameterParser parser = (ParameterParser) c.getConstructor().newInstance();
                        strs =
                                this.getContextDataStrings(
                                        ctx.getId(), RecordContext.TYPE_URL_PARSER_CONFIG);
                        if (strs.size() == 1) {
                            parser.init(strs.get(0));
                        }
                        parser.setContext(ctx);
                        ctx.setUrlParamParser(parser);
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load URL parser for context {}", ctx.getId(), e);
            }
            try {

                List<String> strs =
                        this.getContextDataStrings(
                                ctx.getId(), RecordContext.TYPE_POST_PARSER_CLASSNAME);
                if (strs.size() == 1) {
                    Class<?> c = ExtensionFactory.getAddOnLoader().loadClass(strs.get(0));
                    if (c == null) {
                        LOGGER.error(
                                "Failed to load POST parser for context {} : {}",
                                ctx.getId(),
                                strs.get(0));
                    } else {
                        ParameterParser parser = (ParameterParser) c.getConstructor().newInstance();
                        strs =
                                this.getContextDataStrings(
                                        ctx.getId(), RecordContext.TYPE_POST_PARSER_CONFIG);
                        if (strs.size() == 1) {
                            parser.init(strs.get(0));
                        }
                        parser.setContext(ctx);
                        ctx.setPostParamParser(parser);
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load POST parser for context {}", ctx.getId(), e);
            }

            try {

                List<String> strs =
                        this.getContextDataStrings(
                                ctx.getId(), RecordContext.TYPE_DATA_DRIVEN_NODES);
                for (String str : strs) {
                    ctx.addDataDrivenNodes(new StructuralNodeModifier(str));
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load data driven nodes for context {}", ctx.getId(), e);
            }

            ctx.restructureSiteTree();
        }

        if (View.isInitialised()) {
            View.getSingleton().getSiteTreePanel().getTreeSite().setModel(siteTree);
            View.getSingleton().getSiteTreePanel().expandRoot();
        }
        this.refreshScope();
        Stats.clearAll();

        System.gc();
    }

    boolean isCleanUpRequired() {
        if (!isNewState()) {
            return true;
        }

        if (Database.DB_TYPE_HSQLDB.equals(model.getDb().getType())) {
            return false;
        }

        return true;
    }

    private List<String> sessionUrlListToStringList(List<RecordSessionUrl> rsuList) {
        List<String> urlList = new ArrayList<>(rsuList.size());
        for (RecordSessionUrl url : rsuList) {
            urlList.add(url.getUrl());
        }
        return urlList;
    }

    protected void save(final String fileName, final SessionListener callback) {
        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                Exception thrownException = null;
                                try {
                                    save(fileName);
                                } catch (Exception e) {

                                    LOGGER.warn(e.getMessage(), e);
                                    thrownException = e;
                                }
                                if (callback != null) {
                                    callback.sessionSaved(thrownException);
                                }
                            }
                        });
        t.setPriority(Thread.NORM_PRIORITY - 2);
        t.start();
    }

    protected void save(String fileName) throws Exception {
        configuration.save(new File(fileName));
        if (isNewState()) {
            model.moveSessionDb(fileName);
        } else {
            if (!this.fileName.equals(fileName)) {

                model.copySessionDb(this.fileName, fileName);
            }
        }
        this.fileName = fileName;

        if (!Constant.isLowMemoryOptionSet()) {
            synchronized (siteTree) {
                saveSiteTree(siteTree.getRoot());
            }
        }

        model.getDb().getTableSession().update(getSessionId(), getSessionName());
    }

    protected void persistProperties() throws Exception {
        if (isNewState()) {
            return;
        }

        if (Database.DB_TYPE_HSQLDB.equals(model.getDb().getType())) {
            configuration.save(new File(fileName));
        }
        model.getDb().getTableSession().update(getSessionId(), getSessionName());
    }

    protected void snapshot(final String fileName, final SessionListener callback) {
        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                Exception thrownException = null;
                                try {
                                    snapshot(fileName);
                                } catch (Exception e) {

                                    LOGGER.warn(e.getMessage(), e);
                                    thrownException = e;
                                }
                                if (callback != null) {
                                    callback.sessionSnapshot(thrownException);
                                }
                            }
                        });
        t.setPriority(Thread.NORM_PRIORITY - 2);
        t.start();
    }

    protected void snapshot(String fileName) throws Exception {
        configuration.save(new File(fileName));
        model.snapshotSessionDb(this.fileName, fileName);
    }

    public void setSessionDesc(String sessionDesc) {
        this.sessionDesc = sessionDesc;
        configuration.setProperty(SESSION_DESC, sessionDesc);
    }

    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;

        configuration.setProperty(SESSION_ID, Long.toString(sessionId));
    }

    public void setSessionName(String name) {
        this.sessionName = name;

        configuration.setProperty(SESSION_NAME, name);
    }

    public String getFileName() {
        return fileName;
    }

    private void saveSiteTree(SiteNode node) {
        HttpMessage msg = null;

        if (!node.isRoot()) {
            if (node.getHistoryReference().getHistoryType() < 0) {

                saveNodeMsg(msg);
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            try {
                saveSiteTree((SiteNode) node.getChildAt(i));
            } catch (Exception e) {

                LOGGER.warn(e.getMessage(), e);
            }
        }
    }

    private void saveNodeMsg(HttpMessage msg) {

    }

    public String getSessionFolder() {
        String result = "";
        if (fileName.equals("")) {

            result = Constant.getInstance().FOLDER_SESSION;
        } else {
            File file = new File(fileName);
            result = file.getParent();
        }
        return result;
    }

    public List<String> getExcludeFromProxyRegexs() {
        return excludeFromProxyRegexs;
    }

    private List<String> stripEmptyLines(List<String> list) {
        List<String> slist = new ArrayList<>();
        for (String str : list) {
            if (str.length() > 0) {
                slist.add(str);
            }
        }
        return slist;
    }

    private void refreshScope(SiteNode node) {
        if (node == null) {
            return;
        }
        if (node.isIncludedInScope() == !this.isIncludedInScope(node)) {

            node.setIncludedInScope(!node.isIncludedInScope(), false);
        }
        if (node.isExcludedFromScope() == !this.isExcludedFromScope(node)) {

            node.setExcludedFromScope(!node.isExcludedFromScope(), false);
        }

        if (node.getChildCount() > 0) {
            SiteNode c = (SiteNode) node.getFirstChild();
            while (c != null) {
                refreshScope(c);
                c = (SiteNode) node.getChildAfter(c);
            }
        }
    }

    private void refreshScope() {

        if (Constant.isLowMemoryOptionSet()) {

            return;
        }

        if (EventQueue.isDispatchThread()) {
            refreshScope(siteTree.getRoot());
            Control.getSingleton().sessionScopeChanged();
        } else {
            try {
                EventQueue.invokeLater(
                        new Runnable() {
                            @Override
                            public void run() {
                                refreshScope(siteTree.getRoot());
                                Control.getSingleton().sessionScopeChanged();
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    protected boolean isIncludedInScope(SiteNode sn) {
        if (sn == null) {
            return false;
        }
        return isIncludedInScope(sn.getHierarchicNodeName(false));
    }

    private boolean isIncludedInScope(String url) {
        if (url == null) {
            return false;
        }
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        for (Context context : contexts) {
            if (context.isInScope() && context.isIncluded(url)) {
                return true;
            }
        }
        return false;
    }

    protected boolean isExcludedFromScope(SiteNode sn) {
        if (sn == null) {
            return false;
        }
        return isExcludedFromScope(sn.getHierarchicNodeName(false));
    }

    private boolean isExcludedFromScope(String url) {
        if (url == null) {
            return false;
        }
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        for (Context context : contexts) {
            if (context.isInScope() && context.isExcluded(url)) {
                return true;
            }
        }
        return false;
    }

    public boolean isInScope(HistoryReference href) {
        if (href == null) {
            return false;
        }
        if (href.getSiteNode() != null) {
            return this.isInScope(href.getSiteNode());
        }
        try {
            return this.isInScope(href.getURI().toString());
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        return false;
    }

    public boolean isInScope(SiteNode sn) {
        if (sn == null) {
            return false;
        }
        return isInScope(sn.getHierarchicNodeName(false));
    }

    public boolean isInScope(String url) {
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        if (!this.isIncludedInScope(url)) {

            return false;
        }

        return !this.isExcludedFromScope(url);
    }

    public List<SiteNode> getNodesInScopeFromSiteTree() {
        List<SiteNode> nodes = new LinkedList<>();
        SiteNode rootNode = getSiteTree().getRoot();
        fillNodesInScope(rootNode, nodes);
        return nodes;
    }

    public List<SiteNode> getTopNodesInScopeFromSiteTree() {
        List<SiteNode> nodes = new LinkedList<>();
        SiteNode rootNode = getSiteTree().getRoot();
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = rootNode.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isContainsNodesInScope(sn)) {
                nodes.add(sn);
            }
        }
        return nodes;
    }

    private boolean isContainsNodesInScope(SiteNode node) {
        if (node.isIncludedInScope()) {
            return true;
        }
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = node.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isContainsNodesInScope(sn)) {
                return true;
            }
        }
        return false;
    }

    private void fillNodesInScope(SiteNode rootNode, List<SiteNode> nodesList) {
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = rootNode.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isInScope(sn)) nodesList.add(sn);
            fillNodesInScope(sn, nodesList);
        }
    }

    public List<SiteNode> getNodesInContextFromSiteTree(Context context) {
        List<SiteNode> nodes = new LinkedList<>();
        SiteNode rootNode = getSiteTree().getRoot();
        fillNodesInContext(rootNode, nodes, context);
        return nodes;
    }

    private void fillNodesInContext(SiteNode rootNode, List<SiteNode> nodesList, Context context) {
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = rootNode.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (context.isInContext(sn)) nodesList.add(sn);
            fillNodesInContext(sn, nodesList, context);
        }
    }

    public void setExcludeFromProxyRegexs(List<String> ignoredRegexs) throws DatabaseException {

        for (String url : ignoredRegexs) {
            Pattern.compile(url, Pattern.CASE_INSENSITIVE);
        }

        this.excludeFromProxyRegexs = stripEmptyLines(ignoredRegexs);

        model.getDb()
                .getTableSessionUrl()
                .setUrls(RecordSessionUrl.TYPE_EXCLUDE_FROM_PROXY, this.excludeFromProxyRegexs);
    }

    public void addExcludeFromProxyRegex(String ignoredRegex) throws DatabaseException {

        Pattern.compile(ignoredRegex, Pattern.CASE_INSENSITIVE);

        this.excludeFromProxyRegexs.add(ignoredRegex);
        model.getDb()
                .getTableSessionUrl()
                .setUrls(RecordSessionUrl.TYPE_EXCLUDE_FROM_PROXY, this.excludeFromProxyRegexs);
    }

    public List<String> getExcludeFromScanRegexs() {
        return excludeFromScanRegexs;
    }

    public void addExcludeFromScanRegexs(String ignoredRegex) throws DatabaseException {

        Pattern.compile(ignoredRegex, Pattern.CASE_INSENSITIVE);

        this.excludeFromScanRegexs.add(ignoredRegex);
        model.getDb()
                .getTableSessionUrl()
                .setUrls(RecordSessionUrl.TYPE_EXCLUDE_FROM_SCAN, this.excludeFromScanRegexs);
    }

    public void setExcludeFromScanRegexs(List<String> ignoredRegexs) throws DatabaseException {

        for (String url : ignoredRegexs) {
            Pattern.compile(url, Pattern.CASE_INSENSITIVE);
        }

        this.excludeFromScanRegexs = stripEmptyLines(ignoredRegexs);
        model.getDb()
                .getTableSessionUrl()
                .setUrls(RecordSessionUrl.TYPE_EXCLUDE_FROM_SCAN, this.excludeFromScanRegexs);
    }

    public List<String> getExcludeFromSpiderRegexs() {
        return excludeFromSpiderRegexs;
    }

    public void addExcludeFromSpiderRegex(String ignoredRegex) throws DatabaseException {

        Pattern.compile(ignoredRegex, Pattern.CASE_INSENSITIVE);

        this.excludeFromSpiderRegexs.add(ignoredRegex);
        model.getDb()
                .getTableSessionUrl()
                .setUrls(RecordSessionUrl.TYPE_EXCLUDE_FROM_SPIDER, this.excludeFromSpiderRegexs);
    }

    public void setExcludeFromSpiderRegexs(List<String> ignoredRegexs) throws DatabaseException {

        for (String url : ignoredRegexs) {
            Pattern.compile(url, Pattern.CASE_INSENSITIVE);
        }

        this.excludeFromSpiderRegexs = stripEmptyLines(ignoredRegexs);
        model.getDb()
                .getTableSessionUrl()
                .setUrls(RecordSessionUrl.TYPE_EXCLUDE_FROM_SPIDER, this.excludeFromSpiderRegexs);
    }

    @Deprecated
    public void forceGlobalExcludeURLRefresh() {}

    public List<String> getGlobalExcludeURLRegexs() {
        var supplier = globalExcludedUrlsSupplier;
        if (supplier != null) {
            var list = supplier.get();
            if (list != null) {
                return list;
            }
        }
        return List.of();
    }

    public void setGlobalExcludedUrlRegexsSupplier(Supplier<List<String>> supplier) {
        globalExcludedUrlsSupplier = supplier;
    }

    public void setSessionUrls(int type, List<String> urls) throws DatabaseException {
        model.getDb().getTableSessionUrl().setUrls(type, urls);
    }

    public void setSessionUrl(int type, String url) throws DatabaseException {
        List<String> list = new ArrayList<>(1);
        list.add(url);
        this.setSessionUrls(type, list);
    }

    public List<String> getSessionUrls(int type) throws DatabaseException {
        List<RecordSessionUrl> urls = model.getDb().getTableSessionUrl().getUrlsForType(type);
        List<String> list = new ArrayList<>(urls.size());
        for (RecordSessionUrl url : urls) {
            list.add(url.getUrl());
        }
        return list;
    }

    public List<String> getContextDataStrings(int contextId, int type) throws DatabaseException {
        List<RecordContext> dataList =
                model.getDb().getTableContext().getDataForContextAndType(contextId, type);
        List<String> list = new ArrayList<>();
        for (RecordContext data : dataList) {
            list.add(data.getData());
        }
        return list;
    }

    public String getContextDataString(int contextId, int type, String defaultValue)
            throws DatabaseException {
        List<RecordContext> dataList =
                model.getDb().getTableContext().getDataForContextAndType(contextId, type);
        if (dataList.size() > 0) {
            return dataList.get(0).getData();
        }
        return defaultValue;
    }

    public int getContextDataInteger(int contextId, int type, int defaultValue)
            throws DatabaseException {
        List<RecordContext> dataList =
                model.getDb().getTableContext().getDataForContextAndType(contextId, type);
        if (dataList.size() > 0) {
            try {
                return Integer.parseInt(dataList.get(0).getData());
            } catch (NumberFormatException e) {
                LOGGER.error("Failed to parse context value type {}", type, e);
            }
        }
        return defaultValue;
    }

    public void setContextData(int contextId, int type, String data) throws DatabaseException {
        List<String> list = new ArrayList<>();
        list.add(data);
        this.setContextData(contextId, type, list);
    }

    public void setContextData(int contextId, int type, List<String> dataList)
            throws DatabaseException {
        model.getDb().getTableContext().setData(contextId, type, dataList);
    }

    public void clearContextDataForType(int contextId, int type) throws DatabaseException {
        model.getDb().getTableContext().deleteAllDataForContextAndType(contextId, type);
    }

    public void clearContextData(int contextId) throws DatabaseException {
        model.getDb().getTableContext().deleteAllDataForContext(contextId);
    }

    private List<String> techListToStringList(TreeSet<Tech> techList) {
        List<String> strList = new ArrayList<>();
        Iterator<Tech> iter = techList.iterator();
        while (iter.hasNext()) {
            strList.add(iter.next().toString());
        }
        return strList;
    }

    private List<String> snmListToStringList(List<StructuralNodeModifier> list) {
        List<String> strList = new ArrayList<>();
        for (StructuralNodeModifier snm : list) {
            strList.add(snm.getConfig());
        }
        return strList;
    }

    public void saveContext(Context c) {
        try {
            this.setContextData(c.getId(), RecordContext.TYPE_NAME, c.getName());
            this.setContextData(c.getId(), RecordContext.TYPE_DESCRIPTION, c.getDescription());
            this.setContextData(
                    c.getId(), RecordContext.TYPE_IN_SCOPE, Boolean.toString(c.isInScope()));
            this.setContextData(
                    c.getId(), RecordContext.TYPE_INCLUDE, c.getIncludeInContextRegexs());
            this.setContextData(
                    c.getId(), RecordContext.TYPE_EXCLUDE, c.getExcludeFromContextRegexs());
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_INCLUDE_TECH,
                    techListToStringList(c.getTechSet().getIncludeTech()));
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_EXCLUDE_TECH,
                    techListToStringList(c.getTechSet().getExcludeTech()));
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_URL_PARSER_CLASSNAME,
                    c.getUrlParamParser().getClass().getCanonicalName());
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_URL_PARSER_CONFIG,
                    c.getUrlParamParser().getConfig());
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_POST_PARSER_CLASSNAME,
                    c.getPostParamParser().getClass().getCanonicalName());
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_POST_PARSER_CONFIG,
                    c.getPostParamParser().getConfig());
            this.setContextData(
                    c.getId(),
                    RecordContext.TYPE_DATA_DRIVEN_NODES,
                    snmListToStringList(c.getDataDrivenNodes()));

            model.saveContext(c);
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }

        if (View.isInitialised()) {
            View.getSingleton().changeContext(c);
            refreshScope();
        }
    }

    public void saveAllContexts() {
        for (Context c : contexts) {
            this.saveContext(c);
        }
    }

    public Context getNewContext(String name) {
        validateContextName(name);
        Context c = createContext(name);
        this.addContext(c);
        return c;
    }

    private Context createContext(String name) {
        Context context = new Context(this, this.nextContextId++);
        context.setName(name);
        return context;
    }

    private void validateContextName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalContextNameException(
                    IllegalContextNameException.Reason.EMPTY_NAME,
                    "The context name must not be null nor empty.");
        }

        if (getContext(name) != null) {
            throw new IllegalContextNameException(
                    IllegalContextNameException.Reason.DUPLICATED_NAME,
                    "A context with the given name [" + name + "] already exists.");
        }
    }

    public void addContext(Context c) {
        if (c == null) {
            throw new IllegalArgumentException("The context must not be null. ");
        }
        validateContextName(c.getName());

        this.contexts.add(c);
        this.model.loadContext(c);

        for (OnContextsChangedListener l : contextsChangedListeners) {
            l.contextAdded(c);
        }

        if (View.isInitialised()) {
            View.getSingleton().addContext(c);
        }
    }

    public void deleteContext(Context c) {
        this.contexts.remove(c);
        try {
            this.clearContextData(c.getId());
        } catch (DatabaseException e) {
            LOGGER.error(e.getMessage(), e);
        }

        for (OnContextsChangedListener l : contextsChangedListeners) {
            l.contextDeleted(c);
        }

        if (View.isInitialised()) {
            View.getSingleton().deleteContext(c);
            refreshScope();
        }
    }

    public Context getContext(int id) {
        for (Context context : contexts) {
            if (context.getId() == id) {
                return context;
            }
        }
        return null;
    }

    public Context getContext(String name) {
        for (Context context : contexts) {
            if (context.getName().equals(name)) {
                return context;
            }
        }
        return null;
    }

    public List<Context> getContexts() {
        return contexts;
    }

    public List<Context> getContextsForNode(SiteNode sn) {
        if (sn == null) {
            return new ArrayList<>();
        }
        return getContextsForUrl(sn.getHierarchicNodeName(false));
    }

    public List<Context> getContextsForUrl(String url) {
        List<Context> ctxList = new ArrayList<>();
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        for (Context context : contexts) {
            if (context.isInContext(url)) {
                ctxList.add(context);
            }
        }
        return ctxList;
    }

    public void exportContext(int contextId, File file) throws ConfigurationException {
        this.exportContext(this.getContext(contextId), file);
    }

    public void exportContext(Context c, File file) throws ConfigurationException {
        ZapXmlConfiguration config = new ZapXmlConfiguration();

        config.setProperty(Context.CONTEXT_CONFIG_NAME, c.getName());
        config.setProperty(Context.CONTEXT_CONFIG_DESC, c.getDescription());
        config.setProperty(Context.CONTEXT_CONFIG_INSCOPE, c.isInScope());
        config.setProperty(Context.CONTEXT_CONFIG_INC_REGEXES, c.getIncludeInContextRegexs());
        config.setProperty(Context.CONTEXT_CONFIG_EXC_REGEXES, c.getExcludeFromContextRegexs());
        config.setProperty(
                Context.CONTEXT_CONFIG_TECH_INCLUDE,
                techListToStringList(c.getTechSet().getIncludeTech()));
        config.setProperty(
                Context.CONTEXT_CONFIG_TECH_EXCLUDE,
                techListToStringList(c.getTechSet().getExcludeTech()));
        config.setProperty(
                Context.CONTEXT_CONFIG_URLPARSER_CLASS,
                c.getUrlParamParser().getClass().getCanonicalName());
        config.setProperty(
                Context.CONTEXT_CONFIG_URLPARSER_CONFIG, c.getUrlParamParser().getConfig());
        config.setProperty(
                Context.CONTEXT_CONFIG_POSTPARSER_CLASS,
                c.getPostParamParser().getClass().getCanonicalName());
        config.setProperty(
                Context.CONTEXT_CONFIG_POSTPARSER_CONFIG, c.getPostParamParser().getConfig());
        for (StructuralNodeModifier snm : c.getDataDrivenNodes()) {
            config.addProperty(Context.CONTEXT_CONFIG_DATA_DRIVEN_NODES, snm.getConfig());
        }

        model.exportContext(c, config);
        config.save(file);
    }

    public Context importContext(File file)
            throws ConfigurationException,
                    ClassNotFoundException,
                    InstantiationException,
                    IllegalAccessException,
                    IllegalArgumentException,
                    InvocationTargetException,
                    NoSuchMethodException,
                    SecurityException {
        return importContext(new ZapXmlConfiguration(file));
    }

    public Context importContext(ZapXmlConfiguration config)
            throws ConfigurationException,
                    ClassNotFoundException,
                    InstantiationException,
                    IllegalAccessException,
                    IllegalArgumentException,
                    InvocationTargetException,
                    NoSuchMethodException,
                    SecurityException {
        String name = config.getString(Context.CONTEXT_CONFIG_NAME);
        validateContextName(name);

        Context c = createContext(name);

        c.setDescription(config.getString(Context.CONTEXT_CONFIG_DESC));
        c.setInScope(config.getBoolean(Context.CONTEXT_CONFIG_INSCOPE, false));
        for (Object obj : config.getList(Context.CONTEXT_CONFIG_INC_REGEXES)) {
            c.addIncludeInContextRegex(obj.toString());
        }
        for (Object obj : config.getList(Context.CONTEXT_CONFIG_EXC_REGEXES)) {
            c.addExcludeFromContextRegex(obj.toString());
        }

        TechSet techSet = new TechSet();
        for (Object obj : config.getList(Context.CONTEXT_CONFIG_TECH_INCLUDE)) {
            techSet.include(new Tech(obj.toString()));
        }
        for (Object obj : config.getList(Context.CONTEXT_CONFIG_TECH_EXCLUDE)) {
            techSet.exclude(new Tech(obj.toString()));
        }
        c.setTechSet(techSet);

        String urlParserClass = config.getString(Context.CONTEXT_CONFIG_URLPARSER_CLASS);
        if (urlParserClass == null) {

            urlParserClass = config.getString(Context.CONTEXT_CONFIG_URLPARSER);
        }
        if (urlParserClass == null) {
            urlParserClass = StandardParameterParser.class.getCanonicalName();
        }
        Class<?> cl = ExtensionFactory.getAddOnLoader().loadClass(urlParserClass);
        if (cl == null) {
            throw new ConfigurationException(
                    "Failed to load URL parser for context " + urlParserClass);
        } else {
            ParameterParser parser = (ParameterParser) cl.getConstructor().newInstance();
            parser.init(config.getString(Context.CONTEXT_CONFIG_URLPARSER_CONFIG));
            parser.setContext(c);
            c.setUrlParamParser(parser);
        }

        String postParserClass = config.getString(Context.CONTEXT_CONFIG_POSTPARSER_CLASS);
        String postParserConfig = config.getString(Context.CONTEXT_CONFIG_POSTPARSER_CONFIG);
        if (postParserClass == null) {

            postParserClass = config.getString(urlParserClass);
            postParserConfig = config.getString(Context.CONTEXT_CONFIG_URLPARSER_CONFIG);
        }
        if (postParserClass == null) {
            postParserClass = StandardParameterParser.class.getCanonicalName();
        }
        cl = ExtensionFactory.getAddOnLoader().loadClass(postParserClass);
        if (cl == null) {
            throw new ConfigurationException(
                    "Failed to load POST parser for context " + postParserClass);
        } else {
            ParameterParser parser = (ParameterParser) cl.getConstructor().newInstance();
            parser.init(postParserConfig);
            parser.setContext(c);
            c.setPostParamParser(parser);
        }
        for (Object obj : config.getList(Context.CONTEXT_CONFIG_DATA_DRIVEN_NODES)) {
            c.addDataDrivenNodes(new StructuralNodeModifier(obj.toString()));
        }

        model.importContext(c, config);

        c.restructureSiteTree();

        addContext(c);
        saveContext(c);
        return c;
    }

    public ParameterParser getUrlParamParser(String url) {
        List<Context> contexts = getContextsForUrl(url);
        if (contexts.size() > 0) {
            return contexts.get(0).getUrlParamParser();
        }
        return this.defaultParamParser;
    }

    public ParameterParser getFormParamParser(String url) {
        List<Context> contexts = getContextsForUrl(url);
        if (contexts.size() > 0) {
            return contexts.get(0).getPostParamParser();
        }
        return this.defaultParamParser;
    }

    @Deprecated
    public Map<String, String> getParams(HttpMessage msg, HtmlParameter.Type type) {
        switch (type) {
            case form:
                return this.getFormParamParser(msg.getRequestHeader().getURI().toString())
                        .getParams(msg, type);
            case url:
                return this.getUrlParamParser(msg.getRequestHeader().getURI().toString())
                        .getParams(msg, type);
            default:
                throw new InvalidParameterException("Type not supported: " + type);
        }
    }

    public List<NameValuePair> getParameters(HttpMessage msg, HtmlParameter.Type type) {
        if (msg == null) {
            throw new IllegalArgumentException("Parameter msg must not be null.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Parameter type must not be null.");
        }

        switch (type) {
            case form:
                return this.getFormParamParser(msg.getRequestHeader().getURI().toString())
                        .getParameters(msg, type);
            case url:
                return this.getUrlParamParser(msg.getRequestHeader().getURI().toString())
                        .getParameters(msg, type);
            default:
                throw new IllegalArgumentException("The provided type is not supported: " + type);
        }
    }

    @Deprecated
    public Map<String, String> getUrlParams(URI uri) throws URIException {
        Map<String, String> map = new HashMap<>();
        for (NameValuePair parameter :
                getUrlParamParser(uri.toString()).parseParameters(uri.getEscapedQuery())) {
            String value = parameter.getValue();
            if (value == null) {
                value = "";
            }
            map.put(parameter.getName(), value);
        }
        return map;
    }

    public List<NameValuePair> getUrlParameters(URI uri) throws URIException {
        return getUrlParamParser(uri.toString()).parseParameters(uri.getEscapedQuery());
    }

    @Deprecated
    public Map<String, String> getFormParams(URI uri, String formData) throws URIException {
        return this.getFormParamParser(uri.toString()).parse(formData);
    }

    public List<NameValuePair> getFormParameters(URI uri, String formData) throws URIException {
        return this.getFormParamParser(uri.toString()).parseParameters(formData);
    }

    @Deprecated
    public List<String> getTreePath(URI uri) throws URIException {
        return SessionStructure.getTreePath(Model.getSingleton(), uri);
    }

    @Deprecated
    public List<String> getTreePath(HttpMessage msg) throws URIException {
        return SessionStructure.getTreePath(Model.getSingleton(), msg);
    }

    private static List<OnContextsChangedListener> contextsChangedListeners = new LinkedList<>();

    public void addOnContextsChangedListener(OnContextsChangedListener l) {
        contextsChangedListeners.add(l);
    }

    public void removeOnContextsChangedListener(OnContextsChangedListener l) {
        contextsChangedListeners.remove(l);
    }

    public interface OnContextsChangedListener {

        public void contextAdded(Context context);

        public void contextDeleted(Context context);

        public void contextsChanged();
    }
}
