package org.example.tabu.connection;

import org.example.tabu.exception.DaoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseConnectionFactoryTest {

    private static Field instanceField() throws NoSuchFieldException {
        Field field = DatabaseConnectionFactory.class.getDeclaredField("instance");
        field.setAccessible(true);
        return field;
    }

    private DatabaseConnectionFactory savedInstance;

    @BeforeEach
    void saveInstance() throws Exception {
        savedInstance = (DatabaseConnectionFactory) instanceField().get(null);
    }

    @AfterEach
    void restoreInstance() throws Exception {
        instanceField().set(null, savedInstance);
    }

    @Test
    void getInstanceLazilyConstructsFromClasspathProperties() throws Exception {
        instanceField().set(null, null);

        DatabaseConnectionFactory factory = DatabaseConnectionFactory.getInstance();

        assertNotNull(factory);
    }

    @Test
    void getInstanceReturnsCachedInstanceWithoutReconstructing() {
        DatabaseConnectionFactory.configureForTests("jdbc:mariadb://localhost:3306/tabu", "tabu", "tabu");
        DatabaseConnectionFactory first = DatabaseConnectionFactory.getInstance();

        DatabaseConnectionFactory second = DatabaseConnectionFactory.getInstance();

        assertSame(first, second);
    }

    @Test
    void createConnectionThrowsDaoExceptionOnConnectionFailure() {
        DatabaseConnectionFactory.configureForTests("jdbc:mariadb://127.0.0.1:1/doesnotexist", "x", "x");
        DatabaseConnectionFactory factory = DatabaseConnectionFactory.getInstance();

        DaoException exception = assertThrows(DaoException.class, factory::createConnection);
        assertInstanceOf(SQLException.class, exception.getCause());
    }
}
