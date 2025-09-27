package Proyecto.controller;

import Proyecto.service.ServicioPartidos;
import Proyecto.service.ServicioApuesta;
import Proyecto.service.ServicioUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ControladorInicio {

    @Autowired
    private ServicioPartidos servicioPartidos;

    @Autowired
    private ServicioApuesta servicioApuesta;

    @Autowired
    private ServicioUsuario servicioUsuario;

    @GetMapping("/")
    public String inicio(Model model) {
        // Datos para la página principal
        model.addAttribute("partidosEnVivo", servicioPartidos.obtenerPartidosEnVivo());
        model.addAttribute("partidosDestacados", servicioPartidos.obtenerPartidosDestacados());
        model.addAttribute("ligas", servicioPartidos.obtenerTodasLigas());

        // Estadísticas para el hero
        model.addAttribute("totalPartidos", servicioPartidos.obtenerTodosPartidos().size());
        model.addAttribute("totalLigas", servicioPartidos.obtenerTodasLigas().size());
        model.addAttribute("partidosEnVivoCount", servicioPartidos.contarPartidosEnVivo());

        // Datos adicionales
        model.addAttribute("totalUsuarios", servicioUsuario.obtenerTotalUsuarios());
        model.addAttribute("usuariosActivos", servicioUsuario.obtenerUsuariosActivos());

        return "index";
    }


    public String acercaDe(Model model) {
        model.addAttribute("tituloSeccion", "Acerca de Dietano");
        model.addAttribute("descripcion", "La mejor plataforma de apuestas deportivas en línea");
        return "about";
    }
}