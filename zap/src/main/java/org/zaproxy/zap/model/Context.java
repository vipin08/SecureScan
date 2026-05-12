package org.zaproxy.zap.model;

import java.awt.EventQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.tree.TreeNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteMap;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpStatusCode;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.authentication.AuthenticationMethod;
import org.zaproxy.zap.authentication.ManualAuthenticationMethodType.ManualAuthenticationMethod;
import org.zaproxy.zap.extension.authorization.AuthorizationDetectionMethod;
import org.zaproxy.zap.extension.authorization.BasicAuthorizationDetectionMethod;
import org.zaproxy.zap.extension.authorization.BasicAuthorizationDetectionMethod.LogicalOperator;
import org.zaproxy.zap.extension.custompages.CustomPage;
import org.zaproxy.zap.extension.custompages.ExtensionCustomPages;
import org.zaproxy.zap.session.CookieBasedSessionManagementMethodType.CookieBasedSessionManagementMethod;
import org.zaproxy.zap.session.SessionManagementMethod;

public class Context {

    public static final String CONTEXT_CONFIG = "context";
    public static final String CONTEXT_CONFIG_NAME = CONTEXT_CONFIG + ".name";
    public static final String CONTEXT_CONFIG_DESC = CONTEXT_CONFIG + ".desc";
    public static final String CONTEXT_CONFIG_INSCOPE = CONTEXT_CONFIG + ".inscope";
    public static final String CONTEXT_CONFIG_INC_REGEXES = CONTEXT_CONFIG + ".incregexes";
    public static final String CONTEXT_CONFIG_EXC_REGEXES = CONTEXT_CONFIG + ".excregexes";
    public static final String CONTEXT_CONFIG_TECH = CONTEXT_CONFIG + ".tech";
    public static final String CONTEXT_CONFIG_TECH_INCLUDE = CONTEXT_CONFIG_TECH + ".include";
    public static final String CONTEXT_CONFIG_TECH_EXCLUDE = CONTEXT_CONFIG_TECH + ".exclude";
    public static final String CONTEXT_CONFIG_URLPARSER = CONTEXT_CONFIG + ".urlparser";
    public static final String CONTEXT_CONFIG_URLPARSER_CLASS = CONTEXT_CONFIG_URLPARSER + ".class";
    public static final String CONTEXT_CONFIG_URLPARSER_CONFIG =
            CONTEXT_CONFIG_URLPARSER + ".config";
    public static final String CONTEXT_CONFIG_POSTPARSER = CONTEXT_CONFIG + ".postparser";
    public static final String CONTEXT_CONFIG_POSTPARSER_CLASS =
            CONTEXT_CONFIG_POSTPARSER + ".class";
    public static final String CONTEXT_CONFIG_POSTPARSER_CONFIG =
            CONTEXT_CONFIG_POSTPARSER + ".config";
    public static final String CONTEXT_CONFIG_DATA_DRIVEN_NODES = CONTEXT_CONFIG + ".ddns";

    private static final Logger LOGGER = LogManager.getLogger(Context.class);

    private Session session;
    private int id;
    private String name;
    private String description = "";

    private List<String> includeInRegexs = new ArrayList<>();
    private List<String> excludeFromRegexs = new ArrayList<>();
    private List<Pattern> includeInPatterns = new ArrayList<>();
    private List<Pattern> excludeFromPatterns = new ArrayList<>();
    private List<StructuralNodeModifier> dataDrivenNodes = new ArrayList<>();

    private AuthenticationMethod authenticationMethod = null;

    private SessionManagementMethod sessionManagementMethod;

    private AuthorizationDetectionMethod authorizationDetectionMethod;

    private List<CustomPage> customPages = new ArrayList<>();

    private TechSet techSet = new TechSet(Tech.getAll());
    private boolean inScope = true;
    private ParameterParser urlParamParser = new StandardParameterParser();
    private ParameterParser postParamParser = new StandardParameterParser();

