package ejerciciosOpcionales.e2;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import spark.Request;
import spark.Response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class ReservaService {

    private static final Gson gson = new Gson();

    private static boolean solapa(LocalTime inicio1, LocalTime fin1,
                                  LocalTime inicio2, LocalTime fin2) {
        // [inicio1, fin1) solapa con [inicio2, fin2) si inicio1 < fin2 y inicio2 < fin1
        return inicio1.isBefore(fin2) && inicio2.isBefore(fin1);
    }

    public static Object crearReserva(Request req, Response res) {
        JsonObject body = JsonParser.parseString(req.body()).getAsJsonObject();

        String recurso       = body.get("recurso").getAsString();
        String fechaStr      = body.get("fecha").getAsString();
        String horaInicioStr = body.get("horaInicio").getAsString();
        String horaFinStr    = body.get("horaFin").getAsString();
        String nombreUsuario = body.get("nombreUsuario").getAsString();

        LocalDate fecha;
        LocalTime horaInicio;
        LocalTime horaFin;
        try {
            fecha = LocalDate.parse(fechaStr);
            horaInicio = LocalTime.parse(horaInicioStr);
            horaFin = LocalTime.parse(horaFinStr);
        } catch (DateTimeParseException e) {
            res.status(400);
            return gson.toJson(Map.of("error", "Formato de fecha/hora inválido"));
        }

        // Validar fecha futura
        if (!fecha.isAfter(LocalDate.now()) && !fecha.equals(LocalDate.now())) {
            res.status(400);
            return gson.toJson(Map.of("error", "La fecha debe ser futura"));
        }

        if (!horaInicio.isBefore(horaFin)) {
            res.status(400);
            return gson.toJson(Map.of("error", "horaInicio debe ser anterior a horaFin"));
        }

        // Buscar reservas existentes del mismo recurso y fecha
        List<Reserva> existentes = ReservaRepository.findByRecursoYFecha(recurso, fecha);

        for (Reserva r : existentes) {
            if (solapa(horaInicio, horaFin, r.horaInicio, r.horaFin)) {
                res.status(409); // Conflict
                String detalle = "La sala ya está reservada de " +
                        r.horaInicio.toString() + " a " + r.horaFin.toString();
                return gson.toJson(Map.of(
                        "error", "Conflicto de horario",
                        "detalle", detalle
                ));
            }
        }

        Reserva nueva = ReservaRepository.create(recurso, fecha, horaInicio, horaFin, nombreUsuario);

        res.status(201);
        res.type("application/json");
        return gson.toJson(nueva);
    }

    public static Object obtenerTodas(Request req, Response res) {
        String recurso = req.queryParams("recurso");
        List<Reserva> lista = (recurso == null || recurso.isBlank())
                ? ReservaRepository.findAll()
                : ReservaRepository.findByRecurso(recurso);

        res.type("application/json");
        return gson.toJson(lista);
    }

    public static Object obtenerPorId(Request req, Response res) {
        int id = Integer.parseInt(req.params(":id"));
        Reserva r = ReservaRepository.findById(id);
        if (r == null) {
            res.status(404);
            return gson.toJson(Map.of("error", "Reserva no encontrada"));
        }
        res.type("application/json");
        return gson.toJson(r);
    }

    public static Object eliminar(Request req, Response res) {
        int id = Integer.parseInt(req.params(":id"));
        boolean borrada = ReservaRepository.delete(id);
        if (!borrada) {
            res.status(404);
            return gson.toJson(Map.of("error", "Reserva no encontrada"));
            }
        res.status(204); // No Content
        return "";
    }
}
