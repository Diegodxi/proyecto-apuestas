package Proyecto.controller;

import Proyecto.model.Apuesta;
import Proyecto.service.ServicioApuesta;
import Proyecto.service.ServicioUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/apuestas")
public class ControladorApuesta {

    @Autowired
    private ServicioApuesta servicioApuesta;

    @Autowired
    private ServicioUsuario servicioUsuario;

    @GetMapping
    public String listarApuestas(@RequestParam(required = false) String estado, Model model) {
        List<Apuesta> apuestas;
        String titulo = "Historial de Apuestas";

        if (estado != null && !estado.isEmpty() && !estado.equals("todas")) {
            apuestas = servicioApuesta.obtenerApuestasPorEstado(estado);
            titulo = "Apuestas - " + estado;
            model.addAttribute("estadoFiltro", estado);
        } else {
            apuestas = servicioApuesta.obtenerTodasApuestas();
            model.addAttribute("estadoFiltro", "todas");
        }

        model.addAttribute("tituloSeccion", titulo);
        model.addAttribute("apuestas", apuestas);

        // Estadísticas
        model.addAttribute("totalApuestas", servicioApuesta.getTotalApuestas());
        model.addAttribute("montoTotalApostado", servicioApuesta.getMontoTotalApostado());
        model.addAttribute("apuestasGanadas", servicioApuesta.contarApuestasPorEstado("Ganada"));
        model.addAttribute("apuestasPerdidas", servicioApuesta.contarApuestasPorEstado("Perdida"));
        model.addAttribute("apuestasPendientes", servicioApuesta.contarApuestasPorEstado("Pendiente"));

        return "apuestas/lista";
    }

    @GetMapping("/usuario/{username}")
    public String apuestasPorUsuario(@PathVariable String username, Model model) {
        List<Apuesta> apuestas = servicioApuesta.obtenerApuestasPorUsuario(username);

        model.addAttribute("tituloSeccion", "Apuestas de " + username);
        model.addAttribute("apuestas", apuestas);
        model.addAttribute("usuarioFiltro", username);

        // Estadísticas del usuario
        model.addAttribute("gananciasUsuario", servicioApuesta.calcularGananciasUsuario(username));
        model.addAttribute("perdidasUsuario", servicioApuesta.calcularPerdidasUsuario(username));

        return "apuestas/usuario";
    }

    @GetMapping("/crear")
    public String crearApuestaForm(@RequestParam(required = false) String partido, Model model) {
        model.addAttribute("tituloSeccion", "Nueva Apuesta");
        model.addAttribute("apuesta", new Apuesta());

        if (partido != null) {
            model.addAttribute("partidoPreseleccionado", partido);
        }

        // Cuotas disponibles
        Map<String, Double> cuotas = new HashMap<>();
        cuotas.put("Victoria Local", 2.1);
        cuotas.put("Empate", 3.5);
        cuotas.put("Victoria Visitante", 2.8);
        model.addAttribute("cuotas", cuotas);

        // Métodos de pago disponibles
        String[] metodosPago = {"Yape", "Plin", "Tarjeta", "PayPal"};
        model.addAttribute("metodosPago", metodosPago);

        return "apuestas/formulario";
    }

