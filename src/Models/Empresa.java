package Models;

public class Empresa {
    private String ruc;
    private String razonSocial;
    private String representante;
    private String direccion;
    private Contrato contrato; // relación con contrato

    public Empresa(String ruc, String razonSocial, String representante, String direccion) {
        if (ruc == null || ruc.isBlank()) throw new IllegalArgumentException("El RUC no puede estar vacío.");
        if (!ruc.matches("\\d{10,13}")) throw new IllegalArgumentException("RUC inválido (10–13 dígitos).");
        if (razonSocial == null || razonSocial.isBlank()) throw new IllegalArgumentException("La razón social no puede estar vacía.");
        if (representante == null || representante.isBlank()) throw new IllegalArgumentException("El representante no puede estar vacío.");
        if (direccion == null || direccion.isBlank()) throw new IllegalArgumentException("La dirección no puede estar vacía.");

        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.representante = representante;
        this.direccion = direccion;
    }

    public String getRuc() { return ruc; }
    public String getRazonSocial() { return razonSocial; }
    public String getRepresentante() { return representante; }
    public String getDireccion() { return direccion; }

    public Contrato getContrato() { return contrato; }
    public void setContrato(Contrato contrato) {
        if (contrato == null) throw new IllegalArgumentException("El contrato no puede ser nulo.");
        this.contrato = contrato;
    }

    @Override
    public String toString() {
        return "RUC: " + ruc +
                " | Razón Social: " + razonSocial +
                " | Representante: " + representante +
                " | Dirección: " + direccion +
                (contrato != null ? " | Contrato: " + contrato.getNumeroContrato() : "");
    }
}
