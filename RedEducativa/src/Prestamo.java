import java.time.LocalDate;

public class Prestamo {
    private final int id, recursoId;
    private final String solicitante, tipo;
    private final LocalDate inicio, limite;
    private boolean cerrado;

    public Prestamo(int id, int recursoId, String solicitante, LocalDate inicio, LocalDate limite, String tipo, boolean cerrado) {
        this.id = id; this.recursoId = recursoId; this.solicitante = solicitante;
        this.inicio = inicio; this.limite = limite; this.tipo = tipo; this.cerrado = cerrado;
    }
    public int getId() { return id; }
    public int getRecursoId() { return recursoId; }
    public String getSolicitante() { return solicitante; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getLimite() { return limite; }
    public String getTipo() { return tipo; }
    public boolean isCerrado() { return cerrado; }
    public void cerrar() { cerrado = true; }

    public String toCsv() {
        return String.join(";", "" + id, "" + recursoId, solicitante, inicio.toString(), limite.toString(), tipo, "" + cerrado);
    }
    public static Prestamo fromCsv(String[] p) {
        return new Prestamo(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p[2], LocalDate.parse(p[3]),
                LocalDate.parse(p[4]), p[5], Boolean.parseBoolean(p[6]));
    }
}
