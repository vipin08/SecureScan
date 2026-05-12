package org.zaproxy.zap.extension.ascan.filters.impl;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.model.StructuralNode;

public class MethodScanFilter extends AbstractGenericScanFilter<String, String> {

    private static final String FILTER_TYPE = "scan.filter.filterType.HttpMethod";

    @Override
    public FilterResult isFiltered(StructuralNode node) {
        HistoryReference href = node.getHistoryReference();

        String httpMethod = href.getMethod();
        return this.isFiltered(httpMethod);
    }

    @Override
    public String getFilterType() {
        return Constant.messages.getString(FILTER_TYPE);
    }
}
