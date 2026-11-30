import java.util.LinkedList;

public interface Almacenamiento {
    LinkedList<Pagos> getPagos();
    LinkedList<Clientes>  getClientes();
    void setPagos(LinkedList<Pagos> listaPagos);
    void setClientes(LinkedList<Clientes> listaClientes);
    void setUnPago(Pagos p);
    void setUnCliente(Clientes c);
}
