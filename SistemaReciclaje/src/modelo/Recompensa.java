package modelo;

public class Recompensa {
    private int id;
    private int usuarioId;
    private String descripcion;
    private int puntosRequeridos;

    public Recompensa(int usuarioId, String descripcion, int puntosRequeridos) {
        this.usuarioId = usuarioId;
        this.descripcion = descripcion;
        this.puntosRequeridos = puntosRequeridos;
    }

    public Recompensa(int id, int usuarioId, String descripcion, int puntosRequeridos) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.descripcion = descripcion;
        this.puntosRequeridos = puntosRequeridos;
    }

    public int getId() { return id; }
    public int getUsuarioId() { return usuarioId; }
    public String getDescripcion() { return descripcion; }
    public int getPuntosRequeridos() { return puntosRequeridos; }

    public void setId(int id) { this.id = id; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setPuntosRequeridos(int puntosRequeridos) { this.puntosRequeridos = puntosRequeridos; }
}
