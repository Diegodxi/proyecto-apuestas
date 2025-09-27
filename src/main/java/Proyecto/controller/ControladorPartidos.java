package Proyecto.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import Proyecto.model.Liga;
import java.util.ArrayList;
import java.util.List;


@Controller
@RequestMapping("/partidos")
public class ControladorPartidos {

    @GetMapping("/liga/{codigoLiga}")
    public String mostrarLiga(@PathVariable String codigoLiga, Model modelo) {
        // Crear liga de ejemplo con el constructor existente
        Liga liga = new Liga("liga1", "Liga 1 Perú", "Perú");
        liga.setDescripcion("Torneo Clausura 2024"); // usamos setter

        // Agregar al modelo
        modelo.addAttribute("ligaActual", liga);
        modelo.addAttribute("cantidadPartidos", 12);
        modelo.addAttribute("partidosDisponibles", new ArrayList<>());

        return "liga";
    }

    @GetMapping("")
    public String inicio(Model model) {
        // Título de la sección
        model.addAttribute("tituloSeccion", "Lista de Partidos");

        // Liga seleccionada
        model.addAttribute("ligaSeleccionada", "todas");

        // Ligas disponibles (dummy)
        List<Liga> ligas = new ArrayList<>();
        Liga liga1 = new Liga("liga1", "Liga 1 Perú", "Perú");
        liga1.setTemporada("Torneo Clausura 2024");

        Liga liga2 = new Liga("liga2", "Liga MX", "México");
        liga2.setTemporada("Apertura 2024");

        ligas.add(liga1);
        ligas.add(liga2);

        model.addAttribute("ligas", ligas);

        // Lista de partidos (vacía por ahora)
        model.addAttribute("partidos", new ArrayList<>());

        return "partidos/lista";
    }
}
