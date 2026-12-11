package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.CrudController;
import ec.edu.espe.tecnizoneapp.model.Client;
import ec.edu.espe.tecnizoneapp.controller.MongoInventoryController;
import ec.edu.espe.tecnizoneapp.controller.MongoRepairOrderController;
import ec.edu.espe.tecnizoneapp.controller.MongoWarrantyController;
import ec.edu.espe.tecnizoneapp.model.Equipment;
import ec.edu.espe.tecnizoneapp.model.Part;
import ec.edu.espe.tecnizoneapp.components.PageSwitcher;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.components.SidebarMenu;
import ec.edu.espe.tecnizoneapp.utils.UiTask;

import java.awt.*;
import java.net.URL;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import org.bson.Document;

/**
 *
 * @author Lesly Muzo CodeX3Team, @ESPE
 */
public class FrmMenu extends JFrame {

    private final Color PRIMARY_COLOR = new Color(27, 54, 93);
    private final Color SECONDARY_COLOR = new Color(74, 141, 183);
    private final Color RED_COLOR = new Color(200, 55, 45);
    private final Color BACKGROUND_COLOR = new Color(244, 246, 249);

    private final CrudController persistController =
            new CrudController();

    private final ArrayList<Client> clients = new ArrayList<>();
    private final ArrayList<Equipment> equipments = new ArrayList<>();

    // Cliente / equipo de cada fila de la tabla (mismo orden que las filas)
    private final ArrayList<Client> clientRow = new ArrayList<>();
    private final ArrayList<Equipment> equipmentRow = new ArrayList<>();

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
    private static final int TAB_ANALISIS = 9;

    private static final String HOME_SLOGAN =
            "Tu tecnología, en las mejores manos";

    private static final Color WARNING_COLOR = new Color(214, 137, 16);
    private static final Color OK_COLOR = new Color(0, 130, 70);
    private static final int WARRANTY_WARNING_DAYS = 7;

    /** One notice shown in the home carousel. */
    private static final class HomeAlert {

        final String tag;
        final String title;
        final String detail;
        final int targetTab;
        final Color color;

        HomeAlert(String tag, String title, String detail,
                int targetTab, Color color) {
            this.tag = tag;
            this.title = title;
            this.detail = detail;
            this.targetTab = targetTab;
            this.color = color;
        }
    }

    private final ArrayList<HomeAlert> homeAlerts = new ArrayList<>();
    private int alertIndex = 0;

    private JPanel alertCard;
    private JLabel lblAlertTag;
    private JLabel lblAlertTitle;
    private JLabel lblAlertDetail;
    private JLabel lblAlertCounter;
    private JButton btnAlertPrev;
    private JButton btnAlertNext;
    private JButton btnAlertOpen;

    private PageSwitcher pages;
    private SidebarMenu sidebar;
    private final String usuarioActivo;

    public FrmMenu(String usuarioActivo) {
        this.usuarioActivo = usuarioActivo;
        initComponents();
    }

    private void initComponents() {

        setTitle("TecniZoneApp - Sistema de gestion de reparaciones | CodeX3Team");
        setSize(1250, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(12, 18, 8, 18));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(BACKGROUND_COLOR);

        JLabel lblMainTitle =
                new JLabel("TECNIZONE APP  |  SISTEMA DE GESTION");

        lblMainTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblMainTitle.setForeground(PRIMARY_COLOR);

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

            lblHeaderLogo.setForeground(PRIMARY_COLOR);
        }

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(lblHeaderLogo, BorderLayout.EAST);

        pages = new PageSwitcher();

        // El orden debe coincidir con las constantes TAB_*
        pages.addPage(createHomePanel());
        pages.addPage(createClientsAndEquipmentPanel());
        pages.addPage(new RepairOrdersPanel());
        pages.addPage(new RepairCostsPanel());
        pages.addPage(new InventoryPanel());
        pages.addPage(new CustomerPortalPanel());
        pages.addPage(new InvoicesPanel());
        pages.addPage(new ReportsPanel());
        pages.addPage(new WarrantyPanel());
        pages.addPage(new AnalyticsCenterPanel(usuarioActivo));

