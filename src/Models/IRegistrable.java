package Models;

public interface IRegistrable {
    void crear(Usuario usuario);
    void modificar(String id, Usuario usuario);
    void eliminar(String id);
    Usuario consultar(String id);
}
