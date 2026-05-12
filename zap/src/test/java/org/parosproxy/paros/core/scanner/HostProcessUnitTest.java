package org.parosproxy.paros.core.scanner;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.HostProcess.NodeToScan;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.ascan.ScanPolicy;
import org.zaproxy.zap.extension.ascan.filters.FilterResult;
import org.zaproxy.zap.extension.ascan.filters.ScanFilter;
import org.zaproxy.zap.extension.custompages.CustomPage;
import org.zaproxy.zap.extension.ruleconfig.RuleConfigParam;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.StructuralNode;
import org.zaproxy.zap.model.TechSet;
import org.zaproxy.zap.utils.I18N;

class HostProcessUnitTest {

    private StructuralNode rootNode;
    private String hostAndPort;
    private Scanner scanner;
    private ScannerParam scannerParam;
    private PluginFactory pluginFactory;
    private RuleConfigParam ruleConfigParam;

    private HostProcess hostProcess;

    @BeforeEach
    @SuppressWarnings("deprecation")
    void setup() {
        Constant.messages = new I18N(Locale.ENGLISH);

        rootNode = mock(StructuralNode.class);
        given(rootNode.getName()).willReturn("Sites");

        hostAndPort = "http:

        scanner = mock(Scanner.class);
        given(scanner.isInScope(any())).willReturn(true);

        scannerParam = mock(ScannerParam.class);
        Model model = mock(Model.class);
        Model.setSingletonForTesting(model);
        OptionsParam optionsParam = mock(OptionsParam.class);
        given(model.getOptionsParam()).willReturn(optionsParam);
        given(optionsParam.getConnectionParam())
                .willReturn(mock(org.parosproxy.paros.network.ConnectionParam.class));

        pluginFactory = mock(PluginFactory.class);
        given(pluginFactory.clone()).willReturn(pluginFactory);
        ScanPolicy scanPolicy = mock(ScanPolicy.class);
        given(scanPolicy.getPluginFactory()).willReturn(pluginFactory);

        hostProcess =
                new HostProcess(hostAndPort, scanner, scannerParam, scanPolicy, ruleConfigParam);
    }

    @Test
    void shouldNotScanNullStartNodeSet() {

        StructuralNode node = null;
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
    }

    @Test
    void shouldNotScanNullStartNodeAdded() {

        StructuralNode node = null;
        hostProcess.addStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
    }

    @Test
    void shouldNotScanNodeWithoutHistoryReference() {

        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        HistoryReference historyReference = null;
        given(node.getHistoryReference()).willReturn(historyReference);
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
    }

    @Test
    void shouldNotScanNodeWithScannerHistoryReference() {

        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        HistoryReference historyReference = mock(HistoryReference.class);
        given(historyReference.getHistoryType()).willReturn(HistoryReference.TYPE_SCANNER);
        given(node.getHistoryReference()).willReturn(historyReference);
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
    }

    @Test
    void shouldNotScanNodeNotInScope() {

        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        given(scanner.isInScope(any())).willReturn(false);
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
        verify(scanner).isInScope("GET:file");
    }

    @Test
    void shouldNotScanFilteredNode() throws Exception {

        ScanFilter scanFilter = mock(ScanFilter.class);
        String filteredReason = "reason";
        FilterResult filterResult = new FilterResult(filteredReason);
        given(scanFilter.isFiltered(any())).willReturn(filterResult);
        given(scanner.getScanFilters()).willReturn(asList(scanFilter));
        HttpMessage httpMessage = mock(HttpMessage.class);
        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        given(node.getHistoryReference().getHttpMessage()).willReturn(httpMessage);
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
        verify(scanFilter).isFiltered(node);
        verify(scanner).notifyFilteredMessage(httpMessage, filteredReason);
    }

    @Test
    void shouldScanNonFilteredNode() {

        ScanFilter scanFilter = mock(ScanFilter.class);
        given(scanFilter.isFiltered(any())).willReturn(FilterResult.NOT_FILTERED);
        given(scanner.getScanFilters()).willReturn(asList(scanFilter));
        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
        verify(scanFilter).isFiltered(node);
        verify(scanner, times(0)).notifyFilteredMessage(any(), any());
    }

    @Test
    void shouldHandleExceptionsThrownByFilters() {

        ScanFilter scanFilter = mock(ScanFilter.class);
        given(scanFilter.isFiltered(any())).willThrow(RuntimeException.class);
        given(scanner.getScanFilters()).willReturn(asList(scanFilter));
        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
        verify(scanFilter).isFiltered(node);
        verify(scanner, times(0)).notifyFilteredMessage(any(), any());
    }

    @Test
    void shouldScanStartNodeSet() {

        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        hostProcess.setStartNode(node);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
    }

