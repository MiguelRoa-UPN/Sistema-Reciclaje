package modelo;

public class PuntoAcopio {
    private int id;
    private String nombre;
    private String direccion;
    private String distrito;

    public PuntoAcopio() {}

    public PuntoAcopio(int id, String nombre, String direccion, String distrito) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.distrito = distrito;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }
}