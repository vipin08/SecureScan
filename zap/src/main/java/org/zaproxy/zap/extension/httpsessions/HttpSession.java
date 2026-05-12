package org.zaproxy.zap.extension.httpsessions;

import java.net.HttpCookie;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.httpclient.Cookie;

public class HttpSession {

    private String name;

    private boolean active;

    private Map<String, Cookie> tokenValues;

    private boolean valid;

    private int messagesMatched;

    private HttpSessionTokensSet tokenNames;

    public HttpSession(String name, HttpSessionTokensSet tokenNames) {
        super();
        this.name = name;
        this.active = false;
        this.valid = true;
        this.messagesMatched = 0;
        this.tokenValues = new HashMap<>(1);
        this.tokenNames = tokenNames;
    }

    public HttpSessionTokensSet getTokensNames() {
        return tokenNames;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setTokenValue(String tokenName, Cookie value) {
        if (value == null) {
            tokenValues.remove(tokenName);
        } else {
            tokenValues.put(tokenName, value);
        }
    }

    public String getTokenValue(String tokenName) {
        Cookie ck = tokenValues.get(tokenName);
        if (ck != null) {
            return ck.getValue();
        }
        return null;
    }

    public boolean matchesToken(String tokenName, HttpCookie cookie) {

        if (cookie == null) {
            return tokenValues.containsKey(tokenName) ? false : true;
        }

        String tokenValue = getTokenValue(tokenName);
        if (tokenValue != null && tokenValue.equals(cookie.getValue())) {
            return true;
        }
        return false;
    }

    public void removeToken(String tokenName) {
        tokenValues.remove(tokenName);
    }

    @Override
    public String toString() {
        return "HttpSession [name="
                + name
                + ", active="
                + active
                + ", tokenValues='"
                + getTokenValuesString()
                + "']";
    }

    public String getTokenValuesString() {
        if (tokenValues.isEmpty()) {
            return "";
        }
        StringBuilder buf = new StringBuilder();

        for (Map.Entry<String, Cookie> entry : tokenValues.entrySet()) {
            buf.append(entry.getKey()).append('=').append(entry.getValue().getValue()).append(';');
        }
        buf.deleteCharAt(buf.length() - 1);

        return buf.toString();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        HttpSession other = (HttpSession) obj;
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        return true;
    }

    public boolean isValid() {
        return valid;
    }

    public void invalidate() {
        this.valid = false;
    }

    public int getTokenValuesCount() {
        return this.tokenValues.size();
    }

    public Map<String, Cookie> getTokenValuesUnmodifiableMap() {
        return Collections.unmodifiableMap(tokenValues);
    }

    public int getMessagesMatched() {
        return messagesMatched;
    }

    public void setMessagesMatched(int messagesMatched) {
        this.messagesMatched = messagesMatched;
    }
}
