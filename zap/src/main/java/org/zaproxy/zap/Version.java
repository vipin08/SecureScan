package org.zaproxy.zap;

import com.github.zafarkhaja.semver.expr.ExpressionParser;

public final class Version implements Comparable<Version> {

    private final com.github.zafarkhaja.semver.Version impl;

    public Version(String version) throws IllegalArgumentException {
        validateNotEmpty(version, "Parameter version must not be null nor empty.");

        try {
            impl = com.github.zafarkhaja.semver.Version.parse(version);
        } catch (com.github.zafarkhaja.semver.ParseException e) {
            throw new IllegalArgumentException(
                    "Parameter version [" + version + "] is not valid: " + e.getMessage());
        }
    }

    private static void validateNotEmpty(String value, String message) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    public int getMajorVersion() {
        return (int) impl.majorVersion();
    }

    public int getMinorVersion() {
        return (int) impl.minorVersion();
    }

    public int getPatchVersion() {
        return (int) impl.patchVersion();
    }

    public boolean matches(String versionRange) throws IllegalArgumentException {
        validateNotEmpty(versionRange, "Parameter versionRange must not be null nor empty.");

        try {
            return impl.satisfies(versionRange);
        } catch (com.github.zafarkhaja.semver.ParseException e) {
            throw new IllegalArgumentException(
                    "Parameter versionRange ["
                            + versionRange
                            + "] is not valid: "
                            + e.getMessage());
        }
    }

    public static boolean isValidVersionRange(String versionRange) {
        try {
            ExpressionParser.newInstance().parse(versionRange);
            return true;
        } catch (com.github.zafarkhaja.semver.ParseException ignore) {

        }
        return false;
    }

    @Override
    public int hashCode() {
        return 31 + ((impl == null) ? 0 : impl.hashCode());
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
        Version other = (Version) obj;
        if (impl == null) {
            if (other.impl != null) {
                return false;
            }
        } else if (!impl.equals(other.impl)) {
            return false;
        }
        return true;
    }

    @Override
    public int compareTo(Version other) {
        if (other == null) {
            return 1;
        }
        return impl.compareTo(other.impl);
    }

    @Override
    public String toString() {
        return impl.toString();
    }
}