        sidebar = createSidebarMenu();

        JPanel centerContainer = new JPanel(new BorderLayout());

        centerContainer.setBorder(
                new EmptyBorder(0, 14, 14, 14));

        centerContainer.setBackground(BACKGROUND_COLOR);
        centerContainer.add(pages, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
    }



    private SidebarMenu createSidebarMenu() {

        SidebarMenu menu = new SidebarMenu("Menú", this::navigateTo);

        // Nueve opciones principales; las opciones secundarias se despliegan por grupo.
        menu.addItem("Inicio", TAB_INICIO);
        menu.addItem("Clientes y equipos", TAB_CLIENTES);

        SidebarMenu.Group reparaciones = menu.addGroup("Reparaciones");
        reparaciones.addSubItem("Órdenes de reparación", TAB_ORDENES);
        reparaciones.addSubItem("Costos de reparación", TAB_COSTOS);
        reparaciones.addSubItem("Portal del cliente", TAB_PORTAL);
        reparaciones.addSubItem("Garantías", TAB_GARANTIAS);
        reparaciones.addSubItem("Seguimiento de órdenes", TAB_ORDENES);
        reparaciones.addSubItem("Presupuestos de reparación", TAB_COSTOS);

        menu.addItem("Inventario", TAB_INVENTARIO);
        menu.addItem("Facturación", TAB_FACTURAS);
        menu.addItem("Reportes", TAB_REPORTES);
        menu.addItem("Centro de análisis", TAB_ANALISIS);

        SidebarMenu.Group cuenta = menu.addGroup("Cuenta");
        cuenta.addSubAction("Cambiar contraseña", () ->
                new ChangePasswordDialog(this, usuarioActivo).setVisible(true));
        cuenta.addSubAction("Acerca de", () ->
                JOptionPane.showMessageDialog(this,
                        "TecniZoneApp v1.0.0\n"
                        + "Desarrollado por CodeX3Team (C) 2026\n"
                        + "Local: TecniZone - Servicio Técnico",
                        "Acerca de",
                        JOptionPane.INFORMATION_MESSAGE));
        cuenta.addSubAction("Cerrar sesión", () -> {
            new FrmLogin().setVisible(true);
            this.dispose();
        });

        SidebarMenu.Group sistema = menu.addGroup("Sistema");
        sistema.addSubAction("Salir de la aplicación", () -> System.exit(0));

        menu.select(TAB_INICIO);
        return menu;
    }

    /** Shows a page and keeps the side menu highlight in sync. */
    private void navigateTo(int pageIndex) {
        pages.showPage(pageIndex);
        sidebar.select(pageIndex);

        if (pageIndex == TAB_INICIO) {
            refreshHomeAlerts();
        }
    }

    private JPanel createHomePanel() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // "Tecni" in navy + "Zone" in red, same size, side by side
        JLabel lblTecni = new JLabel("Tecni");
        lblTecni.setFont(new Font("Segoe UI", Font.BOLD, 96));
        lblTecni.setForeground(PRIMARY_COLOR);

        JLabel lblZone = new JLabel("Zone");
        lblZone.setFont(new Font("Segoe UI", Font.BOLD, 96));
        lblZone.setForeground(RED_COLOR);

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.setOpaque(false);
        brand.add(lblTecni);
        brand.add(lblZone);

        // Small red divider between the name and the slogan
        JPanel divider = new JPanel();
        divider.setBackground(RED_COLOR);
        divider.setPreferredSize(new Dimension(90, 4));
        divider.setMinimumSize(new Dimension(90, 4));
        divider.setMaximumSize(new Dimension(90, 4));

