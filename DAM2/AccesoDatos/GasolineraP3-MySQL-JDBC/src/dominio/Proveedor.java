package dominio;

/** Proveedor de productos. Debe tener al menos un acuerdo de suministro. */
public class Proveedor {
    private int id;
    private String codigo;
    private String identificacionFiscal;
    private String razonSocial;
    private String contacto;

    public Proveedor() {}

    public Proveedor(String codigo, String identificacionFiscal, String razonSocial, String contacto) {
        this.codigo = codigo;
        this.identificacionFiscal = identificacionFiscal;
        this.razonSocial = razonSocial;
        this.contacto = contacto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getIdentificacionFiscal() { return identificacionFiscal; }
    public void setIdentificacionFiscal(String identificacionFiscal) { this.identificacionFiscal = identificacionFiscal; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    @Override
    public String toString() {
        return "Proveedor{id=" + id + ", codigo='" + codigo + "', razonSocial='" + razonSocial + "'}";
    }
}