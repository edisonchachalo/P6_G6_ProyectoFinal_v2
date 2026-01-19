package Models;

public class TecnicoTI extends Usuario {
    public TecnicoTI(String id, String nombre, String correo) {
        super(id, nombre, correo, AreaUsuario.ADMINISTRACION);

    }

    @Override
    public String mostrarInfo() {
        return "Técnico TI: " + getNombre() +
                " | Correo: " + getCorreo() +
                " | Estado: " + getEstado();
    }
}
