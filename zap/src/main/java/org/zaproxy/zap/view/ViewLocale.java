package org.zaproxy.zap.view;

import java.util.Locale;

public class ViewLocale {

    private final String locale;
    private final String displayName;

    public ViewLocale(String locale, String displayName) {
        this.locale = locale;
        this.displayName = displayName;
    }

    public String getLocale() {
        return locale;
    }

    @Override
    public String toString() {
        return displayName;
    }

    @Override
    public int hashCode() {
        return 31 + ((locale == null) ? 0 : locale.hashCode());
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
        ViewLocale other = (ViewLocale) obj;
        if (locale == null) {
            if (other.locale != null) {
                return false;
            }
        } else if (!locale.equals(other.locale)) {
            return false;
        }
        return true;
    }
}
