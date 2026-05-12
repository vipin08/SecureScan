package org.zaproxy.zap.extension.httpsessions;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class HttpSessionTokensSet {

    private LinkedHashSet<String> sessionTokens = new LinkedHashSet<>();

    public HttpSessionTokensSet() {}

    protected void addToken(String token) {
        synchronized (sessionTokens) {
            sessionTokens.add(token);
        }
    }

    public boolean isEmpty() {
        synchronized (sessionTokens) {
            return sessionTokens.isEmpty();
        }
    }

    protected void removeToken(String token) {
        synchronized (sessionTokens) {
            sessionTokens.remove(token);
        }
    }

    public boolean isSessionToken(String token) {
        synchronized (sessionTokens) {
            return sessionTokens.contains(token);
        }
    }

    public Set<String> getTokensSet() {
        synchronized (sessionTokens) {
            return Collections.unmodifiableSet(sessionTokens);
        }
    }
}
