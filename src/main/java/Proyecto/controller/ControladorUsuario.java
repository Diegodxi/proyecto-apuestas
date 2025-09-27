package Proyecto.controller;
import Proyecto.model.Usuario;
import Proyecto.service.ServicioUsuario;
import Proyecto.service.ServicioApuesta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class ControladorUsuario {

    @Autowired
    private ServicioUsuario servicioUsuario;

    @Autowired
    private ServicioApuesta servicioApuesta;

    @GetMapping
    public String listarUsuarios(Model model) {
        List<Usuario> usuarios = servicioUsuario.obtenerTodosUsuarios();

        model.addAttribute("tituloSeccion", "Gestión de Usuarios");
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("usuariosActivos", servicioUsuario.obtenerUsuariosActivos());

        // Estadísticas adicionales
        double saldoPromedio = usuarios.stream()
                .filter(Usuario::isActivo)
                .mapToDouble(Usuario::getSaldo)
                .average()
                .orElse(0.0);
        model.addAttribute("saldoPromedio", saldoPromedio);

        return "usuarios/lista";
    }

    @GetMapping("/perfil/{username}")
    public String perfilUsuario(@PathVariable String username, Model model) {
        Usuario usuario = servicioUsuario.obtenerUsuarioPorUsername(username);

        if (usuario == null) {
            return "redirect:/usuarios";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("tituloSeccion", "Perfil de " + usuario.getUsername());

        // Estadísticas del usuario
        model.addAttribute("apuestasUsuario", servicioApuesta.obtenerApuestasPorUsuario(username));
        model.addAttribute("gananciasTotal", servicioApuesta.calcularGananciasUsuario(username));
        model.addAttribute("perdidasTotal", servicioApuesta.calcularPerdidasUsuario(username));

        return "usuarios/perfil";
    }

    @GetMapping("/nuevo")
    public String nuevoUsuarioForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("tituloSeccion", "Registrar Nuevo Usuario");
        return "usuarios/formulario";
    }

    @PostMapping("/crear")
    public String crearUsuario(@ModelAttribute Usuario usuario,
                               RedirectAttributes redirectAttributes) {
        try {
            // Validaciones básicas
            if (usuario.getUsername() == null || usuario.getUsername().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "El username es obligatorio");
                return "redirect:/usuarios/nuevo";
            }

            if (servicioUsuario.obtenerUsuarioPorUsername(usuario.getUsername()) != null) {
                redirectAttributes.addFlashAttribute("error", "El usuario ya existe");
                return "redirect:/usuarios/nuevo";
            }

            // Crear usuario
            Usuario nuevoUsuario = servicioUsuario.registrarUsuario(
                    usuario.getUsername(),
                    usuario.getEmail(),
                    usuario.getTelefono()
            );

            redirectAttributes.addFlashAttribute("success",
                    "Usuario " + nuevoUsuario.getUsername() + " creado exitosamente");

            return "redirect:/usuarios";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear el usuario");
            return "redirect:/usuarios/nuevo";
        }
    }

    @PostMapping("/actualizar-saldo")
    public String actualizarSaldo(@RequestParam String username,
                                  @RequestParam double nuevoSaldo,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (servicioUsuario.actualizarSaldo(username, nuevoSaldo)) {
                redirectAttributes.addFlashAttribute("success",
                        "Saldo actualizado correctamente para " + username);
            } else {
                redirectAttributes.addFlashAttribute("error",
                        "No se pudo actualizar el saldo");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar saldo");
        }

        return "redirect:/usuarios";
    }

    @GetMapping("/activos")
    public String usuariosActivos(Model model) {
        List<Usuario> usuariosActivos = servicioUsuario.obtenerUsuariosActivos();

        model.addAttribute("tituloSeccion", "Usuarios Activos");
        model.addAttribute("usuarios", usuariosActivos);
        model.addAttribute("soloActivos", true);

        return "usuarios/lista";
    }

    @GetMapping("/estadisticas")
    public String estadisticasUsuarios(Model model) {
        List<Usuario> todosUsuarios = servicioUsuario.obtenerTodosUsuarios();

        // Calcular estadísticas
        double saldoTotal = todosUsuarios.stream()
                .filter(Usuario::isActivo)
                .mapToDouble(Usuario::getSaldo)
                .sum();

        double saldoPromedio = todosUsuarios.stream()
                .filter(Usuario::isActivo)
                .mapToDouble(Usuario::getSaldo)
                .average()
                .orElse(0.0);

        Usuario usuarioMayorSaldo = todosUsuarios.stream()
                .filter(Usuario::isActivo)
                .max((u1, u2) -> Double.compare(u1.getSaldo(), u2.getSaldo()))
                .orElse(null);

        model.addAttribute("tituloSeccion", "Estadísticas de Usuarios");
        model.addAttribute("totalUsuarios", todosUsuarios.size());
        model.addAttribute("usuariosActivos", servicioUsuario.obtenerUsuariosActivos());
        model.addAttribute("saldoTotal", saldoTotal);
        model.addAttribute("saldoPromedio", saldoPromedio);
        model.addAttribute("usuarioMayorSaldo", usuarioMayorSaldo);

        return "usuarios/estadisticas";
    }
}