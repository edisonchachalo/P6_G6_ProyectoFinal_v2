package Models;

public interface ITicket {
    void crearTicket(String descripcion, Usuario usuarioReporta, Empresa empresa);
    void asignarTecnico(int idTicket, TecnicoTI tecnico);
    void cambiarEstado(int idTicket, EstadoTicket nuevoEstado);
}
