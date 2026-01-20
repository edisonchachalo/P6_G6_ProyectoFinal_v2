package Views;

import Models.*;
import Utils.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SdeskGUI extends JFrame {
    private final SistemaUsuario sistemaUsuario = new SistemaUsuario();
    private final SistemaContrato sistemaContrato = new SistemaContrato();
    private final SistemaTickets sistemaTickets = new SistemaTickets();

    private final JPanel mainPanel;
    private final CardLayout cardLayout;
    private final JPanel cardContainer;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    // Tables and models for bottom info
    private final JTable infoTable;
    private final DefaultTableModel infoModel;

    public SdeskGUI() {
        setTitle("SDESK UDLA");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header
        JLabel header = new JLabel("SDESK UDLA", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 28));
        mainPanel.add(header, BorderLayout.NORTH);

        // Left: main buttons
        JPanel leftPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        JButton btnRegistro = new JButton("Registro");
        JButton btnTickets = new JButton("Tickets");
        JButton btnReportes = new JButton("Reportes");
        JButton btnContratos = new JButton("Contratos");
        leftPanel.add(btnRegistro);
        leftPanel.add(btnTickets);
        leftPanel.add(btnReportes);
        leftPanel.add(btnContratos);

        mainPanel.add(leftPanel, BorderLayout.WEST);

        // Card container center
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.add(createHomePanel(), "HOME");
        cardContainer.add(createRegistroPanel(), "REGISTRO");
        cardContainer.add(createTicketsPanel(), "TICKETS");
        cardContainer.add(createReportesPanel(), "REPORTES");
        cardContainer.add(crearTabContratos(), "CONTRATOS");

        mainPanel.add(cardContainer, BorderLayout.CENTER);

        // Bottom info table
        infoModel = new DefaultTableModel();
        infoTable = new JTable(infoModel);
        JScrollPane sp = new JScrollPane(infoTable);
        sp.setPreferredSize(new Dimension(1080, 240));
        mainPanel.add(sp, BorderLayout.SOUTH);

        // Button actions
        btnRegistro.addActionListener(e -> { cardLayout.show(cardContainer, "REGISTRO"); clearInfoTable(); });
        btnTickets.addActionListener(e -> { cardLayout.show(cardContainer, "TICKETS"); clearInfoTable(); });
        btnReportes.addActionListener(e -> { cardLayout.show(cardContainer, "REPORTES"); clearInfoTable(); });
        btnContratos.addActionListener(e -> { cardLayout.show(cardContainer, "CONTRATOS"); clearInfoTable(); });

        add(mainPanel);
    }

    private JPanel createHomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel l = new JLabel("Seleccione una opción en la izquierda", SwingConstants.CENTER);
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    // -------------------- REGISTRO --------------------
    private JPanel createRegistroPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Registrar Empresa", crearTabRegistrarEmpresa());
        tabs.addTab("Registrar Técnico", crearTabRegistrarTecnico());
        tabs.addTab("Registrar Usuario", crearTabRegistrarUsuario());
        tabs.addTab("Administrar Usuario/Técnico", crearTabAdministrar());

        // cuando se cambia de pestaña, actualizar la información mostrada en la tabla inferior (interactivo)
        tabs.addChangeListener(ev -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) { // Registrar Empresa
                refreshInfoEmpresas();
            } else if (idx == 1) { // Registrar Técnico
                refreshInfoTecnicos();
            } else if (idx == 2) { // Registrar Usuario
                // mostrar todos los usuarios registrados (de todas las empresas)
                clearInfoTable();
                infoModel.setColumnIdentifiers(new Object[]{"ID","Nombre","Correo","Área","Equipo","Empresa","Estado"});
                for (Usuario u : sistemaUsuario.getUsuarios()) {
                    if (u instanceof Empleado) {
                        Empleado em = (Empleado) u;
                        infoModel.addRow(new Object[]{em.getId(), em.getNombre(), em.getCorreo(), em.getArea(), em.getTipoEquipo(), em.getEmpresa().getRazonSocial(), em.getEstado()});
                    }
                }
            } else { // Administrar
                clearInfoTable();
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.add(tabs, BorderLayout.CENTER);
        JButton btnBack = new JButton("Volver");
        btnBack.addActionListener(e -> cardLayout.show(cardContainer, "HOME"));
        top.add(btnBack, BorderLayout.SOUTH);

        p.add(top, BorderLayout.CENTER);
        return p;
    }

    // Crear Empresa tab
    private JPanel crearTabRegistrarEmpresa() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);

        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("RUC:"), c);
        c.gridx = 1; JTextField tfRuc = new JTextField(15); panel.add(tfRuc, c);

        c.gridx = 0; c.gridy++; panel.add(new JLabel("Razón Social:"), c);
        c.gridx = 1; JTextField tfRazon = new JTextField(20); panel.add(tfRazon, c);

        c.gridx = 0; c.gridy++; panel.add(new JLabel("Representante:"), c);
        c.gridx = 1; JTextField tfRep = new JTextField(20); panel.add(tfRep, c);

        c.gridx = 0; c.gridy++; panel.add(new JLabel("Dirección:"), c);
        c.gridx = 1; JTextField tfDir = new JTextField(30); panel.add(tfDir, c);

        c.gridx = 0; c.gridy++; panel.add(new JLabel("Tipo de contrato:"), c);
        c.gridx = 1; JComboBox<String> cbTipo = new JComboBox<>(new String[]{"BÁSICO","EXPERTO"}); panel.add(cbTipo, c);

        c.gridx = 0; c.gridy++; panel.add(new JLabel("Fecha inicio (dd-MM-yyyy):"), c);
        c.gridx = 1; JTextField tfInicio = new JTextField(10); tfInicio.setText(LocalDate.now().format(dateFormatter)); panel.add(tfInicio, c);

        c.gridx = 0; c.gridy++; panel.add(new JLabel("Fecha fin (dd-MM-yyyy):"), c);
        c.gridx = 1; JTextField tfFin = new JTextField(10); panel.add(tfFin, c);

        // Tariff fields (show/hide depending on type)
        c.gridx = 0; c.gridy++; JLabel lblTarifaB = new JLabel("Tarifa básica:"); panel.add(lblTarifaB, c);
        c.gridx = 1; JTextField tfTarifa = new JTextField("25.0",8); panel.add(tfTarifa, c);

        c.gridx = 0; c.gridy++; JLabel lblTarifaE = new JLabel("Tarifa experta:"); panel.add(lblTarifaE, c);
        c.gridx = 1; JTextField tfTarifaExp = new JTextField(8); panel.add(tfTarifaExp, c);

        // Initially hide experta for BASICO
        lblTarifaE.setVisible(false); tfTarifaExp.setVisible(false);

        cbTipo.addActionListener(e -> {
            boolean experto = "EXPERTO".equals(cbTipo.getSelectedItem());
            lblTarifaE.setVisible(experto);
            tfTarifaExp.setVisible(experto);
            // ensure tarifa basica visible always
            lblTarifaB.setVisible(true); tfTarifa.setVisible(true);
        });

        c.gridx = 0; c.gridy++; JButton btnCrear = new JButton("Crear Empresa"); panel.add(btnCrear, c);
        c.gridx = 1; JButton btnCancelar = new JButton("Cancelar"); panel.add(btnCancelar, c);
        c.gridx = 2; JButton btnListar = new JButton("Listar Empresas"); panel.add(btnListar, c);

        btnListar.addActionListener(e -> refreshInfoEmpresas());

        btnCrear.addActionListener(e -> {
            try {
                String ruc = tfRuc.getText().trim();
                String rs = tfRazon.getText().trim();
                String rep = tfRep.getText().trim();
                String dir = tfDir.getText().trim();
                String tipo = (String) cbTipo.getSelectedItem();
                LocalDate inicio = LocalDate.parse(tfInicio.getText().trim(), dateFormatter);
                LocalDate fin = LocalDate.parse(tfFin.getText().trim(), dateFormatter);
                double tarifaB = Double.parseDouble(tfTarifa.getText().trim());
                Double tarifaE = null;
                if ("EXPERTO".equals(tipo)) {
                    String texp = tfTarifaExp.getText().trim();
                    if (texp.isEmpty()) throw new IllegalArgumentException("Ingrese tarifa experta para contrato EXPERTO.");
                    tarifaE = Double.parseDouble(texp);
                }
                Empresa emp = new Empresa(ruc, rs, rep, dir);
                String num = String.format("C-%03d", sistemaContrato.getContratos().size() + 1);
                sistemaContrato.crearContrato(num, emp, "BÁSICO".equals(tipo) ? TipoContrato.BASICO : TipoContrato.EXPERTO, inicio, fin, tarifaB, tarifaE);
                JOptionPane.showMessageDialog(this, "Empresa y contrato registrados: " + num);
                // clear fields
                tfRuc.setText(""); tfRazon.setText(""); tfRep.setText(""); tfDir.setText(""); tfInicio.setText(LocalDate.now().format(dateFormatter)); tfFin.setText(""); tfTarifa.setText("25.0"); tfTarifaExp.setText("");
                // refresh combos in other forms
                refreshAllCompanyCombos();
                refreshInfoEmpresas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        btnCancelar.addActionListener(e -> {
            tfRuc.setText(""); tfRazon.setText(""); tfRep.setText(""); tfDir.setText(""); tfInicio.setText(LocalDate.now().format(dateFormatter)); tfFin.setText(""); tfTarifa.setText("25.0"); tfTarifaExp.setText("");
        });

        return panel;
    }

    // Registrar Técnico
    private JPanel crearTabRegistrarTecnico() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; p.add(new JLabel("ID (números):"), c);
        c.gridx=1; JTextField tfId = new JTextField(12); p.add(tfId, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Nombre:"), c);
        c.gridx=1; JTextField tfNombre = new JTextField(20); p.add(tfNombre, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Correo:"), c);
        c.gridx=1; JTextField tfCorreo = new JTextField(20); p.add(tfCorreo, c);
        c.gridx=0; c.gridy++; JButton btnCrear = new JButton("Registrar Técnico"); p.add(btnCrear, c);
        c.gridx=1; JButton btnCancelar = new JButton("Cancelar"); p.add(btnCancelar, c);

        btnCrear.addActionListener(e -> {
            try {
                String id = tfId.getText().trim();
                String nombre = tfNombre.getText().trim();
                String correo = tfCorreo.getText().trim();
                TecnicoTI tec = new TecnicoTI(id, nombre, correo);
                sistemaUsuario.crear(tec);
                JOptionPane.showMessageDialog(this, "Técnico registrado");
                // clear
                tfId.setText(""); tfNombre.setText(""); tfCorreo.setText("");
                refreshAllTechCombos();
                refreshInfoTecnicos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        btnCancelar.addActionListener(e -> { tfId.setText(""); tfNombre.setText(""); tfCorreo.setText(""); });

        return p;
    }

    // Registrar Usuario
    private JPanel crearTabRegistrarUsuario() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(4,4,4,4);

        c.gridx=0; c.gridy=0; p.add(new JLabel("Seleccionar Empresa:"), c);
        c.gridx=1; JComboBox<String> cbEmpresas = new JComboBox<>(); JButton btnRefreshEmp = new JButton("Actualizar Empresas"); JTextField tfRuc = new JTextField(12);
        JPanel ep = new JPanel(); ep.add(cbEmpresas); ep.add(btnRefreshEmp); ep.add(new JLabel("RUC:")); ep.add(tfRuc);
        c.gridx=1; p.add(ep, c);
        // combo de categorías para el formulario de creación de ticket
        refreshCompanyComboNames(cbEmpresas);
        cbEmpresas.addActionListener(e -> {
            String name = (String) cbEmpresas.getSelectedItem(); if (name==null) return;
            Empresa emp = getEmpresaByName(name); if (emp==null) return; tfRuc.setText(emp.getRuc());
            // no mostrar categorías aquí (la categoría se selecciona al crear tickets)
            refreshInfoUsuarios(emp);
        });
        btnRefreshEmp.addActionListener(e -> refreshCompanyComboNames(cbEmpresas));

        c.gridx=0; c.gridy++; p.add(new JLabel("ID (números):"), c);
        c.gridx=1; JTextField tfId = new JTextField(12); p.add(tfId, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Nombre:"), c);
        c.gridx=1; JTextField tfNombre = new JTextField(20); p.add(tfNombre, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Correo:"), c);
        c.gridx=1; JTextField tfCorreo = new JTextField(20); p.add(tfCorreo, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Área:"), c);
        c.gridx=1; JComboBox<AreaUsuario> cbArea = new JComboBox<>(AreaUsuario.values()); p.add(cbArea, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Tipo equipo:"), c);
        c.gridx=1; JComboBox<String> cbEquipo = new JComboBox<>(new String[]{"PC","Portátil"}); p.add(cbEquipo, c);
        c.gridx=0; c.gridy++; JButton btnCrear = new JButton("Registrar Usuario"); p.add(btnCrear, c);
        c.gridx=1; JButton btnCancelar = new JButton("Cancelar"); p.add(btnCancelar, c);

        btnCrear.addActionListener(e -> {
            try {
                String rucSel = (String) cbEmpresas.getSelectedItem();
                String rucInput = tfRuc.getText().trim();
                String ruc = !rucInput.isEmpty() ? rucInput : rucSel;
                if (ruc == null) throw new IllegalArgumentException("Debe seleccionar o ingresar una empresa (RUC).");
                Empresa emp = sistemaContrato.buscarEmpresaPorRuc(ruc);
                if (emp == null) throw new IllegalArgumentException("Empresa no encontrada: " + ruc);
                String id = tfId.getText().trim();
                String nombre = tfNombre.getText().trim();
                String correo = tfCorreo.getText().trim();
                AreaUsuario area = (AreaUsuario) cbArea.getSelectedItem();
                String tipoEquipo = (String) cbEquipo.getSelectedItem();
                Empleado empleado = new Empleado(id, nombre, correo, area, tipoEquipo, emp);
                sistemaUsuario.crear(empleado);
                JOptionPane.showMessageDialog(this, "Usuario registrado en empresa: " + emp.getRazonSocial());
                // clear
                tfRuc.setText(""); tfId.setText(""); tfNombre.setText(""); tfCorreo.setText("");
                refreshInfoUsuarios(emp);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        btnCancelar.addActionListener(e -> { tfRuc.setText(""); tfId.setText(""); tfNombre.setText(""); tfCorreo.setText(""); });

        return p;
    }

    // Administrar Usuario/Técnico tab (nuevo comportamiento solicitado)
    private JPanel crearTabAdministrar() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        top.add(new JLabel("Acción:"));
        JComboBox<String> cbAction = new JComboBox<>(new String[]{"Modificar","Eliminar","Consultar"});
        top.add(cbAction);
        top.add(new JLabel("Seleccione el grupo que desea administrar:"));
        JButton btnTec = new JButton("Técnicos");
        JButton btnUsu = new JButton("Usuarios");
        top.add(btnTec); top.add(btnUsu);
        panel.add(top, BorderLayout.NORTH);

        // area central donde mostraremos formularios dinámicos
        JPanel central = new JPanel(new CardLayout());
        JPanel empty = new JPanel(); central.add(empty, "EMPTY");

        // ------------------ PANEL TECNICOS ------------------
        JPanel pnlTec = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(6,6,6,6);
        // selection row: elegir tecnico (combo) + actualizar
        c.gridx=0; c.gridy=0; pnlTec.add(new JLabel("Seleccione técnico (o ingrese ID):"), c);
        c.gridx=1; JComboBox<String> cbTec = new JComboBox<>(); cbTec.setPrototypeDisplayValue("XXXXXXXXXXXX"); pnlTec.add(cbTec, c);
        c.gridx=2; JButton btnRefreshTec = new JButton("Actualizar técnicos"); pnlTec.add(btnRefreshTec, c);
        c.gridx=0; c.gridy=1; pnlTec.add(new JLabel("ID técnico:"), c); c.gridx=1; JTextField tfTecId = new JTextField(12); pnlTec.add(tfTecId, c);

        // acciones (Modificar/Eliminar/Consultar)
        c.gridx=0; c.gridy=2; JPanel accionesTec = new JPanel(); JButton btnModTec = new JButton("Modificar"); JButton btnDelTec = new JButton("Eliminar"); JButton btnConsTec = new JButton("Consultar"); accionesTec.add(btnModTec); accionesTec.add(btnDelTec); accionesTec.add(btnConsTec); pnlTec.add(accionesTec, c);
        accionesTec.setVisible(false); // ocultamos botones porque ahora se usa la selección de acción arriba

        // area formulario dinámico para técnico (aparece según acción)
        c.gridx=0; c.gridy=3; c.gridwidth=3; JPanel formTec = new JPanel(new GridBagLayout()); pnlTec.add(formTec, c);

        // llenar combo técnicos
        btnRefreshTec.addActionListener(ev -> { cbTec.removeAllItems(); for (Usuario u : sistemaUsuario.getUsuarios()) if (u instanceof TecnicoTI && u.getEstado()==EstadoUsuario.ACTIVO) cbTec.addItem(u.getId() + " - " + u.getNombre()); });
        cbTec.addActionListener(ev -> { String s = (String) cbTec.getSelectedItem(); if (s!=null) tfTecId.setText(s.split(" - ")[0]); });

        // acción Modificar: mostrar campos nuevos nombre/correo y Aceptar/Cancelar
        btnModTec.addActionListener(ev -> {
            formTec.removeAll(); GridBagConstraints f = new GridBagConstraints(); f.insets=new Insets(4,4,4,4);
            f.gridx=0; f.gridy=0; formTec.add(new JLabel("Nuevo nombre:"), f); f.gridx=1; JTextField tfNuevoNombre = new JTextField(20); formTec.add(tfNuevoNombre, f);
            f.gridx=0; f.gridy=1; formTec.add(new JLabel("Nuevo correo:"), f); f.gridx=1; JTextField tfNuevoCorreo = new JTextField(20); formTec.add(tfNuevoCorreo, f);
            f.gridx=0; f.gridy=2; JButton btnAceptar = new JButton("Aceptar"); JButton btnCanc = new JButton("Cancelar"); JPanel pbtn = new JPanel(); pbtn.add(btnAceptar); pbtn.add(btnCanc); formTec.add(pbtn, f);

            btnAceptar.addActionListener(ae -> {
                try {
                    String id = tfTecId.getText().trim(); Usuario u = sistemaUsuario.consultar(id);
                    if (!(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no encontrado.");
                    if (!tfNuevoNombre.getText().trim().isEmpty()) u.setNombre(tfNuevoNombre.getText().trim());
                    if (!tfNuevoCorreo.getText().trim().isEmpty()) u.setCorreo(tfNuevoCorreo.getText().trim());
                    JOptionPane.showMessageDialog(this, "Técnico modificado correctamente.");
                    tfTecId.setText(""); tfNuevoNombre.setText(""); tfNuevoCorreo.setText("");
                    formTec.removeAll(); formTec.revalidate(); formTec.repaint();
                    refreshInfoTecnicos(); cbTec.removeAllItems(); btnRefreshTec.doClick();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
            btnCanc.addActionListener(ae -> { formTec.removeAll(); formTec.revalidate(); formTec.repaint(); });

            formTec.revalidate(); formTec.repaint();
        });

        // acción Eliminar: mostrar confirmación inline con Aceptar/Cancelar
        btnDelTec.addActionListener(ev -> {
            formTec.removeAll(); GridBagConstraints f = new GridBagConstraints(); f.insets=new Insets(4,4,4,4);
            f.gridx=0; f.gridy=0; formTec.add(new JLabel("ID técnico a eliminar:"), f); f.gridx=1; JTextField tfDelId = new JTextField(12); formTec.add(tfDelId, f);
            f.gridx=0; f.gridy=1; JButton btnAceptar = new JButton("Aceptar"); JButton btnCanc = new JButton("Cancelar"); JPanel pbtnDel = new JPanel(); pbtnDel.add(btnAceptar); pbtnDel.add(btnCanc); formTec.add(pbtnDel, f);
            btnAceptar.addActionListener(ae -> {
                try { String id = tfDelId.getText().trim(); Usuario u = sistemaUsuario.consultar(id); if (u==null || !(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no encontrado"); u.setEstado(EstadoUsuario.ELIMINADO); JOptionPane.showMessageDialog(this, "Técnico marcado como ELIMINADO."); tfDelId.setText(""); formTec.removeAll(); formTec.revalidate(); formTec.repaint(); refreshInfoTecnicos(); cbTec.removeAllItems(); btnRefreshTec.doClick(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
            btnCanc.addActionListener(ae -> { formTec.removeAll(); formTec.revalidate(); formTec.repaint(); });
            formTec.revalidate(); formTec.repaint();
        });

        // acción Consultar: mostrar info del técnico en la tabla inferior
        btnConsTec.addActionListener(ev -> {
            try { String id = tfTecId.getText().trim(); if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID del técnico o selecciónelo."); return; } Usuario u = sistemaUsuario.consultar(id); if (!(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no encontrado"); clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"ID","Nombre","Correo","Estado"}); infoModel.addRow(new Object[]{u.getId(), u.getNombre(), u.getCorreo(), u.getEstado()}); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        central.add(pnlTec, "TECNICOS");

        // ------------------ PANEL USUARIOS ------------------
        JPanel pnlUsu = new JPanel(new GridBagLayout()); GridBagConstraints cu = new GridBagConstraints(); cu.insets=new Insets(6,6,6,6);
        cu.gridx=0; cu.gridy=0; pnlUsu.add(new JLabel("Ingrese RUC (o elegir empresa):"), cu);
        cu.gridx=1; JTextField tfRucUsu = new JTextField(12); pnlUsu.add(tfRucUsu, cu);
        cu.gridx=2; JComboBox<String> cbEmpUsu = new JComboBox<>(); pnlUsu.add(cbEmpUsu, cu);
        cu.gridx=3; JButton btnRefreshEmpUsu = new JButton("Actualizar empresas"); pnlUsu.add(btnRefreshEmpUsu, cu);

        // accept/cancel row (Siguiente)
        cu.gridx=1; cu.gridy=1; JButton btnSiguiente = new JButton("Siguiente"); JButton btnCancelarRuc = new JButton("Cancelar"); JPanel pbtn2 = new JPanel(); pbtn2.add(btnSiguiente); pbtn2.add(btnCancelarRuc); pnlUsu.add(pbtn2, cu);

        // area acciones que aparecerán después de aceptar
        cu.gridx=0; cu.gridy=2; cu.gridwidth=4; JPanel accionesUsu = new JPanel(new FlowLayout()); accionesUsu.setVisible(false);
        JButton btnModUsu = new JButton("Modificar"); JButton btnDelUsu = new JButton("Eliminar"); JButton btnConsUsu = new JButton("Consultar"); accionesUsu.add(btnModUsu); accionesUsu.add(btnDelUsu); accionesUsu.add(btnConsUsu);
        pnlUsu.add(accionesUsu, cu);

        // form area for user actions
        cu.gridx=0; cu.gridy=3; cu.gridwidth=4; JPanel formUsu = new JPanel(new GridBagLayout()); pnlUsu.add(formUsu, cu);

        // populate companies
        btnRefreshEmpUsu.addActionListener(ev -> refreshCompanyComboNames(cbEmpUsu));
        cbEmpUsu.addActionListener(ev -> {
            String name = (String) cbEmpUsu.getSelectedItem(); if (name!=null) { Empresa emp = getEmpresaByName(name); if (emp!=null) tfRucUsu.setText(emp.getRuc()); }
        });

        btnSiguiente.addActionListener(ev -> {
            String ruc = tfRucUsu.getText().trim(); if (ruc.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese o seleccione una empresa."); return; }
            Empresa emp = sistemaContrato.buscarEmpresaPorRuc(ruc);
            if (emp==null) { JOptionPane.showMessageDialog(this, "Empresa no encontrada."); return; }
            // show actions area
            accionesUsu.setVisible(true);
            // depending on selected action, pre-open the corresponding form or show users
            String accion = (String) cbAction.getSelectedItem();
            if ("Consultar".equals(accion)) {
                // mostrar usuarios en la tabla inferior
                refreshInfoUsuarios(emp);
            } else if ("Modificar".equals(accion)) {
                // abrir formulario modificar (simula click en Modificar)
                btnModUsu.doClick();
            } else if ("Eliminar".equals(accion)) {
                btnDelUsu.doClick();
            }
        });

        btnCancelarRuc.addActionListener(ev -> { tfRucUsu.setText(""); cbEmpUsu.removeAllItems(); accionesUsu.setVisible(false); formUsu.removeAll(); formUsu.revalidate(); formUsu.repaint(); clearInfoTable(); });

        // Modificar usuario inline: seleccionar ID, nuevo nombre, nuevo correo
        btnModUsu.addActionListener(ev -> {
            formUsu.removeAll(); GridBagConstraints f = new GridBagConstraints(); f.insets = new Insets(6,6,6,6);
            f.fill = GridBagConstraints.HORIZONTAL;
            // ID
            f.gridx = 0; f.gridy = 0; f.weightx = 0.0; formUsu.add(new JLabel("ID Usuario:"), f);
            f.gridx = 1; f.weightx = 1.0; JTextField tfIdU = new JTextField(12); formUsu.add(tfIdU, f);
            // Nuevo nombre
            f.gridx = 0; f.gridy = 1; f.weightx = 0.0; formUsu.add(new JLabel("Nuevo nombre:"), f);
            f.gridx = 1; f.weightx = 1.0; JTextField tfNewNomU = new JTextField(20); formUsu.add(tfNewNomU, f);
            // Nuevo correo
            f.gridx = 0; f.gridy = 2; f.weightx = 0.0; formUsu.add(new JLabel("Nuevo correo:"), f);
            f.gridx = 1; f.weightx = 1.0; JTextField tfNewMailU = new JTextField(20); formUsu.add(tfNewMailU, f);
            // Nueva Área
            f.gridx = 0; f.gridy = 3; f.weightx = 0.0; formUsu.add(new JLabel("Nueva Área:"), f);
            f.gridx = 1; f.weightx = 1.0; JComboBox<AreaUsuario> cbNewArea = new JComboBox<>(AreaUsuario.values()); formUsu.add(cbNewArea, f);
            // Nuevo equipo
            f.gridx = 0; f.gridy = 4; f.weightx = 0.0; formUsu.add(new JLabel("Nuevo equipo:"), f);
            f.gridx = 1; f.weightx = 1.0; JComboBox<String> cbNewEquipo = new JComboBox<>(new String[]{"PC","Portátil"}); formUsu.add(cbNewEquipo, f);
            // Botones Aceptar/Cancelar
            f.gridx = 0; f.gridy = 5; f.gridwidth = 2; f.weightx = 0.0; JPanel pb = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton btnOk = new JButton("Aceptar"); JButton btnCan = new JButton("Cancelar"); pb.add(btnOk); pb.add(btnCan); formUsu.add(pb, f);
            // acciones
            btnOk.addActionListener(ae -> {
                try {
                    String id = tfIdU.getText().trim(); Usuario u = sistemaUsuario.consultar(id);
                    if (!(u instanceof Empleado)) throw new IllegalArgumentException("Usuario no encontrado");
                    Empleado em = (Empleado) u;
                    if (!tfNewNomU.getText().trim().isEmpty()) em.setNombre(tfNewNomU.getText().trim());
                    if (!tfNewMailU.getText().trim().isEmpty()) em.setCorreo(tfNewMailU.getText().trim());
                    AreaUsuario newArea = (AreaUsuario) cbNewArea.getSelectedItem();
                    String newEquipo = (String) cbNewEquipo.getSelectedItem();
                    if (newArea != null) em.setArea(newArea);
                    if (newEquipo != null && !newEquipo.isEmpty()) em.setTipoEquipo(newEquipo);
                    JOptionPane.showMessageDialog(this, "Usuario modificado.");
                    formUsu.removeAll(); formUsu.revalidate(); formUsu.repaint();
                    refreshInfoUsuarios(sistemaContrato.buscarEmpresaPorRuc(tfRucUsu.getText().trim()) != null ? sistemaContrato.buscarEmpresaPorRuc(tfRucUsu.getText().trim()) : (sistemaContrato.getContratos().isEmpty()? null : sistemaContrato.getContratos().get(0).getEmpresa()));
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
            btnCan.addActionListener(ae -> { formUsu.removeAll(); formUsu.revalidate(); formUsu.repaint(); });
            // request focus to the first field so user can type immediately
            SwingUtilities.invokeLater(() -> tfIdU.requestFocusInWindow());
            formUsu.revalidate(); formUsu.repaint();
        });

        btnDelUsu.addActionListener(ev -> {
            formUsu.removeAll(); GridBagConstraints f = new GridBagConstraints(); f.insets=new Insets(6,6,6,6);
            f.fill = GridBagConstraints.HORIZONTAL;
            f.gridx=0; f.gridy=0; f.weightx = 0.0; formUsu.add(new JLabel("ID Usuario a eliminar:"), f);
            f.gridx=1; f.weightx = 1.0; JTextField tfIdDel = new JTextField(12); formUsu.add(tfIdDel, f);
            f.gridx=0; f.gridy=1; f.gridwidth=2; f.weightx = 0.0; JPanel pb = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton btnOk = new JButton("Aceptar"); JButton btnCan = new JButton("Cancelar"); pb.add(btnOk); pb.add(btnCan); formUsu.add(pb, f);
            btnOk.addActionListener(ae -> {
                try { String id = tfIdDel.getText().trim(); Usuario u = sistemaUsuario.consultar(id); if (!(u instanceof Empleado)) throw new IllegalArgumentException("Usuario no encontrado"); u.setEstado(EstadoUsuario.ELIMINADO); JOptionPane.showMessageDialog(this, "Usuario marcado como ELIMINADO."); formUsu.removeAll(); formUsu.revalidate(); formUsu.repaint();
                    // refresh display for the company if possible
                    try { Empresa emp = sistemaContrato.buscarEmpresaPorRuc(tfRucUsu.getText().trim()); if (emp!=null) refreshInfoUsuarios(emp); else refreshInfoUsuarios(sistemaContrato.getContratos().isEmpty()? null : sistemaContrato.getContratos().get(0).getEmpresa()); } catch (Exception ignored) {}
                }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
            btnCan.addActionListener(ae -> { formUsu.removeAll(); formUsu.revalidate(); formUsu.repaint(); });
            SwingUtilities.invokeLater(() -> tfIdDel.requestFocusInWindow());
            formUsu.revalidate(); formUsu.repaint();
        });

        central.add(pnlUsu, "USUARIOS");

        panel.add(central, BorderLayout.CENTER);

        // wiring: show appropriate card when pressing top buttons
        btnTec.addActionListener(e -> {
            CardLayout cl = (CardLayout) central.getLayout(); cl.show(central, "TECNICOS"); btnRefreshTec.doClick();
            String accion = (String) cbAction.getSelectedItem();
            // construir formulario inline directamente para evitar problemas con doClick()
            formTec.removeAll(); GridBagConstraints f = new GridBagConstraints(); f.insets=new Insets(4,4,4,4);
            if ("Modificar".equals(accion)) {
                f.gridx=0; f.gridy=0; formTec.add(new JLabel("Nuevo nombre:"), f); f.gridx=1; JTextField tfNuevoNombre = new JTextField(20); formTec.add(tfNuevoNombre, f);
                f.gridx=0; f.gridy=1; formTec.add(new JLabel("Nuevo correo:"), f); f.gridx=1; JTextField tfNuevoCorreo = new JTextField(20); formTec.add(tfNuevoCorreo, f);
                f.gridx=0; f.gridy=2; JButton btnAceptar = new JButton("Aceptar"); JButton btnCanc = new JButton("Cancelar"); JPanel pbtn = new JPanel(); pbtn.add(btnAceptar); pbtn.add(btnCanc); formTec.add(pbtn, f);
                btnAceptar.addActionListener(ae -> {
                    try {
                        String id = tfTecId.getText().trim(); Usuario u = sistemaUsuario.consultar(id);
                        if (!(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no encontrado.");
                        if (!tfNuevoNombre.getText().trim().isEmpty()) u.setNombre(tfNuevoNombre.getText().trim());
                        if (!tfNuevoCorreo.getText().trim().isEmpty()) u.setCorreo(tfNuevoCorreo.getText().trim());
                        JOptionPane.showMessageDialog(this, "Técnico modificado correctamente.");
                        tfTecId.setText(""); tfNuevoNombre.setText(""); tfNuevoCorreo.setText("");
                        formTec.removeAll(); formTec.revalidate(); formTec.repaint();
                        refreshInfoTecnicos(); cbTec.removeAllItems(); btnRefreshTec.doClick();
                    } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
                });
                btnCanc.addActionListener(ae -> { formTec.removeAll(); formTec.revalidate(); formTec.repaint(); });
            } else if ("Eliminar".equals(accion)) {
                f.gridx=0; f.gridy=0; formTec.add(new JLabel("ID técnico a eliminar:"), f); f.gridx=1; JTextField tfDelId = new JTextField(12); formTec.add(tfDelId, f);
                f.gridx=0; f.gridy=1; JButton btnAceptar2 = new JButton("Aceptar"); JButton btnCanc2 = new JButton("Cancelar"); JPanel pbtnDel = new JPanel(); pbtnDel.add(btnAceptar2); pbtnDel.add(btnCanc2); formTec.add(pbtnDel, f);
                btnAceptar2.addActionListener(ae -> {
                    try { String id = tfDelId.getText().trim(); Usuario u = sistemaUsuario.consultar(id); if (u==null || !(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no encontrado"); u.setEstado(EstadoUsuario.ELIMINADO); JOptionPane.showMessageDialog(this, "Técnico marcado como ELIMINADO."); tfDelId.setText(""); formTec.removeAll(); formTec.revalidate(); formTec.repaint(); refreshInfoTecnicos(); cbTec.removeAllItems(); btnRefreshTec.doClick(); }
                    catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
                });
                btnCanc2.addActionListener(ae -> { formTec.removeAll(); formTec.revalidate(); formTec.repaint(); });
            } else { // Consultar
                refreshInfoTecnicos();
            }
            formTec.revalidate(); formTec.repaint();
        });
        btnUsu.addActionListener(e -> {
            CardLayout cl = (CardLayout) central.getLayout(); cl.show(central, "USUARIOS"); btnRefreshEmpUsu.doClick();
            // focus on RUC entry; user will click Siguiente
        });

        return panel;
    }

    // -------------------- TICKETS --------------------
    private JPanel createTicketsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        Component tabCrear = crearTabCrearTicket();
        Component tabAsignar = crearTabAsignarTecnico();
        Component tabCambiar = crearTabCambiarEstado();
        Component tabConsultar = crearTabConsultar();
        tabs.addTab("Crear Ticket", tabCrear);
        tabs.addTab("Asignar Técnico", tabAsignar);
        tabs.addTab("Cambiar Estado", tabCambiar);
        tabs.addTab("Consultar Ticket", tabConsultar);

        // Cuando se selecciona la pestaña "Asignar Técnico" refrescar automáticamente los tickets INICIADO
        tabs.addChangeListener(ev -> {
            int idx = tabs.getSelectedIndex();
            String title = tabs.getTitleAt(idx);
            if ("Asignar Técnico".equals(title)) {
                refreshInfoTicketsByState(EstadoTicket.INICIADO);
            } else if ("Crear Ticket".equals(title)) {
                // si hay empresa seleccionada en el formulario, mostrar sus usuarios; por simplicidad mostramos todas las empresas
                clearInfoTable();
                infoModel.setColumnIdentifiers(new Object[]{"RUC","Razón Social","Estado"});
                for (Contrato c : sistemaContrato.getContratos()) {
                    infoModel.addRow(new Object[]{c.getEmpresa().getRuc(), c.getEmpresa().getRazonSocial(), c.getEstado()});
                }
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.add(tabs, BorderLayout.CENTER);
        JButton btnBack = new JButton("Volver");
        btnBack.addActionListener(e -> cardLayout.show(cardContainer, "HOME"));
        top.add(btnBack, BorderLayout.SOUTH);

        p.add(top, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTabCrearTicket() {
        JPanel panel = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; panel.add(new JLabel("Seleccionar Empresa:"), c);
        c.gridx=1; JComboBox<String> cbEmpresas = new JComboBox<>(); JButton btnRefreshEmp = new JButton("Actualizar Empresas"); JTextField tfRuc = new JTextField(12);
        JPanel ep = new JPanel(); ep.add(cbEmpresas); ep.add(btnRefreshEmp); ep.add(new JLabel("RUC:")); ep.add(tfRuc);
        panel.add(ep, c);
        // combo de categorías para el formulario de creación de ticket
        JComboBox<CategoriaProblema> cbCategoria = new JComboBox<>();
        refreshCompanyComboNames(cbEmpresas);
        cbEmpresas.addActionListener(e -> {
            String name = (String) cbEmpresas.getSelectedItem(); if (name==null) return;
            Empresa emp = getEmpresaByName(name); if (emp==null) return; tfRuc.setText(emp.getRuc());
            // populate categories dynamically
            // use the direct reference to cbCategoria declared in this method
            cbCategoria.removeAllItems();
            for (CategoriaProblema cp : CategoriaProblema.values()) if (emp.getContrato().categoriaPermitida(cp)) cbCategoria.addItem(cp);
            refreshInfoUsuarios(emp);
        });
        btnRefreshEmp.addActionListener(e -> refreshCompanyComboNames(cbEmpresas));

        c.gridx=0; c.gridy++; panel.add(new JLabel("ID usuario que reporta:"), c);
        c.gridx=1; JTextField tfUsuario = new JTextField(12); panel.add(tfUsuario, c);

        c.gridx=0; c.gridy++; panel.add(new JLabel("Categoría:"), c);
        c.gridx=1; panel.add(cbCategoria, c);

        c.gridx=0; c.gridy++; panel.add(new JLabel("Descripción:"), c);
        c.gridx=1; JTextField tfDescripcion = new JTextField(30); panel.add(tfDescripcion, c);

        c.gridx=0; c.gridy++; panel.add(new JLabel("Fecha creación (dd-MM-yyyy):"), c);
        c.gridx=1; JTextField tfFecha = new JTextField(10); tfFecha.setText(LocalDate.now().format(dateFormatter)); panel.add(tfFecha, c);

        c.gridx=0; c.gridy++; JButton btnCrear = new JButton("Crear Ticket"); panel.add(btnCrear, c);
        c.gridx=1; JButton btnCancelar = new JButton("Cancelar"); panel.add(btnCancelar, c);

        btnCrear.addActionListener(e -> {
            try {
                String ruc = !tfRuc.getText().trim().isEmpty() ? tfRuc.getText().trim() : null;
                if (ruc==null) throw new IllegalArgumentException("Debe seleccionar o ingresar RUC de la empresa.");
                Empresa emp = sistemaContrato.buscarEmpresaPorRuc(ruc);
                if (emp==null) throw new IllegalArgumentException("Empresa no encontrada.");
                String idUsuario = tfUsuario.getText().trim();
                Usuario u = sistemaUsuario.consultar(idUsuario);
                if (u == null || !(u instanceof Empleado) || !((Empleado) u).getEmpresa().equals(emp)) throw new IllegalArgumentException("Usuario no encontrado o no pertenece a la empresa.");
                CategoriaProblema cat = (CategoriaProblema) cbCategoria.getSelectedItem();
                if (cat==null) throw new IllegalArgumentException("Seleccione una categoría válida.");
                String desc = tfDescripcion.getText().trim();
                sistemaTickets.crearTicket(desc, u, emp);
                List<Ticket> todos = sistemaTickets.getTodosTickets();
                Ticket ultimo = todos.get(todos.size()-1);
                ultimo.setFechaCreacion(LocalDate.parse(tfFecha.getText().trim(), dateFormatter));
                sistemaTickets.asignarCategoria(ultimo.getIdTicket(), cat);
                JOptionPane.showMessageDialog(this, "Ticket creado: " + String.format("%03d", ultimo.getIdTicket()));
                // clear fields
                tfRuc.setText(""); tfUsuario.setText(""); cbCategoria.removeAllItems(); tfDescripcion.setText(""); tfFecha.setText(LocalDate.now().format(dateFormatter));
                refreshInfoTickets();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnCancelar.addActionListener(e -> { tfRuc.setText(""); tfUsuario.setText(""); cbCategoria.removeAllItems(); tfDescripcion.setText(""); tfFecha.setText(LocalDate.now().format(dateFormatter)); });

        return panel;
    }

    private JPanel crearTabAsignarTecnico() {
        JPanel panel = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; panel.add(new JLabel("Ticket ID:"), c); c.gridx=1; JTextField tfTicket = new JTextField(6); panel.add(tfTicket, c);
        c.gridx=0; c.gridy++; panel.add(new JLabel("Técnico (ID o elegir):"), c);
        c.gridx=1; JComboBox<String> cbTecnicos = new JComboBox<>(); JButton btnRefreshTec = new JButton("Actualizar Técnicos"); JTextField tfTecnico = new JTextField(8);
        JPanel tp = new JPanel(); tp.add(cbTecnicos); tp.add(btnRefreshTec); tp.add(new JLabel("o ID:")); tp.add(tfTecnico);
        panel.add(tp, c);
        JButton btnAsignar = new JButton("Asignar Técnico"); c.gridx=0; c.gridy++; panel.add(btnAsignar, c);
        JButton btnCancelar = new JButton("Cancelar"); c.gridx=1; panel.add(btnCancelar, c);

        btnRefreshTec.addActionListener(e -> {
            cbTecnicos.removeAllItems();
            for (Usuario u : sistemaUsuario.getUsuarios()) if (u instanceof TecnicoTI && u.getEstado()==EstadoUsuario.ACTIVO) cbTecnicos.addItem(u.getId());
        });

        cbTecnicos.addActionListener(e -> { String s = (String) cbTecnicos.getSelectedItem(); if (s!=null) tfTecnico.setText(s); });

        btnAsignar.addActionListener(e -> {
            try {
                int idTicket = Integer.parseInt(tfTicket.getText().trim());
                String idTec = tfTecnico.getText().trim();
                Usuario u = sistemaUsuario.consultar(idTec);
                if (!(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no válido.");
                sistemaTickets.asignarTecnico(idTicket, (TecnicoTI) u, null);
                JOptionPane.showMessageDialog(this, "Técnico asignado.");
                tfTicket.setText(""); tfTecnico.setText(""); cbTecnicos.removeAllItems();
                refreshInfoTickets();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnCancelar.addActionListener(e -> { tfTicket.setText(""); tfTecnico.setText(""); cbTecnicos.removeAllItems(); });

        JButton btnMostrar = new JButton("Mostrar Tickets INICIADO"); c.gridx=0; c.gridy++; panel.add(btnMostrar, c);
        btnMostrar.addActionListener(e -> refreshInfoTicketsByState(EstadoTicket.INICIADO));

        return panel;
    }

    private JPanel crearTabCambiarEstado() {
        JPanel panel = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; panel.add(new JLabel("Acción:"), c);
        c.gridx=1; JComboBox<String> cbAcc = new JComboBox<>(new String[]{"Finalizar","Posponer"}); panel.add(cbAcc, c);
        c.gridx=0; c.gridy++; panel.add(new JLabel("Ticket ID:"), c); c.gridx=1; JTextField tfTicket = new JTextField(6); panel.add(tfTicket, c);
        c.gridx=0; c.gridy++; panel.add(new JLabel("Fecha visita (dd-MM-yyyy):"), c); c.gridx=1; JTextField tfFechaVis = new JTextField(10); panel.add(tfFechaVis, c);
        c.gridx=0; c.gridy++; panel.add(new JLabel("Hora inicio (HH:mm):"), c); c.gridx=1; JTextField tfHoraIni = new JTextField(6); panel.add(tfHoraIni, c);

        c.gridx=0; c.gridy++; panel.add(new JLabel("Motivo / Método:"), c); c.gridx=1; JTextField tfMot = new JTextField(30); panel.add(tfMot, c);
        c.gridx=0; c.gridy++; panel.add(new JLabel("Fecha fin (dd-MM-yyyy):"), c); c.gridx=1; JTextField tfFechaFin = new JTextField(10); panel.add(tfFechaFin, c);
        c.gridx=0; c.gridy++; panel.add(new JLabel("Hora fin (HH:mm):"), c); c.gridx=1; JTextField tfHoraFin = new JTextField(6); panel.add(tfHoraFin, c);
        c.gridx=0; c.gridy++; JButton btnEjecutar = new JButton("Ejecutar"); panel.add(btnEjecutar, c);
        c.gridx=1; JButton btnCancelar = new JButton("Cancelar"); panel.add(btnCancelar, c);

        btnEjecutar.addActionListener(e -> {
            try {
                String accion = (String) cbAcc.getSelectedItem();
                int idTicket = Integer.parseInt(tfTicket.getText().trim());
                if ("Posponer".equals(accion)) {
                    LocalDate fVis = LocalDate.parse(tfFechaVis.getText().trim(), dateFormatter);
                    LocalTime hIni = LocalTime.parse(tfHoraIni.getText().trim(), timeFormatter);
                    Ticket t = sistemaTickets.consultarTicket(idTicket);
                    if (t.getSegmentos().isEmpty() || t.getSegmentos().get(t.getSegmentos().size()-1).getFin()!=null) {
                        t.iniciarSegmento(LocalDateTime.of(fVis, hIni));
                    }
                    String motivo = tfMot.getText().trim();
                    LocalDate fPos = LocalDate.parse(tfFechaFin.getText().trim(), dateFormatter);
                    LocalTime hPos = LocalTime.parse(tfHoraFin.getText().trim(), timeFormatter);
                    sistemaTickets.posponerTicket(idTicket, motivo, LocalDateTime.of(fPos, hPos));
                    JOptionPane.showMessageDialog(this, "Ticket pospuesto.");
                } else {
                    LocalDate fVis = LocalDate.parse(tfFechaVis.getText().trim(), dateFormatter);
                    LocalTime hIni = LocalTime.parse(tfHoraIni.getText().trim(), timeFormatter);
                    Ticket t = sistemaTickets.consultarTicket(idTicket);
                    if (t.getEstado() == EstadoTicket.POSPUESTO) {
                        t.iniciarSegmento(LocalDateTime.of(fVis,hIni));
                    } else if (t.getEstado() == EstadoTicket.EN_REVISION) {
                        if (t.getSegmentos().isEmpty() || t.getSegmentos().get(t.getSegmentos().size()-1).getFin()!=null) {
                            t.iniciarSegmento(LocalDateTime.of(fVis,hIni));
                        }
                    }
                    String metodo = tfMot.getText().trim();
                    LocalDate ffin = LocalDate.parse(tfFechaFin.getText().trim(), dateFormatter);
                    LocalTime hfin = LocalTime.parse(tfHoraFin.getText().trim(), timeFormatter);
                    int sol = JOptionPane.showConfirmDialog(this, "Se solucionó?", "Solución", JOptionPane.YES_NO_OPTION);
                    boolean solucionado = sol == JOptionPane.YES_OPTION;
                    sistemaTickets.finalizarTicket(idTicket, metodo, LocalDateTime.of(ffin,hfin), solucionado);
                    JOptionPane.showMessageDialog(this, "Ticket finalizado.");
                }
                clearStateFields(tfTicket, tfFechaVis, tfHoraIni, tfMot, tfFechaFin, tfHoraFin);
                refreshInfoTickets();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnCancelar.addActionListener(e -> clearStateFields(tfTicket, tfFechaVis, tfHoraIni, tfMot, tfFechaFin, tfHoraFin));

        JButton btnMostrar = new JButton("Mostrar disponibles"); c.gridx=0; c.gridy++; panel.add(btnMostrar, c);
        btnMostrar.addActionListener(e -> {
            String acc = (String) cbAcc.getSelectedItem();
            if ("Posponer".equals(acc)) refreshInfoTicketsByState(EstadoTicket.EN_REVISION);
            else refreshInfoTicketsByStates(new EstadoTicket[]{EstadoTicket.EN_REVISION, EstadoTicket.POSPUESTO});
        });

        return panel;
    }

    private void clearStateFields(JTextField... fields) { for (JTextField f : fields) f.setText(""); }

    private JPanel crearTabConsultar() {
        JPanel p = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; p.add(new JLabel("Tipo consulta:"), c);
        c.gridx=1; JComboBox<String> cb = new JComboBox<>(new String[]{"Por Ticket","Por Técnico","Por Empresa"}); p.add(cb, c);

        // subpanels
        JPanel subPanel = new JPanel(new CardLayout());

        // Por Ticket subpanel
        JPanel porTicket = new JPanel(new GridBagLayout()); GridBagConstraints t = new GridBagConstraints(); t.insets=new Insets(4,4,4,4);
        t.gridx=0; t.gridy=0; porTicket.add(new JLabel("Consulta:"), t);
        t.gridx=1; JComboBox<String> cbTicketOpt = new JComboBox<>(new String[]{"Individual","Por Estado","Todos"}); porTicket.add(cbTicketOpt, t);
        t.gridx=0; t.gridy++; porTicket.add(new JLabel("Valor (ID/Estado):"), t); t.gridx=1; JTextField tfTicketVal = new JTextField(12); porTicket.add(tfTicketVal, t);
        t.gridx=0; t.gridy++; JButton btnTicketExec = new JButton("Consultar"); porTicket.add(btnTicketExec, t);

        cbTicketOpt.addActionListener(e -> {
            String sel = (String) cbTicketOpt.getSelectedItem();
            tfTicketVal.setText("");
            if ("Por Estado".equals(sel)) {
                // show state buttons via dialog (kept) or could implement inline; keep dialog choice but show results in table
                String[] states = {"INICIADO","EN_REVISION","POSPUESTO","FINALIZADO"};
                String pick = (String) JOptionPane.showInputDialog(this, "Seleccione estado:", "Estado", JOptionPane.PLAIN_MESSAGE, null, states, states[0]);
                if (pick!=null) {
                    EstadoTicket st = EstadoTicket.valueOf(pick);
                    refreshInfoTicketsByState(st);
                }
            }
        });

        btnTicketExec.addActionListener(e -> {
            try {
                String opt = (String) cbTicketOpt.getSelectedItem();
                if ("Individual".equals(opt)) {
                    int id = Integer.parseInt(tfTicketVal.getText().trim());
                    Ticket tck = sistemaTickets.consultarTicket(id); showTicketDetails(tck);
                } else if ("Todos".equals(opt)) {
                    refreshInfoTickets();
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        // Por Técnico subpanel (layout corrected to place combo and update button side-by-side)
        JPanel porTec = new JPanel(new GridBagLayout()); GridBagConstraints k = new GridBagConstraints(); k.insets=new Insets(4,4,4,4);
        k.gridx=0; k.gridy=0; porTec.add(new JLabel("ID Técnico:"), k);
        k.gridx=1; JTextField tfTecId = new JTextField(12); porTec.add(tfTecId, k);

        k.gridx=0; k.gridy=1; porTec.add(new JLabel("O elegir técnico:"), k);
        k.gridx=1; JComboBox<String> cbTecList = new JComboBox<>(); porTec.add(cbTecList, k);
        k.gridx=2; JButton btnRefreshTec = new JButton("Actualizar técnicos"); porTec.add(btnRefreshTec, k);

        k.gridx=1; k.gridy=2; JButton btnConsTec = new JButton("Consultar"); porTec.add(btnConsTec, k);

        btnRefreshTec.addActionListener(ev -> { cbTecList.removeAllItems(); for (Usuario u : sistemaUsuario.getUsuarios()) if (u instanceof TecnicoTI && u.getEstado()==EstadoUsuario.ACTIVO) cbTecList.addItem(u.getId()); });
        cbTecList.addActionListener(ev -> { String s = (String) cbTecList.getSelectedItem(); if (s!=null) tfTecId.setText(s); });
        btnConsTec.addActionListener(ev -> {
            try { String id = tfTecId.getText().trim(); Usuario u = sistemaUsuario.consultar(id); if (!(u instanceof TecnicoTI)) throw new IllegalArgumentException("Técnico no encontrado"); refreshInfoTicketsByTecnico((TecnicoTI)u); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        // Por Empresa subpanel (layout corrected)
        JPanel porEmp = new JPanel(new GridBagLayout()); GridBagConstraints q = new GridBagConstraints(); q.insets=new Insets(4,4,4,4);
        q.gridx=0; q.gridy=0; porEmp.add(new JLabel("RUC:"), q);
        q.gridx=1; JTextField tfEmpRuc = new JTextField(12); porEmp.add(tfEmpRuc, q);

        q.gridx=0; q.gridy=1; porEmp.add(new JLabel("O elegir empresa:"), q);
        q.gridx=1; JComboBox<String> cbEmpNames = new JComboBox<>(); porEmp.add(cbEmpNames, q);
        q.gridx=2; JButton btnRefreshEmp2 = new JButton("Actualizar empresas"); porEmp.add(btnRefreshEmp2, q);

        q.gridx=1; q.gridy=2; JButton btnConsEmp = new JButton("Consultar"); porEmp.add(btnConsEmp, q);

        btnRefreshEmp2.addActionListener(ev -> refreshCompanyComboNames(cbEmpNames));
        cbEmpNames.addActionListener(ev -> { String name = (String) cbEmpNames.getSelectedItem(); if (name!=null) { Empresa emp = getEmpresaByName(name); if (emp!=null) tfEmpRuc.setText(emp.getRuc()); } });
        btnConsEmp.addActionListener(ev -> { try { String ruc = tfEmpRuc.getText().trim(); Empresa emp = sistemaContrato.buscarEmpresaPorRuc(ruc); if (emp==null) throw new IllegalArgumentException("Empresa no encontrada"); refreshInfoTicketsByEmpresa(emp); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); } });

        subPanel.add(porTicket, "TICKET"); subPanel.add(porTec, "TECNICO"); subPanel.add(porEmp, "EMPRESA");

        cb.addActionListener(e -> {
            CardLayout cl = (CardLayout) subPanel.getLayout(); String sel = (String) cb.getSelectedItem(); if ("Por Ticket".equals(sel)) cl.show(subPanel, "TICKET"); else if ("Por Técnico".equals(sel)) cl.show(subPanel, "TECNICO"); else cl.show(subPanel, "EMPRESA");
        });

        GridBagConstraints gbc = new GridBagConstraints(); gbc.gridx=0; gbc.gridy=1; gbc.gridwidth=2; gbc.fill=GridBagConstraints.HORIZONTAL; p.add(subPanel, gbc);
        return p;
    }

    // -------------------- REPORTES --------------------
    private JPanel createReportesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Bitácora", crearTabBitacora());
        tabs.addTab("Reportes", crearTabReportes());

        JPanel top = new JPanel(new BorderLayout());
        top.add(tabs, BorderLayout.CENTER);
        JButton btnBack = new JButton("Volver");
        btnBack.addActionListener(e -> cardLayout.show(cardContainer, "HOME"));
        top.add(btnBack, BorderLayout.SOUTH);

        p.add(top, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTabBitacora() {
        JPanel p = new JPanel(); JButton btn = new JButton("Mostrar Bitácora"); p.add(btn);
        btn.addActionListener(e -> refreshBitacora()); return p;
    }

    private JPanel crearTabReportes() {
        JPanel p = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; p.add(new JLabel("Reporte:"), c);
        c.gridx=1; JComboBox<String> cb = new JComboBox<>(new String[]{"F","G"}); p.add(cb, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Empresa:"), c);
        c.gridx=1; JComboBox<String> cbEmp = new JComboBox<>(); p.add(cbEmp, c);
        c.gridx=2; JButton btnRefresh = new JButton("Actualizar empresas"); p.add(btnRefresh, c);
        refreshCompanyComboNames(cbEmp);
        c.gridx=0; c.gridy++; p.add(new JLabel("Mes (1-12):"), c); c.gridx=1; JTextField tfMes = new JTextField(4); p.add(tfMes, c);
        c.gridx=0; c.gridy++; p.add(new JLabel("Generar reportes:"), c);
        c.gridx=1; JButton btnGenF = new JButton("Generar Reporte F"); p.add(btnGenF, c);
        c.gridx=2; JButton btnGenG = new JButton("Generar Reporte G"); p.add(btnGenG, c);
        c.gridx=1; c.gridy++; JButton btnCancelar = new JButton("Cancelar"); p.add(btnCancelar, c);

        btnRefresh.addActionListener(e -> refreshCompanyComboNames(cbEmp));
        btnGenF.addActionListener(e -> {
            try {
                String name = (String) cbEmp.getSelectedItem(); if (name==null) throw new IllegalArgumentException("Seleccione empresa");
                Empresa emp = getEmpresaByName(name); if (emp==null) throw new IllegalArgumentException("Empresa no encontrada");
                int mes = Integer.parseInt(tfMes.getText().trim());
                showReporteF(emp, mes);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });
        btnGenG.addActionListener(e -> {
            try {
                String name = (String) cbEmp.getSelectedItem(); if (name==null) throw new IllegalArgumentException("Seleccione empresa");
                Empresa emp = getEmpresaByName(name); if (emp==null) throw new IllegalArgumentException("Empresa no encontrada");
                int mes = Integer.parseInt(tfMes.getText().trim());
                showReporteG(emp, mes);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });
        btnCancelar.addActionListener(e -> { tfMes.setText(""); });
        return p;
    }

    // -------------------- CONTRATOS --------------------
    private JPanel crearTabContratos() {
        JPanel p = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(4,4,4,4);
        c.gridx=0; c.gridy=0; p.add(new JLabel("Acción:"), c);
        c.gridx=1; JComboBox<String> cb = new JComboBox<>(new String[]{"Consultar","Renovar","Finalizar"}); p.add(cb, c);

        JPanel dyn = new JPanel(new GridBagLayout()); c.gridx=0; c.gridy=1; c.gridwidth=2; p.add(dyn, c);

        // components used dynamically
        JTextField tfDato = new JTextField(12);
        JComboBox<String> cbEmp = new JComboBox<>(); JButton btnRefreshEmp = new JButton("Actualizar empresas");
        JTextField tfNuevaInicio = new JTextField(10); JTextField tfNuevaFin = new JTextField(10);
        JButton btnEj = new JButton("Ejecutar"); JButton btnCancel = new JButton("Cancelar");

        btnRefreshEmp.addActionListener(e -> refreshCompanyComboNames(cbEmp));

        // helper to rebuild dyn panel
        Runnable showConsultar = () -> {
            dyn.removeAll(); GridBagConstraints d = new GridBagConstraints(); d.insets=new Insets(4,4,4,4);
            d.gridx=0; d.gridy=0; dyn.add(new JLabel("Ingrese RUC:"), d);
            d.gridx=1; dyn.add(tfDato, d);
            d.gridx=0; d.gridy=1; dyn.add(new JLabel("O seleccionar empresa:"), d);
            d.gridx=1; dyn.add(cbEmp, d);
            d.gridx=2; dyn.add(btnRefreshEmp, d);
            // add buttons inside dyn to avoid overlap
            d.gridx=0; d.gridy=2; dyn.add(btnEj, d); d.gridx=1; dyn.add(btnCancel, d);
            dyn.revalidate(); dyn.repaint();
            refreshCompanyComboNames(cbEmp);
            for (java.awt.event.ActionListener al : btnEj.getActionListeners()) btnEj.removeActionListener(al);
            cbEmp.addActionListener(ev -> { String name = (String) cbEmp.getSelectedItem(); if (name!=null) { Empresa emp = getEmpresaByName(name); if (emp!=null) tfDato.setText(emp.getRuc()); } });
            btnEj.setText("Consultar");
            btnEj.addActionListener(ev -> {
                try { Empresa emp = sistemaContrato.buscarEmpresaPorRuc(tfDato.getText().trim()); if (emp==null) throw new IllegalArgumentException("Empresa no encontrada"); showContratoDetails(emp.getContrato()); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
        };

        Runnable showRenovar = () -> {
            dyn.removeAll(); GridBagConstraints d = new GridBagConstraints(); d.insets=new Insets(4,4,4,4);
            d.gridx=0; d.gridy=0; dyn.add(new JLabel("Ingrese No. Contrato:"), d);
            d.gridx=1; dyn.add(tfDato, d);
            d.gridx=0; d.gridy=1; dyn.add(new JLabel("Nueva fecha inicio (dd-MM-yyyy):"), d);
            d.gridx=1; dyn.add(tfNuevaInicio, d);
            d.gridx=0; d.gridy=2; dyn.add(new JLabel("Nueva fecha fin (dd-MM-yyyy):"), d);
            d.gridx=1; dyn.add(tfNuevaFin, d);
            d.gridx=0; d.gridy=3; dyn.add(btnEj, d); d.gridx=1; dyn.add(btnCancel, d);
            dyn.revalidate(); dyn.repaint();
            for (java.awt.event.ActionListener al : btnEj.getActionListeners()) btnEj.removeActionListener(al);
            btnEj.setText("Renovar");
            btnEj.addActionListener(ev -> {
                try { sistemaContrato.renovarContrato(tfDato.getText().trim(), LocalDate.parse(tfNuevaInicio.getText().trim(), dateFormatter), LocalDate.parse(tfNuevaFin.getText().trim(), dateFormatter)); JOptionPane.showMessageDialog(this, "Contrato renovado."); refreshInfoContratos(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
        };

        Runnable showFinalizar = () -> {
            dyn.removeAll(); GridBagConstraints d = new GridBagConstraints(); d.insets=new Insets(4,4,4,4);
            d.gridx=0; d.gridy=0; dyn.add(new JLabel("Ingrese No. Contrato:"), d);
            d.gridx=1; dyn.add(tfDato, d);
            d.gridx=0; d.gridy=1; dyn.add(btnEj, d); d.gridx=1; dyn.add(btnCancel, d);
            dyn.revalidate(); dyn.repaint();
            for (java.awt.event.ActionListener al : btnEj.getActionListeners()) btnEj.removeActionListener(al);
            btnEj.setText("Finalizar");
            btnEj.addActionListener(ev -> {
                try { sistemaContrato.finalizarContrato(tfDato.getText().trim()); JOptionPane.showMessageDialog(this, "Contrato finalizado."); refreshInfoContratos(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            });
        };

        // default
        showConsultar.run();

        cb.addActionListener(e -> {
            String sel = (String) cb.getSelectedItem();
            if ("Consultar".equals(sel)) showConsultar.run();
            else if ("Renovar".equals(sel)) showRenovar.run();
            else showFinalizar.run();
        });

        // remove previous placement of buttons to avoid overlap (they are added inside dyn)
        return p;
    }

    // -------------------- Helpers --------------------
    private void clearInfoTable() { infoModel.setRowCount(0); infoModel.setColumnCount(0); }

    private Empresa getEmpresaByName(String name) {
        for (Contrato c : sistemaContrato.getContratos()) { if (c.getEmpresa().getRazonSocial().equals(name)) return c.getEmpresa(); }
        return null;
    }

    private void refreshCompanyComboNames(JComboBox<String> cb) {
        cb.removeAllItems();
        for (Contrato c : sistemaContrato.getContratos()) {
            if (c.getEstado() == EstadoContrato.VIGENTE) cb.addItem(c.getEmpresa().getRazonSocial());
        }
    }

    private void refreshAllCompanyCombos() {
        // find all combo boxes in UI that show companies and refresh them
        // simple approach: refresh bottom views
        // This method called after creation to update combos via specific refresh calls
    }

    private void refreshAllTechCombos() { /* placeholder - combos refresh on demand via buttons */ }

    private <T> JComboBox<T> findComboInPanel(Container parent, Class<T> type) {
        for (Component comp : parent.getComponents()) {
            if (comp instanceof JComboBox) {
                try { JComboBox<?> cb = (JComboBox<?>) comp; if (cb.getItemCount()>0 && type.isInstance(cb.getItemAt(0))) return (JComboBox<T>) cb; } catch (Exception ignored) {}
            }
            if (comp instanceof Container) {
                JComboBox<T> res = findComboInPanel((Container) comp, type); if (res!=null) return res;
            }
        }
        return null;
    }

    // refresh and display methods (updated to remove JOptionPane for reports)
    private void refreshInfoEmpresas() {
        clearInfoTable();
        infoModel.setColumnIdentifiers(new Object[]{"RUC","Razón Social","Representante","Dirección","Contrato","Estado","Inicio","Fin"});
        for (Contrato c : sistemaContrato.getContratos()) {
            Empresa e = c.getEmpresa();
            infoModel.addRow(new Object[]{e.getRuc(), e.getRazonSocial(), e.getRepresentante(), e.getDireccion(), c.getNumeroContrato(), c.getEstado(), c.getFechaInicio().format(dateFormatter), c.getFechaFin().format(dateFormatter)});
        }
    }

    private void refreshInfoTecnicos() {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"ID","Nombre","Correo","Estado"});
        for (Usuario u : sistemaUsuario.getUsuarios()) {
            if (u instanceof TecnicoTI) {
                infoModel.addRow(new Object[]{u.getId(), u.getNombre(), u.getCorreo(), u.getEstado()});
            }
        }
    }

    private void refreshInfoUsuarios(Empresa emp) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"ID","Nombre","Correo","Área","Equipo","Estado"});
        for (Usuario u : sistemaUsuario.getUsuarios()) {
            if (u instanceof Empleado) {
                Empleado em = (Empleado) u;
                if (em.getEmpresa().equals(emp)) {
                    infoModel.addRow(new Object[]{em.getId(), em.getNombre(), em.getCorreo(), em.getArea(), em.getTipoEquipo(), em.getEstado()});
                }
            }
        }
    }

    private void refreshInfoTickets() {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"No","Empresa","Usuario","Estado","Técnico","FechaCreación","Descripción","Horas","Costo"});
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            String costo = "N/A";
            try { if (t.getCategoria()!=null) costo = String.format("$%.2f", t.calcularCosto()); } catch (Exception ignored) {}
            infoModel.addRow(new Object[]{String.format("%03d",t.getIdTicket()), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getFechaCreacion().format(dateFormatter), t.getDescripcion(), String.format("%.2f", t.calcularHorasTotales()), costo});
        }
    }

    private void refreshInfoTicketsByState(EstadoTicket state) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"No","Empresa","Usuario","Estado","Técnico","FechaCreacion","Descripción"});
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            if (t.getEstado() == state) infoModel.addRow(new Object[]{String.format("%03d",t.getIdTicket()), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getFechaCreacion().format(dateFormatter), t.getDescripcion()});
        }
    }

    private void refreshInfoTicketsByStates(EstadoTicket[] states) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"No","Empresa","Usuario","Estado","Técnico","FechaCreacion","Descripción"});
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            for (EstadoTicket s : states) if (t.getEstado()==s) infoModel.addRow(new Object[]{String.format("%03d",t.getIdTicket()), t.getEmpresa().getRazonSocial(), t.getUsuarioReporta().getNombre(), t.getEstado(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getFechaCreacion().format(dateFormatter), t.getDescripcion()});
        }
    }

    private void refreshInfoTicketsByTecnico(TecnicoTI tec) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"No","Empresa","Estado","Descripción","Solucionado","Horas"});
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            if (t.getTecnicoAsignado()!=null && t.getTecnicoAsignado().equals(tec)) infoModel.addRow(new Object[]{String.format("%03d",t.getIdTicket()), t.getEmpresa().getRazonSocial(), t.getEstado(), t.getDescripcion(), t.isSolucionado()?"Si":"No", String.format("%.2f", t.calcularHorasTotales())});
        }
    }

    private void refreshInfoTicketsByEmpresa(Empresa emp) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"No","Usuario","Área","Técnico","Estado","FechaCreacion","Horas"});
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            if (t.getEmpresa().equals(emp)) infoModel.addRow(new Object[]{String.format("%03d",t.getIdTicket()), t.getUsuarioReporta().getNombre(), t.getUsuarioReporta().getArea(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getEstado(), t.getFechaCreacion().format(dateFormatter), String.format("%.2f", t.calcularHorasTotales())});
        }
    }

    private void refreshBitacora() {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"No","Categoría","Descripción","Método"});
        Bitacora bit = sistemaTickets.getBitacora();
        for (Solucion s : bit.getSoluciones()) {
            try {
                Ticket t = sistemaTickets.consultarTicket(s.getIdTicket());
                infoModel.addRow(new Object[]{String.format("%03d", s.getIdTicket()), (t.getCategoria()!=null? t.getCategoria():""), t.getDescripcion(), s.getDescripcionSolucion()});
            } catch (Exception ignored) { }
        }
    }

    private void refreshInfoContratos() {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"NoContrato","Empresa","Tipo","Estado","Inicio","Fin","TarifaB","TarifaE"});
        for (Contrato c : sistemaContrato.getContratos()) {
            infoModel.addRow(new Object[]{c.getNumeroContrato(), c.getEmpresa().getRazonSocial(), c.getTipo(), c.getEstado(), c.getFechaInicio().format(dateFormatter), c.getFechaFin().format(dateFormatter), String.format("$%.2f", c.getTarifaBasica()), c.getTipo()==TipoContrato.EXPERTO?String.format("$%.2f", c.getTarifaExperta()):"N/A"});
        }
    }

    private void showTicketDetails(Ticket t) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"Campo","Valor"});
        infoModel.addRow(new Object[]{"No", String.format("%03d", t.getIdTicket())});
        infoModel.addRow(new Object[]{"Empresa", t.getEmpresa().getRazonSocial()});
        infoModel.addRow(new Object[]{"Usuario", t.getUsuarioReporta().getNombre()});
        infoModel.addRow(new Object[]{"Estado", t.getEstado()});
        infoModel.addRow(new Object[]{"Categoría", t.getCategoria()!=null? t.getCategoria():""});
        infoModel.addRow(new Object[]{"Descripción", t.getDescripcion()});
        infoModel.addRow(new Object[]{"Horas totales", String.format("%.2f", t.calcularHorasTotales())});
    }

    private void showContratoDetails(Contrato c) {
        clearInfoTable(); infoModel.setColumnIdentifiers(new Object[]{"Campo","Valor"});
        infoModel.addRow(new Object[]{"NoContrato", c.getNumeroContrato()});
        infoModel.addRow(new Object[]{"Empresa", c.getEmpresa().getRazonSocial()});
        infoModel.addRow(new Object[]{"Tipo", c.getTipo()});
        infoModel.addRow(new Object[]{"Estado", c.getEstado()});
        infoModel.addRow(new Object[]{"Inicio", c.getFechaInicio().format(dateFormatter)});
        infoModel.addRow(new Object[]{"Fin", c.getFechaFin().format(dateFormatter)});
    }

    private void showReporteF(Empresa empresa, int mes) {
        // Mostrar reporte F en tabla con columnas separadas: Ticket, FechaVisita, FechaFin, Usuario, Tecnico, HoraInicio, HoraFin, Horas
        clearInfoTable();
        infoModel.setColumnIdentifiers(new Object[]{"Ticket","FechaVisita","FechaFin","Usuario","Tecnico","HoraInicio","HoraFin","Horas"});
        int totalTickets = 0; double totalHoras = 0.0;
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            if (t.getEmpresa().equals(empresa)) {
                for (SegmentoTrabajo s : t.getSegmentos()) {
                    if (s.getFin()!=null && s.getInicio().getMonthValue()==mes) {
                        double horas = s.duracionHoras(); totalHoras += horas; totalTickets++;
                        infoModel.addRow(new Object[]{String.format("%03d", t.getIdTicket()), s.getInicio().toLocalDate().format(dateFormatter), s.getFin().toLocalDate().format(dateFormatter), t.getUsuarioReporta().getNombre(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), s.getInicio().toLocalTime().format(timeFormatter), s.getFin().toLocalTime().format(timeFormatter), String.format("%.2f", horas)});
                    }
                }
            }
        }
        // agregar fila vacía y totales
        infoModel.addRow(new Object[]{"","","","","","","",""});
        infoModel.addRow(new Object[]{"Total tickets:", totalTickets, "","","","","",""});
        infoModel.addRow(new Object[]{"Total horas:", String.format("%.2f", totalHoras), "","","","","",""});
    }

    private void showReporteG(Empresa empresa, int mes) {
        // Reporte G: Ticket, FechaCreación, Usuario, Técnico, Estado
        clearInfoTable();
        infoModel.setColumnIdentifiers(new Object[]{"Ticket","FechaCreación","Usuario","Técnico","Estado"});
        int total=0;
        for (Ticket t : sistemaTickets.getTodosTickets()) {
            if (t.getEmpresa().equals(empresa) && t.getFechaCreacion().getMonthValue()==mes) {
                infoModel.addRow(new Object[]{String.format("%03d", t.getIdTicket()), t.getFechaCreacion().format(dateFormatter), t.getUsuarioReporta().getNombre(), (t.getTecnicoAsignado()!=null? t.getTecnicoAsignado().getNombre():""), t.getEstado()});
                total++;
            }
        }
        infoModel.addRow(new Object[]{"","","","",""});
        infoModel.addRow(new Object[]{"Total tickets:", total, "","",""});
    }

    // ---------- main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SdeskGUI gui = new SdeskGUI();
            gui.setVisible(true);
        });
    }
}

