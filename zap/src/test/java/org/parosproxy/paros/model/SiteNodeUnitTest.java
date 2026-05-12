package org.parosproxy.paros.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SiteNodeUnitTest {

    private SiteNode rootNode;
    private SiteMap siteMap;

    @BeforeEach
    void setup() throws Exception {
        rootNode = new SiteNode(null, -1, "Sites");
    }

    @Test
    void shouldReturnNameOfRootChildNodeWithScheme() {

        SiteNode siteNode = new SiteNode(siteMap, 0, "http:
        siteNode.add(new SiteNode(siteMap, 0, "GET:path"));
        rootNode.add(siteNode);

        String name = siteNode.getName();

        assertThat(name, is(equalTo("http:
    }

    @Test
    void shouldReturnNameOfRootChildNodeWithSchemeEvenIfLeaf() {

        SiteNode siteNode = new SiteNode(siteMap, 0, "http:
        rootNode.add(siteNode);

        String name = siteNode.getName();

        assertThat(name, is(equalTo("http:
    }

    @Test
    void shouldReturnNameOfLeafChildNodeWithoutMethod() {

        SiteNode siteNode = new SiteNode(siteMap, 0, "http:
        SiteNode leafNode = new SiteNode(siteMap, 0, "GET:leaf");
        siteNode.add(leafNode);
        rootNode.add(siteNode);

        String name = leafNode.getName();

        assertThat(name, is(equalTo("leaf")));
    }

    @Test
    void shouldReturnNameOfBranchChildNode() {

        SiteNode siteNode = new SiteNode(siteMap, 0, "http:
        SiteNode branchNode = new SiteNode(siteMap, 0, "branch");
        SiteNode leafNode = new SiteNode(siteMap, 0, "GET:leaf");
        branchNode.add(leafNode);
        siteNode.add(branchNode);
        rootNode.add(siteNode);

        String name = branchNode.getName();

        assertThat(name, is(equalTo("branch")));
    }
}
