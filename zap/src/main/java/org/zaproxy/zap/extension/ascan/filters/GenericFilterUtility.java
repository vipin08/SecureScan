package org.zaproxy.zap.extension.ascan.filters;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.apache.commons.collections.CollectionUtils;
import org.zaproxy.zap.extension.ascan.filters.impl.AbstractGenericScanFilter;

public class GenericFilterUtility {

    public static <T, V, R extends AbstractGenericScanFilter<T, V>> List<R> createScanFilter(
            List<T> incList, List<T> excList, Supplier<R> constructor) {
        List<R> scanFilterList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(incList)) {
            R abstractScanFilter = constructor.get();
            abstractScanFilter.setFilterCriteria(FilterCriteria.INCLUDE);
            abstractScanFilter.getFilterData().addAll(incList);
            scanFilterList.add(abstractScanFilter);
        }

        if (!CollectionUtils.isEmpty(excList)) {
            R abstractScanFilter = constructor.get();
            abstractScanFilter.setFilterCriteria(FilterCriteria.EXCLUDE);
            abstractScanFilter.getFilterData().addAll(excList);
            scanFilterList.add(abstractScanFilter);
        }
        return scanFilterList;
    }
}
