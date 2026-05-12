package org.zaproxy.zap.extension.ascan.filters.impl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.extension.ascan.filters.FilterCriteria;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.model.StructuralNode;

class GenericFilterUtilityTest extends WithConfigsTest {

    private AbstractGenericScanFilter<String, String> abstractGenericScanFilter;

    @BeforeEach
    void init() {
        abstractGenericScanFilter =
                new AbstractGenericScanFilter<>() {

                    @Override
                    public FilterResult isFiltered(StructuralNode node) {
                        return null;
                    }

                    @Override
                    public String getFilterType() {
                        return null;
                    }
                };
    }

    @Test
    void testEmptyFilterValuesIncludeCriteria() {

        List<String> genericFilterData = new ArrayList<>();
        abstractGenericScanFilter.setFilterData(genericFilterData);

        Set<String> values = new HashSet<>();
        values.add("Dummy");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(false));
    }

    @Test
    void testIncludeCriteriaWithSameValues() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);

        Set<String> values = new HashSet<>();
        values.add("Dummy");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(false));
    }

    @Test
    void testIncludeCriteriaWithMoreFilterValues() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");
        genericFilterData.add("Dummy1");

        abstractGenericScanFilter.setFilterData(genericFilterData);

        Set<String> values = new HashSet<>();
        values.add("Dummy");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(false));
    }

    @Test
    void testIncludeCriteriaWithMoreValues() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);
        Set<String> values = new HashSet<>();
        values.add("Dummy");
        values.add("Dummy1");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(false));
    }

    @Test
    void testShouldFailWhenValuesAndFilterDataValuesMismatchIncludeCriteria() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);

        Set<String> values = new HashSet<>();
        values.add("Dummy1");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(true));
    }

    @Test
    void testEmptyValuesInExcludeCriteria() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);
        abstractGenericScanFilter.setFilterCriteria(FilterCriteria.EXCLUDE);

        Set<String> values = new HashSet<>();

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(false));
    }

    @Test
    void testShouldFailWhenSameValuesInExcludeCriteria() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);
        abstractGenericScanFilter.setFilterCriteria(FilterCriteria.EXCLUDE);

        Set<String> values = new HashSet<>();
        values.add("Dummy");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(true));
    }

    @Test
    void testShouldFailInExcludeCriteriaWithMoreFilterValues() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");
        genericFilterData.add("Dummy1");

        abstractGenericScanFilter.setFilterData(genericFilterData);
        abstractGenericScanFilter.setFilterCriteria(FilterCriteria.EXCLUDE);

        Set<String> values = new HashSet<>();
        values.add("Dummy");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(true));
    }

    @Test
    void testShouldFailWhenExcludeCriteriaWithMoreValues() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);
        abstractGenericScanFilter.setFilterCriteria(FilterCriteria.EXCLUDE);

        Set<String> values = new HashSet<>();
        values.add("Dummy");
        values.add("Dummy1");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(true));
    }

    @Test
    void testShouldPassForValuesAndFilterValuesMismatchInExcludeCriteria() {

        List<String> genericFilterData = new ArrayList<>();
        genericFilterData.add("Dummy");

        abstractGenericScanFilter.setFilterData(genericFilterData);
        abstractGenericScanFilter.setFilterCriteria(FilterCriteria.EXCLUDE);

        Set<String> values = new HashSet<>();
        values.add("Dummy1");

        FilterResult filterResult = abstractGenericScanFilter.isFiltered(values);

        assertThat(filterResult.isFiltered(), is(false));
    }
}
