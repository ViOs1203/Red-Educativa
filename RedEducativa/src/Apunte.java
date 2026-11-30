public class Apunte extends Recurso {
    private final String tema;

    public Apunte(int id, String titulo, String materia, String estado, String modalidad, String propietario, String tema) {
        super(id, titulo, materia, estado, modalidad, propietario);
        this.tema = tema;
    }
    @Override public String getTipo() { return "Apunte"; }
    @Override public String getDetalle() { return "Tema: " + tema; }
    @Override protected String getExtra() { return tema; }
}
