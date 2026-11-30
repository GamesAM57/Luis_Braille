package persistencia;

/** Entidad no encontrada (SELECT sin resultados). */
public class NotFoundException extends DaoException {
    public NotFoundException(String msg) { super(msg); }
}