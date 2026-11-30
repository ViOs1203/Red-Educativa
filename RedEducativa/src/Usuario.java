import java.security.MessageDigest;

public class Usuario {
    private final String correo;
    private final String nombre;
    private final String hash;

    public Usuario(String correo, String nombre, String hash) {
        this.correo = correo; this.nombre = nombre; this.hash = hash;
    }
    public String getCorreo() { return correo; }
    public String getNombre() { return nombre; }
    public boolean validar(String password) { return hash.equals(hashear(password)); }
    public String toCsv() { return String.join(";", correo, nombre, hash); }
    public static Usuario fromCsv(String[] p) { return new Usuario(p[0], p[1], p[2]); }

    public static String hashear(String texto) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(texto.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
