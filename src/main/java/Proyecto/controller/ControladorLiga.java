package Proyecto.controller;

import Proyecto.model.Liga;
import Proyecto.model.Partido;
import Proyecto.service.ServicioPartidos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/liga")
public class ControladorLiga {

    @Autowired
    private ServicioPartidos servicioPartidos;

    @GetMapping("/{ligaId}")
    public String mostrarLiga(@PathVariable String ligaId, Model model) {

        // Obtener información de la liga
        Liga ligaActual = servicioPartidos.obtenerLigaPorCodigo(ligaId);

        if (ligaActual == null) {
            // Si no encuentra la liga, crear una por defecto
            ligaActual = crearLigaPorDefecto(ligaId);
        }

        // Obtener partidos de la liga
        List<Partido> partidosDisponibles = servicioPartidos.obtenerPartidosPorLiga(ligaId);

        // Calcular estadísticas
        long partidosEnVivo = partidosDisponibles.stream()
                .filter(p -> "EN_VIVO".equals(p.getEstado()))
                .count();

        // Agregar datos al modelo
        model.addAttribute("ligaActual", ligaActual);
        model.addAttribute("partidosDisponibles", partidosDisponibles);
        model.addAttribute("cantidadPartidos", partidosDisponibles.size());
        model.addAttribute("partidosEnVivo", partidosEnVivo);

        return "liga";
    }

    private Liga crearLigaPorDefecto(String ligaId) {
        Liga liga = new Liga();
        liga.setCodigo(ligaId); // ✅ corregido

        switch (ligaId) {
            case "liga1" -> {
                liga.setNombre("Liga 1 Perú");
                liga.setPais("Perú");
                liga.setDescripcion("El torneo más importante del fútbol peruano");
            }
            case "premier" -> {
                liga.setNombre("Premier League");
                liga.setPais("Inglaterra");
                liga.setDescripcion("La liga de fútbol más competitiva del mundo");
            }
            case "laliga" -> {
                liga.setNombre("La Liga");
                liga.setPais("España");
                liga.setDescripcion("La liga española con los mejores jugadores");
            }
            case "seriea" -> {
                liga.setNombre("Serie A");
                liga.setPais("Italia");
                liga.setDescripcion("El calcio italiano en su máxima expresión");
            }
            case "nba" -> {
                liga.setNombre("NBA");
                liga.setPais("Estados Unidos");
                liga.setDescripcion("La mejor liga de baloncesto del mundo");
            }
            default -> {
                liga.setNombre("Liga Desconocida");
                liga.setPais("Internacional");
                liga.setDescripcion("Liga deportiva internacional");
            }
        }

        return liga;
    }
}