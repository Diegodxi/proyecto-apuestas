package Proyecto.model;

public class Apuesta {
    private int id;
    private String partido;
    private String tipoApuesta;
    private double monto;
    private double cuota;
    private String estado; // "Pendiente", "Ganada", "Perdida"
    private double ganancia;
    private String metodoPago;
    private String usuario;

    public Apuesta(){

    }

    public Apuesta(int id, String partido, String tipoApuesta, double monto,
                   double cuota, String estado, double ganancia, String metodoPago, String usuario) {
        this.id = id;
        this.partido = partido;
        this.tipoApuesta = tipoApuesta;
        this.monto = monto;
        this.cuota = cuota;
        this.estado = estado;
        this.ganancia = ganancia;
        this.metodoPago = metodoPago;
        this.usuario = usuario;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPartido() {
        return partido;
    }

    public void setPartido(String partido) {
        this.partido = partido;
    }

    public String getTipoApuesta() {
        return tipoApuesta;
    }

    public void setTipoApuesta(String tipoApuesta) {
        this.tipoApuesta = tipoApuesta;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public double getCuota() {
        return cuota;
    }

    public void setCuota(double cuota) {
        this.cuota = cuota;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getGanancia() {
        return ganancia;
    }

    public void setGanancia(double ganancia) {
        this.ganancia = ganancia;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }


    public String getBadgeClass() {
        switch (estado.toLowerCase()) {
            case "ganada":
                return "bg-success";
            case "perdida":
                return "bg-danger";
            case "pendiente":
            default:
                return "bg-warning text-dark";
        }
    }


    public double calcularGananciaPotencial() {
        return monto * cuota;
    }

    @Override
    public String toString() {
        return "Apuesta{" +
                "id=" + id +
                ", partido='" + partido + '\'' +
                ", tipoApuesta='" + tipoApuesta + '\'' +
                ", monto=" + monto +
                ", cuota=" + cuota +
                ", estado='" + estado + '\'' +
                ", ganancia=" + ganancia +
                ", metodoPago='" + metodoPago + '\'' +
                ", usuario='" + usuario + '\'' +
                '}';
    }
}