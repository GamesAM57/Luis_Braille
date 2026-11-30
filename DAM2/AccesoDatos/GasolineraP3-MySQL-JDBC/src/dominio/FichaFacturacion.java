package dominio;

/** Ficha de facturación 1:1 con Estación. */
public class FichaFacturacion {
    private int id;
    private int estacionId;
    private String codigoConfiguracion;
    private String serieTicket;
    private int siguienteNumero;
    private String textoPie;

    public FichaFacturacion() {}

    public FichaFacturacion(int estacionId, String codigoConfiguracion, String serieTicket, int siguienteNumero, String textoPie) {
        this.estacionId = estacionId;
        this.codigoConfiguracion = codigoConfiguracion;
        this.serieTicket = serieTicket;
        this.siguienteNumero = siguienteNumero;
        this.textoPie = textoPie;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEstacionId() { return estacionId; }
    public void setEstacionId(int estacionId) { this.estacionId = estacionId; }

    public String getCodigoConfiguracion() { return codigoConfiguracion; }
    public void setCodigoConfiguracion(String codigoConfiguracion) { this.codigoConfiguracion = codigoConfiguracion; }

    public String getSerieTicket() { return serieTicket; }
    public void setSerieTicket(String serieTicket) { this.serieTicket = serieTicket; }

    public int getSiguienteNumero() { return siguienteNumero; }
    public void setSiguienteNumero(int siguienteNumero) { this.siguienteNumero = siguienteNumero; }

    public String getTextoPie() { return textoPie; }
    public void setTextoPie(String textoPie) { this.textoPie = textoPie; }

    @Override
    public String toString() {
        return "FichaFacturacion{id=" + id + ", estacionId=" + estacionId + ", codigo='" + codigoConfiguracion + "'}";
    }
}