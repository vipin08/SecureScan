package org.zaproxy.zap.model;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.core.scanner.NameValuePair;
import org.parosproxy.paros.core.scanner.Variant;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.WithConfigsTest;
import org.zaproxy.zap.extension.ascan.VariantFactory;

class SessionStructureUnitTest {

    private Model model;
    private Session session;
    private HttpMessage msg;
    private VariantFactory factory;

    @BeforeEach
    void setUp() throws Exception {
        WithConfigsTest.setUpConstantMessages();
        factory = new VariantFactory();
        model = mock(Model.class);
        session = new Session(model);
        given(model.getSession()).willReturn(session);
        given(model.getVariantFactory()).willReturn(factory);
        Control.initSingletonForTesting(model);
        msg = new HttpMessage();
    }

    @AfterEach
    void cleanUp() {
        Constant.messages = null;
    }

    @ParameterizedTest
    @CsvSource({
        "example.com,http:
        "example.com:80,http:
        "example.com:443,https:
        "example.com:8080,http:
    })
    void shouldReturnHostNameFromAuthority(String authority, String expectedHostName)
            throws Exception {

        URI uri = URI.fromAuthority(authority);

        String hostName = SessionStructure.getHostName(uri);

        assertThat(hostName, is(equalTo(expectedHostName)));
    }

