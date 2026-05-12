package org.zaproxy.zap.extension.ascan.filters.impl;

import java.util.regex.Pattern;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.model.StructuralNode;

public class UrlPatternScanFilter extends AbstractGenericScanFilter<Pattern, String> {

    private static final String FILTER_TYPE = "scan.filter.filterType.URLPattern";

    public UrlPatternScanFilter() {
        super(
                (patterns, value) ->
                        patterns.stream().anyMatch((pattern) -> pattern.matcher(value).matches()));
    }

    @Override
    public FilterResult isFiltered(StructuralNode node) {
        HistoryReference hRef = node.getHistoryReference();
        return this.isFiltered(hRef.getURI().toString());
    }

    @Override
    public String getFilterType() {
        return Constant.messages.getString(FILTER_TYPE);
    }
}
