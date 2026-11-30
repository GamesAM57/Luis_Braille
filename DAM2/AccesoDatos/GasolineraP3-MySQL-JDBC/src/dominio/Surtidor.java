package dominio;

/** Surtidor (equipo de repostaje) en una estación. */
public class Surtidor {
    private int id;
    private int estacionId;
    private String codigoEquipo;
    private int numeroVisible;
    private String tipoCombustible;
    private String estadoServicio;

    public Surtidor() {}

    public Surtidor(int estacionId, String codigoEquipo, int numeroVisible, String tipoCombustible, String estadoServicio) {
        this.estacionId = estacionId;
        this.codigoEquipo = codigoEquipo;
        this.numeroVisible = numeroVisible;
        this.tipoCombustible = tipoCombustible;
        this.estadoServicio = estadoServicio;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEstacionId() { return estacionId; }
    public void setEstacionId(int estacionId) { this.estacionId = estacionId; }

    public String getCodigoEquipo() { return codigoEquipo; }
    public void setCodigoEquipo(String codigoEquipo) { this.codigoEquipo = codigoEquipo; }

    public int getNumeroVisible() { return numeroVisible; }
    public void setNumeroVisible(int numeroVisible) { this.numeroVisible = numeroVisible; }

    public String getTipoCombustible() { return tipoCombustible; }
    public void setTipoCombustible(String tipoCombustible) { this.tipoCombustible = tipoCombustible; }

    public String getEstadoServicio() { return estadoServicio; }
    public void setEstadoServicio(String estadoServicio) { this.estadoServicio = estadoServicio; }

    @Override
    public String toString() {
        return "Surtidor{id=" + id + ", estacionId=" + estacionId + ", codigo='" + codigoEquipo + "', num=" + numeroVisible + "}";
    }
}