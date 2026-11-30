package persistencia;

/** Violación de FK, CHECK u otra restricción de integridad. */
public class IntegrityException extends DaoException {
    public IntegrityException(String msg) { super(msg); }
    public IntegrityException(String msg, Throwable cause) { super(msg, cause); }
}