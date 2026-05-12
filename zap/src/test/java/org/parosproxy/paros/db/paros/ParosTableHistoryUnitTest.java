package org.parosproxy.paros.db.paros;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.sql.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.option.DatabaseParam;

class ParosTableHistoryUnitTest {

    private ParosTableHistory table;

    @BeforeEach
    void setUp() {
        table = new ParosTableHistory();
    }

    @Test
    void shouldSetDatabaseOptions() {

        DatabaseParam options = new DatabaseParam();

        assertDoesNotThrow(() -> table.setDatabaseOptions(options));
    }

    @Test
    void shouldThrowWhenSettingNullDatabaseOptions() {

        DatabaseParam options = null;

        assertThrows(NullPointerException.class, () -> table.setDatabaseOptions(options));
    }

    @Test
    void shouldReadDatabaseOptionsOnReconnect() {

        DatabaseParam options = mock(DatabaseParam.class);
        table.setDatabaseOptions(options);
        Connection conn = mock(Connection.class);

        assertThrows(NullPointerException.class, () -> table.reconnect(conn));

        verify(options).getRequestBodySize();
        verify(options).getResponseBodySize();
    }
}
