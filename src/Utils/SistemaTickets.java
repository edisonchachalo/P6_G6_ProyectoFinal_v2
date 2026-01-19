package Utils;

import Models.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SistemaTickets {
    private final List<Ticket> tickets;
    private final Bitacora bitacora; // para registrar soluciones

    public SistemaTickets() {
        tickets = new ArrayList<>();
        bitacora = new Bitacora();
    }

    // Crear ticket
    public void crearTicket(String descripcion, Usuario usuarioReporta, Empresa empresa) {
        if (empresa.getContrato() == null) {
            throw new IllegalArgumentException("La empresa debe tener un contrato vigente.");
        }
        // Validar estado del contrato: no permitir crear ticket si contrato EXPIRADO o FINALIZADO
        EstadoContrato estadoContrato = empresa.getContrato().getEstado();
        if (estadoContrato == EstadoContrato.EXPIRADO || estadoContrato == EstadoContrato.FINALIZADO) {
            throw new IllegalArgumentException("No se puede crear ticket: el contrato de la empresa está " + estadoContrato + ".");
        }
        Ticket t = new Ticket(empresa, usuarioReporta, descripcion);
        tickets.add(t);

        // sincronización: también lo agregamos al contrato
        empresa.getContrato().agregarTicket(t);
    }

    // Consultar ticket por ID
    public Ticket consultarTicket(int idTicket) throws TicketNotFoundException {
        for (Ticket t : tickets) {
            if (t.getIdTicket() == idTicket) {
                return t;
            }
        }
        throw new TicketNotFoundException("Ticket #" + idTicket + " no encontrado.");
    }

    // Asignar técnico
    public void asignarTecnico(int idTicket, TecnicoTI tecnico, LocalDateTime fechaInicio)
            throws TicketNotFoundException {
        Ticket t = consultarTicket(idTicket);
        t.asignarTecnico(tecnico, fechaInicio);
    }

    // Cambiar categoría
    public void asignarCategoria(int idTicket, CategoriaProblema categoria)
            throws TicketNotFoundException, CategoriaNoPermitidaException {
        Ticket t = consultarTicket(idTicket);
        try {
            t.setCategoria(categoria);
        } catch (IllegalArgumentException e) {
            throw new CategoriaNoPermitidaException(e.getMessage());
        }
    }

    // Posponer ticket
    public void posponerTicket(int idTicket, String motivo, LocalDateTime fechaHora)
            throws TicketNotFoundException, OperacionInvalidaException {
        Ticket t = consultarTicket(idTicket);
        try {
            t.posponer(motivo, fechaHora);
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new OperacionInvalidaException(e.getMessage());
        }
    }

    // Finalizar ticket
    public void finalizarTicket(int idTicket, String metodoSolucion, LocalDateTime fechaHora, boolean solucionado)
            throws TicketNotFoundException, OperacionInvalidaException {
        Ticket t = consultarTicket(idTicket);
        try {
            t.finalizar(metodoSolucion, fechaHora, solucionado);
            // registrar en bitácora
            bitacora.agregarSolucion(new Solucion(t.getIdTicket(), metodoSolucion, fechaHora));
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new OperacionInvalidaException(e.getMessage());
        }
    }

    // =========================
    // Métodos adicionales para SdeskCli
    // =========================

    // Listar tickets iniciados
    public String listarTicketsIniciados() {
        StringBuilder sb = new StringBuilder("=== Tickets Iniciados ===\n");
        for (Ticket t : tickets) {
            if (t.getEstado() == EstadoTicket.INICIADO) {
                sb.append("Ticket #").append(t.getIdTicket())
                        .append(" | Empresa: ").append(t.getEmpresa().getRazonSocial())
                        .append(" | Usuario: ").append(t.getUsuarioReporta().getNombre())
                        .append(" | Estado: ").append(t.getEstado())
                        .append(" | Descripción: ").append(t.getDescripcion())
                        .append("\n");
            }
        }
        return sb.toString();
    }

    // Bitácora de soluciones (como String)
    public String bitacoraSoluciones() {
        return bitacora.toString();
    }

    // Exponer la bitácora para vistas
    public Bitacora getBitacora() {
        return bitacora;
    }

    // Reporte F: Tickets por empresa/contrato
    public String generarReporteF(Empresa empresa) {
        StringBuilder sb = new StringBuilder("=== Reporte F: Tickets por Empresa/Contrato ===\n");
        for (Ticket t : tickets) {
            if (t.getEmpresa().equals(empresa)) {
                sb.append("Ticket #").append(t.getIdTicket())
                        .append(" | Usuario: ").append(t.getUsuarioReporta().getNombre())
                        .append(" | Estado: ").append(t.getEstado())
                        .append(" | Técnico: ").append(t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getNombre() : "N/A")
                        .append("\n");
            }
        }
        return sb.toString();
    }

    // Reporte G: Tickets por empleado
    public String generarReporteG(Empresa empresa) {
        StringBuilder sb = new StringBuilder("=== Reporte G: Tickets por Empleado ===\n");
        for (Ticket t : tickets) {
            if (t.getEmpresa().equals(empresa)) {
                sb.append("Empleado: ").append(t.getUsuarioReporta().getNombre())
                        .append(" | Ticket #").append(t.getIdTicket())
                        .append(" | Estado: ").append(t.getEstado())
                        .append("\n");
            }
        }
        return sb.toString();
    }

    // Mostrar todos los tickets
    public String mostrarTickets() {
        if (tickets.isEmpty()) return "No hay tickets registrados.";
        StringBuilder sb = new StringBuilder("=== Lista de Tickets ===\n");
        for (Ticket t : tickets) {
            sb.append(t).append("\n");
        }
        return sb.toString();
    }


    public List<Ticket> getTodosTickets() {
        return new ArrayList<>(tickets);
    }

}
