package magenta.service;

import magenta.dao.MovieDAO;
import magenta.model.Movie;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MovieService {

    private final MovieDAO dao = new MovieDAO();

    public List<Movie> listarTodos() throws Exception { return dao.listAll(); }
    public List<Movie> listarPorGenero(String genero) throws Exception { return dao.listByGenre(genero); }
    public Optional<Movie> buscarPorId(int id) throws Exception { return dao.findById(id); }
    public List<Movie> buscarPorTitulo(String titlePart) throws Exception { return dao.findByTitle(titlePart); }

    public OperationResult insertar(String title, String genre, int duration, double rating, LocalDate release) throws Exception {
        if (dao.existsTitle(title)) return new OperationResult(false, "Ya existe una película con ese título");
        Movie m = new Movie(0, title, genre, duration, rating, release);
        return new OperationResult(dao.insert(m), "Película insertada correctamente");
    }

    public OperationResult modificar(int id, String title, String genre, int duration, double rating, LocalDate release) throws Exception {
        Movie m = new Movie(id, title, genre, duration, rating, release);
        boolean ok = dao.update(m);
        return new OperationResult(ok, ok ? "Película modificada" : "No se pudo modificar");
    }

    public OperationResult eliminar(int id) throws Exception {
        boolean ok = dao.delete(id);
        return new OperationResult(ok, ok ? "Película eliminada" : "No se encontró película");
    }

    public ValidationResult validarCampos(String title, String genre, String dur, String rat, String rel, boolean requireId, String idStr) {
        Map<String,String> errors = new LinkedHashMap<>();
        if (requireId) {
            if (idStr==null||idStr.isBlank()) errors.put("id","ID requerido");
            else try { Integer.parseInt(idStr.trim()); } catch(Exception e){ errors.put("id","ID inválido"); }
        }
        if (title==null||title.isBlank()) errors.put("title","Título requerido");
        if (genre==null||genre.isBlank()) errors.put("genre","Género requerido");
        try { int d = Integer.parseInt(dur.trim()); if(d<=0) errors.put("dur","Duración inválida"); } catch(Exception e){ errors.put("dur","Duración inválida"); }
        try { double r = Double.parseDouble(rat.trim()); if(r<0||r>10) errors.put("rat","Rating fuera de rango"); } catch(Exception e){ errors.put("rat","Rating inválido"); }
        try { LocalDate.parse(rel.trim()); } catch(Exception e){ errors.put("rel","Fecha inválida (YYYY-MM-DD)"); }
        return new ValidationResult(errors.isEmpty(), errors);
    }

    public static class OperationResult {
        private final boolean success;
        private final String message;
        public OperationResult(boolean success,String message){ this.success=success; this.message=message; }
        public boolean isSuccess(){ return success; }
        public String getMessage(){ return message; }
    }

    public static class ValidationResult {
        private final boolean valid;
        private final Map<String,String> errors;
        public ValidationResult(boolean valid, Map<String,String> errors){ this.valid=valid; this.errors=errors; }
        public boolean valid(){ return valid; }
        public Map<String,String> getErrors(){ return errors; }
    }
}
