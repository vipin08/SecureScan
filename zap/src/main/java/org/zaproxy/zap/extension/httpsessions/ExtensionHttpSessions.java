package org.zaproxy.zap.extension.httpsessions;

import java.net.HttpCookie;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.SessionChangedListener;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.extension.search.ExtensionSearch;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.network.HttpSenderListener;
import org.zaproxy.zap.view.ScanPanel;
import org.zaproxy.zap.view.SiteMapListener;
import org.zaproxy.zap.view.SiteMapTreeCellRenderer;

public class ExtensionHttpSessions extends ExtensionAdaptor
        implements SessionChangedListener, SiteMapListener, HttpSenderListener {

    public static final String NAME = "ExtensionHttpSessions";

    private static final Logger LOGGER = LogManager.getLogger(ExtensionHttpSessions.class);

    private HttpSessionsPanel httpSessionsPanel;

    private OptionsHttpSessionsPanel optionsHttpSessionsPanel;

    private Map<String, HttpSessionsSite> sessions;

    private Object sessionLock = new Object();

    private Map<String, HttpSessionTokensSet> sessionTokens;

    private Map<String, HashSet<String>> removedDefaultTokens;

    private HttpSessionsParam param;

    private PopupMenuSetActiveSession popupMenuSetActiveSession;

    private PopupMenuUnsetActiveSession popupMenuUnsetActiveSession;

    private PopupMenuRemoveSession popupMenuRemoveSession;

    private PopupMenuFactoryAddUserFromSession popupMenuAddUserFromSession;

    private PopupMenuItemCopySessionToken popupMenuItemCopySessionToken;
    private PopupMenuSessionSearch popupMenuItemFindRelatedMessages;

    public ExtensionHttpSessions() {
        super(NAME);
        initialize();
    }

    private void initialize() {
        this.setOrder(68);
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("httpsessions.name");
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("httpsessions.desc");
    }

    @Override
    public void init() {
        super.init();
        this.sessionTokens = new HashMap<>();
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        extensionHook.addOptionsParamSet(getParam());

        extensionHook.addSessionListener(this);
        extensionHook.addSiteMapListener(this);
        extensionHook.addHttpSenderListener(this);

        if (getView() != null) {

            extensionHook.getHookView().addStatusPanel(getHttpSessionsPanel());
            extensionHook.getHookView().addOptionPanel(getOptionsHttpSessionsPanel());

            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuSetActiveSession());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuUnsetActiveSession());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuRemoveSession());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuAddUserFromSession());
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuItemCopySessionToken());
            if (Control.getSingleton().getExtensionLoader().getExtension(ExtensionSearch.class)
                    != null) {
                extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuItemFindRelatedMessages());
            }
        }

        extensionHook.addApiImplementor(new HttpSessionsAPI(this));
    }

    private OptionsHttpSessionsPanel getOptionsHttpSessionsPanel() {
        if (optionsHttpSessionsPanel == null) {
            optionsHttpSessionsPanel = new OptionsHttpSessionsPanel();
        }
        return optionsHttpSessionsPanel;
    }

    private PopupMenuSetActiveSession getPopupMenuSetActiveSession() {
        if (popupMenuSetActiveSession == null) {
            popupMenuSetActiveSession = new PopupMenuSetActiveSession();
            popupMenuSetActiveSession.setExtension(this);
        }
        return popupMenuSetActiveSession;
    }

    private PopupMenuRemoveSession getPopupMenuRemoveSession() {
        if (popupMenuRemoveSession == null) {
            popupMenuRemoveSession = new PopupMenuRemoveSession();
            popupMenuRemoveSession.setExtension(this);
        }
        return popupMenuRemoveSession;
    }

    private PopupMenuUnsetActiveSession getPopupMenuUnsetActiveSession() {
        if (popupMenuUnsetActiveSession == null) {
            popupMenuUnsetActiveSession = new PopupMenuUnsetActiveSession();
            popupMenuUnsetActiveSession.setExtension(this);
        }
        return popupMenuUnsetActiveSession;
    }

    private PopupMenuFactoryAddUserFromSession getPopupMenuAddUserFromSession() {
        if (popupMenuAddUserFromSession == null) {
            popupMenuAddUserFromSession = new PopupMenuFactoryAddUserFromSession(this);
        }
        return popupMenuAddUserFromSession;
    }

    private PopupMenuItemCopySessionToken getPopupMenuItemCopySessionToken() {
        if (popupMenuItemCopySessionToken == null) {
            popupMenuItemCopySessionToken =
                    new PopupMenuItemCopySessionToken(getHttpSessionsPanel());
        }
        return popupMenuItemCopySessionToken;
    }

    private PopupMenuSessionSearch getPopupMenuItemFindRelatedMessages() {
        if (popupMenuItemFindRelatedMessages == null) {
            popupMenuItemFindRelatedMessages = new PopupMenuSessionSearch(httpSessionsPanel);
        }
        return popupMenuItemFindRelatedMessages;
    }

    public HttpSessionsParam getParam() {
        if (param == null) {
            param = new HttpSessionsParam();
        }
        return param;
    }

    public boolean isDefaultSessionToken(String token) {
        if (getParam().getDefaultTokensEnabled().contains(token.toLowerCase(Locale.ENGLISH)))
            return true;
        return false;
    }

    private boolean isRemovedDefaultSessionToken(String site, String token) {
        if (removedDefaultTokens == null) return false;
        HashSet<String> removed = removedDefaultTokens.get(site);
        if (removed == null || !removed.contains(token)) return false;
        return true;
    }

    private void markRemovedDefaultSessionToken(String site, String token) {
        if (removedDefaultTokens == null) removedDefaultTokens = new HashMap<>(1);
        HashSet<String> removedSet = removedDefaultTokens.get(site);
        if (removedSet == null) {
            removedSet = new HashSet<>(1);
            removedDefaultTokens.put(site, removedSet);
        }
        removedSet.add(token);
    }

    private void unmarkRemovedDefaultSessionToken(String site, String token) {
        if (removedDefaultTokens == null) return;
        HashSet<String> removed = removedDefaultTokens.get(site);
        if (removed == null) return;
        removed.remove(token);
    }

    public boolean isSessionToken(String site, String token) {

        if (!site.contains(":")) {
            site = site + (":80");
        }
        HttpSessionTokensSet siteTokens = sessionTokens.get(site);
        if (siteTokens == null) return false;
        return siteTokens.isSessionToken(token);
    }

    public void addHttpSessionToken(String site, String token) {

        if (!site.contains(":")) {
            site = site + (":80");
        }
        HttpSessionTokensSet siteTokens = sessionTokens.get(site);
        if (siteTokens == null) {
            siteTokens = new HttpSessionTokensSet();
            sessionTokens.put(site, siteTokens);
        }

        LOGGER.debug("Added new session token for site '{}': {}", site, token);

        siteTokens.addToken(token);

        unmarkRemovedDefaultSessionToken(site, token);
    }

    public void removeHttpSessionToken(String site, String token) {

        if (!site.contains(":")) {
            site = site + (":80");
        }
        HttpSessionTokensSet siteTokens = sessionTokens.get(site);
        if (siteTokens != null) {

            siteTokens.removeToken(token);
            if (siteTokens.isEmpty()) sessionTokens.remove(site);

            this.getHttpSessionsSite(site).cleanupSessionToken(token);
        }

        if (isDefaultSessionToken(token)) markRemovedDefaultSessionToken(site, token);

        LOGGER.debug("Removed session token for site '{}': {}", site, token);
    }

    public final HttpSessionTokensSet getHttpSessionTokensSet(String site) {

        if (!site.contains(":")) {
            site = site + (":80");
        }
        return sessionTokens.get(site);
    }

    protected HttpSessionsPanel getHttpSessionsPanel() {
        if (httpSessionsPanel == null) {
            httpSessionsPanel = new HttpSessionsPanel(this);
        }
        return httpSessionsPanel;
    }

    public HttpSessionsSite getHttpSessionsSite(String site) {
        return getHttpSessionsSite(site, true);
    }

    public HttpSessionsSite getHttpSessionsSite(String site, boolean createIfNeeded) {

        if (!site.contains(":")) {
            site = site + (":80");
        }
        synchronized (sessionLock) {
            if (sessions == null) {
                if (!createIfNeeded) {
                    return null;
                }
                sessions = new HashMap<>();
            }
            HttpSessionsSite hss = sessions.get(site);
            if (hss == null) {
                if (!createIfNeeded) return null;
                hss = new HttpSessionsSite(this, site);
                sessions.put(site, hss);
            }
            return hss;
        }
    }

    @Override
    public void nodeSelected(SiteNode node) {

        this.getHttpSessionsPanel().nodeSelected(node);
    }

    @Override
    public void onReturnNodeRendererComponent(
            SiteMapTreeCellRenderer component, boolean leaf, SiteNode value) {}

    @Override
    public void sessionChanged(Session session) {}

    @Override
    public void sessionAboutToChange(Session session) {
        sessionTokens = new HashMap<>();
        synchronized (sessionLock) {
            sessions = null;
        }
        removedDefaultTokens = null;
        if (getView() != null) {
            getHttpSessionsPanel().reset();
        }
        HttpSessionsSite.resetLastGeneratedSessionId();
    }

    @Override
    public void sessionScopeChanged(Session session) {}

    @Override
    public void sessionModeChanged(Mode mode) {}

    public List<HttpSession> getHttpSessionsForContext(Context context) {
        List<HttpSession> sessions = new LinkedList<>();
        if (this.sessions == null) {
            return sessions;
        }

        synchronized (sessionLock) {
            for (Entry<String, HttpSessionsSite> e : this.sessions.entrySet()) {
                String siteName = e.getKey();
                siteName = "http:
                if (context.isInContext(siteName)) sessions.addAll(e.getValue().getHttpSessions());
            }
        }

        return sessions;
    }

    public HttpSessionTokensSet getHttpSessionTokensSetForContext(Context context) {

        for (Entry<String, HttpSessionTokensSet> e : this.sessionTokens.entrySet()) {
            String siteName = e.getKey();
            siteName = "http:
            if (context.isInContext(siteName)) return e.getValue();
        }
        return null;
    }

    public List<String> getSites() {
        List<String> sites = new ArrayList<>();
        if (this.sessions == null) {
            return sites;
        }

        synchronized (sessionLock) {
            sites.addAll(this.sessions.keySet());
        }

        return sites;
    }

    @Override
    public int getListenerOrder() {
        return 1;
    }

    @Override
    public void onHttpRequestSend(HttpMessage msg, int initiator, HttpSender sender) {
        if (initiator == HttpSender.AUTHENTICATION_INITIATOR
                || initiator == HttpSender.AUTHENTICATION_POLL_INITIATOR) {
            return;
        }

        String site =
                msg.getRequestHeader().getHostName() + ":" + msg.getRequestHeader().getHostPort();

        site = ScanPanel.cleanSiteName(site, true);
        if (getView() != null) {
            this.getHttpSessionsPanel().addSiteAsynchronously(site);
        }

        if (getParam().isEnabledProxyOnly() && initiator != HttpSender.PROXY_INITIATOR) return;

        List<HttpCookie> requestCookies;
        try {
            requestCookies = msg.getRequestHeader().getHttpCookies();
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Failed to obtain the cookies: {}", e.getMessage(), e);
            return;
        }

        for (HttpCookie cookie : requestCookies) {

            if (this.isDefaultSessionToken(cookie.getName())
                    && !this.isSessionToken(site, cookie.getName())
                    && !this.isRemovedDefaultSessionToken(site, cookie.getName())) {
                this.addHttpSessionToken(site, cookie.getName());
            }
        }

        HttpSessionsSite session = getHttpSessionsSite(site);
        session.processHttpRequestMessage(msg);
    }

    @Override
    public void onHttpResponseReceive(HttpMessage msg, int initiator, HttpSender sender) {
        if (initiator != HttpSender.PROXY_INITIATOR
                && initiator != HttpSender.MANUAL_REQUEST_INITIATOR) {

            return;
        }

        String site =
                msg.getRequestHeader().getHostName() + ":" + msg.getRequestHeader().getHostPort();

        site = ScanPanel.cleanSiteName(site, true);
        if (getView() != null) {
            this.getHttpSessionsPanel().addSiteAsynchronously(site);
        }

        if (getParam().isEnabledProxyOnly() && initiator != HttpSender.PROXY_INITIATOR) {
            return;
        }

        List<HttpCookie> responseCookies =
                msg.getResponseHeader().getHttpCookies(msg.getRequestHeader().getHostName());
        for (HttpCookie cookie : responseCookies) {

            if (this.isDefaultSessionToken(cookie.getName())
                    && !this.isSessionToken(site, cookie.getName())
                    && !this.isRemovedDefaultSessionToken(site, cookie.getName())) {
                this.addHttpSessionToken(site, cookie.getName());
            }
        }

        HttpSessionsSite sessionsSite = getHttpSessionsSite(site);
        sessionsSite.processHttpResponseMessage(msg);
    }
}
