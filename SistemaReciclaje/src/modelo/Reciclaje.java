package modelo;

import java.time.LocalDateTime;

public class Reciclaje {
    private int id;
    private int usuarioId;
    private int puntoAcopioId;
    private String material;
    private double pesoKg;
    private LocalDateTime fecha;

    public Reciclaje() {}

    public Reciclaje(int id, int usuarioId, int puntoAcopioId, String material, double pesoKg, LocalDateTime fecha) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.puntoAcopioId = puntoAcopioId;
        this.material = material;
        this.pesoKg = pesoKg;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public int getPuntoAcopioId() { return puntoAcopioId; }
    public void setPuntoAcopioId(int puntoAcopioId) { this.puntoAcopioId = puntoAcopioId; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public double getPesoKg() { return pesoKg; }
    public void setPesoKg(double pesoKg) { this.pesoKg = pesoKg; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}