    public Context(Session session, int id) {
        this.session = session;
        this.id = id;
        this.name = String.valueOf(id);
        this.sessionManagementMethod = new CookieBasedSessionManagementMethod(id);
        this.authenticationMethod = new ManualAuthenticationMethod(id);
        this.authorizationDetectionMethod =
                new BasicAuthorizationDetectionMethod(null, null, null, LogicalOperator.AND);
        this.urlParamParser.setContext(this);
        this.postParamParser.setContext(this);
    }

    public boolean isIncludedInScope(SiteNode sn) {
        if (!this.inScope) {
            return false;
        }
        return this.isIncluded(sn);
    }

    public boolean isIncluded(SiteNode sn) {
        if (sn == null) {
            return false;
        }
        return isIncluded(sn.getHierarchicNodeName(false));
    }

    public boolean isIncluded(String url) {
        if (url == null) {
            return false;
        }
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        for (Pattern p : this.includeInPatterns) {
            if (p.matcher(url).matches()) {
                return true;
            }
        }
        return false;
    }

    public boolean isExcludedFromScope(SiteNode sn) {
        if (!this.inScope) {
            return false;
        }
        return this.isExcluded(sn);
    }

    public boolean isExcluded(SiteNode sn) {
        if (sn == null) {
            return false;
        }
        return isExcluded(sn.getHierarchicNodeName(false));
    }

    public boolean isExcluded(String url) {
        if (url == null) {
            return false;
        }
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        for (Pattern p : this.excludeFromPatterns) {
            if (p.matcher(url).matches()) {
                return true;
            }
        }
        return false;
    }

