package ejerciciosObligatorios.e2;

import static spark.Spark.*;

import com.google.gson.Gson;
import spark.Request;
import spark.Response;
import spark.ResponseTransformer;

import java.util.*;
import java.util.stream.Collectors;

public class BibliotecaApi {

    private static final Map<String, Libro> libros = new HashMap<>();
    private static final Gson gson = new Gson();

    // ==== MODELO ====
    public static class Libro {
        private String isbn;
        private String titulo;
        private String autor;
        private int fechaPublicacion;
        private boolean disponible = true;

        public Libro() {} // Necesario para Gson

        public Libro(String isbn, String titulo, String autor, int fechaPublicacion) {
            this.isbn = isbn;
            this.titulo = titulo;
            this.autor = autor;
            this.fechaPublicacion = fechaPublicacion;
            this.disponible = true;
        }

        // Getters y setters...
        public String getIsbn() { return isbn; }
        public void setIsbn(String isbn) { this.isbn = isbn; }
        public String getTitulo() { return titulo; }
        public void setTitulo(String titulo) { this.titulo = titulo; }
        public String getAutor() { return autor; }
        public void setAutor(String autor) { this.autor = autor; }
        public int getFechaPublicacion() { return fechaPublicacion; }
        public void setFechaPublicacion(int fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
        public boolean isDisponible() { return disponible; }
        public void setDisponible(boolean disponible) { this.disponible = disponible; }
    }

    // ==== TRANSFORMER JSON ====
    public static class JsonTransformer implements ResponseTransformer {
        @Override
        public String render(Object model) {
            return gson.toJson(model);
        }
    }

    public static void main(String[] args) {
        configurarRutas();
    }

    /*
     * Registra todas las rutas de la API
     */
    public static void configurarRutas() {
        port(4567);

        JsonTransformer jsonTransformer = new JsonTransformer();

        // Filtro común
        before((req, res) -> res.type("application/json"));

        // GET /libros y GET /libros?autor=X
        get("/libros", BibliotecaApi::obtenerLibros, jsonTransformer);

        // GET /libros/:isbn
        get("/libros/:isbn", BibliotecaApi::obtenerLibroPorIsbn, jsonTransformer);

        // GET /libros/buscar?q=X
        get("/libros/buscar", BibliotecaApi::buscarLibros, jsonTransformer);

        // POST /libros
        post("/libros", BibliotecaApi::crearLibro, jsonTransformer);

        // PUT /libros/:isbn
        put("/libros/:isbn", BibliotecaApi::actualizarLibro, jsonTransformer);

        // DELETE /libros/:isbn
        delete("/libros/:isbn", BibliotecaApi::eliminarLibro, jsonTransformer);
    }

    /*
     * Obtiene todos los libros o filtra por autor (case-insensitive)
     */
    public static Object obtenerLibros(Request req, Response res) {
        String autor = req.queryParams("autor");
        Collection<Libro> values = libros.values();

        if (autor == null || autor.isBlank()) {
            res.status(200);
            return new ArrayList<>(values);
        }

        String autorLower = autor.toLowerCase();
        List<Libro> filtrados = values.stream()
                .filter(l -> l.getAutor() != null &&
                        l.getAutor().toLowerCase().contains(autorLower))
                .collect(Collectors.toList());

        res.status(200);
        return filtrados;
    }

    /*
     * Obtiene un libro específico por ISBN
     */
    public static Object obtenerLibroPorIsbn(Request req, Response res) {
        String isbn = req.params("isbn");
        Libro libro = libros.get(isbn);

        if (libro == null) {
            res.status(404);
            return Map.of("error", "Libro no encontrado");
        }

        res.status(200);
        return libro;
    }

    /*
     * Crea un nuevo libro
     */
    public static Object crearLibro(Request req, Response res) {
        try {
            Libro libro = gson.fromJson(req.body(), Libro.class);

            // Validación básica
            if (libro == null ||
                    libro.getIsbn() == null || libro.getIsbn().isBlank() ||
                    libro.getTitulo() == null || libro.getTitulo().isBlank() ||
                    libro.getAutor() == null || libro.getAutor().isBlank()) {
                res.status(400);
                return Map.of("error", "Datos de libro inválidos");
            }

            if (!validarIsbnBasico(libro.getIsbn())) {
                res.status(400);
                return Map.of("error", "Formato de ISBN inválido");
            }

            if (libros.containsKey(libro.getIsbn())) {
                res.status(409);
                return Map.of("error", "Ya existe un libro con ese ISBN");
            }

            libro.setDisponible(true);
            libros.put(libro.getIsbn(), libro);

            res.status(201);
            return libro;
        } catch (Exception e) {
            res.status(400);
            return Map.of("error", "JSON inválido");
        }
    }

    /*
     * Busca libros por título (búsqueda parcial, case-insensitive)
     */
    public static Object buscarLibros(Request req, Response res) {
        String q = req.queryParams("q");
        if (q == null || q.isBlank()) {
            res.status(400);
            return Map.of("error", "Parámetro de búsqueda 'q' requerido");
        }

        String qLower = q.toLowerCase();
        List<Libro> resultados = libros.values().stream()
                .filter(l -> l.getTitulo() != null &&
                        l.getTitulo().toLowerCase().contains(qLower))
                .collect(Collectors.toList());

        res.status(200);
        return resultados;
    }

    /*
     * Actualiza un libro existente
     */
    public static Object actualizarLibro(Request req, Response res) {
        String isbn = req.params("isbn");
        Libro existente = libros.get(isbn);

        if (existente == null) {
            res.status(404);
            return Map.of("error", "Libro no encontrado");
        }

        try {
            Libro datos = gson.fromJson(req.body(), Libro.class);

            if (datos.getTitulo() != null) {
                existente.setTitulo(datos.getTitulo());
            }
            if (datos.getAutor() != null) {
                existente.setAutor(datos.getAutor());
            }
            if (datos.getFechaPublicacion() != 0) {
                existente.setFechaPublicacion(datos.getFechaPublicacion());
            }
            existente.setDisponible(datos.isDisponible());

            res.status(200);
            return existente;
        } catch (Exception e) {
            res.status(400);
            return Map.of("error", "JSON inválido");
        }
    }

    /*
     * Elimina un libro por ISBN
     */
    public static Object eliminarLibro(Request req, Response res) {
        String isbn = req.params("isbn");
        Libro eliminado = libros.remove(isbn);

        if (eliminado == null) {
            res.status(404);
            return Map.of("error", "Libro no encontrado");
        }

        res.status(204); // Sin contenido
        return "";
    }

    // ==== Validación básica de ISBN ====
    private static boolean validarIsbnBasico(String isbn) {
        // Validación muy simple: cadena no vacía y al menos 10 caracteres con dígitos o '-'
        String limpio = isbn.replace("-", "");
        return limpio.matches("\\d{10,13}");
    }
}
