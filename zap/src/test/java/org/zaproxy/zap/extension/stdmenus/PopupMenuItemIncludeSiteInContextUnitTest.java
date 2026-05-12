package org.zaproxy.zap.extension.stdmenus;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.utils.I18N;

class PopupMenuItemIncludeSiteInContextUnitTest {

    private PopupMenuItemIncludeSiteInContext popup;

    @BeforeAll
    static void setupAll() {
        Constant.messages = mock(I18N.class);
    }

    @AfterAll
    static void cleanup() {
        Constant.messages = null;
    }

    @BeforeEach
    void setup() {
        popup = new PopupMenuItemIncludeSiteInContext();
    }

    @Test
    void shouldTraverseParentsUntilHostNodeForRegex() throws DatabaseException {

        SiteNode sitesNode = mock(SiteNode.class);
        SiteNode hostNodeNode = mock(SiteNode.class);

        given(hostNodeNode.isRoot()).willReturn(true);
        given(hostNodeNode.getParent()).willReturn(sitesNode);
        SiteNode leafHostNode = mock(SiteNode.class);
        given(leafHostNode.getParent()).willReturn(hostNodeNode);

        String regex = popup.createRegex(leafHostNode);

        assertThat(regex, is(equalTo(".*")));
    }
}
