package org.parosproxy.paros.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SiteNodeStringComparatorUnitTest {

    private SiteNodeStringComparator comparator;

    @BeforeEach
    void setUp() {
        comparator = new SiteNodeStringComparator();
    }

    @Test
    void shouldHaveSameOrderIfSameMethodAndName() {

        SiteNode sn1 = createSiteNode("GET", "path");
        SiteNode sn2 = createSiteNode("GET", "path");

        int result = comparator.compare(sn1, sn2);

        assertThat(result, is(equalTo(0)));
    }

    @Test
    void shouldDifferentiateByCaseInMethod() {

        SiteNode sn1 = createSiteNode("GET", "path");
        SiteNode sn2 = createSiteNode("get", "path");

        int result = comparator.compare(sn1, sn2);

        assertThat(result, is(lessThan(0)));
    }

    @Test
    void shouldDifferentiateByCaseInName() {

        SiteNode sn1 = createSiteNode("GET", "PATH");
        SiteNode sn2 = createSiteNode("GET", "path");

        int result = comparator.compare(sn1, sn2);

        assertThat(result, is(lessThan(0)));
    }

    private static SiteNode createSiteNode(String method, String path) {
        return new SiteNode(null, -1, method + ":" + path);
    }
}
