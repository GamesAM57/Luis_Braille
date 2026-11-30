package dominio;

import java.time.LocalDate;

/** Cliente registrado. */
public class Cliente {
    private int id;
    private String codigo;
    private String nombre;
    private String email;
    private String telefono;

    public Cliente() {}

    public Cliente(String codigo, String nombre, String email, String telefono) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return "Cliente{id=" + id + ", codigo='" + codigo + "', nombre='" + nombre + "', email='" + email + "'}";
    }
}