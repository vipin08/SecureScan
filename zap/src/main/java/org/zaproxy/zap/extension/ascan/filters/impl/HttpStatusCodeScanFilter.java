package org.zaproxy.zap.extension.ascan.filters.impl;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.model.StructuralNode;

public class HttpStatusCodeScanFilter extends AbstractGenericScanFilter<Integer, Integer> {

    private static final String FILTER_TYPE = "scan.filter.filterType.HttpStatusCode";

    @Override
    public FilterResult isFiltered(StructuralNode node) {
        HistoryReference href = node.getHistoryReference();
        int statusCode = href.getStatusCode();
        return this.isFiltered(statusCode);
    }

    @Override
    public String getFilterType() {
        return Constant.messages.getString(FILTER_TYPE);
    }
}
