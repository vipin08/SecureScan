package org.zaproxy.zap.extension.ascan.filters;

import org.zaproxy.zap.model.StructuralNode;

public interface ScanFilter {

    FilterResult isFiltered(StructuralNode node);
}
