package org.example.tabu.exception;

/** Wraps any unexpected {@link java.sql.SQLException} so JDBC details don't leak past the DAO layer. */
public class DaoException extends RuntimeException {

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
