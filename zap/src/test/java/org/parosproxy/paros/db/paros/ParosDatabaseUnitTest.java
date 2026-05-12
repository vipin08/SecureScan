package org.parosproxy.paros.db.paros;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.option.DatabaseParam;

class ParosDatabaseUnitTest {

    private ParosDatabase database;

    @BeforeEach
    void setUp() {
        database = new ParosDatabase();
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
