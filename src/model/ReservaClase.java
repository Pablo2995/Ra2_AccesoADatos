package model;

import java.sql.Date;

public class ReservaClase {
    private int id;
    private String actividad;
    private String sala;
    private double precioExtra;
    private String estado;
    private Date fechaReserva;
    private int idSocio;

    public ReservaClase() {}

    public ReservaClase(int id, String actividad, String sala, double precioExtra,
                        String estado, Date fechaReserva, int idSocio) {
        this.id = id;
        this.actividad = actividad;
        this.sala = sala;
        this.precioExtra = precioExtra;
        this.estado = estado;
        this.fechaReserva = fechaReserva;
        this.idSocio = idSocio;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getActividad() { return actividad; }
    public void setActividad(String actividad) { this.actividad = actividad; }
    public String getSala() { return sala; }
    public void setSala(String sala) { this.sala = sala; }
    public double getPrecioExtra() { return precioExtra; }
    public void setPrecioExtra(double precioExtra) { this.precioExtra = precioExtra; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Date getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(Date fechaReserva) { this.fechaReserva = fechaReserva; }
    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    @Override
    public String toString() {
        return "ReservaClase [id=" + id + ", actividad=" + actividad + ", sala=" + sala +
               ", precioExtra=" + String.format("%.2f", precioExtra) + ", estado=" + estado +
               ", fechaReserva=" + fechaReserva + ", idSocio=" + idSocio + "]";
    }
}
