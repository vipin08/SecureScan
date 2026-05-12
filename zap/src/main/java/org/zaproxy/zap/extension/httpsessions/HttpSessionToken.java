package org.zaproxy.zap.extension.httpsessions;

import org.zaproxy.zap.utils.Enableable;

public class HttpSessionToken extends Enableable {

    private String name;

    public HttpSessionToken() {
        this("", false);
    }

    public HttpSessionToken(String name) {
        this(name, true);
    }

    public HttpSessionToken(String name, boolean enabled) {
        super(enabled);

        this.name = name;
    }

    public HttpSessionToken(HttpSessionToken token) {
        this(token.name, token.isEnabled());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + ((name == null) ? 0 : name.hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!super.equals(obj)) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        HttpSessionToken other = (HttpSessionToken) obj;
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        return true;
    }
}
