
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
                tabbedPane.setSelectedIndex(0));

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
                tabbedPane.setSelectedIndex(1));

        mClientes.add(miClientes);

        JMenu mReparaciones = new JMenu("Reparaciones");

        JMenuItem miOrdenes =
                new JMenuItem("Ordenes de Reparacion");

        miOrdenes.addActionListener(e ->
                tabbedPane.setSelectedIndex(2));

        JMenuItem miPortal =
                new JMenuItem("Portal Cliente / Garantia");

        miPortal.addActionListener(e ->
                tabbedPane.setSelectedIndex(4));

        mReparaciones.add(miOrdenes);
        mReparaciones.add(miPortal);

        JMenu mInventario = new JMenu("Inventario");

        JMenuItem miInventario =
                new JMenuItem("Repuestos y Stock");

        miInventario.addActionListener(e ->
                tabbedPane.setSelectedIndex(3));

        mInventario.add(miInventario);

        JMenu mFacturacion = new JMenu("Facturacion");

        JMenuItem miFacturas =
                new JMenuItem("Facturas y Ventas Directas");

        miFacturas.addActionListener(e ->
                tabbedPane.setSelectedIndex(5));

        mFacturacion.add(miFacturas);

        JMenu mReportes = new JMenu("Reportes");

        JMenuItem miReportes =
                new JMenuItem("Reportes Mensuales");

        miReportes.addActionListener(e ->
                tabbedPane.setSelectedIndex(6));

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

        tabbedPane.addTab("Inicio", crearPanelInicio());

        tabbedPane.addTab(
                "Clientes y equipos",
                crearPanelClientesYEquipos()
        );

        tabbedPane.addTab("Ordenes", crearPanelModulo(
                "DATOS DE LA ORDEN DE REPARACION",
                new String[]{
                    "ID Orden",
                    "ID Cliente",
                    "No. Serie Equipo",
                    "Tecnico Asignado",
                    "Diagnostico",
                    "Estado"
                },
                "ORDENES DE REPARACION REGISTRADAS",
                new String[]{
                    "ID Orden", "Cliente", "Equipo", "Tecnico", "Estado"
                }
        ));

        tabbedPane.addTab("Inventario", crearPanelModulo(
                "GESTION DE REPUESTOS E INVENTARIO",
                new String[]{
                    "Codigo Repuesto",
                    "Nombre / Descripcion",
                    "Proveedor",
                    "Stock Actual",
                    "Stock Minimo",
                    "Precio Unitario ($)"
                },
                "INVENTARIO Y ALERTAS DE STOCK",
                new String[]{
                    "Codigo", "Repuesto", "Stock", "Precio", "Alerta"
                }
        ));

        tabbedPane.addTab("Portal cliente", crearPanelModulo(
                "CONSULTA DE ESTADO Y GARANTIA",
                new String[]{
                    "ID Orden / Cedula",
                    "No. de Serie",
                    "Checklist Garantia",
                    "Observaciones"
                },
                "SEGUIMIENTO EN TIEMPO REAL",
                new String[]{
                    "Orden", "Equipo", "Fecha Ingreso",
                    "Estado Actual", "Garantia"
                }
        ));

        tabbedPane.addTab("Facturas", crearPanelModulo(
                "EMISION DE FACTURAS Y VENTA DIRECTA",
                new String[]{
                    "No. Factura",
                    "ID Cliente / Cedula",
                    "ID Orden (opcional)",
                    "Subtotal ($)",
                    "IVA (%)",
                    "Total ($)"
                },
                "HISTORIAL DE FACTURACION",
                new String[]{
                    "No. Factura", "Cliente", "Concepto", "Total", "Estado"
                }
        ));

        tabbedPane.addTab("Reportes", crearPanelModulo(
                "GENERACION DE REPORTE MENSUAL",
                new String[]{
                    "Mes / Ano",
                    "Tipo de Reporte",
                    "Filtro Tecnico",
                    "Formato Exportacion"
                },
                "RESUMEN DE INGRESOS Y REPARACIONES",
                new String[]{
                    "Periodo", "Ordenes Cerradas",
                    "Ventas Repuestos", "Total Ingresos"
                }
        ));

        JPanel centerContainer = new JPanel(new BorderLayout());

        centerContainer.setBorder(
                new EmptyBorder(0, 14, 14, 14));

        centerContainer.setBackground(COLOR_FONDO);
        centerContainer.add(tabbedPane, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
    }

    // ==================== INICIO ====================

    private JPanel crearPanelInicio() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));

        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblBienvenida = new JLabel(
                "Bienvenido a TecniZoneApp - Centro de Servicio Tecnico");

        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBienvenida.setForeground(COLOR_PRIMARIO);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        cardsGrid.setBackground(Color.WHITE);

        cardsGrid.add(crearTarjetaAcceso(
                "Clientes y Equipos",
                "Registrar clientes y equipos ingresados", 1));

        cardsGrid.add(crearTarjetaAcceso(
                "Ordenes de Reparacion",
                "Asignar tecnicos y actualizar diagnosticos", 2));

        cardsGrid.add(crearTarjetaAcceso(
                "Inventario de Repuestos",
                "Controlar stock y alertas de minimos", 3));

        cardsGrid.add(crearTarjetaAcceso(
                "Portal del Cliente",
                "Consultar estado y checklist de garantia", 4));

        cardsGrid.add(crearTarjetaAcceso(
                "Facturacion",
                "Generar facturas y ventas directas", 5));

        cardsGrid.add(crearTarjetaAcceso(
                "Reportes Mensuales",
                "Visualizar metricas e historial", 6));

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
                fieldsPanel, gbc, "Marca / modelo", txtMarca, row++);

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

        JLabel lblTablaSub =
                new JLabel("Registros almacenados en MongoDB Atlas");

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

        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        JLabel lblFooterInfo = new JLabel(
                "<html><b>Persistencia de datos:</b><br>"
                + "Clientes y equipos - MongoDB Atlas<br>"
                + "Otros modulos - Integracion pendiente</html>"
        );

        lblFooterInfo.setFont(
                new Font("Segoe UI", Font.PLAIN, 11));

        lblFooterInfo.setForeground(COLOR_PRIMARIO);

        rightPanel.add(rightHeader, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        rightPanel.add(lblFooterInfo, BorderLayout.SOUTH);

        JPanel btnBar =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

        btnBar.setBackground(Color.WHITE);

        JButton btnRegistrar = new JButton("Registrar");

        btnRegistrar.setBackground(COLOR_PRIMARIO);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFocusPainted(false);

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

            if (!nombre.matches("[\\p{L} ]{3,60}")) {

                JOptionPane.showMessageDialog(this,
                        "El nombre debe contener letras y minimo 3 caracteres.",
                        "Dato invalido",
                        JOptionPane.ERROR_MESSAGE);

                txtNombre.requestFocus();
                return;
            }

            if (!telefono.matches("\\d{7,15}")) {

                JOptionPane.showMessageDialog(this,
                        "El telefono debe contener entre 7 y 15 digitos.",
                        "Dato invalido",
                        JOptionPane.ERROR_MESSAGE);

                txtTelefono.requestFocus();
                return;
            }

            try {

                Client client = new Client(
                        id,
                        nombre,
                        telefono
                );

                Equipment equipment = new Equipment(
                        serie,
                        tipo,
                        marca,
                        "N/A",
                        falla,
                        client
                );

                persistController.saveClient(client);

                persistController.saveEquipment(equipment);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "No se completo el registro en MongoDB.\n"
                        + "Es posible que el cliente se haya guardado.\n"
                        + "Detalle: " + ex.getClass().getSimpleName(),
                        "Error de almacenamiento",
                        JOptionPane.ERROR_MESSAGE);

                return;
            }

            try {

                cargarClientesYEquipos(tableModel);

                JOptionPane.showMessageDialog(this,
                        "Cliente y equipo registrados correctamente en MongoDB.",
                        "Registro exitoso",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Los datos se guardaron, pero no se pudo actualizar la tabla.",
                        "Error de consulta",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton btnConsultar = new JButton("Consultar");

        btnConsultar.setBackground(COLOR_SECUNDARIO);
        btnConsultar.setForeground(Color.WHITE);
        btnConsultar.setFocusPainted(false);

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
                        + ex.getClass().getSimpleName(),
                        "Error de consulta",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnLimpiar = new JButton("Limpiar");

        btnLimpiar.setBackground(COLOR_ROJO);
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFocusPainted(false);

        btnLimpiar.addActionListener(e -> {

            txtIdCliente.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");

            txtSerie.setText("");
            txtTipo.setText("");
            txtMarca.setText("");
            txtFalla.setText("");

            txtIdCliente.requestFocus();
        });

        btnBar.add(btnRegistrar);
        btnBar.add(btnConsultar);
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
                        + ex.getClass().getSimpleName(),
                        "Error de conexion",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        return splitContainer;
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
