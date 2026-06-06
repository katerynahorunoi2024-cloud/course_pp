package ua.lpnu.taxipark.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {

    @BeforeEach
    @AfterEach
    public void resetSingleton() throws Exception {
        Field instanceField = DatabaseManager.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        DatabaseManager currentInstance = (DatabaseManager) instanceField.get(null);
        if (currentInstance != null) {
            currentInstance.close();
        }
        instanceField.set(null, null);
    }

    @Test
    public void testGetInstanceSuccess() throws Exception {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        assertNotNull(dbManager);
        Connection conn = dbManager.getConnection();
        assertNotNull(conn);
        assertFalse(conn.isClosed());

        try (Statement stmt = conn.createStatement()) {
            stmt.executeQuery("SELECT * FROM vehicle");
            stmt.executeQuery("SELECT * FROM fleet_settings");
        }

        assertSame(dbManager, DatabaseManager.getInstance());

        dbManager.close();
    }

    @Test
    public void testCloseWithClosedConnection() throws Exception {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        assertNotNull(dbManager);

        dbManager.close();

        assertDoesNotThrow(() -> dbManager.close());
    }
}
