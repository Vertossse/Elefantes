package turbine.modelo;

import java.nio.charset.StandardCharsets;

/** El PDF se simula como texto: el contenido es lo que iria en el documento. */
public class PDF extends Archivo {
    public PDF(String nombre, String texto) {
        super(nombre, texto.getBytes(StandardCharsets.UTF_8));
    }

    public String texto() {
        return new String(getContenido(), StandardCharsets.UTF_8);
    }
}
