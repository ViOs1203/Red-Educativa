import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Lógica del sistema y persistencia en archivos CSV (carpeta "datos"). */
public class Plataforma {
    private static final Path DIR = Paths.get("datos");
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Recurso> recursos = new ArrayList<>();
    private final List<Prestamo> prestamos = new ArrayList<>();
    private Usuario actual;

    public Plataforma() { cargar(); }

    // ---------- Usuarios ----------
    public String registrar(String correo, String nombre, String password) {
        if (correo.isEmpty() || nombre.isEmpty() || password.length() < 4)
            return "Completa todos los campos (contraseña de al menos 4 caracteres).";
        if (correo.contains(";") || nombre.contains(";")) return "No uses ';' en los datos.";
        for (Usuario u : usuarios) if (u.getCorreo().equalsIgnoreCase(correo)) return "Ese correo ya está registrado.";
        usuarios.add(new Usuario(correo, nombre, Usuario.hashear(password)));
        guardar();
        return "Registro exitoso. Ya puedes iniciar sesión.";
    }
    public Usuario login(String correo, String password) {
        for (Usuario u : usuarios)
            if (u.getCorreo().equalsIgnoreCase(correo) && u.validar(password)) return actual = u;
        return null;
    }
    public Usuario getActual() { return actual; }

    // ---------- Recursos ----------
    public int siguienteIdRecurso() { return recursos.stream().mapToInt(Recurso::getId).max().orElse(0) + 1; }
    public void agregar(Recurso r) { recursos.add(r); guardar(); }

    public List<Recurso> buscar(String texto, String materia, boolean soloDisponibles) {
        String t = texto.toLowerCase(), m = materia.toLowerCase();
        return recursos.stream()
                .filter(r -> r.getTitulo().toLowerCase().contains(t) || r.getDetalle().toLowerCase().contains(t))
                .filter(r -> r.getMateria().toLowerCase().contains(m))
                .filter(r -> !soloDisponibles || r.isDisponible())
                .collect(Collectors.toList());
    }
    public Recurso recursoPorId(int id) {
        return recursos.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
    }

    // ---------- Préstamos ----------
    public String solicitar(Recurso r) {
        if (!r.isDisponible()) return "El recurso no está disponible.";
        if (r.getPropietario().equalsIgnoreCase(actual.getCorreo())) return "Este recurso ya es tuyo.";
        int id = prestamos.stream().mapToInt(Prestamo::getId).max().orElse(0) + 1;
        LocalDate hoy = LocalDate.now();
        if (r.getModalidad().equals("PRESTAMO")) {
            r.setDisponible(false);
            prestamos.add(new Prestamo(id, r.getId(), actual.getCorreo(), hoy, hoy.plusDays(14), "PRESTAMO", false));
            guardar();
            return "Préstamo registrado. Devuélvelo antes del " + hoy.plusDays(14) + ".";
        }
        r.setPropietario(actual.getCorreo());   // donación o intercambio: cambia de dueño
        prestamos.add(new Prestamo(id, r.getId(), actual.getCorreo(), hoy, hoy, r.getModalidad(), true));
        guardar();
        return "Listo, el recurso ahora es tuyo (" + r.getModalidad().toLowerCase() + ").";
    }
    public List<Prestamo> misPrestamos() {
        return prestamos.stream().filter(p -> p.getSolicitante().equalsIgnoreCase(actual.getCorreo()))
                .collect(Collectors.toList());
    }
    public void devolver(Prestamo p) {
        Recurso r = recursoPorId(p.getRecursoId());
        if (r != null) r.setDisponible(true);
        p.cerrar();
        guardar();
    }

    // ---------- Persistencia ----------
    private <T> void escribir(String archivo, List<T> datos, Function<T, String> f) throws IOException {
        Files.write(DIR.resolve(archivo), datos.stream().map(f).collect(Collectors.toList()));
    }
    private List<String[]> leer(String archivo) throws IOException {
        Path p = DIR.resolve(archivo);
        if (!Files.exists(p)) return new ArrayList<>();
        return Files.readAllLines(p).stream().filter(l -> !l.isBlank())
                .map(l -> l.split(";", -1)).collect(Collectors.toList());
    }
    public void guardar() {
        try {
            Files.createDirectories(DIR);
            escribir("usuarios.csv", usuarios, Usuario::toCsv);
            escribir("recursos.csv", recursos, Recurso::toCsv);
            escribir("prestamos.csv", prestamos, Prestamo::toCsv);
        } catch (IOException e) { System.err.println("Error al guardar: " + e.getMessage()); }
    }
    private void cargar() {
        try {
            for (String[] p : leer("usuarios.csv")) usuarios.add(Usuario.fromCsv(p));
            for (String[] p : leer("recursos.csv")) recursos.add(Recurso.fromCsv(p));
            for (String[] p : leer("prestamos.csv")) prestamos.add(Prestamo.fromCsv(p));
        } catch (Exception e) { System.err.println("Error al cargar: " + e.getMessage()); }
    }
}
