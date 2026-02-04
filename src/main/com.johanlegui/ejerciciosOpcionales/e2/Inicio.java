package ejerciciosOpcionales.e2;

import static spark.Spark.*;

public class Inicio {
    public static void main(String[] args) {
        port(4567);

        // GET /reservas - Obtener todas o filtrar por recurso
        get("/reservas", ReservaService::obtenerTodas);

        // GET /reservas/:id
        get("/reservas/:id", ReservaService::obtenerPorId);

        // POST /reservas
        post("/reservas", ReservaService::crearReserva);

        // DELETE /reservas/:id
        delete("/reservas/:id", ReservaService::eliminar);
    }
}