    public boolean isInContext(HistoryReference href) {
        if (href == null) {
            return false;
        }
        if (href.getSiteNode() != null) {
            return this.isInContext(href.getSiteNode());
        }
        try {
            return this.isInContext(href.getURI().toString());
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        return false;
    }

    public boolean isInContext(SiteNode sn) {
        if (sn == null) {
            return false;
        }
        return isInContext(sn.getHierarchicNodeName(false));
    }

    public boolean isInContext(String url) {
        if (url.indexOf("?") > 0) {

            url = url.substring(0, url.indexOf("?"));
        }
        if (!this.isIncluded(url)) {

            return false;
        }

        return !this.isExcluded(url);
    }

    public List<SiteNode> getNodesInContextFromSiteTree() {
        List<SiteNode> nodes = new LinkedList<>();
        SiteNode rootNode = session.getSiteTree().getRoot();
        fillNodesInContext(rootNode, nodes);
        return nodes;
    }

    public boolean hasNodesInContextFromSiteTree() {
        return hasNodesInContext(session.getSiteTree().getRoot());
    }

    private boolean hasNodesInContext(SiteNode node) {
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = node.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isInContext(sn)) {
                return true;
            }
            if (hasNodesInContext(sn)) {
                return true;
            }
        }
        return false;
    }

    public List<SiteNode> getTopNodesInContextFromSiteTree() {
        List<SiteNode> nodes = new LinkedList<>();
        SiteNode rootNode = session.getSiteTree().getRoot();
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = rootNode.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isContainsNodesInContext(sn)) {
                nodes.add(sn);
            }
        }
        return nodes;
    }

    private void fillNodesInContext(SiteNode rootNode, List<SiteNode> nodesList) {
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = rootNode.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isInContext(sn)) {
                nodesList.add(sn);
            }
            fillNodesInContext(sn, nodesList);
        }
    }

    private boolean isContainsNodesInContext(SiteNode node) {
        if (isInContext(node)) {
            return true;
        }
        @SuppressWarnings("unchecked")
        Enumeration<TreeNode> en = node.children();
        while (en.hasMoreElements()) {
            SiteNode sn = (SiteNode) en.nextElement();
            if (isContainsNodesInContext(sn)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getIncludeInContextRegexs() {
        return Collections.unmodifiableList(includeInRegexs);
    }

    private static void validateRegexs(List<String> regexs) {
        for (String regex : regexs) {
            validateRegex(regex);
        }
    }

    private static void validateRegex(String regex) {
        if (regex == null) {
            throw new IllegalArgumentException("The regular expression must not be null.");
        }
        String trimmedRegex = regex.trim();
        if (trimmedRegex.isEmpty()) {
            throw new IllegalArgumentException("The regular expression must not be empty.");
        }
        Pattern.compile(trimmedRegex, Pattern.CASE_INSENSITIVE);
    }

    public void setIncludeInContextRegexs(List<String> includeRegexs) {
        validateRegexs(includeRegexs);

        if (includeInRegexs.equals(includeRegexs)) {

            return;
        }
        includeInRegexs.clear();
        includeInPatterns.clear();
        for (String url : includeRegexs) {
            url = url.trim();
            if (url.length() > 0) {
                Pattern p = Pattern.compile(url, Pattern.CASE_INSENSITIVE);
                includeInRegexs.add(url);
                includeInPatterns.add(p);
            }
        }
    }

    public void excludeFromContext(SiteNode sn, boolean recurse) throws Exception {
        excludeFromContext(new StructuralSiteNode(sn), recurse);
    }

    public void excludeFromContext(StructuralNode sn, boolean recurse) throws Exception {
        addExcludeFromContextRegex(sn.getRegexPattern(recurse));
    }

    public void addIncludeInContextRegex(String includeRegex) {
        validateRegex(includeRegex);
        includeInPatterns.add(Pattern.compile(includeRegex, Pattern.CASE_INSENSITIVE));
        includeInRegexs.add(includeRegex);
    }

    public List<String> getExcludeFromContextRegexs() {
        return Collections.unmodifiableList(excludeFromRegexs);
    }

    public void setExcludeFromContextRegexs(List<String> excludeRegexs) {
        validateRegexs(excludeRegexs);

        if (excludeFromRegexs.equals(excludeRegexs)) {

            return;
        }

        excludeFromRegexs.clear();
        excludeFromPatterns.clear();
        for (String url : excludeRegexs) {
            url = url.trim();
            if (url.length() > 0) {
                Pattern p = Pattern.compile(url, Pattern.CASE_INSENSITIVE);
                excludeFromPatterns.add(p);
                excludeFromRegexs.add(url);
            }
        }
    }

    public void addExcludeFromContextRegex(String excludeRegex) {
        validateRegex(excludeRegex);
        excludeFromPatterns.add(Pattern.compile(excludeRegex, Pattern.CASE_INSENSITIVE));
        excludeFromRegexs.add(excludeRegex);
    }

    public void save() {
        this.session.saveContext(this);
    }

    public TechSet getTechSet() {
        return techSet;
    }

    public void setTechSet(TechSet techSet) {
        this.techSet = techSet;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalContextNameException(
                    IllegalContextNameException.Reason.EMPTY_NAME,
                    "The context name must not be null nor empty.");
        }

        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Deprecated
    public int getIndex() {
        return getId();
    }

    public int getId() {
        return this.id;
    }

    public boolean isInScope() {
        return inScope;
    }

    public void setInScope(boolean inScope) {
        this.inScope = inScope;
    }

    public AuthenticationMethod getAuthenticationMethod() {
        return authenticationMethod;
    }

    public void setAuthenticationMethod(AuthenticationMethod authenticationMethod) {
        this.authenticationMethod = authenticationMethod;
    }

    public SessionManagementMethod getSessionManagementMethod() {
        return sessionManagementMethod;
    }

    public void setSessionManagementMethod(SessionManagementMethod sessionManagementMethod) {
        this.sessionManagementMethod = sessionManagementMethod;
    }

    public AuthorizationDetectionMethod getAuthorizationDetectionMethod() {
        return authorizationDetectionMethod;
    }

    public void setAuthorizationDetectionMethod(
            AuthorizationDetectionMethod authorizationDetectionMethod) {
        this.authorizationDetectionMethod = authorizationDetectionMethod;
    }

    public ParameterParser getUrlParamParser() {
        return urlParamParser;
    }

    public void setUrlParamParser(ParameterParser paramParser) {
        this.urlParamParser = paramParser;
    }

    public ParameterParser getPostParamParser() {
        return postParamParser;
    }

    public void setPostParamParser(ParameterParser postParamParser) {
        this.postParamParser = postParamParser;
    }

    public void restructureSiteTree() {
        if (!View.isInitialised() || EventQueue.isDispatchThread()) {
            restructureSiteTreeEventHandler();
        } else {
            try {
                EventQueue.invokeLater(
                        new Runnable() {
                            @Override
                            public void run() {
                                restructureSiteTreeEventHandler();
                            }
                        });
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void restructureSiteTreeEventHandler() {
        LOGGER.debug("Restructure site tree for context: {}", this.getName());
        List<SiteNode> nodes = this.getTopNodesInContextFromSiteTree();
        for (SiteNode sn : nodes) {
            checkNode(sn);
        }
    }

    private boolean checkNode(SiteNode sn) {

        int origChildren = sn.getChildCount();
        int movedChildren = 0;
        for (SiteNode childNode : getChildren(sn)) {
            if (checkNode(childNode)) {
                movedChildren++;
            }
        }

        if (this.isInContext(sn)) {
            SiteMap sitesTree = this.session.getSiteTree();
            HistoryReference href = sn.getHistoryReference();

            try {
                SiteNode sn2;
                if (HttpRequestHeader.POST.equals(href.getMethod())) {

                    sn2 = sitesTree.findNode(href.getHttpMessage());
                } else {

                    sn2 = sitesTree.findNode(href.getURI());
                }

                if (sn2 == null
                        || !sn.getHierarchicNodeName().equals(sn2.getHierarchicNodeName())) {
                    if (!sn.isDataDriven()) {
                        moveNode(sitesTree, sn);
                        return true;
                    }
                }
                if (movedChildren > 0 && movedChildren == origChildren && sn.getChildCount() == 0) {
                    if (href.getHistoryType() == HistoryReference.TYPE_TEMPORARY) {

                        deleteNode(sitesTree, sn);
                        return true;
                    }
                }

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return false;
    }

    private List<SiteNode> getChildren(SiteNode siteNode) {
        int childCount = siteNode.getChildCount();
        if (childCount == 0) {
            return Collections.emptyList();
        }

        List<SiteNode> children = new ArrayList<>(childCount);
        for (int i = 0; i < childCount; i++) {
            children.add((SiteNode) siteNode.getChildAt(i));
        }
        return children;
    }

    private void moveNode(SiteMap sitesTree, SiteNode sn) {
        List<Alert> alerts = sn.getAlerts();

        deleteNode(sitesTree, sn);

        SiteNode sn2 = sitesTree.addPath(sn.getHistoryReference());
        LOGGER.debug(
                "Moved node {} to {}", sn.getHierarchicNodeName(), sn2.getHierarchicNodeName());

        for (Alert alert : alerts) {
            sn2.addAlert(alert);
        }
    }

    private void deleteNode(SiteMap sitesTree, SiteNode sn) {
        LOGGER.debug("Deleting node {}", sn.getHierarchicNodeName());
        sn.deleteAlerts(sn.getAlerts());

        sitesTree.removeNodeFromParent(sn);
        sitesTree.removeHistoryReference(sn.getHistoryReference().getHistoryId());
    }

    public List<StructuralNodeModifier> getDataDrivenNodes() {
        List<StructuralNodeModifier> ddns = new ArrayList<>(this.dataDrivenNodes.size());
        for (StructuralNodeModifier ddn : this.dataDrivenNodes) {
            ddns.add(ddn.clone());
        }
        return ddns;
    }

    public void setDataDrivenNodes(List<StructuralNodeModifier> dataDrivenNodes) {
        this.dataDrivenNodes = dataDrivenNodes;
    }

    public void addDataDrivenNodes(StructuralNodeModifier ddn) {
        this.dataDrivenNodes.add(ddn.clone());
    }

    public String getDefaultDDNName() {
        int i = 1;
        while (true) {
            boolean found = false;
            String name = "DDN" + i;
            for (StructuralNodeModifier ddn : this.dataDrivenNodes) {
                if (ddn.getName().equals(name)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return name;
            }

            i++;
        }
    }

    public List<CustomPage> getCustomPages() {
        return Collections.unmodifiableList(customPages);
    }

    public boolean hasCustomPages() {
        return !customPages.isEmpty();
    }

    public boolean hasCustomPageOfType(CustomPage.Type cpType) {
        if (!hasCustomPages()) {
            return false;
        }
        for (CustomPage cp : customPages) {
            if (cp.getType().equals(cpType)) {
                return true;
            }
        }
        return false;
    }

    public void setCustomPages(List<CustomPage> customPages) {
        this.customPages = new ArrayList<>(customPages);
    }

    public void addCustomPage(CustomPage customPage) {
        if (customPage != null) {
            this.customPages.add(customPage);
        }
    }

    public boolean removeCustomPage(CustomPage customPage) {
        return this.customPages.remove(customPage);
    }

    public void removeAllCustomPages() {
        this.customPages.clear();
    }

    public boolean isCustomPage(HttpMessage msg, CustomPage.Type cpType) {
        return isCustomPage(msg, cpType, false);
    }

    public boolean isCustomPageWithFallback(HttpMessage msg, CustomPage.Type cpType) {
        return isCustomPage(msg, cpType, true);
    }

    private boolean isCustomPage(HttpMessage msg, CustomPage.Type cpType, boolean fallback) {
        for (CustomPage customPage : customPages) {
            if (customPage.isCustomPage(msg, cpType)) {
                return true;
            }
        }

        if (fallback) {
            return statusCodeFallback(msg, cpType);
        }
        return false;
    }

    private boolean statusCodeFallback(HttpMessage msg, CustomPage.Type cpType) {
        switch (cpType) {
            case ERROR_500:
                return msg.getResponseHeader().getStatusCode()
                        == HttpStatusCode.INTERNAL_SERVER_ERROR;
            case NOTFOUND_404:
                return msg.getResponseHeader().getStatusCode() == HttpStatusCode.NOT_FOUND;
            case OK_200:
                return msg.getResponseHeader().getStatusCode() == HttpStatusCode.OK;
            case AUTH_4XX:
                return ExtensionCustomPages.AUTH_HTTP_STATUS_CODES.contains(
                        msg.getResponseHeader().getStatusCode());
            default:
                return false;
        }
    }

    public Context duplicate() {
        Context newContext = new Context(session, getId());
        newContext.description = this.description;
        newContext.name = this.name;
        newContext.includeInRegexs = new ArrayList<>(this.includeInRegexs);
        newContext.includeInPatterns = new ArrayList<>(this.includeInPatterns);
        newContext.excludeFromRegexs = new ArrayList<>(this.excludeFromRegexs);
        newContext.excludeFromPatterns = new ArrayList<>(this.excludeFromPatterns);
        newContext.inScope = this.inScope;
        newContext.techSet = new TechSet(this.techSet);
        newContext.authenticationMethod = this.authenticationMethod.clone();
        newContext.sessionManagementMethod = this.sessionManagementMethod.clone();
        newContext.urlParamParser = this.urlParamParser.clone();
        newContext.postParamParser = this.postParamParser.clone();
        newContext.authorizationDetectionMethod = this.authorizationDetectionMethod.clone();
        newContext.dataDrivenNodes = this.getDataDrivenNodes();
        newContext.setCustomPages(getCustomPages());
        return newContext;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        Context other = (Context) obj;
        if (id != other.id) return false;
        return true;
    }
}
