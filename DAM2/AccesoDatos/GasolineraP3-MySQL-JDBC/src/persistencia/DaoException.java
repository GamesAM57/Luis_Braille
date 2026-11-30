package persistencia;

/** Excepción base de capa de persistencia. */
public class DaoException extends Exception {
    public DaoException(String msg) { super(msg); }
    public DaoException(String msg, Throwable cause) { super(msg, cause); }
}