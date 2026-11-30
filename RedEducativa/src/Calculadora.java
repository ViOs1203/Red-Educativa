public class Calculadora extends Recurso {
    private final String modelo;

    public Calculadora(int id, String titulo, String materia, String estado, String modalidad, String propietario, String modelo) {
        super(id, titulo, materia, estado, modalidad, propietario);
        this.modelo = modelo;
    }
    @Override public String getTipo() { return "Calculadora"; }
    @Override public String getDetalle() { return "Modelo: " + modelo; }
    @Override protected String getExtra() { return modelo; }
}
