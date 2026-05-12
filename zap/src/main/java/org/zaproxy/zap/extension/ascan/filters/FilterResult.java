package org.zaproxy.zap.extension.ascan.filters;

public final class FilterResult {

    public static final FilterResult NOT_FILTERED = new FilterResult();

    private final boolean filtered;

    private final String reason;

    private FilterResult() {
        this.filtered = false;
        reason = null;
    }

    public FilterResult(String reason) {
        this.filtered = true;
        this.reason = reason;
    }

    public boolean isFiltered() {
        return filtered;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return "FilterResult [filtered=" + filtered + ", reason=" + reason + "]";
    }
}