    @PostMapping("/crear")
    public String procesarApuesta(@ModelAttribute Apuesta apuesta,
                                  @RequestParam String usuario,
                                  RedirectAttributes redirectAttributes) {
        try {
            // Validaciones
            if (apuesta.getMonto() < 10) {
                redirectAttributes.addFlashAttribute("error", "El monto mínimo es S/ 10");
                return "redirect:/apuestas/crear";
            }

            if (apuesta.getMonto() > 10000) {
                redirectAttributes.addFlashAttribute("error", "El monto máximo es S/ 10,000");
                return "redirect:/apuestas/crear";
            }

            // Verificar saldo del usuario
            double saldoUsuario = servicioUsuario.obtenerSaldoUsuario(usuario);
            if (saldoUsuario < apuesta.getMonto()) {
                redirectAttributes.addFlashAttribute("error", "Saldo insuficiente");
                return "redirect:/apuestas/crear";
            }

            // Obtener cuota según tipo de apuesta
            double cuota = obtenerCuota(apuesta.getTipoApuesta());

            // Crear la apuesta
            Apuesta nuevaApuesta = servicioApuesta.crearApuesta(
                    apuesta.getPartido(),
                    apuesta.getTipoApuesta(),
                    apuesta.getMonto(),
                    cuota,
                    apuesta.getMetodoPago(),
                    usuario
            );

            // Actualizar saldo del usuario
            double nuevoSaldo = saldoUsuario - apuesta.getMonto();
            servicioUsuario.actualizarSaldo(usuario, nuevoSaldo);

            redirectAttributes.addFlashAttribute("success",
                    "Apuesta creada exitosamente. ID: " + nuevaApuesta.getId());

            return "redirect:/apuestas";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al procesar la apuesta");
            return "redirect:/apuestas/crear";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarEstado(@PathVariable int id,
                                   @RequestParam String nuevoEstado,
                                   RedirectAttributes redirectAttributes) {
        try {
            Apuesta apuesta = servicioApuesta.obtenerApuestaPorId(id);
            if (apuesta == null) {
                redirectAttributes.addFlashAttribute("error", "Apuesta no encontrada");
                return "redirect:/apuestas";
            }

            double ganancia = 0.0;
            if ("Ganada".equals(nuevoEstado)) {
                ganancia = apuesta.calcularGananciaPotencial();
                // Actualizar saldo del usuario
                double saldoActual = servicioUsuario.obtenerSaldoUsuario(apuesta.getUsuario());
                servicioUsuario.actualizarSaldo(apuesta.getUsuario(), saldoActual + ganancia);
            }

            servicioApuesta.actualizarEstadoApuesta(id, nuevoEstado, ganancia);

            redirectAttributes.addFlashAttribute("success",
                    "Estado de apuesta actualizado a: " + nuevoEstado);

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la apuesta");
        }

        return "redirect:/apuestas";
    }

    @GetMapping("/estadisticas")
    public String estadisticasApuestas(Model model) {
        model.addAttribute("tituloSeccion", "Estadísticas de Apuestas");

        // Estadísticas generales
        model.addAttribute("totalApuestas", servicioApuesta.getTotalApuestas());
        model.addAttribute("montoTotalApostado", servicioApuesta.getMontoTotalApostado());

        // Por estado
        model.addAttribute("apuestasGanadas", servicioApuesta.contarApuestasPorEstado("Ganada"));
        model.addAttribute("apuestasPerdidas", servicioApuesta.contarApuestasPorEstado("Perdida"));
        model.addAttribute("apuestasPendientes", servicioApuesta.contarApuestasPorEstado("Pendiente"));

        // Métodos de pago populares
        model.addAttribute("metodosPagoPopulares", servicioApuesta.obtenerMetodosPagoPopulares());

        return "apuestas/estadisticas";
    }

    // API REST para obtener datos dinámicos
    @GetMapping("/api/estadisticas")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> estadisticasAPI() {
        Map<String, Object> estadisticas = new HashMap<>();

        estadisticas.put("totalApuestas", servicioApuesta.getTotalApuestas());
        estadisticas.put("montoTotal", servicioApuesta.getMontoTotalApostado());
        estadisticas.put("ganadas", servicioApuesta.contarApuestasPorEstado("Ganada"));
        estadisticas.put("perdidas", servicioApuesta.contarApuestasPorEstado("Perdida"));
        estadisticas.put("pendientes", servicioApuesta.contarApuestasPorEstado("Pendiente"));

        return ResponseEntity.ok(estadisticas);
    }

    @PostMapping("/api/calcular-ganancia")
    @ResponseBody
    public ResponseEntity<Map<String, Double>> calcularGanancia(@RequestBody Map<String, Object> datos) {
        double monto = Double.parseDouble(datos.get("monto").toString());
        String tipoApuesta = datos.get("tipoApuesta").toString();

        double cuota = obtenerCuota(tipoApuesta);
        double ganancia = monto * cuota;

        Map<String, Double> resultado = new HashMap<>();
        resultado.put("cuota", cuota);
        resultado.put("ganancia", ganancia);

        return ResponseEntity.ok(resultado);
    }

    private double obtenerCuota(String tipoApuesta) {
        switch (tipoApuesta) {
            case "Victoria Local":
                return 2.1;
            case "Empate":
                return 3.5;
            case "Victoria Visitante":
                return 2.8;
            default:
                return 1.0;
        }
    }
}