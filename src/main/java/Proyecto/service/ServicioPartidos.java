package Proyecto.service;

import Proyecto.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicioPartidos {

    private List<Liga> ligas = new ArrayList<>();
    private List<Equipo> equipos = new ArrayList<>();
    private List<Partido> partidos = new ArrayList<>();

    // Constructor: inicializa datos de prueba
    public ServicioPartidos() {
        inicializarLigas();
        inicializarEquipos();
        inicializarPartidos();
    }

    private void inicializarLigas() {
        ligas.add(new Liga("liga1", "Liga 1 Perú", "Perú", "Torneo Clausura 2024", "fas fa-flag", ""));
        ligas.add(new Liga("premier", "Premier League", "Inglaterra", "2024-25", "fas fa-crown", "premier-bg"));
        ligas.add(new Liga("laliga", "La Liga", "España", "2024-25", "fas fa-futbol", "laliga-bg"));
        ligas.add(new Liga("seriea", "Serie A", "Italia", "2024-25", "fas fa-trophy", "seriea-bg"));
        ligas.add(new Liga("nba", "NBA", "Estados Unidos", "2024-25", "fas fa-basketball-ball", "nba-bg"));
    }

    private void inicializarEquipos() {
        // Liga 1 Perú
        equipos.add(new Equipo(1, "Universitario", "img/equipos/uni.png", "U"));
        equipos.add(new Equipo(2, "Alianza Lima", "Img/Escudo_Alianza_Lima.svg.png", "A"));
        equipos.add(new Equipo(3, "Sporting Cristal", "Img/cristal.png", "SC"));
        equipos.add(new Equipo(4, "Melgar", "Img/melgar.jpg", "M"));
        equipos.add(new Equipo(5, "Cienciano", "img/equipos/cienciano.png", "C"));
        equipos.add(new Equipo(6, "UTC", "Img/utc.png", "UTC"));

        // Premier League
        equipos.add(new Equipo(7, "Manchester City", "https://upload.wikimedia.org/wikipedia/en/e/eb/Manchester_City_FC_badge.svg", "MCI"));
        equipos.add(new Equipo(8, "Liverpool", "https://upload.wikimedia.org/wikipedia/en/0/0c/Liverpool_FC.svg", "LIV"));
        equipos.add(new Equipo(9, "Arsenal", "https://upload.wikimedia.org/wikipedia/en/5/53/Arsenal_FC.svg", "ARS"));
        equipos.add(new Equipo(10, "Chelsea", "https://upload.wikimedia.org/wikipedia/en/c/cc/Chelsea_FC.svg", "CHE"));

        // La Liga
        equipos.add(new Equipo(11, "Real Madrid", "https://upload.wikimedia.org/wikipedia/en/5/56/Real_Madrid_CF.svg", "RM"));
        equipos.add(new Equipo(12, "Barcelona", "https://upload.wikimedia.org/wikipedia/en/4/47/FC_Barcelona_%28crest%29.svg", "BAR"));

        // NBA
        equipos.add(new Equipo(13, "Los Angeles Lakers", "https://upload.wikimedia.org/wikipedia/commons/3/3c/Los_Angeles_Lakers_logo.svg", "LAL"));
        equipos.add(new Equipo(14, "Golden State Warriors", "https://upload.wikimedia.org/wikipedia/en/0/01/Golden_State_Warriors_logo.svg", "GSW"));
    }

    private void inicializarPartidos() {
        Liga liga1 = obtenerLigaPorCodigo("liga1");
        Liga premier = obtenerLigaPorCodigo("premier");
        Liga laliga = obtenerLigaPorCodigo("laliga");
        Liga nba = obtenerLigaPorCodigo("nba");

        // Liga 1 Perú
        partidos.add(new Partido(1, obtenerEquipoPorId(1), obtenerEquipoPorId(2), "Sáb 15 Abr", "3:30 PM", 62, liga1, false, "", ""));
        partidos.add(new Partido(2, obtenerEquipoPorId(3), obtenerEquipoPorId(4), "Dom 16 Abr", "8:00 PM", 54, liga1, false, "", ""));
        partidos.add(new Partido(3, obtenerEquipoPorId(5), obtenerEquipoPorId(6), "Lun 17 Abr", "6:15 PM", 60, liga1, false, "", ""));

        // Premier League
        partidos.add(new Partido(4, obtenerEquipoPorId(7), obtenerEquipoPorId(8), "Sáb 15 Abr", "10:00 AM", 58, premier, false, "", ""));
        partidos.add(new Partido(5, obtenerEquipoPorId(9), obtenerEquipoPorId(10), "Dom 16 Abr", "12:30 PM", 52, premier, false, "", ""));

        // La Liga
        partidos.add(new Partido(6, obtenerEquipoPorId(11), obtenerEquipoPorId(12), "Sáb 15 Abr", "3:00 PM", 55, laliga, true, "2-1", "75'"));

        // NBA
        partidos.add(new Partido(7, obtenerEquipoPorId(13), obtenerEquipoPorId(14), "Vie 14 Abr", "9:00 PM", 56, nba, false, "", ""));
    }

    public List<Liga> obtenerTodasLigas() {
        return new ArrayList<>(ligas);
    }

    public Liga obtenerLigaPorCodigo(String codigo) {
        return ligas.stream()
                .filter(l -> l.getCodigo().equals(codigo))
                .findFirst()
                .orElse(null);
    }

    public List<Partido> obtenerPartidosPorLiga(String codigoLiga) {
        return partidos.stream()
                .filter(p -> p.getLiga().getCodigo().equals(codigoLiga))
                .collect(Collectors.toList());
    }

    public List<Partido> obtenerPartidosEnVivo() {
        return partidos.stream()
                .filter(Partido::isEnVivo)
                .collect(Collectors.toList());
    }

    public List<Partido> obtenerTodosPartidos() {
        return new ArrayList<>(partidos);
    }

    public Partido obtenerPartidoPorId(int id) {
        return partidos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public Equipo obtenerEquipoPorId(int id) {
        return equipos.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Equipo> obtenerTodosEquipos() {
        return new ArrayList<>(equipos);
    }

    public int contarPartidosPorLiga(String codigoLiga) {
        return (int) partidos.stream()
                .filter(p -> p.getLiga().getCodigo().equals(codigoLiga))
                .count();
    }

    public int contarPartidosEnVivo() {
        return (int) partidos.stream()
                .filter(Partido::isEnVivo)
                .count();
    }

    // Método para obtener partidos destacados (los 3 más importantes)
    public List<Partido> obtenerPartidosDestacados() {
        return partidos.stream()
                .filter(p -> p.isEnVivo() || p.getProbabilidadLocal() > 55)
                .limit(3)
                .collect(Collectors.toList());
    }
}