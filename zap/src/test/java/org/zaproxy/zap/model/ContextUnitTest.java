package org.zaproxy.zap.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteMap;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.utils.I18N;

@ExtendWith(MockitoExtension.class)
class ContextUnitTest {

    @Mock Session session;

    private Context context;

    @BeforeEach
    void setUp() throws Exception {
        context = new Context(session, 1);
        Constant.messages = new I18N(Locale.ENGLISH);
    }

    @Test
    void shouldNullUrlNeverBeIncluded() {
        assertThat(context.isIncluded((String) null), is(false));
    }

    @Test
    void shouldUseIndexAsDefaultName() {

        int index = 1010;

        Context context = new Context(session, index);

        assertThat(context.getName(), is(equalTo(String.valueOf(index))));
    }

    @Test
    void shouldNotAllowToSetNullName() {

        String name = null;

        assertThrows(IllegalContextNameException.class, () -> context.setName(name));
    }

    @Test
    void shouldNotAllowToSetAnEmptyName() {

        String name = "";

        assertThrows(IllegalContextNameException.class, () -> context.setName(name));
    }

    @Test
    void shouldSetNonEmptyName() {

        String name = "Default Context";

        context.setName(name);

        assertThat(context.getName(), is(equalTo(name)));
    }

    @Test
    void shouldIncludeDataDrivenNodesInContext() {

        SiteMap siteMap = SiteMap.createTree(mock(Model.class));
        var hostNode = new SiteNode(siteMap, HistoryReference.TYPE_ZAP_USER, "https:
        var ddn =
                new SiteNode(
                        siteMap,
                        HistoryReference.TYPE_ZAP_USER,
                        SessionStructure.DATA_DRIVEN_NODE_PREFIX
                                + "id"
                                + SessionStructure.DATA_DRIVEN_NODE_POSTFIX);
        var endNode = new SiteNode(siteMap, HistoryReference.TYPE_ZAP_USER, "endpoint");
        siteMap.getRoot().add(hostNode);
        hostNode.add(ddn);
        ddn.add(endNode);
        context.setIncludeInContextRegexs(List.of("https:

        assertThat(context.isIncluded(endNode), is(true));
        assertThat(context.isInContext(endNode), is(true));
    }

    @Test
    void shouldExcludeDataDrivenNodesFromContext() {

        SiteMap siteMap = SiteMap.createTree(mock(Model.class));
        var hostNode = new SiteNode(siteMap, HistoryReference.TYPE_ZAP_USER, "https:
        var ddn =
                new SiteNode(
                        siteMap,
                        HistoryReference.TYPE_ZAP_USER,
                        SessionStructure.DATA_DRIVEN_NODE_PREFIX
                                + "id"
                                + SessionStructure.DATA_DRIVEN_NODE_POSTFIX);
        var endNode = new SiteNode(siteMap, HistoryReference.TYPE_ZAP_USER, "endpoint");
        siteMap.getRoot().add(hostNode);
        hostNode.add(ddn);
        ddn.add(endNode);
        context.setIncludeInContextRegexs(List.of("https:
        context.setExcludeFromContextRegexs(List.of("https:

        assertThat(context.isExcluded(endNode), is(true));
        assertThat(context.isInContext(endNode), is(false));
    }

    @Test
    void shouldIncludeNodesWithParamsInContext() {

        SiteMap siteMap = SiteMap.createTree(mock(Model.class));
        var hostNode = new SiteNode(siteMap, HistoryReference.TYPE_ZAP_USER, "https:
        var endNode =
                new SiteNode(
                        siteMap,
                        HistoryReference.TYPE_ZAP_USER,
                        "endpoint(param1)(param2)",
                        "endpoint");
        siteMap.getRoot().add(hostNode);
        hostNode.add(endNode);
        context.setIncludeInContextRegexs(List.of("https:

        assertThat(context.isIncluded(endNode), is(true));
        assertThat(context.isInContext(endNode), is(true));
    }

    @Test
    void shouldExcludeNodesWithParamsFromContext() {

        SiteMap siteMap = SiteMap.createTree(mock(Model.class));
        var hostNode = new SiteNode(siteMap, HistoryReference.TYPE_ZAP_USER, "https:
        var endNode =
                new SiteNode(
                        siteMap,
                        HistoryReference.TYPE_ZAP_USER,
                        "endpoint(param1)(param2)",
                        "endpoint");
        siteMap.getRoot().add(hostNode);
        hostNode.add(endNode);
        context.setIncludeInContextRegexs(List.of("https:
        context.setExcludeFromContextRegexs(List.of("https:

        assertThat(context.isExcluded(endNode), is(true));
        assertThat(context.isInContext(endNode), is(false));
    }
}
