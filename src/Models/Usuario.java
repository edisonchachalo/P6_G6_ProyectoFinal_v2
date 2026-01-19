package Models;

public abstract class Usuario {
    private String id;
    private String nombre;
    private String correo;
    private AreaUsuario area;
    private EstadoUsuario estado;

    public Usuario(String id, String nombre, String correo, AreaUsuario area) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("El ID no puede estar vacío.");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede estar vacío.");
        if (correo == null || correo.isBlank()) throw new IllegalArgumentException("El correo no puede estar vacío.");
        if (!correo.contains("@")) throw new IllegalArgumentException("Correo inválido.");
        if (area == null) throw new IllegalArgumentException("El área no puede ser nula.");

        this.id = id.trim();
        this.nombre = nombre.trim();
        this.correo = correo.trim();
        this.area = area;
        this.estado = EstadoUsuario.ACTIVO;
    }

    // Getters
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public AreaUsuario getArea() { return area; }
    public EstadoUsuario getEstado() { return estado; }

    // Setters controlados
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede estar vacío.");
        this.nombre = nombre.trim();
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) throw new IllegalArgumentException("El correo no puede estar vacío.");
        if (!correo.contains("@")) throw new IllegalArgumentException("Correo inválido.");
        this.correo = correo.trim();
    }

    public void setArea(AreaUsuario area) {
        if (area == null) throw new IllegalArgumentException("El área no puede ser nula.");
        this.area = area;
    }

    public void setEstado(EstadoUsuario estado) {
        if (estado == null) throw new IllegalArgumentException("El estado no puede ser nulo.");
        this.estado = estado;
    }

    // Método abstracto para mostrar información
    public abstract String mostrarInfo();

    @Override
    public String toString() {
        return "Usuario: " + nombre +
                " | ID: " + id +
                " | Correo: " + correo +
                " | Área: " + area +
                " | Estado: " + estado;
    }
}
