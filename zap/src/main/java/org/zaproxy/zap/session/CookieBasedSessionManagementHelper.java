package org.zaproxy.zap.session;

import java.net.HttpCookie;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.httpsessions.HttpSession;
import org.zaproxy.zap.extension.httpsessions.HttpSessionTokensSet;

public class CookieBasedSessionManagementHelper {

    private static final Logger LOGGER =
            LogManager.getLogger(CookieBasedSessionManagementHelper.class);

    public static void processMessageToMatchSession(HttpMessage message, HttpSession session) {
        processMessageToMatchSession(message, message.getRequestHeader().getHttpCookies(), session);
    }

    public static void processMessageToMatchSession(
            HttpMessage message, List<HttpCookie> requestCookies, HttpSession session) {

        HttpSessionTokensSet tokensSet = session.getTokensNames();

        if (tokensSet == null) {
            tokensSet = new HttpSessionTokensSet();
        }

        Set<String> unsetSiteTokens = new LinkedHashSet<>(tokensSet.getTokensSet());

        Iterator<HttpCookie> it = requestCookies.iterator();
        while (it.hasNext()) {
            HttpCookie cookie = it.next();
            String cookieName = cookie.getName();

            if (tokensSet.isSessionToken(cookieName)) {
                String tokenValue = session.getTokenValue(cookieName);
                LOGGER.debug("Changing value of token '{}' to: {}", cookieName, tokenValue);

                if (tokenValue != null) {
                    cookie.setValue(tokenValue);
                } 
                else {
                    it.remove();
                }

                unsetSiteTokens.remove(cookieName);
            }
        }

        for (String token : unsetSiteTokens) {
            String tokenValue = session.getTokenValue(token);

            if (tokenValue != null) {
                LOGGER.debug("Adding token '{}' with value: {}", token, tokenValue);
                HttpCookie cookie = new HttpCookie(token, tokenValue);
                requestCookies.add(cookie);
            }
        }

        message.setHttpSession(session);

        message.getRequestHeader().setCookies(requestCookies);
    }

    public static HttpSession getMatchingHttpSession(
            final Collection<HttpSession> sessions,
            List<HttpCookie> cookies,
            final HttpSessionTokensSet siteTokens) {

        if (sessions.isEmpty()) {
            return null;
        }

        List<HttpSession> matchingSessions = new LinkedList<>(sessions);
        for (String token : siteTokens.getTokensSet()) {

            HttpCookie matchingCookie = null;
            for (HttpCookie cookie : cookies) {
                if (cookie.getName().equals(token)) {
                    matchingCookie = cookie;
                    break;
                }
            }

            Iterator<HttpSession> it = matchingSessions.iterator();
            while (it.hasNext()) {
                if (!it.next().matchesToken(token, matchingCookie)) {
                    it.remove();
                }
            }
        }

        if (matchingSessions.size() >= 1) {
            if (matchingSessions.size() > 1) {
                LOGGER.warn(
                        "Multiple sessions matching the cookies from response. Using first one.");
            }
            return matchingSessions.get(0);
        }
        return null;
    }
}
