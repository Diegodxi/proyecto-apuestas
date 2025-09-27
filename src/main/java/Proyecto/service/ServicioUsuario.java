package Proyecto.service;

import Proyecto.model.Usuario;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ServicioUsuario {

    private List<Usuario> usuarios = new ArrayList<>();

    // Constructor: inicializa datos de prueba
    public ServicioUsuario() {
        inicializarDatosPrueba();
    }

    private void inicializarDatosPrueba() {
        usuarios.add(new Usuario("jperez", "juan.perez@gmail.com", "987654321", 1250.00, true));
        usuarios.add(new Usuario("mlopez", "maria.lopez@hotmail.com", "986543210", 850.50, true));
        usuarios.add(new Usuario("crodriguez", "carlos.rodriguez@yahoo.com", "985432109", 2100.75, true));
        usuarios.add(new Usuario("agarcia", "ana.garcia@gmail.com", "984321098", 450.25, false));
        usuarios.add(new Usuario("rsanchez", "roberto.sanchez@hotmail.com", "983210987", 1800.00, true));
        usuarios.add(new Usuario("lmendoza", "lucia.mendoza@gmail.com", "982109876", 950.30, true));
    }

    public List<Usuario> obtenerTodosUsuarios() {
        return new ArrayList<>(usuarios);
    }

    public List<Usuario> obtenerUsuariosActivos() {
        return usuarios.stream()
                .filter(Usuario::isActivo)
                .toList();
    }

    public Usuario obtenerUsuarioPorUsername(String username) {
        return usuarios.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    public boolean validarCredenciales(String username, String password) {
        // Simulación de validación - en producción sería contra BD
        Usuario usuario = obtenerUsuarioPorUsername(username);
        return usuario != null && usuario.isActivo();
    }

    public Usuario registrarUsuario(String username, String email, String telefono) {
        Usuario nuevoUsuario = new Usuario(username, email, telefono, 100.00, true); // Saldo inicial
        usuarios.add(nuevoUsuario);
        return nuevoUsuario;
    }

    public boolean actualizarSaldo(String username, double nuevoSaldo) {
        Usuario usuario = obtenerUsuarioPorUsername(username);
        if (usuario != null) {
            usuario.setSaldo(nuevoSaldo);
            return true;
        }
        return false;
    }

    public double obtenerSaldoUsuario(String username) {
        Usuario usuario = obtenerUsuarioPorUsername(username);
        return usuario != null ? usuario.getSaldo() : 0.0;
    }

    public int obtenerTotalUsuarios() {
        return usuarios.size();
    }

    public int contarUsuariosActivos() {
        return (int) usuarios.stream().filter(Usuario::isActivo).count();
    }
}