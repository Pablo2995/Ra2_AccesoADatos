package model;

public class Socio {
    private int id;
    private String nombre;
    private String dni;
    private double cuotaMensual;
    private boolean activo;

    public Socio() {}

    public Socio(int id, String nombre, String dni, double cuotaMensual, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.cuotaMensual = cuotaMensual;
        this.activo = activo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public double getCuotaMensual() { return cuotaMensual; }
    public void setCuotaMensual(double cuotaMensual) { this.cuotaMensual = cuotaMensual; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Socio [id=" + id + ", nombre=" + nombre + ", dni=" + dni +
               ", cuotaMensual=" + String.format("%.2f", cuotaMensual) + ", activo=" + activo + "]";
    }
}
