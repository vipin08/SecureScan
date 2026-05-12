package org.zaproxy.zap.view.panelsearch;

public final class Generic {

    @SuppressWarnings({"unchecked"})
    public static <T> T uncheckedCast(Object component) {
        T casted;
        try {
            casted = (T) component;
        } catch (ClassCastException ex) {
            return null;
        }
        return casted;
    }
}
