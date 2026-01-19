package Views;

import Utils.*;
import Models.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class SdeskCli {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        SistemaUsuario sistemaUsuario = new SistemaUsuario();
        SistemaContrato sistemaContrato = new SistemaContrato();
        SistemaTickets sistemaTickets = new SistemaTickets();

        int opcion;

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        do {
            System.out.println("==== SERVICE DESK UDLA ====");
            System.out.println("1. Registrar empresa");
            System.out.println("2. Registrar técnico");
            System.out.println("3. Registrar usuarios");
            System.out.println("4. Administrar usuario - técnico");
            System.out.println("5. Crear ticket");
            System.out.println("6. Asignar técnico a ticket");
            System.out.println("7. Cambiar estado ticket");
            System.out.println("8. Consultar ticket");
            System.out.println("9. Contratos");
            System.out.println("10. Bitácora de soluciones");
            System.out.println("11. Reportes");
            System.out.println("12. Salir");

            while (true) {
                System.out.print("Seleccione una opción: ");
                try {
                    opcion = Integer.parseInt(sc.nextLine());
                    if (opcion < 1 || opcion > 12) {
                        System.out.println("Opción inválida. Intente nuevamente.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Entrada inválida. Ingrese un número.");
                }
            }

            switch (opcion) {
                case 1: {
                    try {
                        String ruc;
                        while (true) {
                            System.out.print("RUC: ");
                            ruc = sc.nextLine().trim();
                            try {
                                if (!ruc.matches("\\d{10,13}")) throw new IllegalArgumentException("RUC inválido (10–13 dígitos).");
                                if (sistemaContrato.buscarEmpresaPorRuc(ruc) != null) {
                                    System.out.println("Error: Ya existe una empresa con ese RUC. Ingrese otro RUC.");
                                    continue;
                                }
                                break;
                            } catch (IllegalArgumentException e) {
                                System.out.println("Error: " + e.getMessage());
                            }
                        }

                        System.out.print("Razón Social: ");
                        String razonSocial = sc.nextLine();
                        System.out.print("Representante: ");
                        String representante = sc.nextLine();
                        System.out.print("Dirección: ");
                        String direccion = sc.nextLine();

                        Empresa empresa = new Empresa(ruc, razonSocial, representante, direccion);

                        System.out.println("Seleccione el tipo de contrato");
                        System.out.println("1. Básico");
                        System.out.println("2. Experto");
                        System.out.print(">> ");
                        int tipoSel = Integer.parseInt(sc.nextLine());
                        TipoContrato tipo = (tipoSel == 1) ? TipoContrato.BASICO : TipoContrato.EXPERTO;

                        System.out.print("Fecha inicio (DD-MM-YYYY): ");
                        LocalDate inicio = LocalDate.parse(sc.nextLine(), dateFormatter);
                        System.out.print("Fecha fin (DD-MM-YYYY): ");
                        LocalDate fin = LocalDate.parse(sc.nextLine(), dateFormatter);
                        System.out.print("Tarifa básica: ");
                        double tarifaBasica = Double.parseDouble(sc.nextLine());
                        Double tarifaExperta = null;
                        if (tipo == TipoContrato.EXPERTO) {
                            System.out.print("Tarifa experta: ");
                            tarifaExperta = Double.parseDouble(sc.nextLine());
                        }

                        String numeroContrato = String.format("C-%03d", sistemaContrato.getContratos().size() + 1);
                        sistemaContrato.crearContrato(numeroContrato, empresa, tipo, inicio, fin, tarifaBasica, tarifaExperta);

                        System.out.println("== Contrato No. " + numeroContrato + " ==");
                        System.out.println("RUC: " + ruc);
                        System.out.println("Razón Social: " + razonSocial);
                        System.out.println("Representante: " + representante);
                        System.out.println("Dirección: " + direccion);
                        System.out.println("Fecha inicio de contrato: " + inicio.format(dateFormatter));
                        System.out.println("Fecha de expiración de contrato: " + fin.format(dateFormatter));
                        System.out.println("Empresa registrada correctamente.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error inesperado: " + e.getMessage());
                    }
                } break;

                case 2: {
                    try {
                        String id;
                        while (true) {
                            System.out.print("ID (solo números): ");
                            id = sc.nextLine().trim();
                            if (!id.matches("\\d+")) {
                                System.out.println("Error: El ID debe contener solo números.");
                                continue;
                            }
                            if (sistemaUsuario.consultar(id) != null) {
                                System.out.println("Error: Ya existe un usuario/tecnico con ese ID.");
                                continue;
                            }
                            break;
                        }

                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();
                        System.out.print("Correo: ");
                        String correo = sc.nextLine();

                        TecnicoTI tecnico = new TecnicoTI(id, nombre, correo);
                        sistemaUsuario.crear(tecnico);
                        System.out.println("Técnico registrado correctamente.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error inesperado: " + e.getMessage());
                    }
                } break;

                case 3: {
                    try {
                        List<Contrato> listaContratos = sistemaContrato.getContratos();
                        if (listaContratos.isEmpty()) {
                            System.out.println("No hay empresas registradas.");
                            break;
                        }

                        System.out.println("Seleccione la empresa donde quiere registrar el usuario:");
                        System.out.println("#   RUC              Razón Social");
                        for (int i = 0; i < listaContratos.size(); i++) {
                            Empresa emp = listaContratos.get(i).getEmpresa();
                            System.out.printf("%d   %s   %s%n", (i + 1), emp.getRuc(), emp.getRazonSocial());
                        }

                        int seleccion;
                        while (true) {
                            System.out.print(">> ");
                            try {
                                seleccion = Integer.parseInt(sc.nextLine());
                                if (seleccion < 1 || seleccion > listaContratos.size()) {
                                    System.out.println("Selección inválida. Intente nuevamente.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }

                        Empresa empresaSel = listaContratos.get(seleccion - 1).getEmpresa();

                        String id;
                        while (true) {
                            System.out.print("ID (solo números): ");
                            id = sc.nextLine().trim();
                            if (!id.matches("\\d+")) {
                                System.out.println("Error: El ID debe contener solo números.");
                                continue;
                            }
                            if (sistemaUsuario.consultar(id) != null) {
                                System.out.println("Error: Ya existe un usuario con ese ID.");
                                continue;
                            }
                            break;
                        }

                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();
                        System.out.print("Correo: ");
                        String correo = sc.nextLine();

                        int areaSel;
                        while (true) {
                            System.out.print("Área (1. VENTAS, 2. CONTABILIDAD, 3. ADMINISTRACION, 4. MARKETING):");
                            try {
                                areaSel = Integer.parseInt(sc.nextLine());
                                if (areaSel < 1 || areaSel > AreaUsuario.values().length) {
                                    System.out.println("Selección inválida.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }
                        AreaUsuario area = AreaUsuario.values()[areaSel - 1];

                        int tipoEqSel;
                        while (true) {
                            System.out.print("Tipo de equipo (1. PC, 2. Portátil): ");
                            try {
                                tipoEqSel = Integer.parseInt(sc.nextLine());
                                if (tipoEqSel != 1 && tipoEqSel != 2) {
                                    System.out.println("Selección inválida.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }
                        String tipoEquipo = (tipoEqSel == 1) ? "PC" : "Portátil";

                        Empleado empNuevo = new Empleado(id, nombre, correo, area, tipoEquipo, empresaSel);
                        sistemaUsuario.crear(empNuevo);

                        System.out.println("Usuario registrado en empresa " + empresaSel.getRazonSocial());
                    } catch (Exception e) {
                        System.out.println("Error al registrar usuario: " + e.getMessage());
                    }
                } break;

                case 4: {
                    try {
                        int grupo;
                        while (true) {
                            System.out.println("Seleccione el grupo que desea administrar");
                            System.out.println("1. Técnico");
                            System.out.println("2. Usuarios");
                            System.out.print(">> ");
                            try {
                                grupo = Integer.parseInt(sc.nextLine());
                                if (grupo != 1 && grupo != 2) {
                                    System.out.println("Opción inválida. Intente nuevamente.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }

                        if (grupo == 1) {
                            int accion;
                            while (true) {
                                System.out.println("Seleccione la acción");
                                System.out.println("1. Modificar");
                                System.out.println("2. Eliminar");
                                System.out.println("3. Consultar");
                                System.out.print(">> ");
                                try {
                                    accion = Integer.parseInt(sc.nextLine());
                                    if (accion < 1 || accion > 3) {
                                        System.out.println("Opción inválida. Intente nuevamente.");
                                        continue;
                                    }
                                    break;
                                } catch (NumberFormatException e) {
                                    System.out.println("Entrada inválida. Ingrese un número.");
                                }
                            }

                            if (accion == 1) {
                                System.out.print("Ingrese ID del técnico a modificar: ");
                                String id = sc.nextLine();
                                Usuario u = sistemaUsuario.consultar(id);
                                if (!(u instanceof TecnicoTI)) {
                                    System.out.println("Técnico no encontrado.");
                                } else {
                                    System.out.print("Nuevo nombre: ");
                                    String nuevoNombre = sc.nextLine();
                                    System.out.print("Nuevo correo: ");
                                    String nuevoCorreo = sc.nextLine();
                                    u.setNombre(nuevoNombre);
                                    u.setCorreo(nuevoCorreo);
                                    System.out.println("Técnico modificado correctamente.");
                                }
                            } else if (accion == 2) {
                                System.out.print("Ingrese ID del técnico a eliminar: ");
                                String id = sc.nextLine();
                                Usuario u = sistemaUsuario.consultar(id);
                                if (!(u instanceof TecnicoTI)) {
                                    System.out.println("Técnico no encontrado.");
                                } else {
                                    u.setEstado(EstadoUsuario.ELIMINADO);
                                    System.out.println("Técnico eliminado (estado ELIMINADO).");
                                }
                            } else if (accion == 3) {
                                System.out.println("ID\tNombre\tCorreo\tEstado");
                                for (Usuario u : sistemaUsuario.getUsuarios()) {
                                    if (u instanceof TecnicoTI) {
                                        System.out.printf("%s\t%s\t%s\t%s\n", u.getId(), u.getNombre(), u.getCorreo(), u.getEstado());
                                    }
                                }
                            }

                        } else {
                            List<Contrato> listaContratos = sistemaContrato.getContratos();
                            if (listaContratos.isEmpty()) {
                                System.out.println("No hay empresas registradas.");
                                break;
                            }
                            System.out.println("Seleccione la empresa:");
                            for (int i = 0; i < listaContratos.size(); i++) {
                                Empresa emp = listaContratos.get(i).getEmpresa();
                                System.out.printf("%d. %s%n", (i + 1), emp.getRazonSocial());
                            }

                            int sel;
                            while (true) {
                                System.out.print(">> ");
                                try {
                                    sel = Integer.parseInt(sc.nextLine());
                                    if (sel < 1 || sel > listaContratos.size()) {
                                        System.out.println("Selección inválida.");
                                        continue;
                                    }
                                    break;
                                } catch (NumberFormatException e) {
                                    System.out.println("Entrada inválida. Ingrese un número.");
                                }
                            }
                            Empresa empresaSel = listaContratos.get(sel - 1).getEmpresa();

                            int accion;
                            while (true) {
                                System.out.println("Seleccione la acción");
                                System.out.println("1. Modificar");
                                System.out.println("2. Eliminar");
                                System.out.println("3. Consultar");
                                System.out.print(">> ");
                                try {
                                    accion = Integer.parseInt(sc.nextLine());
                                    if (accion < 1 || accion > 3) {
                                        System.out.println("Opción inválida. Intente nuevamente.");
                                        continue;
                                    }
                                    break;
                                } catch (NumberFormatException e) {
                                    System.out.println("Entrada inválida. Ingrese un número.");
                                }
                            }

                            if (accion == 1) {
                                System.out.print("Ingrese ID del usuario a modificar: ");
                                String id = sc.nextLine();
                                Usuario u = sistemaUsuario.consultar(id);
                                if (u == null || !(u instanceof Empleado) || !((Empleado) u).getEmpresa().equals(empresaSel)) {
                                    System.out.println("Usuario no encontrado en la empresa seleccionada.");
                                } else {
                                    System.out.print("Nuevo nombre: ");
                                    String nuevoNombre = sc.nextLine();
                                    System.out.print("Nuevo correo: ");
                                    String nuevoCorreo = sc.nextLine();
                                    u.setNombre(nuevoNombre);
                                    u.setCorreo(nuevoCorreo);
                                    System.out.println("Usuario modificado correctamente.");
                                }
                            } else if (accion == 2) {
                                System.out.print("Ingrese ID del usuario a eliminar: ");
                                String id = sc.nextLine();
                                Usuario u = sistemaUsuario.consultar(id);
                                if (u == null || !(u instanceof Empleado) || !((Empleado) u).getEmpresa().equals(empresaSel)) {
                                    System.out.println("Usuario no encontrado en la empresa seleccionada.");
                                } else {
                                    u.setEstado(EstadoUsuario.ELIMINADO);
                                    System.out.println("Usuario eliminado (estado ELIMINADO).");
                                }
                            } else if (accion == 3) {
                                System.out.println("ID\tNombre\tCorreo\tÁrea\tEquipo\tEstado");
                                for (Usuario u : sistemaUsuario.getUsuarios()) {
                                    if (u instanceof Empleado) {
                                        Empleado emp = (Empleado) u;
                                        if (emp.getEmpresa().equals(empresaSel)) {
                                            System.out.printf("%s\t%s\t%s\t%s\t%s\t%s\n",
                                                    emp.getId(), emp.getNombre(), emp.getCorreo(), emp.getArea(), emp.getTipoEquipo(), emp.getEstado());
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                } break;

                case 5: {
                    try {
                        List<Contrato> listaContratos = sistemaContrato.getContratos();
                        if (listaContratos.isEmpty()) {
                            System.out.println("No hay empresas registradas.");
                            break;
                        }

                        System.out.println("Seleccione empresa:");
                        for (int i = 0; i < listaContratos.size(); i++) {
                            Empresa emp = listaContratos.get(i).getEmpresa();
                            System.out.printf("%d. %s%n", (i + 1), emp.getRazonSocial());
                        }

                        int sel;
                        while (true) {
                            System.out.print(">> ");
                            try {
                                sel = Integer.parseInt(sc.nextLine());
                                if (sel < 1 || sel > listaContratos.size()) {
                                    System.out.println("Selección inválida.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }
                        Empresa empresaSel = listaContratos.get(sel - 1).getEmpresa();

                        // ID del usuario
                        System.out.print("ID usuario que reporta: ");
                        String idUsuario = sc.nextLine();
                        Usuario usuario = sistemaUsuario.consultar(idUsuario);
                        if (usuario == null || !(usuario instanceof Empleado) || !((Empleado) usuario).getEmpresa().equals(empresaSel)) {
                            System.out.println("Usuario no encontrado o no pertenece a la empresa seleccionada.");
                            break;
                        }

                        // Seleccionar categoría primero
                        System.out.println("Seleccione la categoría del ticket:");
                        CategoriaProblema[] categorias = CategoriaProblema.values();
                        int index = 1;
                        for (CategoriaProblema c : categorias) {
                            if (empresaSel.getContrato().categoriaPermitida(c)) {
                                System.out.printf("%d. %s%n", index++, c);
                            }
                        }

                        int catSel;
                        while (true) {
                            System.out.print(">> ");
                            try {
                                catSel = Integer.parseInt(sc.nextLine());
                                if (catSel < 1 || catSel >= index) {
                                    System.out.println("Selección inválida.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }

                        // Después pedir descripción
                        System.out.print("Descripción: ");
                        String descripcion = sc.nextLine();

                        // Seleccionar fecha de creación (DD-MM-YYYY)
                        System.out.print("Fecha de creación (DD-MM-YYYY): ");
                        LocalDate fechaCreacion = LocalDate.parse(sc.nextLine(), dateFormatter);

                        // Crear ticket y establecer fecha de creación
                        sistemaTickets.crearTicket(descripcion, usuario, empresaSel);
                        List<Ticket> todos = sistemaTickets.getTodosTickets();
                        Ticket ultimo = todos.get(todos.size() - 1);
                        ultimo.setFechaCreacion(fechaCreacion);

                        // Asignar categoría elegido
                        index = 1;
                        CategoriaProblema elegido = null;
                        for (CategoriaProblema c : categorias) {
                            if (empresaSel.getContrato().categoriaPermitida(c)) {
                                if (index == catSel) elegido = c;
                                index++;
                            }
                        }
                        if (elegido == null) {
                            System.out.println("Categoría inválida para el contrato.");
                            break;
                        }
                        sistemaTickets.asignarCategoria(ultimo.getIdTicket(), elegido);

                        System.out.println("=== No. Ticket: " + String.format("%03d", ultimo.getIdTicket()) + " ===");
                        System.out.println("Fecha creación: " + fechaCreacion.format(dateFormatter));
                        System.out.println("Ticket creado exitosamente!");
                    } catch (CategoriaNoPermitidaException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al crear ticket: " + e.getMessage());
                    }
                } break;

                case 6: {
                    try {
                        System.out.println("Tickets disponibles (estado INICIADO):");
                        System.out.println(sistemaTickets.listarTicketsIniciados());
                        System.out.print("Ingrese el No. de ticket: ");
                        int idTicket = Integer.parseInt(sc.nextLine());

                        System.out.println("Técnicos disponibles:");
                        System.out.println("ID\tNombre\tEstado");
                        for (Usuario u : sistemaUsuario.getUsuarios()) {
                            if (u instanceof TecnicoTI && u.getEstado() == EstadoUsuario.ACTIVO) {
                                System.out.printf("%s\t%s\t%s\n", u.getId(), u.getNombre(), u.getEstado());
                            }
                        }
                        System.out.print("Ingrese el ID del técnico: ");
                        String idTecnico = sc.nextLine();
                        Usuario u = sistemaUsuario.consultar(idTecnico);

                        if (!(u instanceof TecnicoTI)) {
                            System.out.println("El usuario no es técnico TI.");
                            break;
                        }

                        // Validación de 3 tickets EN_REVISION en la misma fecha (con base en segmentos abiertos)
                        int contador = 0;
                        for (Ticket t : sistemaTickets.getTodosTickets()) {
                            if (t.getTecnicoAsignado() != null && t.getTecnicoAsignado().equals(u)
                                    && t.getEstado() == EstadoTicket.EN_REVISION) {
                                // si tiene un segmento abierto, usamos la fecha del inicio del segmento
                                List<SegmentoTrabajo> segs = t.getSegmentos();
                                if (!segs.isEmpty()) {
                                    LocalDate d = segs.get(segs.size()-1).getInicio().toLocalDate();
                                    // comparar con fecha de hoy
                                    if (d.equals(LocalDate.now())) contador++;
                                }
                            }
                        }
                        if (contador >= 3) {
                            System.out.println("El técnico ya tiene 3 o más tickets en revisión en la fecha de hoy.");
                            break;
                        }

                        // Asignar sin pedir fecha/hora (no se inicia segmento aquí)
                        sistemaTickets.asignarTecnico(idTicket, (TecnicoTI) u, null);
                        System.out.println("Técnico " + idTecnico + " asignado correctamente al ticket " + String.format("%03d", idTicket));
                    } catch (TicketNotFoundException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error inesperado: " + e.getMessage());
                    }
                } break;

                case 7: {
                    System.out.println("Seleccione acción:");
                    System.out.println("1. Finalizar");
                    System.out.println("2. Posponer");
                    int accion;
                    while (true) {
                        System.out.print(">> ");
                        try {
                            accion = Integer.parseInt(sc.nextLine());
                            if (accion < 1 || accion > 2) {
                                System.out.println("Opción inválida. Intente nuevamente.");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("Entrada inválida. Ingrese un número.");
                        }
                    }

                    try {
                        if (accion == 1) {
                            // Mostrar tickets EN_REVISION y POSPUESTO para finalizar
                            System.out.println("Tickets disponibles para finalizar (EN_REVISION/POSPUESTO):");
                            System.out.println("No\tEmpresa\tUsuario\tEstado\tTécnico\tFechaCreación\tDescripción");
                            for (Ticket t : sistemaTickets.getTodosTickets()) {
                                if (t.getEstado() == EstadoTicket.EN_REVISION || t.getEstado() == EstadoTicket.POSPUESTO) {
                                    System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\t%s\n", t.getIdTicket(), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getFechaCreacion().format(dateFormatter), t.getDescripcion());
                                }
                            }

                            System.out.print("Ingrese el número de ticket a finalizar: ");
                            int idTicket = Integer.parseInt(sc.nextLine());

                            // Pedir fecha/hora de visita (inicio visita)
                            System.out.print("Ingrese fecha de visita (DD-MM-YYYY): ");
                            LocalDate fechaVisita = LocalDate.parse(sc.nextLine(), dateFormatter);
                            System.out.print("Ingrese hora de inicio visita (HH:mm): ");
                            LocalTime horaInicio = LocalTime.parse(sc.nextLine(), timeFormatter);

                            // Iniciar segmento con fecha/hora de visita
                            Ticket tFin = sistemaTickets.consultarTicket(idTicket);
                            if (tFin.getEstado() == EstadoTicket.POSPUESTO) {
                                // si estaba pospuesto, al retomar no pedimos fecha, pero ahora iniciamos segmento con fechaVisita/horaInicio
                                tFin.iniciarSegmento(LocalDateTime.of(fechaVisita, horaInicio));
                            } else if (tFin.getEstado() == EstadoTicket.EN_REVISION) {
                                // iniciar segmento si no hay segmento abierto
                                if (tFin.getSegmentos().isEmpty() || tFin.getSegmentos().get(tFin.getSegmentos().size()-1).getFin()!=null) {
                                    tFin.iniciarSegmento(LocalDateTime.of(fechaVisita, horaInicio));
                                }
                            }

                            System.out.print("Método de solución: ");
                            String metodo = sc.nextLine();

                            System.out.print("Ingrese fecha de finalización (DD-MM-YYYY): ");
                            LocalDate fechaFin = LocalDate.parse(sc.nextLine(), dateFormatter);
                            System.out.print("Ingrese hora de finalización (HH:mm): ");
                            LocalTime horaFin = LocalTime.parse(sc.nextLine(), timeFormatter);

                            System.out.println("Se solucionó (1. Sí / 2. No): ");
                            int solucionadoSel = Integer.parseInt(sc.nextLine());
                            boolean solucionado = (solucionadoSel == 1);

                            sistemaTickets.finalizarTicket(idTicket, metodo, LocalDateTime.of(fechaFin, horaFin), solucionado);
                            System.out.println("Ticket finalizado correctamente.");

                        } else if (accion == 2) {
                            // Posponer: mostrar tickets EN_REVISION
                            System.out.println("Tickets en revisión (disponibles para posponer):");
                            System.out.println("No\tEmpresa\tUsuario\tTécnico\tFechaCreación\tDescripción");
                            for (Ticket t : sistemaTickets.getTodosTickets()) {
                                if (t.getEstado() == EstadoTicket.EN_REVISION) {
                                    System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\n", t.getIdTicket(), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getFechaCreacion().format(dateFormatter), t.getDescripcion());
                                }
                            }

                            System.out.print("Ingrese el número de ticket a posponer: ");
                            int idTicket = Integer.parseInt(sc.nextLine());

                            System.out.print("Ingrese fecha de visita (DD-MM-YYYY): ");
                            LocalDate fechaVisita = LocalDate.parse(sc.nextLine(), dateFormatter);
                            System.out.print("Ingrese hora de inicio visita (HH:mm): ");
                            LocalTime horaInicio = LocalTime.parse(sc.nextLine(), timeFormatter);

                            // iniciar segmento si no existe
                            Ticket tPos = sistemaTickets.consultarTicket(idTicket);
                            if (tPos.getSegmentos().isEmpty() || tPos.getSegmentos().get(tPos.getSegmentos().size()-1).getFin()!=null) {
                                tPos.iniciarSegmento(LocalDateTime.of(fechaVisita, horaInicio));
                            }

                            System.out.print("Motivo: ");
                            String motivo = sc.nextLine();

                            System.out.print("Ingrese fecha que se pospone (DD-MM-YYYY): ");
                            LocalDate fechaPos = LocalDate.parse(sc.nextLine(), dateFormatter);
                            System.out.print("Ingrese hora que se pospone (HH:mm): ");
                            LocalTime horaPos = LocalTime.parse(sc.nextLine(), timeFormatter);

                            sistemaTickets.posponerTicket(idTicket, motivo, LocalDateTime.of(fechaPos, horaPos));
                            System.out.println("Ticket pospuesto correctamente.");

                        }
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                } break;

                case 8: {
                    try {
                        int tipoConsulta;
                        while (true) {
                            System.out.println("Seleccione tipo de consulta:");
                            System.out.println("1. Por Ticket");
                            System.out.println("2. Por Técnico");
                            System.out.println("3. Por Empresa");
                            System.out.print(">> ");
                            try {
                                tipoConsulta = Integer.parseInt(sc.nextLine());
                                if (tipoConsulta < 1 || tipoConsulta > 3) {
                                    System.out.println("Opción inválida. Intente nuevamente.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }

                        if (tipoConsulta == 1) {
                            int subSel;
                            while (true) {
                                System.out.println("Seleccione la consulta:");
                                System.out.println("1. Individual");
                                System.out.println("2. Por Estado");
                                System.out.println("3. Todos");
                                System.out.print(">> ");
                                try {
                                    subSel = Integer.parseInt(sc.nextLine());
                                    if (subSel < 1 || subSel > 3) {
                                        System.out.println("Opción inválida. Intente nuevamente.");
                                        continue;
                                    }
                                    break;
                                } catch (NumberFormatException e) {
                                    System.out.println("Entrada inválida. Ingrese un número.");
                                }
                            }

                            if (subSel == 1) {
                                System.out.print("Ingrese el número de ticket: ");
                                int idTicket = Integer.parseInt(sc.nextLine());
                                Ticket t = sistemaTickets.consultarTicket(idTicket);
                                // Mostrar en formato tabla
                                System.out.println("No. Ticket\tEmpresa\tUsuario\tEstado\tCategoría\tTécnico\tDescripción\tTotal Horas\tCosto");
                                System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\t%s\t%.2f\t%s\n", t.getIdTicket(), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getCategoria()!=null? t.getCategoria():""), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getDescripcion(), t.calcularHorasTotales(), (t.getCategoria()!=null? String.format("$%.2f", t.calcularCosto()):"N/A"));

                            } else if (subSel == 2) {
                                System.out.println("Seleccione estado:");
                                System.out.println("1. Iniciado");
                                System.out.println("2. En Revisión");
                                System.out.println("3. Pospuesto");
                                System.out.println("4. Finalizado");
                                System.out.print(">> ");
                                int estSel = Integer.parseInt(sc.nextLine());
                                EstadoTicket estado = EstadoTicket.values()[estSel - 1];

                                System.out.println("No. Ticket\tEmpresa\tUsuario\tEstado\tCategoría\tTécnico\tTotal Horas\tCosto");
                                for (Ticket t : sistemaTickets.getTodosTickets()) {
                                    if (t.getEstado() == estado) {
                                        System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\t%.2f\t%s\n", t.getIdTicket(), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getCategoria()!=null? t.getCategoria():""), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.calcularHorasTotales(), (t.getCategoria()!=null? String.format("$%.2f", t.calcularCosto()):"N/A"));
                                    }
                                }
                            } else if (subSel == 3) {
                                System.out.println("No. Ticket\tEmpresa\tUsuario\tEstado\tCategoría\tTécnico\tTotal Horas\tCosto");
                                for (Ticket t : sistemaTickets.getTodosTickets()) {
                                    System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\t%.2f\t%s\n", t.getIdTicket(), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getCategoria()!=null? t.getCategoria():""), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.calcularHorasTotales(), (t.getCategoria()!=null? String.format("$%.2f", t.calcularCosto()):"N/A"));
                                }
                            }

                        } else if (tipoConsulta == 2) {
                            System.out.print("Ingrese el ID del técnico: ");
                            String idTecnico = sc.nextLine();
                            Usuario u = sistemaUsuario.consultar(idTecnico);
                            if (u instanceof TecnicoTI) {
                                System.out.println("No. Ticket\tEmpresa\tEstado\tDetalle\tSolucionado\tTotal Horas");
                                for (Ticket t : sistemaTickets.getTodosTickets()) {
                                    if (t.getTecnicoAsignado() != null && t.getTecnicoAsignado().equals(u)) {
                                        System.out.printf("%03d\t%s\t%s\t%s\t%s\t%.2f\n", t.getIdTicket(), t.getEmpresa().getRazonSocial(), t.getEstado(), t.getDescripcion(), t.isSolucionado() ? "Si" : "No", t.calcularHorasTotales());
                                    }
                                }
                            } else {
                                System.out.println("El usuario no es técnico TI.");
                            }
                        } else if (tipoConsulta == 3) {
                            List<Contrato> listaContratos = sistemaContrato.getContratos();
                            System.out.println("Seleccione empresa:");
                            for (int i = 0; i < listaContratos.size(); i++) {
                                Empresa emp = listaContratos.get(i).getEmpresa();
                                System.out.printf("%d. %s%n", (i + 1), emp.getRazonSocial());
                            }
                            System.out.print(">> ");
                            int sel = Integer.parseInt(sc.nextLine());
                            Empresa empresaSel = listaContratos.get(sel - 1).getEmpresa();

                            System.out.println("== Tickets Empresa " + empresaSel.getRazonSocial() + " ==");
                            System.out.println("No. Ticket\tUsuario\tÁrea\tTécnico\tEstado\tFechaCreación\tTotal Horas\tCosto");
                            for (Ticket t : sistemaTickets.getTodosTickets()) {
                                if (t.getEmpresa().equals(empresaSel)) {
                                    System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\t%.2f\t%s\n", t.getIdTicket(), t.getUsuarioReporta().getNombre(), t.getUsuarioReporta().getArea(), (t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getNombre() : ""), t.getEstado(), t.getFechaCreacion().format(dateFormatter), t.calcularHorasTotales(), (t.getCategoria()!=null? String.format("$%.2f", t.calcularCosto()):"N/A"));
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                } break;

                case 9: {
                    try {
                        int accion;
                        while (true) {
                            System.out.println("Seleccione acción:");
                            System.out.println("1. Consultar");
                            System.out.println("2. Renovar");
                            System.out.println("3. Finalizar");
                            System.out.print(">> ");
                            try {
                                accion = Integer.parseInt(sc.nextLine());
                                if (accion < 1 || accion > 3) {
                                    System.out.println("Opción inválida. Intente nuevamente.");
                                    continue;
                                }
                                break;
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Ingrese un número.");
                            }
                        }

                        if (accion == 1) {
                            int subSel;
                            while (true) {
                                System.out.println("Seleccione consulta:");
                                System.out.println("1. Individual");
                                System.out.println("2. Todos");
                                System.out.print(">> ");
                                try {
                                    subSel = Integer.parseInt(sc.nextLine());
                                    if (subSel < 1 || subSel > 2) {
                                        System.out.println("Opción inválida. Intente nuevamente.");
                                        continue;
                                    }
                                    break;
                                } catch (NumberFormatException e) {
                                    System.out.println("Entrada inválida. Ingrese un número.");
                                }
                            }

                            if (subSel == 1) {
                                System.out.print("Ingrese RUC de la empresa: ");
                                String ruc = sc.nextLine();
                                Empresa emp = sistemaContrato.buscarEmpresaPorRuc(ruc);
                                if (emp != null) {
                                    // Mostrar información del contrato en formato tabla
                                    Contrato c = emp.getContrato();
                                    System.out.println("No. Contrato\tEmpresa\tEstado\tFecha Inicio\tFecha Fin\tTipo\tTarifa Básica\tTarifa Experta\tTickets");
                                    System.out.printf("%s\t%s\t%s\t%s\t%s\t%s\t$%.2f\t%s\t%d\n", c.getNumeroContrato(), emp.getRazonSocial(), c.getEstado(), c.getFechaInicio().format(dateFormatter), c.getFechaFin().format(dateFormatter), c.getTipo(), c.getTarifaBasica(), (c.getTipo()==TipoContrato.EXPERTO? String.format("$%.2f", c.getTarifaExperta()):"N/A"), c.getTickets().size());
                                } else {
                                    System.out.println("Empresa no encontrada.");
                                }
                            } else {
                                // Mostrar todos los contratos en formato tabla
                                System.out.println("No. Contrato\tEmpresa\tEstado\tFecha Inicio\tFecha Fin\tTipo\tTarifa Básica\tTarifa Experta\tTickets");
                                for (Contrato c : sistemaContrato.getContratos()) {
                                    System.out.printf("%s\t%s\t%s\t%s\t%s\t%s\t$%.2f\t%s\t%d\n", c.getNumeroContrato(), c.getEmpresa().getRazonSocial(), c.getEstado(), c.getFechaInicio().format(dateFormatter), c.getFechaFin().format(dateFormatter), c.getTipo(), c.getTarifaBasica(), (c.getTipo()==TipoContrato.EXPERTO? String.format("$%.2f", c.getTarifaExperta()):"N/A"), c.getTickets().size());
                                }
                            }
                        } else if (accion == 2) {
                            // Renovar: mostrar contratos expirados
                            System.out.println("Contratos registrados:");
                            System.out.println("No. Contrato\tEmpresa\tEstado\tFecha Inicio\tFecha Fin");
                            for (Contrato c : sistemaContrato.getContratos()) {
                                System.out.printf("%s\t%s\t%s\t%s\t%s\n", c.getNumeroContrato(), c.getEmpresa().getRazonSocial(), c.getEstado(), c.getFechaInicio().format(dateFormatter), c.getFechaFin().format(dateFormatter));
                            }

                            System.out.print("Ingrese el No. de Contrato que desea renovar: ");
                            String num = sc.nextLine();

                            System.out.print("Ingrese nueva fecha de inicio (DD-MM-YYYY): ");
                            LocalDate nuevaInicio = LocalDate.parse(sc.nextLine(), dateFormatter);
                            System.out.print("Ingrese nueva fecha de expiración (DD-MM-YYYY): ");
                            LocalDate nuevaFin = LocalDate.parse(sc.nextLine(), dateFormatter);

                            sistemaContrato.renovarContrato(num, nuevaInicio, nuevaFin);
                            System.out.println("Contrato renovado exitosamente");

                        } else if (accion == 3) {
                            System.out.println("Contratos vigentes/expirados:");
                            System.out.println("No. Contrato\tEmpresa\tEstado\tFecha Inicio\tFecha Fin");
                            for (Contrato c : sistemaContrato.getContratos()) {
                                if (c.getEstado() != EstadoContrato.FINALIZADO) {
                                    System.out.printf("%s\t%s\t%s\t%s\t%s\n", c.getNumeroContrato(), c.getEmpresa().getRazonSocial(), c.getEstado(), c.getFechaInicio().format(dateFormatter), c.getFechaFin().format(dateFormatter));
                                }
                            }
                            System.out.print("Ingrese el No. de Contrato que desea finalizar: ");
                            String num = sc.nextLine();
                            System.out.print("Desea finalizar el contrato (1. Si / 2. No): ");
                            int confirm = Integer.parseInt(sc.nextLine());
                            if (confirm == 1) {
                                System.out.print("Ingrese fecha de finalización (DD-MM-YYYY): ");
                                LocalDate fechaFin = LocalDate.parse(sc.nextLine(), dateFormatter);
                                sistemaContrato.finalizarContrato(num);
                                System.out.println("Contrato finalizado correctamente");
                            } else {
                                System.out.println("Operación cancelada.");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                } break;

                case 10: {
                    try {
                        // Mostrar bitácora en formato tabla: No. Ticket, Categoría, Descripción, Método de Solución
                        Bitacora bit = sistemaTickets.getBitacora();
                        if (bit.estaVacia()) {
                            System.out.println("No hay soluciones registradas.");
                        } else {
                            System.out.println("No. Ticket\tCategoría\tDescripción\tMétodo de Solución");
                            for (Solucion s : bit.getSoluciones()) {
                                // buscar ticket para obtener categoría y descripción
                                Ticket t = sistemaTickets.consultarTicket(s.getIdTicket());
                                System.out.printf("%03d\t%s\t%s\t%s\n", s.getIdTicket(), (t.getCategoria()!=null? t.getCategoria():""), t.getDescripcion(), s.getDescripcionSolucion());
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Error al mostrar bitácora: " + e.getMessage());
                    }
                } break;

                case 11: {
                    try {
                        System.out.println("Seleccione reporte:");
                        System.out.println("1. Reporte F");
                        System.out.println("2. Reporte G");
                        int rep = Integer.parseInt(sc.nextLine());

                        List<Contrato> listaContratos = sistemaContrato.getContratos();
                        if (listaContratos.isEmpty()) {
                            System.out.println("No hay empresas registradas.");
                            break;
                        }

                        System.out.println("Seleccione empresa:");
                        for (int i = 0; i < listaContratos.size(); i++) {
                            Empresa emp = listaContratos.get(i).getEmpresa();
                            System.out.printf("%d. %s%n", (i + 1), emp.getRazonSocial());
                        }
                        System.out.print(">> ");
                        int sel = Integer.parseInt(sc.nextLine());
                        if (sel < 1 || sel > listaContratos.size()) {
                            System.out.println("Selección inválida.");
                            break;
                        }
                        Empresa empresa = listaContratos.get(sel - 1).getEmpresa();

                        if (rep == 1) {
                            System.out.println("Reporte \"F\" SDESK UDLA - Sistema de gestión de TI\n");
                            System.out.println("Empresa: " + empresa.getRazonSocial());
                            System.out.println("Contrato: " + empresa.getContrato().getNumeroContrato());
                            System.out.println("Tipo: " + empresa.getContrato().getTipo());
                            System.out.println("Estado contrato: " + empresa.getContrato().getEstado());
                            System.out.print("Ingrese mes (1-12): ");
                            int mes = Integer.parseInt(sc.nextLine());

                            System.out.println("Valor hora/fracción: $" + String.format("%.2f", empresa.getContrato().getTarifaBasica()));
                            System.out.println("\nSoportes efectuados en el mes");
                            System.out.println("Ticket\tFecha Visita\tFecha Fin\tUsuario\tTecnico\tHora Inicio\tHora Fin\tEstado\tTotal Horas");

                            int totalTickets = 0;
                            double totalHoras = 0.0;
                            for (Ticket t : sistemaTickets.getTodosTickets()) {
                                if (t.getEmpresa().equals(empresa)) {
                                    // Considerar visitas: cada segmento cerrado representa una visita
                                    for (SegmentoTrabajo s : t.getSegmentos()) {
                                        if (s.getFin() != null && s.getInicio().getMonthValue() == mes) {
                                            totalTickets++;
                                            double horas = s.duracionHoras();
                                            totalHoras += horas;
                                            System.out.printf("%03d\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%.2f\n",
                                                    t.getIdTicket(), s.getInicio().toLocalDate().format(dateFormatter), s.getFin().toLocalDate().format(dateFormatter), t.getUsuarioReporta().getNombre(), (t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getNombre() : ""), s.getInicio().toLocalTime(), s.getFin().toLocalTime(), t.getEstado(), horas);
                                        }
                                    }
                                }
                            }
                            System.out.println("\nTotal tickets: " + totalTickets);
                            System.out.println("Total horas mes: " + String.format("%.2f", totalHoras) + " horas");

                        } else if (rep == 2) {
                            System.out.println("Reporte \"G\" SDESK UDLA - Sistema de gestión de TI\n");
                            System.out.println("Empresa: " + empresa.getRazonSocial());
                            System.out.println("Contrato: " + empresa.getContrato().getNumeroContrato());
                            System.out.println("Estado contrato: " + empresa.getContrato().getEstado());
                            System.out.print("Ingrese mes (1-12): ");
                            int mes = Integer.parseInt(sc.nextLine());

                            System.out.println("\nSoportes efectuados en el mes");
                            System.out.println("Ticket\tFecha Creación\tUsuario\tTecnico\tEstado");
                            int total = 0;
                            for (Ticket t : sistemaTickets.getTodosTickets()) {
                                if (t.getEmpresa().equals(empresa) && t.getFechaCreacion().getMonthValue() == mes) {
                                    total++;
                                    System.out.printf("%03d\t%s\t%s\t%s\t%s\n", t.getIdTicket(), t.getFechaCreacion().format(dateFormatter), t.getUsuarioReporta().getNombre(), (t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getNombre() : ""), t.getEstado());
                                }
                            }
                            System.out.println("\nTotal tickets generados: " + total);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al generar reporte: " + e.getMessage());
                    }
                } break;

                case 12: {
                    System.out.println("Saliendo del programa...");
                } break;

                default: {
                    System.out.println("Opción no válida. Intente nuevamente.");
                } break;
            }

            System.out.println();
        } while (opcion != 12);

        sc.close();
    }
}
