package org.zaproxy.zap.extension.httpsessions;

import java.net.HttpCookie;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import org.apache.commons.httpclient.Cookie;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.session.CookieBasedSessionManagementHelper;
import org.zaproxy.zap.utils.ThreadUtils;

public class HttpSessionsSite {

    private static final Logger LOGGER = LogManager.getLogger(HttpSessionsSite.class);

    private static int lastGeneratedSessionID = 0;

    private ExtensionHttpSessions extension;

    private String site;

    private Set<HttpSession> sessions;

    private HttpSession activeSession;

    private HttpSessionsTableModel model;

    public HttpSessionsSite(ExtensionHttpSessions extension, String site) {
        super();
        this.extension = extension;
        this.site = site;
        this.sessions = new LinkedHashSet<>();
        this.model = new HttpSessionsTableModel(this);
        this.activeSession = null;
    }

    public void addHttpSession(HttpSession session) {
        synchronized (this.sessions) {
            this.sessions.add(session);
        }
        ThreadUtils.invokeLater(() -> this.model.addHttpSession(session));
    }

    public void removeHttpSession(HttpSession session) {
        if (session == activeSession) {
            activeSession = null;
        }
        synchronized (this.sessions) {
            this.sessions.remove(session);
        }
        ThreadUtils.invokeLater(() -> this.model.removeHttpSession(session));
        session.invalidate();
    }

    public String getSite() {
        return site;
    }

    public void setSite(String site) {
        this.site = site;
    }

    public HttpSession getActiveSession() {
        return activeSession;
    }

    public void setActiveSession(HttpSession activeSession) {
        LOGGER.info("Setting new active session for site '{}': {}", site, activeSession);
        if (activeSession == null) {
            throw new IllegalArgumentException(
                    "When setting an active session, a non-null session has to be provided.");
        }

        if (this.activeSession == activeSession) {
            return;
        }

        if (this.activeSession != null) {
            this.activeSession.setActive(false);

            if (this.activeSession.getTokenValuesCount() == 0) {
                this.removeHttpSession(this.activeSession);
            } else {

                model.fireHttpSessionUpdated(this.activeSession);
            }
        }
        this.activeSession = activeSession;
        activeSession.setActive(true);

        model.fireHttpSessionUpdated(activeSession);
    }

    public void unsetActiveSession() {
        LOGGER.info("Setting no active session for site '{}'.", site);

        if (this.activeSession != null) {
            this.activeSession.setActive(false);

            if (this.activeSession.getTokenValuesCount() == 0) {
                this.removeHttpSession(this.activeSession);
            } else {

                model.fireHttpSessionUpdated(this.activeSession);
            }

            this.activeSession = null;
        }
    }

    private String generateUniqueSessionName() {
        String name;
        do {
            name =
                    Constant.messages.getString(
                            "httpsessions.session.defaultName", lastGeneratedSessionID++);
        } while (!isSessionNameUnique(name));

        return name;
    }

