package org.zaproxy.zap.extension.ascan.filters.impl;

import java.util.List;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.model.StructuralNode;

public class TagScanFilter extends AbstractGenericScanFilter<String, String> {

    private static final String FILTER_TYPE = "scan.filter.filterType.Tag";

    @Override
    public FilterResult isFiltered(StructuralNode node) {
        HistoryReference href = node.getHistoryReference();

        List<String> nodeTags = href.getTags();
        return this.isFiltered(nodeTags);
    }

    @Override
    public String getFilterType() {
        return Constant.messages.getString(FILTER_TYPE);
    }
}
