package org.zaproxy.zap.db.sql;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.sql.Connection;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.option.DatabaseParam;

class SqlTableHistoryUnitTest {

    private SqlTableHistory table;

    @BeforeEach
    void setUp() throws Exception {
        DbSQL.setSqlProperties(new Properties());

        table = new SqlTableHistory();
    }

    @AfterEach
    void cleanUp() {
        DbSQL.reset();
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
