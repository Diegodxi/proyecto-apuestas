package Proyecto.service;

import Proyecto.model.Apuesta;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicioApuesta {

    private List<Apuesta> apuestas = new ArrayList<>();
    private int siguienteId = 1;

    // Constructor: inicializa datos de prueba
    public ServicioApuesta() {
        inicializarDatosPrueba();
    }

    private void inicializarDatosPrueba() {
        apuestas.add(new Apuesta(siguienteId++, "Real Madrid vs Barcelona", "Victoria Local", 100.0, 2.1, "Ganada", 210.0, "Yape", "jperez"));
        apuestas.add(new Apuesta(siguienteId++, "PSG vs Bayern", "Empate", 50.0, 3.2, "Perdida", 0.0, "Tarjeta", "mlopez"));
        apuestas.add(new Apuesta(siguienteId++, "Universitario vs Alianza", "Victoria Visitante", 80.0, 2.8, "Pendiente", 0.0, "Plin", "crodriguez"));
        apuestas.add(new Apuesta(siguienteId++, "Manchester City vs Liverpool", "Victoria Local", 150.0, 1.95, "Ganada", 292.50, "Yape", "jperez"));
        apuestas.add(new Apuesta(siguienteId++, "Lakers vs Warriors", "Victoria Visitante", 75.0, 2.3, "Pendiente", 0.0, "PayPal", "rsanchez"));
    }

    public List<Apuesta> obtenerTodasApuestas() {
        return new ArrayList<>(apuestas);
    }

    public List<Apuesta> obtenerApuestasPorUsuario(String usuario) {
        return apuestas.stream()
                .filter(a -> a.getUsuario().equals(usuario))
                .collect(Collectors.toList());
    }

    public List<Apuesta> obtenerApuestasPorEstado(String estado) {
        return apuestas.stream()
                .filter(a -> a.getEstado().equalsIgnoreCase(estado))
                .collect(Collectors.toList());
    }

    public Apuesta crearApuesta(String partido, String tipoApuesta, double monto,
                                double cuota, String metodoPago, String usuario) {
        double gananciaPotencial = monto * cuota;
        Apuesta nuevaApuesta = new Apuesta(siguienteId++, partido, tipoApuesta, monto,
                cuota, "Pendiente", gananciaPotencial, metodoPago, usuario);
        apuestas.add(nuevaApuesta);
        return nuevaApuesta;
    }

    public boolean actualizarEstadoApuesta(int id, String nuevoEstado, double ganancia) {
        Apuesta apuesta = obtenerApuestaPorId(id);
        if (apuesta != null) {
            apuesta.setEstado(nuevoEstado);
            apuesta.setGanancia(ganancia);
            return true;
        }
        return false;
    }

    public Apuesta obtenerApuestaPorId(int id) {
        return apuestas.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public double calcularGananciasUsuario(String usuario) {
        return apuestas.stream()
                .filter(a -> a.getUsuario().equals(usuario) && "Ganada".equals(a.getEstado()))
                .mapToDouble(Apuesta::getGanancia)
                .sum();
    }

    public double calcularPerdidasUsuario(String usuario) {
        return apuestas.stream()
                .filter(a -> a.getUsuario().equals(usuario) && "Perdida".equals(a.getEstado()))
                .mapToDouble(Apuesta::getMonto)
                .sum();
    }

    public int contarApuestasPorEstado(String estado) {
        return (int) apuestas.stream()
                .filter(a -> a.getEstado().equalsIgnoreCase(estado))
                .count();
    }

    public List<String> obtenerMetodosPagoPopulares() {
        return apuestas.stream()
                .collect(Collectors.groupingBy(Apuesta::getMetodoPago, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .map(e -> e.getKey())
                .collect(Collectors.toList());
    }

    // Método para obtener estadísticas generales
    public int getTotalApuestas() {
        return apuestas.size();
    }

    public double getMontoTotalApostado() {
        return apuestas.stream().mapToDouble(Apuesta::getMonto).sum();
    }
}