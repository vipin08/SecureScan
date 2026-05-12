package org.zaproxy.zap.view.table;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.utils.I18N;
import org.zaproxy.zap.view.table.HistoryReferencesTableModel.Column;

class DefaultHistoryReferencesTableEntryUnitTest {

    @BeforeAll
    static void beforeAll() {
        Constant.messages = mock(I18N.class);
    }

    @AfterAll
    static void afterAll() {
        Constant.messages = null;
    }

    @Test
    void shouldHaveHostNameForUriWithJustAuthority() throws Exception {

        HistoryReference historyReference = mock(HistoryReference.class);
        given(historyReference.getMethod()).willReturn("CONNECT");
        given(historyReference.getURI()).willReturn(URI.fromAuthority("example.com:443"));
        Column[] columns = {Column.HOSTNAME};

        DefaultHistoryReferencesTableEntry entry =
                new DefaultHistoryReferencesTableEntry(historyReference, columns);

        assertThat(entry.getHostName(), is(equalTo("example.com")));
    }

    @Test
    void shouldHaveHostNameForUriWithHost() {

        HistoryReference historyReference = mock(HistoryReference.class);
        given(historyReference.getURI()).willReturn(createUri("https:
        Column[] columns = {Column.HOSTNAME};

        DefaultHistoryReferencesTableEntry entry =
                new DefaultHistoryReferencesTableEntry(historyReference, columns);

        assertThat(entry.getHostName(), is(equalTo("example.com")));
    }

    private static URI createUri(String uri) {
        try {
            return new URI(uri, true);
        } catch (URIException | NullPointerException e) {
            throw new RuntimeException("Failed to create URI from: " + uri, e);
        }
    }
}
