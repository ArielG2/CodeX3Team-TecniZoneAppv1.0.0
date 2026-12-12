
package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.DataPersistController;
import ec.edu.espe.tecnizoneapp.model.Client;
import ec.edu.espe.tecnizoneapp.model.Equipment;

import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Lesly Muzo CodeX3Team, @ESPE
 */
public class FrmMenu extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_SECUNDARIO = new Color(74, 141, 183);
    private final Color COLOR_ROJO = new Color(200, 55, 45);
    private final Color COLOR_FONDO = new Color(244, 246, 249);

    private final DataPersistController persistController =
            new DataPersistController();

    private final ArrayList<Client> clients = new ArrayList<>();
    private final ArrayList<Equipment> equipments = new ArrayList<>();

    // Cliente / equipo de cada fila de la tabla (mismo orden que las filas)
    private final ArrayList<Client> filaCliente = new ArrayList<>();
    private final ArrayList<Equipment> filaEquipo = new ArrayList<>();

    // Indices de las pestanas (deben coincidir con el orden de addTab)
    private static final int TAB_INICIO = 0;
    private static final int TAB_CLIENTES = 1;
    private static final int TAB_ORDENES = 2;
    private static final int TAB_COSTOS = 3;
    private static final int TAB_INVENTARIO = 4;
    private static final int TAB_PORTAL = 5;
    private static final int TAB_FACTURAS = 6;
    private static final int TAB_REPORTES = 7;
    private static final int TAB_GARANTIAS = 8;

    private JTabbedPane tabbedPane;
    private final String usuarioActivo;

    public FrmMenu(String usuarioActivo) {
        this.usuarioActivo = usuarioActivo;
        initComponents();
    }

    private void initComponents() {

        setTitle("TecniZoneApp - Sistema de gestion de reparaciones | CodeX3Team");
        setSize(1020, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);

        JMenu mArchivo = new JMenu("Archivo");

        JMenuItem miInicio = new JMenuItem("Inicio");
        miInicio.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_INICIO));

        JMenuItem miCerrarSesion = new JMenuItem("Cerrar sesion");
        miCerrarSesion.addActionListener(e -> {
            new FrmLogin().setVisible(true);
            this.dispose();
        });

        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(e -> System.exit(0));

        mArchivo.add(miInicio);
        mArchivo.add(miCerrarSesion);
        mArchivo.addSeparator();
        mArchivo.add(miSalir);

        JMenu mClientes = new JMenu("Clientes");

        JMenuItem miClientes =
                new JMenuItem("Gestion de Clientes y Equipos");

        miClientes.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_CLIENTES));

        mClientes.add(miClientes);

        JMenu mReparaciones = new JMenu("Reparaciones");

        JMenuItem miOrdenes =
                new JMenuItem("Ordenes de Reparacion");

        miOrdenes.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_ORDENES));

        JMenuItem miPortal =
                new JMenuItem("Portal Cliente / Garantia");

        miPortal.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_PORTAL));

        JMenuItem miCostos =
                new JMenuItem("Costos de Reparacion");

        miCostos.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_COSTOS));

        JMenuItem miGarantias =
                new JMenuItem("Garantias");

        miGarantias.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_GARANTIAS));

        mReparaciones.add(miOrdenes);
        mReparaciones.add(miCostos);
        mReparaciones.add(miPortal);
        mReparaciones.add(miGarantias);

        JMenu mInventario = new JMenu("Inventario");

        JMenuItem miInventario =
                new JMenuItem("Repuestos y Stock");

        miInventario.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_INVENTARIO));

        mInventario.add(miInventario);

        JMenu mFacturacion = new JMenu("Facturacion");

        JMenuItem miFacturas =
                new JMenuItem("Facturas y Ventas Directas");

        miFacturas.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_FACTURAS));

        mFacturacion.add(miFacturas);

        JMenu mReportes = new JMenu("Reportes");

        JMenuItem miReportes =
                new JMenuItem("Reportes Mensuales");

        miReportes.addActionListener(e ->
                tabbedPane.setSelectedIndex(TAB_REPORTES));

        mReportes.add(miReportes);

        JMenu mAyuda = new JMenu("Ayuda");

        JMenuItem miAcerca =
                new JMenuItem("Acerca de TecniZoneApp");

        miAcerca.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "TecniZoneApp v0.9.9\n"
                        + "Desarrollado por CodeX3Team (C) 2026\n"
                        + "Local: TecniZone - Servicio Tecnico",
                        "Acerca de",
                        JOptionPane.INFORMATION_MESSAGE));

        mAyuda.add(miAcerca);

        menuBar.add(mArchivo);
        menuBar.add(mClientes);
        menuBar.add(mReparaciones);
        menuBar.add(mInventario);
        menuBar.add(mFacturacion);
        menuBar.add(mReportes);
        menuBar.add(mAyuda);

        setJMenuBar(menuBar);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_FONDO);
        headerPanel.setBorder(new EmptyBorder(12, 18, 8, 18));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(COLOR_FONDO);

        JLabel lblMainTitle =
                new JLabel("TECNIZONE APP  |  SISTEMA DE GESTION");

        lblMainTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblMainTitle.setForeground(COLOR_PRIMARIO);

        JLabel lblSubTitle = new JLabel(
                "Registro de clientes, equipos, ordenes de reparacion, "
                + "inventario y facturacion  |  Usuario: "
                + usuarioActivo);

        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubTitle.setForeground(Color.DARK_GRAY);

        titleBox.add(lblMainTitle);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(lblSubTitle);

        JLabel lblHeaderLogo = new JLabel();

        URL imgUrl = getClass().getResource("/images/logo.png");

        if (imgUrl != null) {

            ImageIcon raw = new ImageIcon(imgUrl);

            Image scaled = raw.getImage()
                    .getScaledInstance(48, 48, Image.SCALE_SMOOTH);

            lblHeaderLogo.setIcon(new ImageIcon(scaled));

        } else {

            lblHeaderLogo.setText("[ TECNI-ZONE ]");
            lblHeaderLogo.setFont(
                    new Font("Segoe UI", Font.BOLD, 16));

            lblHeaderLogo.setForeground(COLOR_PRIMARIO);
        }

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(lblHeaderLogo, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabbedPane.setBackground(Color.WHITE);

        // El orden debe coincidir con las constantes TAB_*
        tabbedPane.addTab("Inicio", crearPanelInicio());
        tabbedPane.addTab("Clientes y equipos", crearPanelClientesYEquipos());
        tabbedPane.addTab("Ordenes", new PanelOrdenes());
        tabbedPane.addTab("Costos", new PanelCostosReparacion());
        tabbedPane.addTab("Inventario", new PanelInventario());
        tabbedPane.addTab("Portal cliente", new PanelPortalCliente());
        tabbedPane.addTab("Facturas", new PanelFacturas());
        tabbedPane.addTab("Reportes", new PanelReportes());
        tabbedPane.addTab("Garantias", new PanelGarantias());

        JPanel centerContainer = new JPanel(new BorderLayout());

        centerContainer.setBorder(
                new EmptyBorder(0, 14, 14, 14));

        centerContainer.setBackground(COLOR_FONDO);
        centerContainer.add(tabbedPane, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
    }



    private JPanel crearPanelInicio() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));

        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblBienvenida = new JLabel(
                "Bienvenido a TecniZoneApp - Centro de Servicio Tecnico");

        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBienvenida.setForeground(COLOR_PRIMARIO);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 4, 15, 15));
        cardsGrid.setBackground(Color.WHITE);

        cardsGrid.add(crearTarjetaAcceso(
                "Clientes y Equipos",
                "Registrar clientes y equipos ingresados", TAB_CLIENTES));

        cardsGrid.add(crearTarjetaAcceso(
                "Ordenes de Reparacion",
                "Asignar tecnicos y actualizar diagnosticos", TAB_ORDENES));

        cardsGrid.add(crearTarjetaAcceso(
                "Costos de Reparacion",
                "Agregar repuestos y mano de obra a una orden", TAB_COSTOS));

        cardsGrid.add(crearTarjetaAcceso(
                "Inventario de Repuestos",
                "Controlar stock y alertas de minimos", TAB_INVENTARIO));

        cardsGrid.add(crearTarjetaAcceso(
                "Portal del Cliente",
                "Consultar estado y checklist de garantia", TAB_PORTAL));

        cardsGrid.add(crearTarjetaAcceso(
                "Facturacion",
                "Generar facturas y ventas directas", TAB_FACTURAS));

        cardsGrid.add(crearTarjetaAcceso(
                "Reportes Mensuales",
                "Visualizar metricas e historial", TAB_REPORTES));

        cardsGrid.add(crearTarjetaAcceso(
                "Garantias",
                "Revisar garantias registradas", TAB_GARANTIAS));

        panel.add(lblBienvenida, BorderLayout.NORTH);
        panel.add(cardsGrid, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearTarjetaAcceso(
            String titulo, String desc, int tabIndex) {

        JPanel card = new JPanel(new BorderLayout(8, 8));

        card.setBackground(COLOR_FONDO);

        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_SECUNDARIO, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblT = new JLabel(titulo);

        lblT.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblT.setForeground(COLOR_PRIMARIO);

        JLabel lblD = new JLabel("<html>" + desc + "</html>");

        lblD.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblD.setForeground(Color.DARK_GRAY);

        JButton btnAbrir = new JButton("Abrir modulo >>");

        btnAbrir.setBackground(COLOR_PRIMARIO);
        btnAbrir.setForeground(Color.WHITE);
        btnAbrir.setFocusPainted(false);

        btnAbrir.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        btnAbrir.addActionListener(e ->
                tabbedPane.setSelectedIndex(tabIndex));

        card.add(lblT, BorderLayout.NORTH);
        card.add(lblD, BorderLayout.CENTER);
        card.add(btnAbrir, BorderLayout.SOUTH);

        return card;
    }

    // ==================== MONGODB ====================

    private void cargarClientesYEquipos(DefaultTableModel tableModel) {

        persistController.loadClients(clients);

        persistController.loadEquipments(equipments, clients);

        tableModel.setRowCount(0);

        // Estas listas van en el mismo orden que las filas de la tabla
        filaCliente.clear();
        filaEquipo.clear();

        Set<String> clientesConEquipo = new HashSet<>();

        for (Equipment equipment : equipments) {

            Client owner = equipment.getOwnerClient();

            String id = owner != null
                    ? owner.getClientId() : "N/A";

            String nombre = owner != null
                    ? owner.getFullName() : "Sin cliente";

            if (owner != null) {
                clientesConEquipo.add(id);
            }

            String marcaModelo = equipment.getBrand();

            if (equipment.getModel() != null
                    && !equipment.getModel().isBlank()
                    && !equipment.getModel().equals("N/A")) {

                marcaModelo += " " + equipment.getModel();
            }

            tableModel.addRow(new Object[]{
                id,
                nombre,
                equipment.getDeviceType(),
                marcaModelo,
                "Registrado"
            });

            filaCliente.add(owner);
            filaEquipo.add(equipment);
        }

        for (Client client : clients) {

            if (!clientesConEquipo.contains(client.getClientId())) {

                tableModel.addRow(new Object[]{
                    client.getClientId(),
                    client.getFullName(),
                    "Sin equipo",
                    "-",
                    "Registrado"
                });

                filaCliente.add(client);
                filaEquipo.add(null);
            }
        }

        System.out.println(
                ">> Tabla de clientes y equipos actualizada desde MongoDB."
        );
    }

    // ==================== CLIENTES Y EQUIPOS ====================

    private JPanel crearPanelClientesYEquipos() {

        JPanel splitContainer =
                new JPanel(new GridLayout(1, 2, 16, 0));

        splitContainer.setBackground(Color.WHITE);

        splitContainer.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JPanel leftPanel = new JPanel(new BorderLayout());

        leftPanel.setBackground(Color.WHITE);

        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 215, 222), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());

        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtIdCliente = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtTelefono = new JTextField();

        JTextField txtSerie = new JTextField();
        JTextField txtTipo = new JTextField();
        JTextField txtMarca = new JTextField();
        JTextField txtFalla = new JTextField();

        int row = 0;

        agregarSubtitulo(
                fieldsPanel, gbc, "DATOS DEL CLIENTE", row++);

        agregarCampo(
                fieldsPanel, gbc, "ID de cliente", txtIdCliente, row++);

        agregarCampo(
                fieldsPanel, gbc, "Nombre completo", txtNombre, row++);

        agregarCampo(
                fieldsPanel, gbc, "Telefono", txtTelefono, row++);

        agregarSubtitulo(
                fieldsPanel, gbc, "DATOS DEL EQUIPO", row++);

        agregarCampo(
                fieldsPanel, gbc, "No. de serie", txtSerie, row++);

        agregarCampo(
                fieldsPanel, gbc, "Tipo", txtTipo, row++);

        agregarCampo(
                fieldsPanel, gbc, "Marca", txtMarca, row++);

        agregarCampo(
                fieldsPanel, gbc, "Falla reportada", txtFalla, row++);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 215, 222), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel rightHeader = new JPanel();

        rightHeader.setLayout(
                new BoxLayout(rightHeader, BoxLayout.Y_AXIS));

        rightHeader.setBackground(Color.WHITE);

        JLabel lblTablaTitle =
                new JLabel("CLIENTES Y EQUIPOS REGISTRADOS");

        lblTablaTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        lblTablaTitle.setForeground(COLOR_PRIMARIO);

        JLabel lblTablaSub = new JLabel(
                "Seleccione una fila para actualizarla o eliminarla");

        lblTablaSub.setFont(
                new Font("Segoe UI", Font.PLAIN, 11));

        lblTablaSub.setForeground(Color.GRAY);

        rightHeader.add(lblTablaTitle);
        rightHeader.add(lblTablaSub);

        String[] columnas = {
            "ID", "Cliente", "Equipo", "Marca", "Estado"
        };

        DefaultTableModel tableModel =
                new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabla = new JTable(tableModel);

        tabla.setRowHeight(24);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        JLabel lblFooterInfo = new JLabel(
                "<html><b>Persistencia de datos:</b><br>"
                + "Clientes, equipos, ordenes, inventario, facturas "
                + "y garantias - MongoDB Atlas</html>"
        );

        lblFooterInfo.setFont(
                new Font("Segoe UI", Font.PLAIN, 11));

        lblFooterInfo.setForeground(COLOR_PRIMARIO);

        rightPanel.add(rightHeader, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        rightPanel.add(lblFooterInfo, BorderLayout.SOUTH);

        // ==================== SELECCION DE FILA ====================

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (e.getValueIsAdjusting()) {
                return;
            }

            int fila = tabla.getSelectedRow();

            if (fila < 0 || fila >= filaCliente.size()) {
                return;
            }

            Client cliente = filaCliente.get(fila);
            Equipment equipo = filaEquipo.get(fila);

            txtIdCliente.setText(
                    cliente != null ? cliente.getClientId() : "");

            txtNombre.setText(
                    cliente != null ? cliente.getFullName() : "");

            txtTelefono.setText(
                    cliente != null ? cliente.getPhoneNumber() : "");

            txtSerie.setText(
                    equipo != null ? equipo.getSerialNumber() : "");

            txtTipo.setText(
                    equipo != null ? equipo.getDeviceType() : "");

            txtMarca.setText(
                    equipo != null ? equipo.getBrand() : "");

            txtFalla.setText(
                    equipo != null && equipo.getReportedFaults() != null
                            ? equipo.getReportedFaults() : "");
        });

        // ==================== LIMPIAR ====================

        Runnable limpiarCampos = () -> {

            tabla.clearSelection();

            txtIdCliente.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");

            txtSerie.setText("");
            txtTipo.setText("");
            txtMarca.setText("");
            txtFalla.setText("");

            txtIdCliente.requestFocus();
        };

        // ==================== BOTONES ====================

        JPanel btnBar = new JPanel(new GridLayout(3, 2, 8, 8));

        btnBar.setBackground(Color.WHITE);

        JButton btnRegistrar = crearBoton("Registrar", COLOR_PRIMARIO);
        JButton btnConsultar = crearBoton("Consultar", COLOR_SECUNDARIO);
        JButton btnActualizar = crearBoton("Actualizar", COLOR_PRIMARIO);
        JButton btnEliminar = crearBoton("Eliminar", COLOR_ROJO);
        JButton btnLimpiar = crearBoton("Limpiar", COLOR_ROJO);

        // ---------- CREAR ----------

        btnRegistrar.addActionListener(e -> {

            String id = txtIdCliente.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();

            String serie = txtSerie.getText().trim();
            String tipo = txtTipo.getText().trim();
            String marca = txtMarca.getText().trim();
            String falla = txtFalla.getText().trim();

            if (id.isEmpty() || nombre.isEmpty()
                    || telefono.isEmpty() || serie.isEmpty()
                    || tipo.isEmpty() || marca.isEmpty()
                    || falla.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Todos los campos del cliente y del equipo son obligatorios.",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            if (!validarCliente(nombre, telefono,
                    txtNombre, txtTelefono)) {

                return;
            }

            boolean clienteExistente;

            try {

                if (persistController.equipmentExists(serie)) {

                    JOptionPane.showMessageDialog(this,
                            "Ya existe un equipo con ese numero de serie.\n"
                            + "Seleccione su fila en la tabla y use Actualizar.",
                            "Equipo duplicado",
                            JOptionPane.WARNING_MESSAGE);

                    txtSerie.requestFocus();
                    return;
                }

                Client client = persistController.findClient(id);

                clienteExistente = client != null;

                if (!clienteExistente) {

                    client = new Client(id, nombre, telefono);

                    persistController.saveClient(client);
                }

                Equipment equipment = new Equipment(
                        serie,
                        tipo,
                        marca,
                        "N/A",
                        falla,
                        client
                );

                persistController.saveEquipment(equipment);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "No se completo el registro en MongoDB.\n"
                        + "Es posible que el cliente se haya guardado.\n"
                        + "Detalle: " + ex.getClass().getSimpleName()
                        + ": " + ex.getMessage(),
                        "Error de almacenamiento",
                        JOptionPane.ERROR_MESSAGE);

                return;
            }

            try {

                cargarClientesYEquipos(tableModel);

                JOptionPane.showMessageDialog(this,
                        clienteExistente
                        ? "El cliente ya existia: se agrego el equipo sin\n"
                          + "modificar los datos del cliente (use Actualizar\n"
                          + "para cambiarlos)."
                        : "Cliente y equipo registrados correctamente en MongoDB.",
                        "Registro exitoso",
                        JOptionPane.INFORMATION_MESSAGE);

                limpiarCampos.run();

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Los datos se guardaron, pero no se pudo actualizar la tabla.",
                        "Error de consulta",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        // ---------- LEER ----------

        btnConsultar.addActionListener(e -> {

            try {

                cargarClientesYEquipos(tableModel);

                JOptionPane.showMessageDialog(this,
                        "Datos actualizados desde MongoDB Atlas.\n"
                        + "Clientes: " + clients.size() + "\n"
                        + "Equipos: " + equipments.size(),
                        "Consulta exitosa",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "No se pudieron consultar los datos de MongoDB.\n"
                        + ex.getClass().getSimpleName()
                        + ": " + ex.getMessage(),
                        "Error de consulta",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // ---------- ACTUALIZAR ----------

        btnActualizar.addActionListener(e -> {

            String id = txtIdCliente.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();

            String serie = txtSerie.getText().trim();
            String tipo = txtTipo.getText().trim();
            String marca = txtMarca.getText().trim();
            String falla = txtFalla.getText().trim();

            if (id.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Seleccione un registro de la tabla o complete\n"
                        + "los datos del cliente (ID, nombre y telefono).",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            boolean hayEquipo = !(serie.isEmpty() && tipo.isEmpty()
                    && marca.isEmpty() && falla.isEmpty());

            if (hayEquipo && (serie.isEmpty() || tipo.isEmpty()
                    || marca.isEmpty() || falla.isEmpty())) {

                JOptionPane.showMessageDialog(this,
                        "Para actualizar el equipo complete serie, tipo,\n"
                        + "marca y falla reportada.",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            if (!validarCliente(nombre, telefono,
                    txtNombre, txtTelefono)) {

                return;
            }

            try {

                if (!persistController.clientExists(id)) {

                    JOptionPane.showMessageDialog(this,
                            "El cliente no existe en MongoDB.\n"
                            + "El ID no se puede cambiar: seleccione un\n"
                            + "registro de la tabla o use Registrar.",
                            "Cliente no encontrado",
                            JOptionPane.ERROR_MESSAGE);

                    return;
                }

                if (hayEquipo) {

                    Equipment actual =
                            persistController.findEquipment(serie);

                    if (actual == null) {

                        JOptionPane.showMessageDialog(this,
                                "El equipo no existe en MongoDB.\n"
                                + "El numero de serie no se puede cambiar:\n"
                                + "seleccione un registro o use Registrar.",
                                "Equipo no encontrado",
                                JOptionPane.ERROR_MESSAGE);

                        return;
                    }

                    Client owner = actual.getOwnerClient();

                    if (owner == null
                            || !id.equals(owner.getClientId())) {

                        JOptionPane.showMessageDialog(this,
                                "Ese equipo pertenece a otro cliente.",
                                "Datos inconsistentes",
                                JOptionPane.ERROR_MESSAGE);

                        return;
                    }
                }

                persistController.updateClient(id, nombre, telefono);

                if (hayEquipo) {

                    persistController.updateEquipment(
                            serie, tipo, marca, falla);
                }

                cargarClientesYEquipos(tableModel);

                JOptionPane.showMessageDialog(this,
                        "Datos actualizados correctamente en MongoDB.",
                        "Actualizacion exitosa",
                        JOptionPane.INFORMATION_MESSAGE);

                limpiarCampos.run();

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "No se pudo actualizar en MongoDB.\n"
                        + ex.getClass().getSimpleName()
                        + ": " + ex.getMessage(),
                        "Error de almacenamiento",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // ---------- ELIMINAR ----------

        btnEliminar.addActionListener(e -> {

            int fila = tabla.getSelectedRow();

            if (fila < 0 || fila >= filaCliente.size()) {

                JOptionPane.showMessageDialog(this,
                        "Seleccione en la tabla el registro que desea eliminar.",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            Client cliente = filaCliente.get(fila);
            Equipment equipo = filaEquipo.get(fila);

            try {

                boolean eliminado = false;

                if (equipo != null && cliente != null) {

                    String[] opciones = {
                        "Solo el equipo",
                        "Cliente y todos sus equipos",
                        "Cancelar"
                    };

                    int opcion = JOptionPane.showOptionDialog(this,
                            "Que desea eliminar?\n\n"
                            + "Equipo: " + equipo.getSerialNumber() + "\n"
                            + "Cliente: " + cliente.getFullName(),
                            "Confirmar eliminacion",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.WARNING_MESSAGE,
                            null,
                            opciones,
                            opciones[2]);

                    if (opcion == 0) {

                        eliminado = eliminarEquipoRegistrado(equipo);

                    } else if (opcion == 1) {

                        eliminado = eliminarClienteRegistrado(cliente);

                    } else {

                        return;
                    }

                } else if (equipo != null) {

                    int opcion = JOptionPane.showConfirmDialog(this,
                            "Desea eliminar el equipo "
                            + equipo.getSerialNumber() + " de MongoDB?",
                            "Confirmar eliminacion",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

                    if (opcion != JOptionPane.YES_OPTION) {
                        return;
                    }

                    eliminado = eliminarEquipoRegistrado(equipo);

                } else if (cliente != null) {

                    int opcion = JOptionPane.showConfirmDialog(this,
                            "Desea eliminar al cliente "
                            + cliente.getFullName() + " de MongoDB?",
                            "Confirmar eliminacion",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

                    if (opcion != JOptionPane.YES_OPTION) {
                        return;
                    }

                    eliminado = eliminarClienteRegistrado(cliente);
                }

                if (eliminado) {

                    cargarClientesYEquipos(tableModel);

                    JOptionPane.showMessageDialog(this,
                            "Registro eliminado correctamente de MongoDB.",
                            "Eliminacion exitosa",
                            JOptionPane.INFORMATION_MESSAGE);

                    limpiarCampos.run();
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "No se pudo eliminar el registro.\n"
                        + ex.getClass().getSimpleName()
                        + ": " + ex.getMessage(),
                        "Error de almacenamiento",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // ---------- LIMPIAR ----------

        btnLimpiar.addActionListener(e -> limpiarCampos.run());

        btnBar.add(btnRegistrar);
        btnBar.add(btnConsultar);
        btnBar.add(btnActualizar);
        btnBar.add(btnEliminar);
        btnBar.add(btnLimpiar);

        leftPanel.add(fieldsPanel, BorderLayout.NORTH);
        leftPanel.add(btnBar, BorderLayout.SOUTH);

        splitContainer.add(leftPanel);
        splitContainer.add(rightPanel);

        SwingUtilities.invokeLater(() -> {

            try {

                cargarClientesYEquipos(tableModel);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "No se pudieron cargar los registros de MongoDB.\n"
                        + ex.getClass().getSimpleName()
                        + ": " + ex.getMessage(),
                        "Error de conexion",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        return splitContainer;
    }

    // ==================== VALIDACION Y BORRADO ====================

    private boolean validarCliente(
            String nombre,
            String telefono,
            JTextField txtNombre,
            JTextField txtTelefono) {

        if (!nombre.matches("[\\p{L} ]{3,60}")) {

            JOptionPane.showMessageDialog(this,
                    "El nombre debe contener letras y minimo 3 caracteres.",
                    "Dato invalido",
                    JOptionPane.ERROR_MESSAGE);

            txtNombre.requestFocus();
            return false;
        }

        if (!telefono.matches("\\d{7,15}")) {

            JOptionPane.showMessageDialog(this,
                    "El telefono debe contener entre 7 y 15 digitos.",
                    "Dato invalido",
                    JOptionPane.ERROR_MESSAGE);

            txtTelefono.requestFocus();
            return false;
        }

        return true;
    }

    /** Elimina un equipo si no tiene ordenes de reparacion. */
    private boolean eliminarEquipoRegistrado(Equipment equipo) {

        long ordenes = persistController
                .countOrdersBySerial(equipo.getSerialNumber());

        if (ordenes > 0) {

            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar el equipo: tiene "
                    + ordenes + " orden(es) de reparacion.\n"
                    + "Elimine primero esas ordenes.",
                    "Eliminacion no permitida",
                    JOptionPane.WARNING_MESSAGE);

            return false;
        }

        return persistController
                .deleteEquipment(equipo.getSerialNumber());
    }

    /**
     * Elimina un cliente y sus equipos si no tiene ordenes
     * de reparacion ni facturas.
     */
    private boolean eliminarClienteRegistrado(Client cliente) {

        String id = cliente.getClientId();

        long ordenes = persistController.countOrdersByClient(id);
        long facturas = persistController.countInvoicesByClient(id);

        if (ordenes > 0 || facturas > 0) {

            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar al cliente: tiene "
                    + ordenes + " orden(es) y "
                    + facturas + " factura(s) asociadas.\n"
                    + "Elimine primero esos registros.",
                    "Eliminacion no permitida",
                    JOptionPane.WARNING_MESSAGE);

            return false;
        }

        persistController.deleteEquipmentsByClient(id);

        return persistController.deleteClient(id);
    }

    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    // ==================== OTROS MODULOS ====================

    private JPanel crearPanelModulo(
            String tituloForm,
            String[] campos,
            String tituloTabla,
            String[] columnasTabla) {

        JPanel splitContainer =
                new JPanel(new GridLayout(1, 2, 16, 0));

        splitContainer.setBackground(Color.WHITE);

        splitContainer.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        JPanel leftPanel = new JPanel(new BorderLayout());

        leftPanel.setBackground(Color.WHITE);

        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 215, 222), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());

        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregarSubtitulo(fieldsPanel, gbc, tituloForm, 0);

        JTextField[] inputs = new JTextField[campos.length];

        for (int i = 0; i < campos.length; i++) {

            inputs[i] = new JTextField();

            agregarCampo(
                    fieldsPanel, gbc, campos[i], inputs[i], i + 1);
        }

        DefaultTableModel model =
                new DefaultTableModel(columnasTabla, 0);

        JTable table = new JTable(model);

        table.setRowHeight(24);

        table.getTableHeader().setBackground(COLOR_PRIMARIO);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        JPanel btnBar =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

        btnBar.setBackground(Color.WHITE);

        JButton btnGuardar = new JButton("Registrar");

        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);

        btnGuardar.addActionListener(e -> {

            for (int i = 0; i < campos.length; i++) {

                String valor = inputs[i].getText().trim();
                String etiqueta = campos[i];

                if (valor.isEmpty()
                        && !etiqueta.toLowerCase().contains("opcional")) {

                    JOptionPane.showMessageDialog(this,
                            "El campo '" + etiqueta + "' no puede estar vacio.",
                            "Validacion de campos",
                            JOptionPane.WARNING_MESSAGE);

                    inputs[i].requestFocus();
                    return;
                }

                if (etiqueta.contains("Stock")) {

                    try {

                        int num = Integer.parseInt(valor);

                        if (num < 0) {
                            throw new NumberFormatException();
                        }

                    } catch (NumberFormatException ex) {

                        JOptionPane.showMessageDialog(this,
                                "El campo '" + etiqueta
                                + "' debe ser un numero entero no negativo.",
                                "Formato numerico invalido",
                                JOptionPane.ERROR_MESSAGE);

                        inputs[i].requestFocus();
                        return;
                    }
                }

                if (etiqueta.contains("($)")
                        || etiqueta.contains("(%)")) {

                    try {

                        double dec = Double.parseDouble(valor);

                        if (dec < 0 || !Double.isFinite(dec)) {
                            throw new NumberFormatException();
                        }

                    } catch (NumberFormatException ex) {

                        JOptionPane.showMessageDialog(this,
                                "El campo '" + etiqueta
                                + "' debe ser un valor numerico valido.",
                                "Formato numerico invalido",
                                JOptionPane.ERROR_MESSAGE);

                        inputs[i].requestFocus();
                        return;
                    }
                }
            }

            Object[] rowData = new Object[columnasTabla.length];

            for (int i = 0; i < columnasTabla.length; i++) {

                rowData[i] = (i < inputs.length
                        && !inputs[i].getText().trim().isEmpty())
                        ? inputs[i].getText().trim() : "-";
            }

            model.addRow(rowData);

            JOptionPane.showMessageDialog(this,
                    "Registro agregado a la tabla.\n"
                    + "Este modulo aun no tiene persistencia en MongoDB.",
                    "Registro temporal",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        JButton btnLimpiar = new JButton("Limpiar");

        btnLimpiar.setBackground(COLOR_ROJO);
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFocusPainted(false);

        btnLimpiar.addActionListener(e -> {

            for (JTextField tf : inputs) {
                tf.setText("");
            }
        });

        btnBar.add(btnGuardar);
        btnBar.add(btnLimpiar);

        leftPanel.add(fieldsPanel, BorderLayout.NORTH);
        leftPanel.add(btnBar, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 215, 222), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblT = new JLabel(tituloTabla);

        lblT.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblT.setForeground(COLOR_PRIMARIO);

        rightPanel.add(lblT, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(table), BorderLayout.CENTER);

        splitContainer.add(leftPanel);
        splitContainer.add(rightPanel);

        return splitContainer;
    }

    // ==================== COMPONENTES ====================

    private void agregarSubtitulo(
            JPanel panel,
            GridBagConstraints gbc,
            String texto,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        JLabel lbl = new JLabel(texto);

        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_PRIMARIO);

        lbl.setBorder(
                new EmptyBorder(row == 0 ? 0 : 10, 0, 4, 0));

        panel.add(lbl, gbc);

        gbc.gridwidth = 1;
    }

    private void agregarCampo(
            JPanel panel,
            GridBagConstraints gbc,
            String etiqueta,
            JTextField campo,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;

        JLabel lbl = new JLabel(etiqueta);

        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.65;

        campo.setPreferredSize(new Dimension(180, 26));

        panel.add(campo, gbc);
    }
}