    static Stream<String> methodProvider() {
        return Stream.of(HttpRequestHeader.METHODS);
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForNoPathNoSlashNoParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri, true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri)));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForNoPathWithSlashNoParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri, true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri)));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForNoPathNoSlashWithParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri + "?a=b&c=d", true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)")));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForNoPathWithSlashWithParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri + "?a=b&c=d", true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)")));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForWithPathNoSlashNoParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri, true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri)));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForWithPathWithSlashNoParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri, true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri)));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForWithPathNoSlashWithParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri + "?a=b&c=d", true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)")));
    }

    @ParameterizedTest
    @MethodSource("methodProvider")
    void shouldReturnCorrectNameForWithPathWithSlashWithParams(String method) throws Exception {

        msg.getRequestHeader().setMethod(method);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri + "?a=b&c=d", true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)")));
    }

    @Test
    void shouldReturnCorrectNameForPostNoPathNoSlashNoParams() throws Exception {

        msg.getRequestHeader().setMethod(HttpRequestHeader.POST);
        String uri = "https:
        msg.getRequestHeader().setURI(new URI(uri, true));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri)));
    }

    @Test
    void shouldReturnCorrectNameForPostNoPathNoSlashNoUrlParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, null, "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " ()(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostNoPathWithSlashNoUrlParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, null, "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " ()(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostNoPathNoSlashWithParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, "a=b&c=d", "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostNoPathWithSlashWithParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, "a=b&c=d", "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostWithPathNoSlashNoUrlParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, null, "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " ()(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostWithPathWithSlashNoUrlParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, null, "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " ()(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostWithPathNoSlashWithParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, "a=b&c=d", "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostWithPathWithSlashWithParams() throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, "a=b&c=d", "e=f&g=h");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)(e,g)")));
    }

    @Test
    void shouldReturnCorrectNameForPostWithPathWithSlashWithSameUrlAndPostParams()
            throws Exception {

        String uri = "https:
        createPostMsgWithFormParams(uri, "a=b&c=d", "a=b&c=d");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (a,c)(a,c)")));
    }

    @Test
    void shouldReturnCorrectNameForJsonPost() throws Exception {

        String uri = "https:
        msg.getRequestHeader().setMethod(HttpRequestHeader.POST);
        msg.getRequestHeader().setURI(new URI(uri + "?aa=bb&cc=dd&ee=ff", true));
        msg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, "application/json");
        msg.setRequestBody("{\"aaa\":\"bbb\", \"ccc\":\"ddd\", \"eee\":\"fff\"}");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (aa,cc,ee)({aaa,ccc,eee})")));
    }

    @Test
    void shouldReturnCorrectNameForXmlPost() throws Exception {

        String uri = "https:
        msg.getRequestHeader().setMethod(HttpRequestHeader.POST);
        msg.getRequestHeader().setURI(new URI(uri + "?aa=bb&cc=dd&ee=ff", true));
        msg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, "text/xml");
        msg.setRequestBody("<aaa><bbb>BBB</bbb><ccc>CCC</ccc><ddd>DDD</ddd></aaa>");

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(nodeName, is(equalTo(uri + " (aa,cc,ee)(<aaa:<bbb>,<ccc>,<ddd>>)")));
    }

    @Test
    void shouldReturnCorrectNameForMultipartPost() throws Exception {

        String uri = "https:
        msg.getRequestHeader().setMethod(HttpRequestHeader.POST);
        msg.getRequestHeader().setURI(new URI(uri + "?aa=bb&cc=dd&ee=ff", true));
        String boundry = "----zaptestboundry6345896464398764398";
        msg.getRequestHeader()
                .setHeader(HttpHeader.CONTENT_TYPE, "multipart/form-data; boundary=" + boundry);
        msg.setRequestBody(getTestMultipartData(boundry));

        String nodeName = SessionStructure.getNodeName(model, msg);

        assertThat(
                nodeName, is(equalTo(uri + " (aa,cc,ee)(multipart:username,file1,file2,file3)")));
    }

    @Nested
    static class RegexGenerationTests {

        private StructuralSiteNode sitesNode;
        private StructuralSiteNode hostNode;

        @BeforeEach
        void setup() throws Exception {
            sitesNode = mock(StructuralSiteNode.class);
            given(sitesNode.isRoot()).willReturn(true);
            hostNode = mock(StructuralSiteNode.class);
            given(hostNode.getParent()).willReturn(sitesNode);
            given(hostNode.isLeaf()).willReturn(true);
            URI uri = new URI("https:
            given(hostNode.getURI()).willReturn(uri);
            given(hostNode.getName()).willReturn("https:
        }

        @Test
        void shouldReturnCorrectRegexForNoPathNoSlashNoParams() throws Exception {

            String nodeRegex = SessionStructure.getRegexPattern(hostNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForNoPathWithSlashNoParams() throws Exception {

            StructuralNode leafNode = getLeafNode("https:

            String nodeRegex = SessionStructure.getRegexPattern(leafNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForNoPathNoSlashWithParams() throws Exception {

            URI uri = new URI("https:
            given(hostNode.getURI()).willReturn(uri);
            given(hostNode.getName()).willReturn("https:

            String nodeRegex = SessionStructure.getRegexPattern(hostNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForNoPathWithSlashWithParams() throws Exception {

            StructuralSiteNode leafNode = getLeafNode("https:

            String nodeRegex = SessionStructure.getRegexPattern(leafNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForWithPathNoSlashNoParams() throws Exception {

            StructuralSiteNode leafNode = getLeafNode("https:

            String nodeRegex = SessionStructure.getRegexPattern(leafNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForWithPathWithSlashNoParams() throws Exception {

            StructuralSiteNode leafNode = getLeafNode("https:
            StructuralSiteNode leafLeafNode = getLeafNode("https:
            given(leafLeafNode.getParent()).willReturn(leafNode);

            String nodeRegex = SessionStructure.getRegexPattern(leafLeafNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForWithPathWithSlashWithParams() throws Exception {

            StructuralSiteNode leafNode = getLeafNode("https:
            StructuralSiteNode leafLeafNode = getLeafNode("https:
            given(leafLeafNode.getParent()).willReturn(leafNode);

            String nodeRegex = SessionStructure.getRegexPattern(leafLeafNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        @Test
        void shouldReturnCorrectRegexForWithPathNoSlashWithParams() throws Exception {

            StructuralSiteNode leafNode = getLeafNode("https:

            String nodeRegex = SessionStructure.getRegexPattern(leafNode);

            assertThat(nodeRegex, is(equalTo("https:
        }

        private StructuralSiteNode getLeafNode(String url) throws Exception {
            StructuralSiteNode leafNode = mock(StructuralSiteNode.class);
            URI leafUri = new URI(url, true);
            given(leafNode.getParent()).willReturn(hostNode);
            given(leafNode.isLeaf()).willReturn(true);
            given(leafNode.getURI()).willReturn(leafUri);
            given(leafNode.getName()).willReturn(url);
            return leafNode;
        }
    }

    @Test
    void shouldReturnShortPathTree() throws Exception {

        URI uri = new URI("https:
        HttpMessage msg = new HttpMessage(uri);

        List<String> pathTree = SessionStructure.getTreePath(model, msg);

        assertThat(pathTree.size(), is(equalTo(1)));
        assertThat(pathTree.get(0), is(equalTo("path")));
    }

    @Test
    void shouldReturnLongPathTree() throws Exception {

        URI uri = new URI("https:
        HttpMessage msg = new HttpMessage(uri);

        List<String> pathTree = SessionStructure.getTreePath(model, msg);

        assertThat(pathTree.size(), is(equalTo(7)));
        assertThat(pathTree.get(0), is(equalTo("path")));
        assertThat(pathTree.get(1), is(equalTo("a")));
        assertThat(pathTree.get(2), is(equalTo("b")));
        assertThat(pathTree.get(3), is(equalTo("c")));
        assertThat(pathTree.get(4), is(equalTo("d")));
        assertThat(pathTree.get(5), is(equalTo("e")));
        assertThat(pathTree.get(6), is(equalTo("f")));
    }

    @Test
    void shouldReturnOverridenPathTree() throws Exception {

        URI uri = new URI("https:
        HttpMessage msg = new HttpMessage(uri);
        Variant variant = new PathTreeVariant();
        factory.addVariant(variant.getClass());
        List<String> expectedTreePath = variant.getTreePath(msg);

        List<String> actualTreePath = SessionStructure.getTreePath(model, msg);

        assertThat(actualTreePath.size(), is(equalTo(expectedTreePath.size())));
        for (int i = 0; i < actualTreePath.size(); i++) {
            assertThat(actualTreePath.get(i), is(equalTo(expectedTreePath.get(i))));
        }
    }

    @Nested
    static class NodeNameTests {

        private Model model;
        private Session session;
        private VariantFactory factory;

        HttpMessage getParams;
        HttpMessage getNoParams;
        HttpMessage postParamsFormData;
        HttpMessage postNoParamsFormData;
        HttpMessage postParamsJsonData;
        HttpMessage postParamsXmlData;
        HttpMessage postMultipartData;

        @BeforeEach
        void setup() throws Exception {
            WithConfigsTest.setUpConstantMessages();
            model = mock(Model.class);
            session = new Session(model);
            factory = new VariantFactory();
            given(model.getSession()).willReturn(session);
            given(model.getVariantFactory()).willReturn(factory);
            getParams =
                    new HttpMessage(new URI("https:
            getNoParams = new HttpMessage(new URI("https:
            postParamsFormData =
                    getPostMsgWithFormParams(
                            "https:
            postNoParamsFormData =
                    getPostMsgWithFormParams("https:
            postParamsJsonData =
                    getPostMsg(
                            "https:
                            "aa=bb&cc=dd",
                            "{\"aaa\":\"bbb\", \"ccc\":\"ddd\", \"eee\":\"fff\"}",
                            "application/json");
            postParamsXmlData =
                    getPostMsg(
                            "https:
                            "aa=bb&cc=dd",
                            "<aaa><bbb>BBB</bbb><ccc>CCC</ccc><ddd>DDD</ddd></aaa>",
                            "text/xml");

            String boundry = "----zaptestboundry6345896464398764398";

            postMultipartData =
                    getPostMsg(
                            "https:
                            "aa=bb&cc=dd",
                            getTestMultipartData(boundry),
                            "multipart/form-data; boundary=" + boundry);

            Control.initSingletonForTesting(model);
        }

        @AfterEach
        void cleanUp() {
            Constant.messages = null;
        }

        @Test
        void shouldGetNodeName() throws URIException {
            assertThat(
                    SessionStructure.getNodeName(model, getParams),
                    is(equalTo("https:
            assertThat(
                    SessionStructure.getNodeName(model, getNoParams),
                    is(equalTo("https:
            assertThat(
                    SessionStructure.getNodeName(model, postParamsFormData),
                    is(equalTo("https:
            assertThat(
                    SessionStructure.getNodeName(model, postNoParamsFormData),
                    is(equalTo("https:
            assertThat(
                    SessionStructure.getNodeName(model, postParamsJsonData),
                    is(equalTo("https:
            assertThat(
                    SessionStructure.getNodeName(model, postParamsXmlData),
                    is(equalTo("https:
            assertThat(
                    SessionStructure.getNodeName(model, postMultipartData),
                    is(
                            equalTo(
                                    "https:
        }

        @Test
        void shouldGetLeafName1() throws URIException {
            assertThat(
                    SessionStructure.getLeafName(model, "test", getParams),
                    is(equalTo("GET:test(aa,cc)")));
            assertThat(
                    SessionStructure.getLeafName(model, "test", getNoParams),
                    is(equalTo("GET:test")));
            assertThat(
                    SessionStructure.getLeafName(model, "test", postParamsFormData),
                    is(equalTo("POST:test(aa,cc)(ee,gg)")));
            assertThat(
                    SessionStructure.getLeafName(model, "test", postNoParamsFormData),
                    is(equalTo("POST:test()(ee,gg)")));
            assertThat(
                    SessionStructure.getLeafName(model, "test", postParamsJsonData),
                    is(equalTo("POST:test(aa,cc)({aaa,ccc,eee})")));
            assertThat(
                    SessionStructure.getLeafName(model, "test", postParamsXmlData),
                    is(equalTo("POST:test(aa,cc)(<aaa:<bbb>,<ccc>,<ddd>>)")));
            assertThat(
                    SessionStructure.getLeafName(model, "test", postMultipartData),
                    is(equalTo("POST:test(aa,cc)(multipart:username,file1,file2,file3)")));
        }

        @Test
        void shouldGetLeafName2() throws Exception {
            assertThat(getLeafName2(getParams), is(equalTo("GET:test(aa,cc)")));
            assertThat(getLeafName2(getNoParams), is(equalTo("GET:test")));
            assertThat(getLeafName2(postParamsFormData), is(equalTo("POST:test(aa,cc)(ee,gg)")));
            assertThat(getLeafName2(postNoParamsFormData), is(equalTo("POST:test()(ee,gg)")));
            assertThat(
                    getLeafName2(postParamsJsonData),
                    is(equalTo("POST:test(aa,cc)({aaa,ccc,eee})")));
            assertThat(
                    getLeafName2(postParamsXmlData),
                    is(equalTo("POST:test(aa,cc)(<aaa:<bbb>,<ccc>,<ddd>>)")));

            assertThat(
                    getLeafName2(postMultipartData),
                    is(
                            equalTo(
                                    "POST:test(aa,cc)(multipart:username,file1,file1,file1,file2,file2,file2,file3,file3,file3)")));
        }

        @Test
        void shouldHandleInvalidXmlName() throws URIException {

            HttpMessage msg =
                    getPostMsg("https:

            assertThat(
                    SessionStructure.getNodeName(model, msg),
                    is(equalTo("https:
        }

        @Test
        void shouldHandleInvalidJsonName() throws URIException {

            HttpMessage msg =
                    getPostMsg(
                            "https:

            assertThat(
                    SessionStructure.getNodeName(model, msg),
                    is(equalTo("https:
        }

        String getLeafName2(HttpMessage msg) throws Exception {
            return SessionStructure.getLeafName(
                    model,
                    "test",
                    msg.getRequestHeader().getURI(),
                    msg.getRequestHeader().getMethod(),
                    msg.getRequestBody().toString());
        }
    }

    private void createPostMsgWithFormParams(String uri, String queryParams, String formParams)
            throws URIException {
        msg = getPostMsgWithFormParams(uri, queryParams, formParams);
    }

    private static HttpMessage getPostMsgWithFormParams(
            String uri, String queryParams, String formParams) throws URIException {
        return getPostMsg(uri, queryParams, formParams, "application/x-www-form-urlencoded");
    }

    private static HttpMessage getPostMsg(
            String uri, String queryParams, String formParams, String contentType)
            throws URIException {
        HttpMessage message = new HttpMessage();
        message.getRequestHeader().setMethod(HttpRequestHeader.POST);
        queryParams = queryParams == null ? "" : "?" + queryParams;
        message.getRequestHeader().setURI(new URI(uri + queryParams, true));
        message.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, contentType);
        message.setRequestBody(formParams);
        return message;
    }

    private static String getTestMultipartData(String boundary) {
        return String.join(
                HttpHeader.CRLF,
                "--" + boundary,
                "Content-Disposition: form-data; name=\"username\"",
                "",
                "john_doe",
                "",
                "--" + boundary,
                "Content-Disposition: form-data; name=\"file1\"; filename=\"a.txt\"",
                "Content-Type: text/plan",
                "",
                "Text file content.",
                "",
                "--" + boundary,
                "Content-Disposition: form-data; name=\"file2\"; filename=\"a.html\"",
                "Content-Type: text/plan",
                "",
                "<!DOCTYPE html><title>HTML file content.</title>",
                "",
                "--" + boundary,
                "Content-Disposition: form-data; name=\"file3\"; filename=\"a.json\"",
                "Content-Type: application/json",
                "",
                "{\"age\":30,\"location\":\"New York\"}",
                "--" + boundary + "--");
    }

    public static final class PathTreeVariant implements Variant {
        private final List<String> expectedTreePath;

        public PathTreeVariant() {
            expectedTreePath = new ArrayList<>();
            expectedTreePath.add("Path1");
            expectedTreePath.add("Path2");
        }

        @Override
        public List<String> getTreePath(HttpMessage msg) {
            return expectedTreePath;
        }

        @Override
        public void setMessage(HttpMessage msg) {}

        @Override
        public List<NameValuePair> getParamList() {
            return null;
        }

        @Override
        public String setParameter(
                HttpMessage msg, NameValuePair originalPair, String param, String value) {
            return null;
        }

        @Override
        public String setEscapedParameter(
                HttpMessage msg, NameValuePair originalPair, String param, String value) {
            return null;
        }
    }
}