    private boolean isSessionNameUnique(final String name) {
        synchronized (this.sessions) {
            for (HttpSession session : sessions) {
                if (name.equals(session.getName())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void validateSessionName(final String name) {
        if (name == null) {
            throw new IllegalArgumentException("Session name must not be null.");
        }
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Session name must not be empty.");
        }
    }

    private void createEmptySessionAndSetAsActive(final String name) {
        validateSessionName(name);

        final HttpSession session =
                new HttpSession(name, extension.getHttpSessionTokensSet(getSite()));
        addHttpSession(session);
        setActiveSession(session);
    }

    public void createEmptySession(final String name) {
        validateSessionName(name);

        if (!isSessionNameUnique(name)) {
            return;
        }
        createEmptySessionAndSetAsActive(name);
    }

    public void createEmptySession() {
        createEmptySessionAndSetAsActive(generateUniqueSessionName());
    }

    public HttpSessionsTableModel getModel() {
        return model;
    }

    public void processHttpRequestMessage(HttpMessage message) {

        HttpSessionTokensSet siteTokensSet = extension.getHttpSessionTokensSet(getSite());

        if (siteTokensSet == null) {
            LOGGER.debug("No session tokens for: {}", this.getSite());
            return;
        }

        List<HttpCookie> requestCookies = message.getRequestHeader().getHttpCookies();
        HttpSession session = getMatchingHttpSession(requestCookies, siteTokensSet);
        LOGGER.debug("Matching session for request message (for site {}): {}", getSite(), session);

        if (activeSession != null && activeSession != session) {
            CookieBasedSessionManagementHelper.processMessageToMatchSession(
                    message, requestCookies, activeSession);
        } else {
            if (activeSession == session) {
                LOGGER.debug(
                        "Session of request message is the same as the active session, so no request changes needed.");
            } else {
                LOGGER.debug("No active session is selected.");
            }

            message.setHttpSession(session);
        }
    }

    public void processHttpResponseMessage(HttpMessage message) {

        HttpSessionTokensSet siteTokensSet = extension.getHttpSessionTokensSet(getSite());

        if (siteTokensSet == null) {
            LOGGER.debug("No session tokens for: {}", this.getSite());
            return;
        }

        Map<String, Cookie> tokenValues = new HashMap<>();

        List<HttpCookie> cookiesToSet =
                message.getResponseHeader()
                        .getHttpCookies(message.getRequestHeader().getHostName());
        for (HttpCookie cookie : cookiesToSet) {
            String lcCookieName = cookie.getName();
            if (siteTokensSet.isSessionToken(lcCookieName)) {
                try {

                    long maxAge = cookie.getMaxAge() < -1 ? 0 : cookie.getMaxAge();
                    Cookie ck =
                            new Cookie(
                                    cookie.getDomain(),
                                    lcCookieName,
                                    cookie.getValue(),
                                    cookie.getPath(),
                                    (int) maxAge,
                                    cookie.getSecure());
                    tokenValues.put(lcCookieName, ck);
                } catch (IllegalArgumentException e) {
                    LOGGER.warn(
                            "Failed to create cookie [{}] for site [{}]: {}",
                            cookie,
                            getSite(),
                            e.getMessage());
                }
            }
        }

        List<HttpCookie> requestCookies = message.getRequestHeader().getHttpCookies();

        HttpSession session = message.getHttpSession();
        if (session == null || !session.isValid()) {
            session = getMatchingHttpSession(requestCookies, siteTokensSet);
            LOGGER.debug(
                    "Matching session for response message (from site {}): {}", getSite(), session);
        } else {
            LOGGER.debug(
                    "Matching cached session for response message (from site {}): {}",
                    getSite(),
                    session);
        }

        boolean newSession = false;

        if (session == null) {
            session =
                    new HttpSession(
                            generateUniqueSessionName(),
                            extension.getHttpSessionTokensSet(getSite()));
            this.addHttpSession(session);

            for (HttpCookie cookie : requestCookies) {
                String cookieName = cookie.getName();
                if (siteTokensSet.isSessionToken(cookieName)) {
                    if (!tokenValues.containsKey(cookieName)) {

                        String domain = cookie.getDomain();
                        if (domain == null) {
                            domain = message.getRequestHeader().getHostName();
                        }

                        String path = cookie.getPath();
                        if (path == null) {
                            path = "/"; 
                        }

                        Cookie ck =
                                new Cookie(
                                        domain,
                                        cookieName,
                                        cookie.getValue(),
                                        path,
                                        (int) cookie.getMaxAge(),
                                        cookie.getSecure());
                        tokenValues.put(cookieName, ck);
                    }
                }
            }
            newSession = true;
        }

        if (!tokenValues.isEmpty()) {
            for (Entry<String, Cookie> tv : tokenValues.entrySet()) {
                session.setTokenValue(tv.getKey(), tv.getValue());
            }
        }

        if (newSession) {
            LOGGER.debug("Created a new session as no match was found: {}", session);
        }

        session.setMessagesMatched(session.getMessagesMatched() + 1);

        this.model.fireHttpSessionUpdated(session);

        message.setHttpSession(session);
    }

    private HttpSession getMatchingHttpSession(
            List<HttpCookie> cookies, final HttpSessionTokensSet siteTokens) {
        Collection<HttpSession> sessionsCopy;
        synchronized (sessions) {
            sessionsCopy = new ArrayList<>(sessions);
        }
        return CookieBasedSessionManagementHelper.getMatchingHttpSession(
                sessionsCopy, cookies, siteTokens);
    }

    @Override
    public String toString() {
        return "HttpSessionsSite [site="
                + site
                + ", activeSession="
                + activeSession
                + ", sessions="
                + sessions
                + "]";
    }

    protected void cleanupSessionToken(String token) {

        if (sessions.isEmpty()) {
            return;
        }

        LOGGER.debug(
                "Removing duplicates and cleaning up sessions for site - token: {} - {}",
                site,
                token);

        synchronized (this.sessions) {

            HttpSessionTokensSet siteTokensSet = extension.getHttpSessionTokensSet(site);
            if (siteTokensSet == null) {
                LOGGER.info("No more session tokens. Removing all sessions...");

                for (HttpSession session : this.sessions) {
                    session.invalidate();
                }

                this.sessions.clear();
                this.activeSession = null;
                ThreadUtils.invokeLater(() -> this.model.removeAllElements());
                return;
            }

            Map<String, HttpSession> uniqueSession = new HashMap<>(sessions.size());
            List<HttpSession> toDelete = new LinkedList<>();
            for (HttpSession session : this.sessions) {

                session.removeToken(token);
                if (session.getTokenValuesCount() == 0 && !session.isActive()) {
                    toDelete.add(session);
                    continue;
                } else {
                    model.fireHttpSessionUpdated(session);
                }

                if (uniqueSession.containsKey(session.getTokenValuesString())) {
                    HttpSession prevSession = uniqueSession.get(session.getTokenValuesString());

                    if (session.isActive()) {
                        toDelete.add(prevSession);
                        session.setMessagesMatched(
                                session.getMessagesMatched() + prevSession.getMessagesMatched());
                    } else {
                        toDelete.add(session);
                        prevSession.setMessagesMatched(
                                session.getMessagesMatched() + prevSession.getMessagesMatched());
                    }
                }

                else {
                    uniqueSession.put(session.getTokenValuesString(), session);
                }
            }

            LOGGER.info("Removing duplicate or empty sessions: {}", toDelete);
            Iterator<HttpSession> it = toDelete.iterator();
            while (it.hasNext()) {
                HttpSession ses = it.next();
                ses.invalidate();
                sessions.remove(ses);
                ThreadUtils.invokeLater(() -> model.removeHttpSession(ses));
            }
        }
    }

    public Set<HttpSession> getHttpSessions() {
        synchronized (this.sessions) {
            return Collections.unmodifiableSet(sessions);
        }
    }

    public HttpSession getHttpSession(String name) {
        synchronized (this.sessions) {
            for (HttpSession session : sessions) {
                if (session.getName().equals(name)) {
                    return session;
                }
            }
        }
        return null;
    }

    public boolean renameHttpSession(String oldName, String newName) {

        if (newName == null || newName.isEmpty()) {
            LOGGER.warn("Trying to rename session from {} illegal name: {}", oldName, newName);
            return false;
        }

        HttpSession session = getHttpSession(oldName);
        if (session == null) {
            return false;
        }

        if (getHttpSession(newName) != null) {
            LOGGER.warn(
                    "Trying to rename session from {} to already existing: {}", oldName, newName);
            return false;
        }

        session.setName(newName);
        this.model.fireHttpSessionUpdated(session);

        return true;
    }

    static void resetLastGeneratedSessionId() {
        lastGeneratedSessionID = 0;
    }

    public static int getNextSessionId() {
        return lastGeneratedSessionID++;
    }
}
