package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoRepairOrderController;
import ec.edu.espe.tecnizoneapp.domain.IntakeChecklist;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;

import org.bson.Document;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class CustomerPortalPanel extends JPanel {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_SECUNDARIO = new Color(74, 141, 183);
    private final Color COLOR_ROJO = new Color(200, 55, 45);
    private final Color COLOR_FONDO = new Color(244, 246, 249);

    private final MongoRepairOrderController controller =
            new MongoRepairOrderController();

    private final JTextField txtBusqueda = new JTextField();

    private final JComboBox<String> cmbBusqueda =
            new JComboBox<>(new String[]{
                "Numero de orden",
                "ID del cliente",
                "Numero de serie"
            });

    private final JLabel lblOrden = new JLabel("-");
    private final JLabel lblCliente = new JLabel("-");
    private final JLabel lblEquipo = new JLabel("-");
    private final JLabel lblTecnico = new JLabel("-");
    private final JLabel lblFecha = new JLabel("-");
    private final JLabel lblEstado = new JLabel("-");
    private final JLabel lblGarantia = new JLabel("No registrada");
    private final JLabel lblEntrega = new JLabel("-");
    private final JLabel lblServicio = new JLabel("-");

    private static final String ORDER_NUMBER_OPTION = "Numero de orden";

    private final JTextArea txtDiagnostico = new JTextArea();
    private final JTextArea txtHistorial = new JTextArea();

    private final ArrayList<Document> resultados =
            new ArrayList<>();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Orden",
                        "Equipo",
                        "Fecha Ingreso",
                        "Estado Actual",
                        "Garantia"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    public CustomerPortalPanel() {

        this(false);
    }

    /**
     * @param publicAccess true for the customer portal opened without
     *        login (PB-08): read-only and searchable only by order number
     */
    public CustomerPortalPanel(boolean publicAccess) {

        initComponents();

        if (publicAccess) {

            cmbBusqueda.setModel(new DefaultComboBoxModel<>(
                    new String[]{ORDER_NUMBER_OPTION}));
            cmbBusqueda.setEnabled(false);
        }
    }

    // ==================== INTERFAZ GRAFICA ====================

    private void initComponents() {

        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));

        leftPanel.setBackground(Color.WHITE);

        leftPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222), 1),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JPanel contenido = new JPanel();

        contenido.setLayout(
                new BoxLayout(contenido, BoxLayout.Y_AXIS));

        contenido.setBackground(Color.WHITE);

        JLabel titulo = new JLabel(
                "CONSULTA DE ESTADO Y GARANTIA"
        );

        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(COLOR_PRIMARIO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(15));

        JPanel panelBusqueda = new JPanel(new GridBagLayout());

        panelBusqueda.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregarCampo(panelBusqueda, gbc,
                "Buscar por", cmbBusqueda, 0);

        agregarCampo(panelBusqueda, gbc,
                "Identificador", txtBusqueda, 1);

        panelBusqueda.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(panelBusqueda);
        contenido.add(Box.createVerticalStrut(10));

        // ==================== BOTONES ====================

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));

        botones.setBackground(Color.WHITE);

        JButton btnConsultar = crearBoton(
                "Consultar", COLOR_PRIMARIO);

        JButton btnLimpiar = crearBoton(
                "Limpiar", COLOR_ROJO);

        btnConsultar.addActionListener(e -> consultarOrden());

        btnLimpiar.addActionListener(e -> limpiarCampos());

        txtBusqueda.addActionListener(e -> consultarOrden());

        botones.add(btnConsultar);
        botones.add(btnLimpiar);

        botones.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(botones);
        contenido.add(Box.createVerticalStrut(15));

        // ==================== INFORMACION DE LA ORDEN ====================

        JPanel detalles = new JPanel(new GridBagLayout());

        detalles.setBackground(COLOR_FONDO);

        detalles.setBorder(
                BorderFactory.createTitledBorder(
                        new LineBorder(COLOR_SECUNDARIO),
                        "INFORMACION DE LA REPARACION"
                )
        );

        GridBagConstraints gbcDetalles =
                new GridBagConstraints();

        gbcDetalles.insets = new Insets(5, 5, 5, 5);

        gbcDetalles.fill = GridBagConstraints.HORIZONTAL;

        agregarCampo(detalles, gbcDetalles,
                "Orden:", lblOrden, 0);

        agregarCampo(detalles, gbcDetalles,
                "Cliente:", lblCliente, 1);

        agregarCampo(detalles, gbcDetalles,
                "Equipo:", lblEquipo, 2);

        agregarCampo(detalles, gbcDetalles,
                "Tecnico:", lblTecnico, 3);

        agregarCampo(detalles, gbcDetalles,
                "Fecha ingreso:", lblFecha, 4);

        agregarCampo(detalles, gbcDetalles,
                "Estado actual:", lblEstado, 5);

        agregarCampo(detalles, gbcDetalles,
                "Garantia:", lblGarantia, 6);

        agregarCampo(detalles, gbcDetalles,
                "Entrega estimada:", lblEntrega, 7);

        agregarCampo(detalles, gbcDetalles,
                "Tipo de servicio:", lblServicio, 8);

        lblEstado.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        detalles.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(detalles);
        contenido.add(Box.createVerticalStrut(10));

        JLabel lblDiagnostico = new JLabel("DIAGNOSTICO");

        lblDiagnostico.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        lblDiagnostico.setForeground(COLOR_PRIMARIO);

        lblDiagnostico.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(lblDiagnostico);

        txtDiagnostico.setEditable(false);
        txtDiagnostico.setLineWrap(true);
        txtDiagnostico.setWrapStyleWord(true);
        txtDiagnostico.setRows(4);

        JScrollPane scrollDiagnostico =
                new JScrollPane(txtDiagnostico);

        scrollDiagnostico.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        contenido.add(scrollDiagnostico);

        JScrollPane scrollContenido =
                new JScrollPane(contenido);

        scrollContenido.setBorder(null);

        leftPanel.add(scrollContenido, BorderLayout.CENTER);

        // ==================== PANEL DERECHO ====================

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222), 1),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JLabel tituloTabla = new JLabel(
                "SEGUIMIENTO DE REPARACIONES"
        );

        tituloTabla.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        tituloTabla.setForeground(COLOR_PRIMARIO);

        tabla.setRowHeight(26);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() >= 0) {

                mostrarDetalles(
                        resultados.get(tabla.getSelectedRow())
                );
            }
        });

        // ==================== HISTORIAL ====================

        JPanel panelHistorial =
                new JPanel(new BorderLayout(5, 5));

        panelHistorial.setBackground(Color.WHITE);

        JLabel lblHistorial =
                new JLabel("HISTORIAL DE ESTADOS");

        lblHistorial.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        lblHistorial.setForeground(COLOR_PRIMARIO);

        txtHistorial.setEditable(false);
        txtHistorial.setLineWrap(true);
        txtHistorial.setWrapStyleWord(true);
        txtHistorial.setRows(7);

        txtHistorial.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        panelHistorial.add(
                lblHistorial, BorderLayout.NORTH);

        panelHistorial.add(
                new JScrollPane(txtHistorial),
                BorderLayout.CENTER);

        rightPanel.add(tituloTabla, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        rightPanel.add(
                panelHistorial, BorderLayout.SOUTH);

        add(leftPanel);
        add(rightPanel);
    }

    // ==================== CONSULTAR ORDEN ====================

    private void consultarOrden() {

        String busqueda = txtBusqueda.getText().trim();

        if (busqueda.isEmpty()) {

            mostrarError(
                    "Ingrese un identificador para consultar."
            );

            return;
        }

        try {

            model.setRowCount(0);
            resultados.clear();
            limpiarDetalles();

            int opcion = cmbBusqueda.getSelectedIndex();

            switch (opcion) {

                case 0 -> {

                    Document order =
                            controller.findOrder(busqueda);

                    if (order != null) {
                        resultados.add(order);
                    }
                }

                case 1 -> {

                    resultados.addAll(
                            controller.findOrdersByClient(busqueda)
                    );
                }

                case 2 -> {

                    for (Document order : controller.loadOrders()) {

                        if (busqueda.equals(
                                order.getString("serialNumber"))) {

                            resultados.add(order);
                        }
                    }
                }
            }

            if (resultados.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontraron reparaciones.",
                        "Sin resultados",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            for (Document order : resultados) {

                model.addRow(new Object[]{
                    order.getString("orderNumber"),
                    order.getString("serialNumber"),
                    formatearFecha(order.getDate("createdAt")),
                    AppConstants.toOrderStatusLabel(order.getString("currentStatus")),
                    obtenerGarantia(order)
                });
            }

            tabla.setRowSelectionInterval(0, 0);

            System.out.println(
                    ">> Consulta del portal realizada desde MongoDB."
            );

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo realizar la consulta.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== MOSTRAR DETALLES ====================

    private void mostrarDetalles(Document order) {

        lblOrden.setText(
                order.getString("orderNumber"));

        lblCliente.setText(
                order.getString("clientName"));

        lblEquipo.setText(
                order.getString("serialNumber"));

        lblTecnico.setText(
                order.getString("assignedTechnician"));

        lblFecha.setText(
                formatearFecha(order.getDate("createdAt")));

        String estado = AppConstants.toOrderStatusLabel(order.getString("currentStatus"));

        lblEstado.setText(estado);

        lblGarantia.setText(obtenerGarantia(order));

        lblEntrega.setText(formatDeliveryDate(
                order.getDate("estimatedDeliveryDate")));

        lblServicio.setText(order.getString("serviceType") == null
                ? IntakeChecklist.PAID_SERVICE
                : order.getString("serviceType"));

        txtDiagnostico.setText(
                order.getString("diagnosis"));

        actualizarColorEstado(estado);

        mostrarHistorial(order);
    }

    // ==================== HISTORIAL ====================

    private void mostrarHistorial(Document order) {

        txtHistorial.setText("");

        List<Document> historial =
                order.getList("statusHistory", Document.class);

        if (historial == null || historial.isEmpty()) {

            txtHistorial.setText(
                    "No existe historial de estados registrado."
            );

            return;
        }

        StringBuilder texto = new StringBuilder();

        for (Document registro : historial) {

            texto.append(
                    formatearFecha(registro.getDate("date"))
            );

            texto.append(" - ");

            texto.append(
                    AppConstants.toOrderStatusLabel(
                            registro.getString("status"))
            );

            texto.append("\n");
        }

        txtHistorial.setText(texto.toString());

        txtHistorial.setCaretPosition(0);
    }


private String obtenerGarantia(Document order) {

    return ec.edu.espe.tecnizoneapp.controller
            .MongoWarrantyController
            .getWarrantyStatus(order);
}


   
    private void actualizarColorEstado(String estado) {

        if (estado == null) {

            lblEstado.setForeground(COLOR_PRIMARIO);
            return;
        }

        switch (estado) {

            case "Registrada" ->
                lblEstado.setForeground(COLOR_PRIMARIO);

            case "En Diagnostico" ->
                lblEstado.setForeground(
                        new Color(190, 120, 0));

            case "Reparacion" ->
                lblEstado.setForeground(COLOR_SECUNDARIO);

            case "Lista", "Entregada" ->
                lblEstado.setForeground(
                        new Color(0, 130, 70));

            case "Cancelada" ->
                lblEstado.setForeground(COLOR_ROJO);

            default ->
                lblEstado.setForeground(Color.DARK_GRAY);
        }
    }

    // ==================== FORMATEAR FECHA ====================

    private String formatDeliveryDate(Date date) {

        return date == null
                ? "Por definir"
                : new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    private String formatearFecha(Date fecha) {

        if (fecha == null) {
            return "N/A";
        }

        SimpleDateFormat formato =
                new SimpleDateFormat("dd/MM/yyyy HH:mm");

        return formato.format(fecha);
    }

    // ==================== LIMPIAR ====================

    private void limpiarCampos() {

        txtBusqueda.setText("");

        cmbBusqueda.setSelectedIndex(0);

        tabla.clearSelection();

        model.setRowCount(0);

        resultados.clear();

        limpiarDetalles();

        txtBusqueda.requestFocus();
    }

    private void limpiarDetalles() {

        lblOrden.setText("-");
        lblCliente.setText("-");
        lblEquipo.setText("-");
        lblTecnico.setText("-");
        lblFecha.setText("-");
        lblEstado.setText("-");
        lblGarantia.setText("No registrada");
        lblEntrega.setText("-");
        lblServicio.setText("-");

        lblEstado.setForeground(COLOR_PRIMARIO);

        txtDiagnostico.setText("");
        txtHistorial.setText("");
    }

    // ==================== COMPONENTES ====================

    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    private void agregarCampo(
            JPanel panel,
            GridBagConstraints gbc,
            String etiqueta,
            JComponent campo,
            int row) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;

        JLabel label = new JLabel(etiqueta);

        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        campo.setPreferredSize(new Dimension(180, 26));

        panel.add(campo, gbc);
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "TecniZoneApp - Portal Cliente",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
