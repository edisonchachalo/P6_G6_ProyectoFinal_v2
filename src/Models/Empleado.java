package Models;

public class Empleado extends Usuario {
    private String tipoEquipo; // "PC" o "Portátil"
    private final Empresa empresa; // nueva asociación a la empresa donde trabaja el empleado

    public Empleado(String id, String nombre, String correo, AreaUsuario area, String tipoEquipo, Empresa empresa) {
        super(id, nombre, correo, area);
        if (empresa == null) throw new IllegalArgumentException("La empresa no puede ser nula para un empleado.");
        setTipoEquipo(tipoEquipo);
        this.empresa = empresa;
    }

    public String getTipoEquipo() { return tipoEquipo; }

    public Empresa getEmpresa() { return empresa; }

    public void setTipoEquipo(String tipoEquipo) {
        if (tipoEquipo == null || tipoEquipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de equipo no puede estar vacío.");
        }
        String t = tipoEquipo.trim().toLowerCase();
        if (!t.equals("pc") && !t.equals("portátil") && !t.equals("portatil")) {
            throw new IllegalArgumentException("Tipo de equipo inválido. Use 'PC' o 'Portátil'.");
        }
        this.tipoEquipo = (t.equals("pc") ? "PC" : "Portátil");
    }

    @Override
    public String mostrarInfo() {
        return "Empleado (" + getArea() + "): " + getNombre() +
                " | Correo: " + getCorreo() +
                " | Equipo: " + tipoEquipo +
                " | Empresa: " + (empresa != null ? empresa.getRazonSocial() : "N/A") +
                " | Estado: " + getEstado();
    }
}
