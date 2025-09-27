package Proyecto.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Partido {
    private Long id;
    private Equipo equipoLocal;
    private Equipo equipoVisitante;
    private LocalDateTime fechaHora;
    private Liga liga;
    private Integer golesLocal;
    private Integer golesVisitante;
    private String estado;
    private Double cuotaLocal;
    private Double cuotaEmpate;
    private Double cuotaVisitante;
    private Integer probabilidadLocal;
    private List<Apuesta> apuestas;
    private int minuto;



    public Partido() {
        this.apuestas = new ArrayList<>();
        this.estado = "PROGRAMADO";
        this.minuto = 0;
    }

    public Partido(Long id, Equipo equipoLocal, Equipo equipoVisitante,
                   LocalDateTime fechaHora, Liga liga,String logoUrl) {
        this.id = id;
        this.equipoLocal = equipoLocal;
        this.equipoVisitante = equipoVisitante;
        this.fechaHora = fechaHora;
        this.liga = liga;
        this.apuestas = new ArrayList<>();
        this.estado = "PROGRAMADO";
        this.minuto = 0;

    }


    public Partido(int id, Equipo equipoLocal, Equipo equipoVisitante,
                   String fecha, String hora, int probabilidadLocal,
                   Liga liga, boolean enVivo, String marcador, String minuto) {
        this.id = (long) id;
        this.equipoLocal = equipoLocal;
        this.equipoVisitante = equipoVisitante;
        this.fechaHora = LocalDateTime.now();
        this.liga = liga;
        this.probabilidadLocal = probabilidadLocal;
        this.estado = enVivo ? "EN_VIVO" : "PROGRAMADO";
        this.apuestas = new ArrayList<>();

        // Manejo seguro del minuto
        try {
            this.minuto = (minuto != null && !minuto.isBlank()) ? Integer.parseInt(minuto) : 0;
        } catch (NumberFormatException e) {
            this.minuto = 0;
        }

        // Manejo del marcador "X-Y"
        if (marcador != null && marcador.contains("-")) {
            String[] goles = marcador.split("-");
            try {
                this.golesLocal = Integer.parseInt(goles[0].trim());
                this.golesVisitante = Integer.parseInt(goles[1].trim());
            } catch (NumberFormatException e) {
                this.golesLocal = 0;
                this.golesVisitante = 0;
            }
        } else {
            this.golesLocal = 0;
            this.golesVisitante = 0;
        }
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Equipo getEquipoLocal() { return equipoLocal; }
    public void setEquipoLocal(Equipo equipoLocal) { this.equipoLocal = equipoLocal; }

    public Equipo getEquipoVisitante() { return equipoVisitante; }
    public void setEquipoVisitante(Equipo equipoVisitante) { this.equipoVisitante = equipoVisitante; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Liga getLiga() { return liga; }
    public void setLiga(Liga liga) { this.liga = liga; }

    public Integer getGolesLocal() { return golesLocal; }
    public void setGolesLocal(Integer golesLocal) { this.golesLocal = golesLocal; }

    public Integer getGolesVisitante() { return golesVisitante; }
    public void setGolesVisitante(Integer golesVisitante) { this.golesVisitante = golesVisitante; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Double getCuotaLocal() { return cuotaLocal; }
    public void setCuotaLocal(Double cuotaLocal) { this.cuotaLocal = cuotaLocal; }

    public Double getCuotaEmpate() { return cuotaEmpate; }
    public void setCuotaEmpate(Double cuotaEmpate) { this.cuotaEmpate = cuotaEmpate; }

    public Double getCuotaVisitante() { return cuotaVisitante; }
    public void setCuotaVisitante(Double cuotaVisitante) { this.cuotaVisitante = cuotaVisitante; }

    public Integer getProbabilidadLocal() { return probabilidadLocal; }
    public void setProbabilidadLocal(Integer probabilidadLocal) { this.probabilidadLocal = probabilidadLocal; }

    public List<Apuesta> getApuestas() { return apuestas; }
    public void setApuestas(List<Apuesta> apuestas) { this.apuestas = apuestas; }

    public int getMinuto() { return minuto; }
    public void setMinuto(int minuto) { this.minuto = minuto; }

    // --- Métodos de utilidad ---
    public String getResultado() {
        if (golesLocal != null && golesVisitante != null) {
            return golesLocal + " - " + golesVisitante;
        }
        return "vs";
    }

    public boolean isEnVivo() { return "EN_VIVO".equals(this.estado); }
    public boolean isFinalizado() { return "FINALIZADO".equals(this.estado); }

    public String getEstadoPartido() {
        return switch (estado) {
            case "PROGRAMADO" -> "Próximo";
            case "EN_VIVO" -> "En Vivo";
            case "FINALIZADO" -> "Finalizado";
            default -> estado;
        };
    }

    @Override
    public String toString() {
        String local = (equipoLocal != null) ? equipoLocal.getNombre() : "Equipo Local";
        String visitante = (equipoVisitante != null) ? equipoVisitante.getNombre() : "Equipo Visitante";
        return local + " vs " + visitante;
    }
}
