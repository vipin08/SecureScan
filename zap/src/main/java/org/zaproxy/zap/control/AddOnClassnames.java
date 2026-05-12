package org.zaproxy.zap.control;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

final class AddOnClassnames {

    public static final AddOnClassnames ALL_ALLOWED =
            new AddOnClassnames(Collections.<String>emptyList(), Collections.<String>emptyList());

    private final List<String> allowedClassnames;
    private final List<String> restrictedClassnames;

    public AddOnClassnames(List<String> allowedClassnames, List<String> restrictedClassnames) {
        if (allowedClassnames == null) {
            throw new IllegalArgumentException("Parameter allowedClassnames must not be null.");
        }
        if (restrictedClassnames == null) {
            throw new IllegalArgumentException("Parameter restrictedClassnames must not be null.");
        }

        this.allowedClassnames = allowedClassnames;
        this.restrictedClassnames = restrictedClassnames;
    }

    List<String> getAllowedClassnames() {
        return allowedClassnames;
    }

    List<String> getRestrictedClassnames() {
        return restrictedClassnames;
    }

    public boolean isAllowed(String classname) {
        Objects.requireNonNull(classname);

        if (!restrictedClassnames.isEmpty()) {
            for (String restrictedClassname : restrictedClassnames) {
                if (classname.startsWith(restrictedClassname)) {
                    return false;
                }
            }
        }
        if (!allowedClassnames.isEmpty()) {
            for (String allowedClassname : allowedClassnames) {
                if (classname.startsWith(allowedClassname)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
}
