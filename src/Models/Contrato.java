package Models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Contrato {
    private final String numeroContrato;
    private final Empresa empresa;
    private final TipoContrato tipo;
    private EstadoContrato estado;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    // Tarifas SLA
    private final double tarifaBasica;
    private final double tarifaExperta;

    //Nueva relación: un contrato tiene muchos tickets
    private final List<Ticket> tickets;

    public Contrato(String numeroContrato,
                    Empresa empresa,
                    TipoContrato tipo,
                    LocalDate fechaInicio,
                    LocalDate fechaFin,
                    double tarifaBasica,
                    Double tarifaExpertaOpt) {

        if (numeroContrato == null || numeroContrato.isBlank()) throw new IllegalArgumentException("El número de contrato no puede estar vacío.");
        if (empresa == null) throw new IllegalArgumentException("La empresa no puede ser nula.");
        if (tipo == null) throw new IllegalArgumentException("El tipo de contrato no puede ser nulo.");
        if (fechaInicio == null || fechaFin == null) throw new IllegalArgumentException("Las fechas no pueden ser nulas.");
        if (fechaFin.isBefore(fechaInicio)) throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio.");
        if (tarifaBasica <= 0) throw new IllegalArgumentException("La tarifa básica debe ser mayor a 0.");

        if (tipo == TipoContrato.EXPERTO) {
            if (tarifaExpertaOpt == null || tarifaExpertaOpt <= 0) {
                throw new IllegalArgumentException("La tarifa experta debe ser mayor a 0 para contratos EXPERTO.");
            }
            this.tarifaExperta = tarifaExpertaOpt;
        } else {
            this.tarifaExperta = 0.0;
        }

        this.numeroContrato = numeroContrato;
        this.empresa = empresa;
        this.tipo = tipo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.tarifaBasica = tarifaBasica;
        this.estado = EstadoContrato.VIGENTE;
        this.tickets = new ArrayList<>(); // inicializamos lista
        actualizarEstadoPorFecha();
    }

    // Getters
    public String getNumeroContrato() { return numeroContrato; }
    public Empresa getEmpresa() { return empresa; }
    public TipoContrato getTipo() { return tipo; }
    public EstadoContrato getEstado() { return estado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public double getTarifaBasica() { return tarifaBasica; }
    public double getTarifaExperta() { return tarifaExperta; }
    public List<Ticket> getTickets() { return new ArrayList<>(tickets); }

    // 🔹 Nuevo método para agregar tickets al contrato
    public void agregarTicket(Ticket ticket) {
        if (ticket == null) throw new IllegalArgumentException("El ticket no puede ser nulo.");
        tickets.add(ticket);
    }

    // Operaciones de contrato (renovar, finalizar, etc.)
    public void renovar(LocalDate nuevaFechaInicio, LocalDate nuevaFechaFin) {
        if (nuevaFechaInicio == null || nuevaFechaFin == null) {
            throw new IllegalArgumentException("Las nuevas fechas no pueden ser nulas.");
        }
        if (nuevaFechaFin.isBefore(nuevaFechaInicio)) {
            throw new IllegalArgumentException("La nueva fecha de fin debe ser posterior a la nueva fecha de inicio.");
        }
        this.fechaInicio = nuevaFechaInicio;
        this.fechaFin = nuevaFechaFin;
        // Actualizar estado según la nueva fecha de fin y la fecha actual
        LocalDate hoy = LocalDate.now();
        this.estado = (hoy.isAfter(this.fechaFin)) ? EstadoContrato.EXPIRADO : EstadoContrato.VIGENTE;
    }

    public void finalizar() {
        this.estado = EstadoContrato.FINALIZADO;
    }

    public void actualizarEstadoPorFecha() {
        LocalDate hoy = LocalDate.now();
        if (estado != EstadoContrato.FINALIZADO) {
            this.estado = (hoy.isAfter(fechaFin)) ? EstadoContrato.EXPIRADO : EstadoContrato.VIGENTE;
        }
    }

    // Validación SLA
    public boolean categoriaPermitida(CategoriaProblema categoria) {
        if (categoria == null) return false;
        if (tipo == TipoContrato.BASICO) {
            return switch (categoria) {
                case SISTEMA_OPERATIVO, INTERNET, REDES, IMPRESORAS, OFFICE, HARDWARE, CORREO -> true;
                default -> false;
            };
        }
        return true;
    }

    public double tarifaPara(CategoriaProblema categoria) {
        if (!categoriaPermitida(categoria)) {
            throw new IllegalArgumentException("La categoría no está permitida por el contrato.");
        }
        if (tipo == TipoContrato.BASICO) {
            return tarifaBasica;
        }
        return switch (categoria) {
            case SISTEMA_OPERATIVO, INTERNET, REDES, IMPRESORAS, OFFICE, HARDWARE, CORREO -> tarifaBasica;
            default -> tarifaExperta;
        };
    }

    @Override
    public String toString() {
        return "Contrato No. " + numeroContrato +
                " | Empresa: " + empresa.getRazonSocial() +
                " | Tipo: " + tipo +
                " | Estado: " + estado +
                " | Inicio: " + fechaInicio +
                " | Fin: " + fechaFin +
                " | Tarifa básica: $" + String.format("%.2f", tarifaBasica) +
                (tipo == TipoContrato.EXPERTO ? " | Tarifa experta: $" + String.format("%.2f", tarifaExperta) : "") +
                " | Tickets asociados: " + tickets.size();
    }
}
