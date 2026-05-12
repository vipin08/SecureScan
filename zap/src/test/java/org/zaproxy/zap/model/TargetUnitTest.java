package org.zaproxy.zap.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.Test;
import org.parosproxy.paros.model.SiteNode;

class TargetUnitTest {

    @Test
    void shouldNotSetNullSiteNodeWhenConstructing() {

        SiteNode startNode = null;

        Target target = new Target(startNode, null, true, true);

        assertThat(target.getStartNode(), is(nullValue()));
        assertThat(target.getStartNodes(), is(nullValue()));
    }

    @Test
    void shouldNotSetNullStartSiteNode() {

        SiteNode siteNode = null;
        Target target = new Target();

        target.setStartNode(siteNode);

        assertThat(target.getStartNode(), is(nullValue()));
        assertThat(target.getStartNodes(), is(nullValue()));
    }
}
