package Proyecto.model;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

public class Liga {
    private String codigo;
    private String nombre;
    private String pais;
    private String temporada;
    private String descripcion;
    private String icono;
    private String estiloFondo;
    private boolean activa;
    private List<Equipo> equipos;
    private List<Partido> partidos;

    public Liga() {
        this.equipos = new ArrayList<>();
        this.partidos = new ArrayList<>();
        this.activa = true;
    }

    public Liga(String codigo, String nombre, String pais) {
        this();
        this.codigo = codigo;
        this.nombre = nombre;
        this.pais = pais;
    }

    public Liga(String codigo, String nombre, String pais, String temporada) {
        this(codigo, nombre, pais);
        this.temporada = temporada;
    }

    public Liga(String codigo, String nombre, String pais, String temporada, String icono, String estiloFondo) {
        this(codigo, nombre, pais, temporada);
        this.icono = icono;
        this.estiloFondo = estiloFondo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTemporada() {
        return temporada;
    }

    public void setTemporada(String temporada) {
        this.temporada = temporada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }

    public String getEstiloFondo() {
        return estiloFondo;
    }

    public void setEstiloFondo(String estiloFondo) {
        this.estiloFondo = estiloFondo;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public List<Equipo> getEquipos() {
        return equipos;
    }

    public void setEquipos(List<Equipo> equipos) {
        this.equipos = equipos;
    }

    public List<Partido> getPartidos() {
        return partidos;
    }

    public void setPartidos(List<Partido> partidos) {
        this.partidos = partidos;
    }

    public void agregarEquipo(Equipo equipo) {
        if (equipo != null && !equipos.contains(equipo)) {
            equipos.add(equipo);
        }
    }

    public void agregarPartido(Partido partido) {
        if (partido != null && !partidos.contains(partido)) {
            partidos.add(partido);
        }
    }

    public int getCantidadEquipos() {
        return equipos.size();
    }

    public int getCantidadPartidos() {
        return partidos.size();
    }

    public long getPartidosProgramados() {
        return partidos.stream()
                .filter(p -> "PROGRAMADO".equals(p.getEstado()))
                .count();
    }

    public long getPartidosEnVivo() {
        return partidos.stream()
                .filter(p -> "EN_VIVO".equals(p.getEstado()))
                .count();
    }

    public String getNombreCompleto() {
        if (temporada != null && !temporada.isEmpty()) {
            return nombre + " " + temporada;
        }
        return nombre;
    }

    public String getIconoLiga() {
        if (icono != null && !icono.isEmpty()) return icono;
        return switch (codigo) {
            case "liga1" -> "fas fa-flag";
            case "premier" -> "fas fa-crown";
            case "laliga" -> "fas fa-futbol";
            case "seriea" -> "fas fa-trophy";
            case "bundesliga" -> "fas fa-eagle";
            case "nba" -> "fas fa-basketball-ball";
            default -> "fas fa-trophy";
        };
    }

    public String getColorTematico() {
        if (estiloFondo != null && !estiloFondo.isEmpty()) return estiloFondo;
        return switch (codigo) {
            case "liga1" -> "#20B2AA";
            case "premier" -> "#37003c";
            case "laliga" -> "#ff6b6b";
            case "seriea" -> "#0066cc";
            case "bundesliga" -> "#000000";
            case "nba" -> "#c8102e";
            default -> "#20B2AA";
        };
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + pais + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Liga liga = (Liga) o;
        return Objects.equals(codigo, liga.getCodigo());
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
