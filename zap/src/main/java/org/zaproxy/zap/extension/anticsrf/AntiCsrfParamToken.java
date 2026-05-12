package org.zaproxy.zap.extension.anticsrf;

import org.zaproxy.zap.utils.Enableable;

class AntiCsrfParamToken extends Enableable {

    private String name;

    public AntiCsrfParamToken() {
        this("", false);
    }

    public AntiCsrfParamToken(String name) {
        this(name, true);
    }

    public AntiCsrfParamToken(String name, boolean enabled) {
        super(enabled);

        this.name = name;
    }

    public AntiCsrfParamToken(AntiCsrfParamToken token) {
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
        AntiCsrfParamToken other = (AntiCsrfParamToken) obj;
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
