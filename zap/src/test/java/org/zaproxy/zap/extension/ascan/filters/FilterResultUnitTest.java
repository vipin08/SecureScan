package org.zaproxy.zap.extension.ascan.filters;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.both;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class FilterResultUnitTest {

    @Test
    void shouldHaveNotFilteredInstance() {
        assertThat(FilterResult.NOT_FILTERED.isFiltered(), is(equalTo(false)));
        assertThat(FilterResult.NOT_FILTERED.getReason(), is(nullValue()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "Reason")
    void shouldCreateFilterResultWithReason(String reason) {

        FilterResult filterResult = new FilterResult(reason);

        assertThat(filterResult.isFiltered(), is(equalTo(true)));
        assertThat(filterResult.getReason(), is(equalTo(reason)));
    }

    @Test
    void shouldContainFilteredValueAndNullReasonInToStringForNotFilteredResult() {

        String string = FilterResult.NOT_FILTERED.toString();

        assertThat(
                string, both(containsString("filtered=false")).and(containsString("reason=null")));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "Reason")
    void shouldContainFilteredValueAndReasonInToStringForFilteredResult(String reason) {

        FilterResult filterResult = new FilterResult(reason);

        String string = filterResult.toString();

        assertThat(
                string,
                both(containsString("filtered=true")).and(containsString("reason=" + reason)));
    }
}
