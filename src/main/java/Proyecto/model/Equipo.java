package Proyecto.model;

public class Equipo {
    private int id;
    private String nombre;
    private String logo;
    private String placeholder;
    private String codigoCorto;
    private String logoUrl;  // CAMPO AGREGADO PARA THYMELEAF

    public Equipo() {}

    public Equipo(int id, String nombre, String logo, String placeholder) {
        this.id = id;
        this.nombre = nombre;
        this.logo = logo;
        this.placeholder = placeholder;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    public String getCodigoCorto() {
        return codigoCorto;
    }

    public void setCodigoCorto(String codigoCorto) {
        this.codigoCorto = codigoCorto;
    }

    // GETTER Y SETTER AGREGADOS PARA LOGOURL
    public String getLogoUrl() {
        return logoUrl != null ? logoUrl : logo;  // Si logoUrl es null, usar logo
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getPlaceholderUrl() {
        return "https://via.placeholder.com/50x50/20B2AA/ffffff?text=" + placeholder;
    }

    public String obtenerPlaceholderLogo() {
        return "https://via.placeholder.com/50x50/20B2AA/ffffff?text=" + codigoCorto;
    }

    @Override
    public String toString() {
        return "Equipo{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", logo='" + logo + '\'' +
                ", placeholder='" + placeholder + '\'' +
                '}';
    }
}