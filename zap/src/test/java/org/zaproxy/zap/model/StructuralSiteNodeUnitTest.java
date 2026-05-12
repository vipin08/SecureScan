package org.zaproxy.zap.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.parosproxy.paros.model.SiteNode;

class StructuralSiteNodeUnitTest {

    @Test
    void shouldNotAllowToConstructWithNullNode() {

        SiteNode node = null;

        assertThrows(NullPointerException.class, () -> new StructuralSiteNode(node));
    }

    @Test
    void shouldConstructWithNonNullNode() {

        SiteNode node = mock(SiteNode.class);

        assertDoesNotThrow(() -> new StructuralSiteNode(node));
    }
}
