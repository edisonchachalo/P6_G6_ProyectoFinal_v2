package Utils;

import Models.Usuario;
import Models.Empleado;
import Models.Empresa;
import Models.EstadoContrato;
import java.util.ArrayList;
import java.util.List;

public class SistemaUsuario {
    private final List<Usuario> usuarios;

    public SistemaUsuario() {
        usuarios = new ArrayList<>();
    }

    // Crear usuario
    public void crear(Usuario usuario) {
        if (usuario == null) throw new IllegalArgumentException("El usuario no puede ser nulo.");
        // validar ID único
        if (consultar(usuario.getId()) != null) throw new IllegalArgumentException("ID de usuario ya existe: " + usuario.getId());
        // Si el usuario es Empleado, validar estado del contrato de su empresa
        if (usuario instanceof Empleado) {
            Empleado e = (Empleado) usuario;
            Empresa emp = e.getEmpresa();
            if (emp != null && emp.getContrato() != null) {
                EstadoContrato est = emp.getContrato().getEstado();
                if (est == EstadoContrato.EXPIRADO || est == EstadoContrato.FINALIZADO) {
                    throw new IllegalArgumentException("No se puede registrar usuario: el contrato de la empresa está " + est + ".");
                }
            }
        }
        usuarios.add(usuario);
    }

    // Modificar usuario por ID
    public void modificar(String id, Usuario nuevoUsuario) throws UsuarioNotFoundException {
        Usuario u = consultar(id);
        if (u == null) throw new UsuarioNotFoundException("Usuario con ID " + id + " no encontrado.");
        usuarios.remove(u);
        usuarios.add(nuevoUsuario);
    }

    // Eliminar usuario por ID
    public void eliminar(String id) throws UsuarioNotFoundException {
        Usuario u = consultar(id);
        if (u == null) throw new UsuarioNotFoundException("Usuario con ID " + id + " no encontrado.");
        usuarios.remove(u);
    }

    // Consultar usuario por ID
    public Usuario consultar(String id) {
        for (Usuario u : usuarios) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    // Mostrar todos los usuarios
    public String mostrarUsuarios() {
        if (usuarios.isEmpty()) return "No hay usuarios registrados.";
        StringBuilder sb = new StringBuilder("=== Lista de Usuarios ===\n");
        for (Usuario u : usuarios) {
            sb.append(u).append("\n");
        }
        return sb.toString();
    }

    // Nuevo: obtener lista de usuarios (copia defensiva)
    public List<Usuario> getUsuarios() {
        return new ArrayList<>(usuarios);
    }
}
