package org.zaproxy.zap.model;

public final class DefaultNameValuePair implements NameValuePair, Comparable<DefaultNameValuePair> {

    private final String name;

    private final String value;

    public DefaultNameValuePair() {
        this(null, null);
    }

    public DefaultNameValuePair(String name) {
        this(name, null);
    }

    public DefaultNameValuePair(String name, String value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        StringBuilder strBuilder = new StringBuilder(75);
        strBuilder.append("[");
        if (name != null) {
            strBuilder.append("Name=").append(name);
        }
        if (value != null) {
            if (name != null) {
                strBuilder.append(", ");
            }
            strBuilder.append("Value=").append(value);
        }
        strBuilder.append(']');
        return strBuilder.toString();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null) {
            return false;
        }
        if (getClass() != object.getClass()) {
            return false;
        }

        DefaultNameValuePair other = (DefaultNameValuePair) object;
        if (!equalStrings(name, other.name)) {
            return false;
        }

        if (!equalStrings(value, other.value)) {
            return false;
        }

        return true;
    }

    private static boolean equalStrings(String string, String otherString) {
        if (string == null) {
            if (otherString != null) {
                return false;
            }
        } else if (!string.equals(otherString)) {
            return false;
        }
        return true;
    }

    @Override
    public int compareTo(DefaultNameValuePair other) {
        if (other == null) {
            return 1;
        }

        int res = compareStrings(name, other.name);
        if (res != 0) {
            return res;
        }

        res = compareStrings(value, other.value);
        if (res != 0) {
            return res;
        }

        return 0;
    }

    private static int compareStrings(String string, String otherString) {
        if (string == null) {
            if (otherString != null) {
                return -1;
            }
            return 0;
        } else if (otherString == null) {
            return 1;
        }

        return string.compareTo(otherString);
    }
}
