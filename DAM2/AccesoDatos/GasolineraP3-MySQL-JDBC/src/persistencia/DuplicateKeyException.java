package persistencia;

/** Violación de UNIQUE / PRIMARY KEY en BD. */
public class DuplicateKeyException extends DaoException {
    public DuplicateKeyException(String msg) { super(msg); }
    public DuplicateKeyException(String msg, Throwable cause) { super(msg, cause); }
}