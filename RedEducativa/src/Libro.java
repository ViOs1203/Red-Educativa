public class Libro extends Recurso {
    private final String autor;

    public Libro(int id, String titulo, String materia, String estado, String modalidad, String propietario, String autor) {
        super(id, titulo, materia, estado, modalidad, propietario);
        this.autor = autor;
    }
    @Override public String getTipo() { return "Libro"; }
    @Override public String getDetalle() { return "Autor: " + autor; }
    @Override protected String getExtra() { return autor; }
}
