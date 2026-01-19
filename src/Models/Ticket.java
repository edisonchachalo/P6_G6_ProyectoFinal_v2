package Models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ticket {
    private static int secuencia = 1;

    private final int idTicket;
    private final Empresa empresa;                 // empresa cliente
    private final Usuario usuarioReporta;          // empleado que reporta
    private TecnicoTI tecnicoAsignado;             // técnico de la empresa proveedora
    private EstadoTicket estado;                   // INICIADO, EN_REVISION, POSPUESTO, FINALIZADO
    private CategoriaProblema categoria;           // categoría según SLA del contrato
    private String descripcion;                    // detalle del incidente

    // Fecha creación opcional (puede ser proporcionada desde la vista)
    private LocalDate fechaCreacionOptional;

    // Posposición
    private String motivoPospuesto;
    private LocalDateTime fechaHoraPospuesto;

    // Finalización
    private String metodoSolucion;
    private LocalDateTime fechaHoraFinalizacion;
    private boolean solucionado;                   // métrica: ¿se solucionó?

    // Segmentos de trabajo (para cálculo de horas)
    private final List<SegmentoTrabajo> segmentos;

    public Ticket(Empresa empresa,
                  Usuario usuarioReporta,
                  String descripcion) {
        if (empresa == null) throw new IllegalArgumentException("La empresa no puede ser nula.");
        if (empresa.getContrato() == null) throw new IllegalArgumentException("La empresa debe tener un contrato asociado.");
        if (usuarioReporta == null) throw new IllegalArgumentException("El usuario que reporta no puede ser nulo.");
        if (descripcion == null || descripcion.isBlank()) throw new IllegalArgumentException("La descripción no puede estar vacía.");

        this.idTicket = secuencia++;
        this.empresa = empresa;
        this.usuarioReporta = usuarioReporta;
        this.descripcion = descripcion.trim();
        this.estado = EstadoTicket.INICIADO;
        this.segmentos = new ArrayList<>();
        this.solucionado = false;
    }

    // Getters
    public int getIdTicket() { return idTicket; }
    public Empresa getEmpresa() { return empresa; }
    public Usuario getUsuarioReporta() { return usuarioReporta; }
    public TecnicoTI getTecnicoAsignado() { return tecnicoAsignado; }
    public EstadoTicket getEstado() { return estado; }
    public CategoriaProblema getCategoria() { return categoria; }
    public String getDescripcion() { return descripcion; }
    public String getMotivoPospuesto() { return motivoPospuesto; }
    public LocalDateTime getFechaHoraPospuesto() { return fechaHoraPospuesto; }
    public String getMetodoSolucion() { return metodoSolucion; }
    public LocalDateTime getFechaHoraFinalizacion() { return fechaHoraFinalizacion; }
    public boolean isSolucionado() { return solucionado; }
    public List<SegmentoTrabajo> getSegmentos() { return new ArrayList<>(segmentos); }

    // Nuevo: permitir obtener la fecha de creación (si fue establecida desde la vista)
    public LocalDate getFechaCreacion() {
        if (fechaCreacionOptional != null) return fechaCreacionOptional;
        if (!segmentos.isEmpty()) {
            return segmentos.get(0).getInicio().toLocalDate();
        }
        return LocalDate.now();
    }

    public void setFechaCreacion(LocalDate fecha) {
        if (fecha == null) throw new IllegalArgumentException("La fecha de creación no puede ser nula.");
        this.fechaCreacionOptional = fecha;
    }

    // Setters controlados
    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public void setCategoria(CategoriaProblema categoria) {
        if (categoria == null) throw new IllegalArgumentException("La categoría no puede ser nula.");
        // Validar contra el SLA del contrato
        if (!empresa.getContrato().categoriaPermitida(categoria)) {
            throw new IllegalArgumentException("La categoría " + categoria + " no está permitida por el contrato (" +
                    empresa.getContrato().getTipo() + ").");
        }
        this.categoria = categoria;
    }

    // Operaciones de flujo

    /** Asigna técnico y opcionalmente inicia un segmento si se proporciona fechaHoraInicio. */
    public void asignarTecnico(TecnicoTI tecnico, LocalDateTime fechaHoraInicio) {
        if (tecnico == null) throw new IllegalArgumentException("El técnico no puede ser nulo.");
        if (tecnico.getEstado() == EstadoUsuario.ELIMINADO) {
            throw new IllegalArgumentException("Técnico eliminado, no se puede asignar.");
        }
        if (estado != EstadoTicket.INICIADO) {
            throw new IllegalArgumentException("El ticket no está disponible para asignación.");
        }

        this.tecnicoAsignado = tecnico;
        this.estado = EstadoTicket.EN_REVISION;

        if (fechaHoraInicio != null) {
            iniciarSegmento(fechaHoraInicio);
        }
    }

    /** Inicia un nuevo segmento de trabajo. */
    public void iniciarSegmento(LocalDateTime inicio) {
        if (inicio == null) throw new IllegalArgumentException("La fecha/hora de inicio no puede ser nula.");
        // Permitir iniciar segmento si el ticket está en EN_REVISION o si estaba POSPUESTO
        if (estado == EstadoTicket.POSPUESTO) {
            // Al iniciar un segmento desde POSPUESTO, lo consideramos como retomado a EN_REVISION
            this.estado = EstadoTicket.EN_REVISION;
        }
        if (estado != EstadoTicket.EN_REVISION) {
            throw new IllegalStateException("Solo se puede iniciar segmento cuando el ticket está en EN_REVISION o POSPUESTO.");
        }
        // Validar que no exista un segmento abierto
        if (!segmentos.isEmpty() && segmentos.get(segmentos.size() - 1).getFin() == null) {
            throw new IllegalStateException("Ya existe un segmento abierto; debe cerrarse antes de iniciar otro.");
        }
        segmentos.add(new SegmentoTrabajo(inicio));
    }

    /** Cierra el segmento actual (para posponer o finalizar). */
    private void cerrarSegmentoActual(LocalDateTime fin) {
        if (fin == null) throw new IllegalArgumentException("La fecha/hora de fin no puede ser nula.");
        if (segmentos.isEmpty()) throw new IllegalStateException("No existe segmento de trabajo para cerrar.");
        SegmentoTrabajo actual = segmentos.get(segmentos.size() - 1);
        if (actual.getFin() != null) throw new IllegalStateException("El segmento actual ya está cerrado.");
        if (fin.isBefore(actual.getInicio())) {
            throw new IllegalArgumentException("La hora de fin no puede ser anterior a la hora de inicio.");
        }
        actual.cerrar(fin);
    }

    /** Pospone el ticket: cierra segmento, registra motivo y fecha/hora, cambia estado a POSPUESTO. */
    public void posponer(String motivo, LocalDateTime fechaHoraPospuesto) {
        if (estado != EstadoTicket.EN_REVISION) {
            throw new IllegalStateException("Solo se puede posponer un ticket en revisión.");
        }
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("El motivo no puede estar vacío.");
        if (fechaHoraPospuesto == null) throw new IllegalArgumentException("La fecha/hora de posposición no puede ser nula.");

        cerrarSegmentoActual(fechaHoraPospuesto);
        this.motivoPospuesto = motivo.trim();
        this.fechaHoraPospuesto = fechaHoraPospuesto;
        this.estado = EstadoTicket.POSPUESTO;
        this.solucionado = false; // por defecto
    }

    /** Finaliza el ticket: cierra segmento, registra método y estado de solución, cambia a FINALIZADO. */
    public void finalizar(String metodoSolucion,
                          LocalDateTime fechaHoraFin,
                          boolean solucionado) {
        if (estado != EstadoTicket.EN_REVISION) {
            throw new IllegalStateException("Solo se puede finalizar un ticket en revisión.");
        }
        if (metodoSolucion == null || metodoSolucion.isBlank()) {
            throw new IllegalArgumentException("El método de solución no puede estar vacío.");
        }
        if (fechaHoraFin == null) throw new IllegalArgumentException("La fecha/hora de finalización no puede ser nula.");

        cerrarSegmentoActual(fechaHoraFin);
        this.metodoSolucion = metodoSolucion.trim();
        this.fechaHoraFinalizacion = fechaHoraFin;
        this.solucionado = solucionado;
        this.estado = EstadoTicket.FINALIZADO;
    }

    /** Horas totales sumando todos los segmentos cerrados. */
    public double calcularHorasTotales() {
        double total = 0.0;
        for (SegmentoTrabajo s : segmentos) {
            total += s.duracionHoras();
        }
        return total;
    }

    /** Costo según contrato y categoría (requiere categoría válida). */
    public double calcularCosto() {
        if (categoria == null) {
            throw new IllegalStateException("No se puede calcular costo sin categoría asignada.");
        }
        double tarifa = empresa.getContrato().tarifaPara(categoria);
        return tarifa * calcularHorasTotales();
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Ticket #").append(String.format("%03d", idTicket))
                .append(" | Empresa: ").append(empresa.getRuc())
                .append(" | Usuario: ").append(usuarioReporta.getNombre())
                .append(" | Estado: ").append(estado)
                .append(" | Categoría: ").append(categoria != null ? categoria : "N/A")
                .append(" | Técnico: ").append(tecnicoAsignado != null ? tecnicoAsignado.getNombre() : "N/A")
                .append("\nDescripción: ").append(descripcion);

        if (estado == EstadoTicket.POSPUESTO) {
            sb.append("\nPospuesto: ").append(motivoPospuesto)
                    .append(" | Fecha/Hora: ").append(fechaHoraPospuesto);
        }
        if (estado == EstadoTicket.FINALIZADO) {
            sb.append("\nFinalización: ").append(metodoSolucion)
                    .append(" | Fecha/Hora: ").append(fechaHoraFinalizacion)
                    .append(" | Solucionado: ").append(solucionado ? "Sí" : "No");
        }

        sb.append("\nSegmentos:");
        if (segmentos.isEmpty()) {
            sb.append(" N/A");
        } else {
            for (SegmentoTrabajo s : segmentos) {
                sb.append("\n - ").append(s);
            }
        }

        // Mostrar horas y costo si hay categoría y segmentos cerrados
        double horas = calcularHorasTotales();
        sb.append("\nTotal horas: ").append(String.format("%.2f", horas));
        if (categoria != null) {
            double costo = calcularCosto();
            sb.append(" | Costo: $").append(String.format("%.2f", costo));
        } else {
            sb.append(" | Costo: N/A (sin categoría)");
        }

        return sb.toString();
    }
}
