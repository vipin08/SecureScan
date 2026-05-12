package org.zaproxy.zap.db.sql;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.option.DatabaseParam;

class SqlDatabaseUnitTest {

    private SqlDatabase database;

    @BeforeEach
    void setUp() throws Exception {
        DbSQL.setSqlProperties(new Properties());

        database = new SqlDatabase();
    }

    @AfterEach
    void cleanUp() {
        DbSQL.reset();
    }

    @Test
    void shouldSetDatabaseOptions() {

        DatabaseParam options = new DatabaseParam();

        assertDoesNotThrow(() -> database.setDatabaseOptions(options));
    }

    @Test
    void shouldThrowWhenSettingNullDatabaseOptions() {

        DatabaseParam options = null;

        assertThrows(NullPointerException.class, () -> database.setDatabaseOptions(options));
    }
}
