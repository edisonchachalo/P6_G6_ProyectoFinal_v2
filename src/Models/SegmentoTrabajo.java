package Models;

import java.time.Duration;
import java.time.LocalDateTime;

public class SegmentoTrabajo {
    private LocalDateTime inicio;
    private LocalDateTime fin;

    public SegmentoTrabajo(LocalDateTime inicio) {
        if (inicio == null) throw new IllegalArgumentException("La hora de inicio no puede ser nula.");
        this.inicio = inicio;
    }

    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFin() { return fin; }

    public void cerrar(LocalDateTime fin) {
        if (fin == null) throw new IllegalArgumentException("La hora de fin no puede ser nula.");
        if (fin.isBefore(inicio)) throw new IllegalArgumentException("La hora de fin no puede ser anterior al inicio.");
        this.fin = fin;
    }

    /** Duración en horas (decimal). Si no está cerrado, retorna 0. */
    public double duracionHoras() {
        if (fin == null) return 0.0;
        long minutos = Duration.between(inicio, fin).toMinutes();
        return minutos / 60.0;
    }

    @Override
    public String toString() {
        return "Inicio: " + inicio + " | Fin: " + (fin != null ? fin : "N/A") +
                " | Horas: " + String.format("%.2f", duracionHoras());
    }
}
