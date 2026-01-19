package Utils;

import Models.Contrato;
import Models.Empresa;
import Models.TipoContrato;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SistemaContrato {
    private final List<Contrato> contratos;

    public SistemaContrato() {
        contratos = new ArrayList<>();
    }

    // Crear contrato
    public void crearContrato(String numeroContrato,
                              Empresa empresa,
                              TipoContrato tipo,
                              LocalDate fechaInicio,
                              LocalDate fechaFin,
                              double tarifaBasica,
                              Double tarifaExpertaOpt) {
        // validar RUC único
        if (buscarEmpresaPorRuc(empresa.getRuc()) != null) {
            throw new IllegalArgumentException("Ya existe una empresa con RUC: " + empresa.getRuc());
        }
        Contrato c = new Contrato(numeroContrato, empresa, tipo, fechaInicio, fechaFin, tarifaBasica, tarifaExpertaOpt);
        contratos.add(c);
        empresa.setContrato(c); // relación empresa-contrato
    }

    // Consultar contrato por número
    public Contrato consultarContrato(String numeroContrato) throws ContratoNotFoundException {
        for (Contrato c : contratos) {
            if (c.getNumeroContrato().equals(numeroContrato)) {
                return c;
            }
        }
        throw new ContratoNotFoundException("Contrato con número " + numeroContrato + " no encontrado.");
    }

    // Consultar contrato por empresa
    public Contrato consultarPorEmpresa(Empresa empresa) throws ContratoNotFoundException {
        for (Contrato c : contratos) {
            if (c.getEmpresa().equals(empresa)) {
                return c;
            }
        }
        throw new ContratoNotFoundException("La empresa " + empresa.getRazonSocial() + " no tiene contrato registrado.");
    }

    // Renovar contrato (ahora con nueva fecha inicio y fin)
    public void renovarContrato(String numeroContrato, LocalDate nuevaFechaInicio, LocalDate nuevaFechaFin) throws ContratoNotFoundException {
        Contrato c = consultarContrato(numeroContrato);
        c.renovar(nuevaFechaInicio, nuevaFechaFin);
    }

    // Finalizar contrato
    public void finalizarContrato(String numeroContrato) throws ContratoNotFoundException {
        Contrato c = consultarContrato(numeroContrato);
        c.finalizar();
    }

    // Mostrar todos los contratos
    public String mostrarContratos() {
        if (contratos.isEmpty()) return "No hay contratos registrados.";
        StringBuilder sb = new StringBuilder("=== Lista de Contratos ===\n");
        for (Contrato c : contratos) {
            sb.append(c).append("\n");
        }
        return sb.toString();
    }

    // 🔹 Método adicional: devolver lista de contratos (usado en SdeskCli)
    public List<Contrato> getContratos() {
        return new ArrayList<>(contratos);
    }

    // 🔹 Método adicional: buscar empresa por RUC (usado en SdeskCli)
    public Empresa buscarEmpresaPorRuc(String ruc) {
        for (Contrato c : contratos) {
            if (c.getEmpresa().getRuc().equals(ruc)) {
                return c.getEmpresa();
            }
        }
        return null; // si no existe
    }
}
