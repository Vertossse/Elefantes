package turbine.modelo;

public abstract class Archivo {
    private final String nombre;
    private final byte[] contenido;

    protected Archivo(String nombre, byte[] contenido) {
        this.nombre = nombre;
        this.contenido = contenido;
    }

    public String getNombre() {
        return nombre;
    }

    public byte[] getContenido() {
        return contenido;
    }
}
