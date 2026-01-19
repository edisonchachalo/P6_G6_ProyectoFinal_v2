package Models;

import java.time.LocalDateTime;

public class Solucion {
    private int idTicket;
    private String descripcionSolucion;
    private LocalDateTime fechaCierre;

    public Solucion(int idTicket, String descripcionSolucion, LocalDateTime fechaCierre) {
        if (idTicket <= 0) throw new IllegalArgumentException("ID de ticket inválido.");
        if (descripcionSolucion == null || descripcionSolucion.isBlank()) {
            throw new IllegalArgumentException("La descripción de solución no puede estar vacía.");
        }
        if (fechaCierre == null) throw new IllegalArgumentException("La fecha de cierre no puede ser nula.");

        this.idTicket = idTicket;
        this.descripcionSolucion = descripcionSolucion.trim();
        this.fechaCierre = fechaCierre;
    }

    public int getIdTicket() { return idTicket; }
    public String getDescripcionSolucion() { return descripcionSolucion; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }

    @Override
    public String toString() {
        return "Ticket #" + String.format("%03d", idTicket) +
                " | Solución: " + descripcionSolucion +
                " | Cierre: " + fechaCierre;
    }
}