    @Test
    void shouldScanStartNodesAdded() {

        StructuralNode node1 = createLeafNode("GET:file1", "GET", "http:
        hostProcess.addStartNode(node1);
        StructuralNode node2 = createLeafNode("GET:file2", "GET", "http:
        hostProcess.addStartNode(node2);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(2)));
    }

    @Test
    void shouldScanStartNodeAndChildrenIfScanChildrenIsEnabled() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode child1 =
                createLeafNode(parentNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(parentNode, "GET:file2", "GET", "http:
        given(parentNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        hostProcess.addStartNode(parentNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(3)));
    }

    @Test
    void shouldNotScanStartNodeChildrenIfScanChildrenIsDisabled() {

        given(scanner.scanChildren()).willReturn(false);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode child1 =
                createLeafNode(parentNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(parentNode, "GET:file2", "GET", "http:
        given(parentNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        hostProcess.addStartNode(parentNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
    }

    @Test
    void shouldScanStartNodeAndMatchingChildrenSiblingsIfScanChildrenIsEnabled() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode child1 =
                createLeafNode(dirNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(dirNode, "GET:file2", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        StructuralNode dirGetNode =
                createLeafNode(parentNode, "GET:dir", "GET", "http:
        StructuralNode otherFileNode =
                createLeafNode(parentNode, "GET:file", "GET", "http:
        given(parentNode.getChildIterator())
                .willReturn(asList(dirNode, dirGetNode, otherFileNode).iterator());
        hostProcess.addStartNode(dirGetNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(3)));
    }

    @Test
    void shouldNotScanStartNodeMatchingChildrenSiblingsIfScanChildrenIsDisabled() {

        given(scanner.scanChildren()).willReturn(false);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode child1 =
                createLeafNode(dirNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(dirNode, "GET:file2", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        StructuralNode dirGetNode =
                createLeafNode(parentNode, "GET:dir", "GET", "http:
        StructuralNode otherFileNode =
                createLeafNode(parentNode, "GET:file", "GET", "http:
        given(parentNode.getChildIterator())
                .willReturn(asList(dirNode, dirGetNode, otherFileNode).iterator());
        hostProcess.addStartNode(dirGetNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
    }

    @Test
    void shouldScanStartDirNodeAndChildrenIfScanChildrenIsEnabled() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode child1 =
                createLeafNode(dirNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(dirNode, "GET:file2", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        given(parentNode.getChildIterator()).willReturn(asList(dirNode).iterator());
        hostProcess.addStartNode(dirNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(3)));
    }

    @Test
    void shouldNotScanDirStartNodeChildrenIfScanChildrenIsDisabled() {

        given(scanner.scanChildren()).willReturn(false);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode child1 =
                createLeafNode(dirNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(dirNode, "GET:file2", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        given(parentNode.getChildIterator()).willReturn(asList(dirNode).iterator());
        hostProcess.addStartNode(dirNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
    }

    @Test
    void shouldNotScanStartDirNodeMatchingSiblingEvenWithScanChildrenIsEnabled() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode child1 =
                createLeafNode(dirNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(dirNode, "GET:file2", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        StructuralNode dirGetNode =
                createLeafNode(parentNode, "GET:dir", "GET", "http:
        StructuralNode otherFileNode =
                createLeafNode(parentNode, "GET:file", "GET", "http:
        given(parentNode.getChildIterator())
                .willReturn(asList(dirNode, dirGetNode, otherFileNode).iterator());
        hostProcess.addStartNode(dirNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(3)));
    }

    @Test
    void shouldScanStartNodeAndAllChildrenIfScanChildrenIsEnabled() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode child1 =
                createLeafNode(dirNode, "GET:file1", "GET", "http:
        StructuralNode child2 =
                createLeafNode(dirNode, "GET:file2", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(child1, child2).iterator());
        StructuralNode otherFileNode =
                createLeafNode(parentNode, "GET:file", "GET", "http:
        given(parentNode.getChildIterator()).willReturn(asList(dirNode, otherFileNode).iterator());
        hostProcess.addStartNode(parentNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(5)));
    }

    @Test
    void shouldNotScanDuplicatedChildDirNodes() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        StructuralNode dirNodeChild =
                createLeafNode(dirNode, "GET:file", "GET", "http:
        given(dirNode.getChildIterator()).willReturn(asList(dirNodeChild).iterator());
        StructuralNode dirNodeGet =
                createLeafNode(parentNode, "GET:dir", "GET", "http:
        StructuralNode pathNode = createDirNode(parentNode, "path", "http:
        StructuralNode pathNodeChild =
                createLeafNode(pathNode, "GET:file", "GET", "http:
        given(pathNode.getChildIterator()).willReturn(asList(pathNodeChild).iterator());
        StructuralNode pathNodeGet =
                createLeafNode(parentNode, "GET:path", "GET", "http:
        given(parentNode.getChildIterator())
                .willReturn(asList(dirNode, dirNodeGet, pathNodeGet, pathNode).iterator());
        hostProcess.addStartNode(parentNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(5)));
    }

    @Test
    void shouldOrderGetPagesInPreferredOrder() {

        Map<String, NodeToScan> nodes = new LinkedHashMap<>();
        addNode(nodes, 1, "");
        addNode(nodes, 2, null);
        addNode(nodes, 3, "/");
        addNode(nodes, 4, "/path");
        addNode(nodes, 5, "/path/");

        List<Integer> idsToScan = new ArrayList<>();

        HostProcess.addGetNodesInPreferredOrder(idsToScan, nodes);

        assertThat(idsToScan, contains(5, 3, 1, 2, 4));
    }

    private static void addNode(Map<String, NodeToScan> nodes, int id, String path) {
        nodes.put("http:
    }

    @Test
    void shouldScanStartNodeAndChildrenWithDifferentMethodsAndData() {

        given(scanner.scanChildren()).willReturn(true);
        StructuralNode parentNode =
                createNode(rootNode, "http:
        given(rootNode.getChildIterator()).willReturn(asList(parentNode).iterator());
        StructuralNode dirNode = createDirNode(parentNode, "dir", "http:
        given(parentNode.getChildIterator()).willReturn(asList(dirNode).iterator());
        StructuralNode getPage =
                createLeafNode(dirNode, "GET:page", "GET", "http:
        StructuralNode getPageAb =
                createLeafNode(
                        dirNode, "GET:page(a,b)", "GET", "http:
        StructuralNode getPageCd =
                createLeafNode(
                        dirNode, "GET:page(c,d)", "GET", "http:
        StructuralNode getPageOpAdd =
                createLeafNode(dirNode, "GET:page(add)", "GET", "http:
        StructuralNode getPageOpEdit =
                createLeafNode(
                        dirNode, "GET:page(edit)", "GET", "http:
        StructuralNode postPageAb =
                createLeafNode(dirNode, "POST:page(a,b)", "POST", "http:
        StructuralNode postPageCd =
                createLeafNode(dirNode, "POST:page(c,d)", "POST", "http:
        given(dirNode.getChildIterator())
                .willReturn(
                        asList(
                                        getPage,
                                        getPageAb,
                                        getPageCd,
                                        getPageOpAdd,
                                        getPageOpEdit,
                                        postPageAb,
                                        postPageCd)
                                .iterator());
        hostProcess.addStartNode(parentNode);

        hostProcess.run();

        assertThat(hostProcess.getTestTotalCount(), is(equalTo(9)));
    }

    @Test
    void shouldNotifyWhenCompleted() {

        hostProcess.run();

        verify(scanner).notifyHostProgress(hostAndPort, null, 100);
        verify(scanner).notifyHostComplete(hostAndPort);
    }

    @Test
    @SuppressWarnings("removal")
    void shouldSetDealyIntoPlugin() {

        int delay = 1234;
        given(scannerParam.getDelayInMs()).willReturn(delay);
        Plugin plugin = createPlugin(Plugin.class, 1);
        setupPluginFactoryWith(plugin);

        hostProcess.run();

        verify(plugin).setDelayInMs(delay);
    }

    @Test
    void shouldUseTechSetAllByDefault() {
        assertThat(hostProcess.getTechSet(), is(equalTo(TechSet.getAllTech())));
    }

    @Test
    void shouldSetNonNullTechSet() {

        TechSet techSet = mock(TechSet.class);

        hostProcess.setTechSet(techSet);

        assertThat(hostProcess.getTechSet(), is(equalTo(techSet)));
    }

    @Test
    void shouldThrowWhenSettingNullTechSet() {

        TechSet techSet = null;

        assertThrows(IllegalArgumentException.class, () -> hostProcess.setTechSet(techSet));
    }

    @Test
    void shouldSetTechSetIntoPlugin() {

        TechSet techSet = mock(TechSet.class);
        Plugin plugin = createPlugin(Plugin.class, 1234);
        setupPluginFactoryWith(plugin);
        hostProcess.setTechSet(techSet);

        hostProcess.run();

        verify(plugin).setTechSet(techSet);
    }

    @Test
    void shouldSkipPluginsIfNoStartNodes() {

        int pluginId = 1234;
        setupPluginFactoryWith(createPlugin(Plugin.class, pluginId));

        hostProcess.run();

        assertThat(hostProcess.getPluginStats(pluginId).isSkipped(), is(equalTo(true)));
        assertThat(
                hostProcess.getPluginStats(pluginId).getSkippedReason(),
                is(equalTo("no nodes to scan")));
        assertThat(hostProcess.getPluginStats(pluginId).getMessageCount(), is(equalTo(0)));
        assertThat(hostProcess.getTestTotalCount(), is(equalTo(0)));
    }

    @Test
    void shouldSkipPluginIfItDoesNotTargetTechSet() {

        int pluginId = 1234;
        Plugin plugin = createPlugin(Plugin.class, pluginId);
        setupPluginFactoryWith(plugin);
        TechSet techSet = mock(TechSet.class);
        given(plugin.targets(techSet)).willReturn(false);
        StructuralNode node = createLeafNode("GET:file", "GET", "http:
        hostProcess.setStartNode(node);
        hostProcess.setTechSet(techSet);

        hostProcess.run();

        verify(plugin).targets(techSet);
        assertThat(hostProcess.getPluginStats(pluginId).isSkipped(), is(equalTo(true)));
        assertThat(
                hostProcess.getPluginStats(pluginId).getSkippedReason(),
                is(equalTo("scan rule does not target selected technologies")));
        assertThat(hostProcess.getPluginStats(pluginId).getMessageCount(), is(equalTo(0)));
        assertThat(hostProcess.getTestTotalCount(), is(equalTo(1)));
    }

    @Test
    void isCustomPageShouldReturnTrueWhenCustomPageMatches() {

        Context context = mock(Context.class);
        hostProcess.setContext(context);
        HttpMessage msg = new HttpMessage();
        CustomPage.Type cpType = CustomPage.Type.OTHER;
        given(context.isCustomPage(msg, cpType)).willReturn(true);

        assertTrue(hostProcess.isCustomPage(msg, cpType));
        verify(context).isCustomPage(msg, cpType);
    }

    @Test
    void isCustomPageShouldReturnFalseWhenCustomPageDoesNotMatch() {

        Context context = mock(Context.class);
        hostProcess.setContext(context);
        HttpMessage msg = new HttpMessage();
        CustomPage.Type cpType = CustomPage.Type.OTHER;
        given(context.isCustomPage(msg, cpType)).willReturn(false);

        assertFalse(hostProcess.isCustomPage(msg, cpType));
        verify(context).isCustomPage(msg, cpType);
    }

    @Test
    void isCustomPageShouldReturnFalseWhenContextIsNull() {

        Context context = mock(Context.class);
        hostProcess.setContext(null);
        HttpMessage msg = new HttpMessage();
        CustomPage.Type cpType = CustomPage.Type.OTHER;

        assertFalse(hostProcess.isCustomPage(msg, cpType));
        verifyNoInteractions(context);
    }

    private static StructuralNode createLeafNode(String name, String method, String uri) {
        return createLeafNode(null, name, method, uri);
    }

    private static StructuralNode createLeafNode(
            StructuralNode parent, String name, String method, String uri) {
        StructuralNode node = createNode(parent, name, method, uri);
        given(node.isLeaf()).willReturn(true);
        given(node.getChildIterator()).willReturn(Collections.emptyIterator());
        return node;
    }

    private static StructuralNode createDirNode(StructuralNode parent, String name, String uri) {
        return createNode(parent, name, "GET", uri, HistoryReference.TYPE_TEMPORARY);
    }

    private static StructuralNode createNode(
            StructuralNode parent, String name, String method, String uri) {
        return createNode(parent, name, method, uri, HistoryReference.TYPE_ZAP_USER);
    }

    private static StructuralNode createNode(
            StructuralNode parent, String name, String method, String uri, int historyType) {
        StructuralNode node = mock(StructuralNode.class);
        given(node.getName()).willReturn(name);
        given(node.getMethod()).willReturn(method);
        HistoryReference historyReference = mock(HistoryReference.class);
        given(historyReference.getHistoryType()).willReturn(historyType);
        given(node.getHistoryReference()).willReturn(historyReference);
        try {
            given(node.getURI()).willReturn(new URI(uri, true));
            given(node.getParent()).willReturn(parent);
            given(historyReference.getHttpMessage()).willReturn(mock(HttpMessage.class));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        given(node.isSameAs(node)).willReturn(true);
        return node;
    }

    private void setupPluginFactoryWith(Plugin plugin) {
        given(pluginFactory.getPending()).willReturn(asList(plugin));
        given(pluginFactory.existPluginToRun()).willReturn(true, false);
        given(pluginFactory.nextPlugin()).willReturn(plugin);
    }

    private static <T extends Plugin> T createPlugin(Class<T> clazz, int id) {
        T plugin = mock(clazz);
        given(plugin.getId()).willReturn(id);
        given(plugin.getCodeName()).willReturn("MockedPlugin");
        return plugin;
    }
}