        JLabel lblSlogan = new JLabel(HOME_SLOGAN);
        lblSlogan.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblSlogan.setForeground(SECONDARY_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy = 0;
        panel.add(brand, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(8, 0, 18, 0);
        panel.add(divider, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(lblSlogan, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(45, 0, 0, 0);
        panel.add(createAlertCarousel(), gbc);

        refreshHomeAlerts();

        return panel;
    }

    // ==================== ALERT CAROUSEL ====================

    private JPanel createAlertCarousel() {

        btnAlertPrev = createArrowButton("\u25C0");
        btnAlertNext = createArrowButton("\u25B6");

        btnAlertPrev.addActionListener(e -> moveAlert(-1));
        btnAlertNext.addActionListener(e -> moveAlert(1));

        lblAlertTag = new JLabel(" ");
        lblAlertTag.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblAlertTitle = new JLabel(" ");
        lblAlertTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblAlertTitle.setForeground(PRIMARY_COLOR);

        lblAlertDetail = new JLabel(" ");
        lblAlertDetail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblAlertDetail.setForeground(Color.DARK_GRAY);

        lblAlertCounter = new JLabel(" ");
        lblAlertCounter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAlertCounter.setForeground(Color.GRAY);

        btnAlertOpen = new JButton("Ver >>");
        btnAlertOpen.setBackground(PRIMARY_COLOR);
        btnAlertOpen.setForeground(Color.WHITE);
        btnAlertOpen.setFocusPainted(false);
        btnAlertOpen.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAlertOpen.addActionListener(e -> {
            if (!homeAlerts.isEmpty()) {
                navigateTo(homeAlerts.get(alertIndex).targetTab);
            }
        });

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);

        lblAlertTag.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAlertTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAlertDetail.setAlignmentX(Component.CENTER_ALIGNMENT);

        text.add(lblAlertTag);
        text.add(Box.createVerticalStrut(6));
        text.add(lblAlertTitle);
        text.add(Box.createVerticalStrut(4));
        text.add(lblAlertDetail);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(lblAlertCounter, BorderLayout.CENTER);
        footer.add(btnAlertOpen, BorderLayout.EAST);
        lblAlertCounter.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(text, BorderLayout.CENTER);
        center.add(footer, BorderLayout.SOUTH);

        alertCard = new JPanel(new BorderLayout(10, 0));
        alertCard.setBackground(BACKGROUND_COLOR);
        alertCard.setPreferredSize(new Dimension(680, 150));
        alertCard.add(btnAlertPrev, BorderLayout.WEST);
        alertCard.add(center, BorderLayout.CENTER);
        alertCard.add(btnAlertNext, BorderLayout.EAST);

        showAlertMessage("Cargando alertas...");

        return alertCard;
    }

    private JButton createArrowButton(String symbol) {

        JButton button = new JButton(symbol);

        button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
        button.setForeground(PRIMARY_COLOR);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(50, 50));

        return button;
    }

    private void setAlertBorder(Color color) {

        alertCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(color, 2, true),
                new EmptyBorder(14, 10, 12, 14)));
    }

    /** Reloads the alerts in the background so the window never freezes. */
    private void refreshHomeAlerts() {

        if (alertCard == null) {
            return;
        }

        UiTask.run(this,
                this::buildHomeAlerts,
                alerts -> {
                    homeAlerts.clear();
                    homeAlerts.addAll(alerts);
                    alertIndex = 0;
                    showCurrentAlert();
                },
                ex -> showAlertMessage(
                        "No se pudieron cargar las alertas"));
    }

    private void moveAlert(int step) {

        if (homeAlerts.size() < 2) {
            return;
        }

        alertIndex = (alertIndex + step + homeAlerts.size())
                % homeAlerts.size();

        showCurrentAlert();
    }

    private void showCurrentAlert() {

        if (homeAlerts.isEmpty()) {

            lblAlertTag.setText("TODO EN ORDEN");
            lblAlertTag.setForeground(OK_COLOR);
            lblAlertTitle.setText("No hay alertas pendientes");
            lblAlertDetail.setText(
                    "Inventario, órdenes y garantías al día.");
            lblAlertCounter.setText(" ");
            setAlertBorder(OK_COLOR);

            btnAlertOpen.setVisible(false);
            btnAlertPrev.setEnabled(false);
            btnAlertNext.setEnabled(false);
            return;
        }

        HomeAlert alert = homeAlerts.get(alertIndex);

        lblAlertTag.setText(alert.tag);
        lblAlertTag.setForeground(alert.color);
        lblAlertTitle.setText(alert.title);
        lblAlertDetail.setText(alert.detail);
        lblAlertCounter.setText("Alerta " + (alertIndex + 1)
                + " de " + homeAlerts.size());
        setAlertBorder(alert.color);

        btnAlertOpen.setVisible(true);
        btnAlertPrev.setEnabled(homeAlerts.size() > 1);
        btnAlertNext.setEnabled(homeAlerts.size() > 1);
    }

    private void showAlertMessage(String message) {

        lblAlertTag.setText(" ");
        lblAlertTitle.setText(message);
        lblAlertDetail.setText(" ");
        lblAlertCounter.setText(" ");
        setAlertBorder(SECONDARY_COLOR);

        btnAlertOpen.setVisible(false);
        btnAlertPrev.setEnabled(false);
        btnAlertNext.setEnabled(false);
    }

    /**
     * Builds the list of alerts, most urgent first. Each source is read
     * on its own so a failure in one does not hide the others.
     */
    private List<HomeAlert> buildHomeAlerts() {

        List<HomeAlert> soldOut = new ArrayList<>();
        List<HomeAlert> overdue = new ArrayList<>();
        List<HomeAlert> lowStock = new ArrayList<>();
        List<HomeAlert> ready = new ArrayList<>();
        List<HomeAlert> warranties = new ArrayList<>();

        LocalDate today = LocalDate.now(ZoneId.of("America/Guayaquil"));

        try {
            MongoInventoryController inventory =
                    new MongoInventoryController();

            for (Part part : inventory.loadParts()) {

                String state = inventory.getStockAlert(part);
                String name = part.getName() + " (" + part.getCode() + ")";

                if ("Agotado".equals(state)) {

                    soldOut.add(new HomeAlert("REPUESTO AGOTADO", name,
                            "No quedan unidades en el inventario.",
                            TAB_INVENTARIO, RED_COLOR));

                } else if ("Stock bajo".equals(state)) {

                    lowStock.add(new HomeAlert("STOCK BAJO", name,
                            "Quedan solo " + part.getCurrentStock()
                            + " unidades.",
                            TAB_INVENTARIO, WARNING_COLOR));
                }
            }
        } catch (RuntimeException ex) {
            // inventory alerts unavailable
        }

        try {
            for (Document order
                    : new MongoRepairOrderController().loadOrders()) {

                String status = AppConstants.toOrderStatusCode(
                        order.getString("currentStatus"));

                String number = order.getString("orderNumber");
                String client = order.getString("clientName");
                String device = order.getString("deviceType");

                String who = (client == null ? "Cliente" : client)
                        + (device == null ? "" : " - " + device);

                if (AppConstants.ORDER_READY.equals(status)) {

                    ready.add(new HomeAlert("LISTA PARA ENTREGAR",
                            "Orden " + number, who,
                            TAB_ORDENES, SECONDARY_COLOR));

                } else if (!AppConstants.ORDER_DELIVERED.equals(status)
                        && !AppConstants.ORDER_CANCELLED.equals(status)) {

                    LocalDate due = MongoRepairOrderController
                            .toLocalDate(order.getDate(
                                    "estimatedDeliveryDate"));

                    if (due != null && due.isBefore(today)) {

                        overdue.add(new HomeAlert("ORDEN ATRASADA",
                                "Orden " + number,
                                who + " - debía entregarse el " + due,
                                TAB_ORDENES, RED_COLOR));
                    }
                }
            }
        } catch (RuntimeException ex) {
            // order alerts unavailable
        }

        try {
            for (Document order
                    : new MongoWarrantyController().loadWarranties()) {

                if (!"Vigente".equals(
                        MongoWarrantyController.getWarrantyStatus(order))) {
                    continue;
                }

                LocalDate expiration = LocalDate.parse(
                        order.get("warranty", Document.class)
                                .getString("expirationDate"));

                long days = java.time.temporal.ChronoUnit.DAYS
                        .between(today, expiration);

                if (days <= WARRANTY_WARNING_DAYS) {

                    warranties.add(new HomeAlert("GARANTÍA POR VENCER",
                            "Orden " + order.getString("orderNumber"),
                            "Vence el " + expiration + " (en " + days
                            + (days == 1 ? " día)" : " días)"),
                            TAB_GARANTIAS, WARNING_COLOR));
                }
            }
        } catch (RuntimeException ex) {
            // warranty alerts unavailable
        }

        List<HomeAlert> all = new ArrayList<>();
        all.addAll(soldOut);
        all.addAll(overdue);
        all.addAll(lowStock);
        all.addAll(ready);
        all.addAll(warranties);

        return all;
    }

    // ==================== MONGODB ====================

    private void loadClientsAndEquipment(DefaultTableModel tableModel) {

        persistController.loadClients(clients);

        persistController.loadEquipments(equipments, clients);

        tableModel.setRowCount(0);

        // Estas listas van en el mismo orden que las filas de la tabla
        clientRow.clear();
        equipmentRow.clear();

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

            clientRow.add(owner);
            equipmentRow.add(equipment);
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

                clientRow.add(client);
                equipmentRow.add(null);
            }
        }

        System.out.println(
                ">> Tabla de clientes y equipos actualizada desde MongoDB."
        );
    }

    // ==================== CLIENTES Y EQUIPOS ====================

    private JPanel createClientsAndEquipmentPanel() {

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
        JTextField txtModel = new JTextField();
        JTextField txtFalla = new JTextField();

        int row = 0;

        addSubtitle(
                fieldsPanel, gbc, "DATOS DEL CLIENTE", row++);

        addField(
                fieldsPanel, gbc, "ID de cliente", txtIdCliente, row++);

        addField(
                fieldsPanel, gbc, "Nombre completo", txtNombre, row++);

        addField(
                fieldsPanel, gbc, "Telefono", txtTelefono, row++);

        addSubtitle(
                fieldsPanel, gbc, "DATOS DEL EQUIPO", row++);

        addField(
                fieldsPanel, gbc, "No. de serie", txtSerie, row++);

        addField(
                fieldsPanel, gbc, "Tipo", txtTipo, row++);

        addField(
                fieldsPanel, gbc, "Marca", txtMarca, row++);

        addField(fieldsPanel, gbc, "Modelo", txtModel, row++);

        addField(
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

        lblTablaTitle.setForeground(PRIMARY_COLOR);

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

        tabla.getTableHeader().setBackground(PRIMARY_COLOR);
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

        lblFooterInfo.setForeground(PRIMARY_COLOR);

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

            if (fila < 0 || fila >= clientRow.size()) {
                return;
            }

            Client cliente = clientRow.get(fila);
            Equipment equipo = equipmentRow.get(fila);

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

            txtModel.setText(equipo != null ? equipo.getModel() : "");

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
            txtModel.setText("");
            txtFalla.setText("");

            txtIdCliente.requestFocus();
        };

        // ==================== BOTONES ====================

        JPanel btnBar = new JPanel(new GridLayout(3, 2, 8, 8));

        btnBar.setBackground(Color.WHITE);

        JButton btnRegistrar = createButton("Registrar", PRIMARY_COLOR);
        JButton btnConsultar = createButton("Consultar", SECONDARY_COLOR);
        JButton btnActualizar = createButton("Actualizar", PRIMARY_COLOR);
        JButton btnEliminar = createButton("Eliminar", RED_COLOR);
        JButton btnLimpiar = createButton("Limpiar", RED_COLOR);

        // ---------- CREAR ----------

        btnRegistrar.addActionListener(e -> {

            String id = txtIdCliente.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();

            String serie = txtSerie.getText().trim();
            String tipo = txtTipo.getText().trim();
            String marca = txtMarca.getText().trim();
            String model = txtModel.getText().trim();
            String falla = txtFalla.getText().trim();

            if (id.isEmpty() || nombre.isEmpty()
                    || telefono.isEmpty() || serie.isEmpty()
                    || tipo.isEmpty() || marca.isEmpty()
                    || model.isEmpty() || falla.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Todos los campos del cliente y del equipo son obligatorios.",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            if (!validateClient(nombre, telefono,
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
                        model,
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

                loadClientsAndEquipment(tableModel);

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

                loadClientsAndEquipment(tableModel);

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
            String model = txtModel.getText().trim();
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
                    && marca.isEmpty() && model.isEmpty() && falla.isEmpty());

            if (hayEquipo && (serie.isEmpty() || tipo.isEmpty()
                    || marca.isEmpty() || model.isEmpty() || falla.isEmpty())) {

                JOptionPane.showMessageDialog(this,
                        "Para actualizar el equipo complete serie, tipo,\n"
                        + "marca, modelo y falla reportada.",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            if (!validateClient(nombre, telefono,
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
                            serie, tipo, marca, model, falla);
                }

                loadClientsAndEquipment(tableModel);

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

            if (fila < 0 || fila >= clientRow.size()) {

                JOptionPane.showMessageDialog(this,
                        "Seleccione en la tabla el registro que desea eliminar.",
                        "Validacion requerida",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            Client cliente = clientRow.get(fila);
            Equipment equipo = equipmentRow.get(fila);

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

                        eliminado = deleteRegisteredEquipment(equipo);

                    } else if (opcion == 1) {

                        eliminado = deleteRegisteredClient(cliente);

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

                    eliminado = deleteRegisteredEquipment(equipo);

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

                    eliminado = deleteRegisteredClient(cliente);
                }

                if (eliminado) {

                    loadClientsAndEquipment(tableModel);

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

                loadClientsAndEquipment(tableModel);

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

    private boolean validateClient(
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
    private boolean deleteRegisteredEquipment(Equipment equipo) {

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
    private boolean deleteRegisteredClient(Client cliente) {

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

    private JButton createButton(String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    // ==================== OTROS MODULOS ====================

    private JPanel createModulePanel(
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

        addSubtitle(fieldsPanel, gbc, tituloForm, 0);

        JTextField[] inputs = new JTextField[campos.length];

        for (int i = 0; i < campos.length; i++) {

            inputs[i] = new JTextField();

            addField(
                    fieldsPanel, gbc, campos[i], inputs[i], i + 1);
        }

        DefaultTableModel model =
                new DefaultTableModel(columnasTabla, 0);

        JTable table = new JTable(model);

        table.setRowHeight(24);

        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        JPanel btnBar =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

        btnBar.setBackground(Color.WHITE);

        JButton btnGuardar = new JButton("Registrar");

        btnGuardar.setBackground(PRIMARY_COLOR);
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

        btnLimpiar.setBackground(RED_COLOR);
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
        lblT.setForeground(PRIMARY_COLOR);

        rightPanel.add(lblT, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(table), BorderLayout.CENTER);

        splitContainer.add(leftPanel);
        splitContainer.add(rightPanel);

        return splitContainer;
    }

    // ==================== COMPONENTES ====================

    private void addSubtitle(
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
        lbl.setForeground(PRIMARY_COLOR);

        lbl.setBorder(
                new EmptyBorder(row == 0 ? 0 : 10, 0, 4, 0));

        panel.add(lbl, gbc);

        gbc.gridwidth = 1;
    }

    private void addField(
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
