/** Clase base abstracta de los recursos educativos (herencia + polimorfismo). */
public abstract class Recurso {
    private final int id;
    private String titulo, materia, estado, modalidad, propietario;
    private boolean disponible = true;

    protected Recurso(int id, String titulo, String materia, String estado, String modalidad, String propietario) {
        this.id = id; this.titulo = titulo; this.materia = materia;
        this.estado = estado; this.modalidad = modalidad; this.propietario = propietario;
    }
    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getMateria() { return materia; }
    public String getEstado() { return estado; }
    public String getModalidad() { return modalidad; }
    public String getPropietario() { return propietario; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean d) { disponible = d; }
    public void setPropietario(String p) { propietario = p; }

    public abstract String getTipo();
    public abstract String getDetalle();   // texto para mostrar
    protected abstract String getExtra();  // dato propio de cada subclase

    private static String s(String t) { return t.replace(";", ","); }

    public String toCsv() {
        return String.join(";", getTipo(), "" + id, s(titulo), s(materia), estado, modalidad,
                propietario, "" + disponible, s(getExtra()));
    }

    public static Recurso fromCsv(String[] p) {
        int id = Integer.parseInt(p[1]);
        Recurso r;
        switch (p[0]) {
            case "Libro": r = new Libro(id, p[2], p[3], p[4], p[5], p[6], p[8]); break;
            case "Calculadora": r = new Calculadora(id, p[2], p[3], p[4], p[5], p[6], p[8]); break;
            default: r = new Apunte(id, p[2], p[3], p[4], p[5], p[6], p[8]);
        }
        r.setDisponible(Boolean.parseBoolean(p[7]));
        return r;
    }
}
