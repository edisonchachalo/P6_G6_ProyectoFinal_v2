package Models;

import java.util.ArrayList;
import java.util.List;

public class Bitacora {
    private List<Solucion> soluciones;

    public Bitacora() {
        this.soluciones = new ArrayList<>();
    }

    public void agregarSolucion(Solucion solucion) {
        if (solucion == null) throw new IllegalArgumentException("La solución no puede ser nula.");
        soluciones.add(solucion);
    }

    public List<Solucion> getSoluciones() { return soluciones; }

    public boolean estaVacia() { return soluciones.isEmpty(); }

    @Override
    public String toString() {
        if (soluciones.isEmpty()) return "No hay soluciones registradas.";
        StringBuilder sb = new StringBuilder("=== Bitácora de Soluciones ===\n");
        for (Solucion s : soluciones) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }
}
