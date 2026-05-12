package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class StatisticsUnitTest {

    private static final String STAT_KEY = "stat.key";

    @Test
    void shouldReturnNullValueIfStatNotPresent() throws Exception {

        Statistics statistics = new Statistics();

        Long value = statistics.getStat(STAT_KEY);

        assertThat(value, is(nullValue()));
    }

    @Test
    void shouldIncreaseCounter() throws Exception {

        Statistics statistics = new Statistics();

        statistics.incCounter(STAT_KEY);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(1L)));
    }

    @Test
    void shouldIncreaseExistingCounter() throws Exception {

        Statistics statistics = new Statistics();
        statistics.incCounter(STAT_KEY);

        statistics.incCounter(STAT_KEY);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(2L)));
    }

    @Test
    void shouldIncreaseCounterWithGivenValue() throws Exception {

        Statistics statistics = new Statistics();

        statistics.incCounter(STAT_KEY, 5);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(5L)));
    }

    @Test
    void shouldIncreaseExistingCounterWithGivenValue() throws Exception {

        Statistics statistics = new Statistics();
        statistics.incCounter(STAT_KEY);

        statistics.incCounter(STAT_KEY, 5);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(6L)));
    }

    @Test
    void shouldIncreaseCounterWithNegativeValues() throws Exception {

        Statistics statistics = new Statistics();

        statistics.incCounter(STAT_KEY, -5);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(-5L)));
    }

    @Test
    void shouldDecreaseCounter() throws Exception {

        Statistics statistics = new Statistics();

        statistics.decCounter(STAT_KEY);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(-1L)));
    }

    @Test
    void shouldDecreaseExistingCounter() throws Exception {

        Statistics statistics = new Statistics();
        statistics.decCounter(STAT_KEY);

        statistics.decCounter(STAT_KEY);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(-2L)));
    }

    @Test
    void shouldDecreaseCounterWithGivenValue() throws Exception {

        Statistics statistics = new Statistics();

        statistics.decCounter(STAT_KEY, 5);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(-5L)));
    }

    @Test
    void shouldDecreaseExistingCounterWithGivenValue() throws Exception {

        Statistics statistics = new Statistics();
        statistics.decCounter(STAT_KEY);

        statistics.decCounter(STAT_KEY, 5);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(-6L)));
    }

    @Test
    void shouldDecreaseCounterWithNegativeValues() throws Exception {

        Statistics statistics = new Statistics();

        statistics.decCounter(STAT_KEY, -5);

        assertThat(statistics.getStat(STAT_KEY), is(equalTo(5L)));
    }

    @Test
    void shouldReturnStatsWithSamePrefix() throws Exception {

        Statistics statistics = new Statistics();
        statistics.incCounter("stats.a");
        statistics.incCounter("stats.b");
        statistics.incCounter("other.stats.a");
        statistics.incCounter("other.stats.b");

        Map<String, Long> stats = statistics.getStats("stats");

        assertThat(
                stats,
                allOf(
                        hasKey("stats.a"),
                        hasKey("stats.b"),
                        not(hasKey("other.stats.a")),
                        not(hasKey("other.stats.b"))));
    }

    @Test
    void shouldReturnNoStatsIfNoneWithGivenPrefix() throws Exception {

        Statistics statistics = new Statistics();
        statistics.incCounter("other.stats.a");
        statistics.incCounter("other.stats.b");
        statistics.incCounter("other.stats.c");

        Map<String, Long> stats = statistics.getStats("stats");

        assertThat(stats.size(), is(equalTo(0)));
    }

    @Test
    void shouldClearAllStats() throws Exception {

        Statistics statistics = new Statistics();
        statistics.incCounter("stats.a");
        statistics.incCounter("other.stats.a");

        statistics.clearAll();

        assertThat(statistics.getStat("stats.a"), is(nullValue()));
        assertThat(statistics.getStat("other.stats.a"), is(nullValue()));
    }

    @Test
    void shouldClearStatsWithSamePrefix() throws Exception {

        Statistics statistics = new Statistics();
        statistics.incCounter("stats");
        statistics.incCounter("stats.a");
        statistics.incCounter("stats.b");
        statistics.incCounter("other.stats.a");
        statistics.incCounter("other.stats.b");

        statistics.clear("stats");

        assertThat(statistics.getStat("stats"), is(nullValue()));
        assertThat(statistics.getStat("stats.a"), is(nullValue()));
        assertThat(statistics.getStat("stats.b"), is(nullValue()));
        assertThat(statistics.getStat("other.stats.a"), is(not(nullValue())));
        assertThat(statistics.getStat("other.stats.b"), is(not(nullValue())));
    }
}
