package ejerciciosOpcionales.e2;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ReservaRepository {

    private static final Map<Integer, Reserva> reservas = new ConcurrentHashMap<>();
    private static final AtomicInteger seq = new AtomicInteger(1);

    public static List<Reserva> findAll() {
        return new ArrayList<>(reservas.values());
    }

    public static List<Reserva> findByRecurso(String recurso) {
        return reservas.values().stream()
                .filter(r -> r.recurso.equalsIgnoreCase(recurso))
                .collect(Collectors.toList());
    }

    public static Reserva findById(int id) {
        return reservas.get(id);
    }

    public static Reserva create(String recurso, LocalDate fecha,
                                 LocalTime inicio, LocalTime fin,
                                 String nombreUsuario) {
        int id = seq.getAndIncrement();
        Reserva r = new Reserva(id, recurso, fecha, inicio, fin, nombreUsuario, "CONFIRMADA");
        reservas.put(id, r);
        return r;
    }

    public static boolean delete(int id) {
        return reservas.remove(id) != null;
    }

    public static List<Reserva> findByRecursoYFecha(String recurso, LocalDate fecha) {
        return reservas.values().stream()
                .filter(r -> r.recurso.equalsIgnoreCase(recurso) && r.fecha.equals(fecha))
                .collect(Collectors.toList());
    }
}
