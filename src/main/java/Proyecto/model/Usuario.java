package Proyecto.model;

public class Usuario {
    private String username;
    private String email;
    private String telefono;
    private double saldo;
    private boolean activo;


    public Usuario() {}

    public Usuario(String username, String email, String telefono, double saldo, boolean activo) {
        this.username = username;
        this.email = email;
        this.telefono = telefono;
        this.saldo = saldo;
        this.activo = activo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", telefono='" + telefono + '\'' +
                ", saldo=" + saldo +
                ", activo=" + activo +
                '}';
    }
}