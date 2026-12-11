package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.utils.MongoRepairOrderController;
import ec.edu.espe.tecnizoneapp.model.IntakeChecklist;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.CatalogController;

import org.bson.Document;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class RepairOrdersPanel extends JPanel {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_SECUNDARIO = new Color(74, 141, 183);
    private final Color COLOR_ROJO = new Color(200, 55, 45);

    private final MongoRepairOrderController controller =
            new MongoRepairOrderController();

    private final JTextField txtOrden = new JTextField();
    private final JTextField txtCliente = new JTextField();
    private final JTextField txtSerie = new JTextField();
    private final CatalogField technicianField = new CatalogField();
    private final CatalogField diagnosisField = new CatalogField();
    private final CatalogController catalogController = new CatalogController();

    private final JComboBox<String> cmbEstado =
            new JComboBox<>(MongoRepairOrderController.STATES);

    // PB-03: visual calendar for the estimated delivery date
    private final DatePickerField deliveryDatePicker = new DatePickerField();

    // PB-04: warranty and physical condition checks at reception
    private final JCheckBox chkUnderWarranty =
            new JCheckBox("Equipo con garantia vigente");
    private final JCheckBox chkPhysicalDamage =
            new JCheckBox("Presenta dano fisico visible");
    private final JCheckBox chkAccessories =
            new JCheckBox("Ingresa con accesorios");
    private final JLabel lblCoverage = new JLabel();

    // PB-05: filter by client name or serial number
    private final JTextField txtFilter = new JTextField();

    private static final int CLIENT_COLUMN = 1;
    private static final int SERIAL_COLUMN = 2;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "ID Orden",
                        "Cliente",
                        "Equipo",
                        "Tecnico",
                        "Estado",
                        "Entrega est."
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

    public RepairOrdersPanel() {

        initComponents();

        SwingUtilities.invokeLater(() -> {
            cargarOrdenes();
            showNextOrderNumber();
        });
    }

 

    private void initComponents() {

        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));

        leftPanel.setBackground(Color.WHITE);

        leftPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222), 1),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JPanel fieldsPanel = new JPanel(new GridBagLayout());

        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel titulo = new JLabel(
                "DATOS DE LA ORDEN DE REPARACION"
        );

        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(COLOR_PRIMARIO);

        fieldsPanel.add(titulo, gbc);

        gbc.gridwidth = 1;

        agregarCampo(fieldsPanel, gbc,
                "ID Orden", txtOrden, 1);

        agregarCampo(fieldsPanel, gbc,
                "ID Cliente", txtCliente, 2);

        agregarCampo(fieldsPanel, gbc,
                "No. Serie Equipo", txtSerie, 3);

        agregarCampo(fieldsPanel, gbc,
                "Tecnico Asignado", technicianField, 4);

        agregarCampo(fieldsPanel, gbc,
                "Diagnostico", diagnosisField, 5);
        diagnosisField.setToolTipText("Seleccione un servicio del catalogo o escriba el diagnostico.");

        agregarCampo(fieldsPanel, gbc,
                "Estado", cmbEstado, 6);

        agregarCampo(fieldsPanel, gbc,
                "Entrega estimada", deliveryDatePicker, 7);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;

        fieldsPanel.add(createIntakeChecklistPanel(), gbc);

        gbc.gridwidth = 1;

        txtOrden.setEditable(false);
        txtOrden.setToolTipText("Se genera automaticamente");

        // ==================== BOTONES ====================

        JPanel botones = new JPanel(new GridLayout(4, 2, 8, 8));

        botones.setBackground(Color.WHITE);

        JButton btnRegistrar = crearBoton(
                "Registrar", COLOR_PRIMARIO);

        JButton btnConsultar = crearBoton(
                "Consultar", COLOR_SECUNDARIO);

        JButton btnEstado = crearBoton(
                "Cambiar estado", COLOR_PRIMARIO);

        JButton btnDiagnostico = crearBoton(
                "Actualizar diagnostico", COLOR_SECUNDARIO);

        JButton btnCancelar = crearBoton(
                "Cancelar orden", COLOR_ROJO);

        JButton btnEliminar = crearBoton(
                "Eliminar orden", COLOR_ROJO);

        JButton btnLimpiar = crearBoton(
                "Limpiar", COLOR_ROJO);

        btnRegistrar.addActionListener(e -> registrarOrden());

        btnConsultar.addActionListener(e -> cargarOrdenes());

        btnEstado.addActionListener(e -> cambiarEstado());

        btnDiagnostico.addActionListener(
                e -> actualizarDiagnostico());

        btnCancelar.addActionListener(e -> cancelarOrden());

        btnEliminar.addActionListener(e -> eliminarOrden());

        btnLimpiar.addActionListener(e -> limpiarCampos());

        botones.add(btnRegistrar);
        botones.add(btnConsultar);
        botones.add(btnEstado);
        botones.add(btnDiagnostico);
        botones.add(btnCancelar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JScrollPane fieldsScroll = new JScrollPane(fieldsPanel);
        fieldsScroll.setBorder(null);
        fieldsScroll.getVerticalScrollBar().setUnitIncrement(16);

        leftPanel.add(fieldsScroll, BorderLayout.CENTER);
        leftPanel.add(botones, BorderLayout.SOUTH);

        

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222), 1),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JLabel tituloTabla = new JLabel(
                "ORDENES DE REPARACION REGISTRADAS"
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

                seleccionarOrden();
            }
        });

        JLabel lblInfo = new JLabel(
                "Datos almacenados en MongoDB Atlas - repairOrders"
        );

        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(COLOR_PRIMARIO);

        tabla.setRowSorter(sorter);

        rightPanel.add(createTableHeader(tituloTabla), BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        rightPanel.add(lblInfo, BorderLayout.SOUTH);

        add(leftPanel);
        add(rightPanel);
    }


    // ==================== PB-04: CHECKLIST DE RECEPCION ====================

    private JPanel createIntakeChecklistPanel() {

        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 2));

        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(COLOR_SECUNDARIO),
                "Verificacion de garantia en la recepcion"));

        for (JCheckBox check : List.of(
                chkUnderWarranty, chkPhysicalDamage, chkAccessories)) {

            check.setBackground(Color.WHITE);
            check.addActionListener(e -> showCoverage());
            panel.add(check);
        }

        lblCoverage.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblCoverage);

        showCoverage();

        return panel;
    }

    private IntakeChecklist readIntakeChecklist() {

        return new IntakeChecklist(
                chkUnderWarranty.isSelected(),
                chkPhysicalDamage.isSelected(),
                chkAccessories.isSelected());
    }

    private void showCoverage() {

        IntakeChecklist intake = readIntakeChecklist();

        lblCoverage.setForeground(intake.isCoveredByWarranty()
                ? new Color(0, 130, 70)
                : COLOR_ROJO);

        lblCoverage.setText(intake.isCoveredByWarranty()
                ? "Cobertura: reparacion cubierta por garantia"
                : "Cobertura: servicio pagado");
    }

    private void showIntakeChecklist(Document order) {

        Document intake = order.get("intakeChecklist", Document.class);

        chkUnderWarranty.setSelected(
                intake != null && intake.getBoolean("underWarranty", false));
        chkPhysicalDamage.setSelected(
                intake != null && intake.getBoolean("hasPhysicalDamage", false));
        chkAccessories.setSelected(
                intake != null && intake.getBoolean("includesAccessories", false));

        showCoverage();
    }

    private void setIntakeEditable(boolean editable) {

        chkUnderWarranty.setEnabled(editable);
        chkPhysicalDamage.setEnabled(editable);
        chkAccessories.setEnabled(editable);
    }

    // ==================== PB-05: FILTRO DE ORDENES ====================

    private JPanel createTableHeader(JLabel title) {

        JPanel filterRow = new JPanel(new BorderLayout(6, 0));
        filterRow.setBackground(Color.WHITE);
        filterRow.add(new JLabel("Buscar (cliente o serie):"),
                BorderLayout.WEST);
        filterRow.add(txtFilter, BorderLayout.CENTER);

        txtFilter.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });

        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setBackground(Color.WHITE);
        header.add(title, BorderLayout.NORTH);
        header.add(filterRow, BorderLayout.SOUTH);

        return header;
    }

    private void applyFilter() {

        String text = txtFilter.getText().trim();

        sorter.setRowFilter(text.isEmpty()
                ? null
                : RowFilter.regexFilter(
                        "(?i)" + Pattern.quote(text),
                        CLIENT_COLUMN, SERIAL_COLUMN));
    }

    // ==================== PB-01: ID AUTOMATICO ====================

    private void showNextOrderNumber() {

        try {

            txtOrden.setText(controller.generateNextOrderNumber());

        } catch (Exception ex) {

            mostrarError("No se pudo generar el numero de orden.\n"
                    + ex.getMessage());
        }
    }

    private static String formatDate(LocalDate date) {

        return date == null ? "" : DATE_FORMAT.format(date);
    }

    private void registrarOrden() {

        try {

            controller.saveOrder(
                    txtOrden.getText().trim(),
                    txtCliente.getText().trim(),
                    txtSerie.getText().trim(),
                    technicianField.getText().trim(),
                    diagnosisField.getText().trim(),
                    String.valueOf(cmbEstado.getSelectedItem()),
                    deliveryDatePicker.getDate(),
                    readIntakeChecklist()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Orden registrada correctamente en MongoDB.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarOrdenes();
            limpiarCampos();

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo registrar la orden.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }


    private void cargarOrdenes() {

        try {

            ArrayList<Document> orders =
                    controller.loadOrders();
            technicianField.loadValues(catalogController.loadTechnicianNames());
            diagnosisField.loadValues(catalogController.loadServiceNames());

            model.setRowCount(0);

            for (Document order : orders) {

                model.addRow(new Object[]{
                    order.getString("orderNumber"),
                    order.getString("clientName"),
                    order.getString("serialNumber"),
                    order.getString("assignedTechnician"),
                    AppConstants.toOrderStatusLabel(order.getString("currentStatus")),
                    formatDate(MongoRepairOrderController.toLocalDate(
                            order.getDate("estimatedDeliveryDate")))
                });
            }

        } catch (Exception ex) {

            mostrarError(
                    "No se pudieron cargar las ordenes.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }



    private void seleccionarOrden() {

        int row = tabla.getSelectedRow();

        if (row < 0) {
            return;
        }

        String numero = model.getValueAt(
                tabla.convertRowIndexToModel(row), 0).toString();

        try {

            Document order = controller.findOrder(numero);

            if (order == null) {

                mostrarError("La orden ya no existe.");
                return;
            }

            txtOrden.setText(
                    order.getString("orderNumber"));

            txtCliente.setText(
                    order.getString("clientId"));

            txtSerie.setText(
                    order.getString("serialNumber"));

            technicianField.setText(
                    order.getString("assignedTechnician"));

            diagnosisField.setText(
                    order.getString("diagnosis"));

            cmbEstado.setSelectedItem(
                    AppConstants.toOrderStatusLabel(order.getString("currentStatus")));

            deliveryDatePicker.setMinimumDate(null);
            deliveryDatePicker.setDate(MongoRepairOrderController.toLocalDate(
                    order.getDate("estimatedDeliveryDate")));

            showIntakeChecklist(order);
            setIntakeEditable(false);

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo consultar la orden.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }


    private void cambiarEstado() {

        String numero = txtOrden.getText().trim();

        if (numero.isEmpty()) {

            mostrarError("Seleccione una orden.");
            return;
        }

        String estado =
                String.valueOf(cmbEstado.getSelectedItem());

        try {

            boolean actualizado =
                    controller.updateStatus(numero, estado);

            if (!actualizado) {

                mostrarError("La orden no existe.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Estado actualizado a: " + estado
            );

            cargarOrdenes();

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo actualizar el estado.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }



    private void actualizarDiagnostico() {

        String numero = txtOrden.getText().trim();

        if (numero.isEmpty()) {

            mostrarError("Seleccione una orden.");
            return;
        }

        try {

            boolean actualizado = controller.updateDiagnosis(
                    numero,
                    diagnosisField.getText().trim(),
                    technicianField.getText().trim(),
                    deliveryDatePicker.getDate()
            );

            if (!actualizado) {

                mostrarError("La orden no existe.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Diagnostico y tecnico actualizados."
            );

            cargarOrdenes();

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo actualizar el diagnostico.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }


    private void cancelarOrden() {

        String numero = txtOrden.getText().trim();

        if (numero.isEmpty()) {

            mostrarError("Seleccione una orden.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "Desea cancelar la orden " + numero + "?",
                "Confirmar cancelacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean cancelada =
                    controller.updateStatus(numero, "Cancelada");

            if (!cancelada) {

                mostrarError("La orden no existe.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Orden cancelada correctamente."
            );

            cargarOrdenes();
            limpiarCampos();

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo cancelar la orden.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== ELIMINAR ====================

    private void eliminarOrden() {

        String numero = txtOrden.getText().trim();

        if (numero.isEmpty()) {

            mostrarError("Seleccione la orden que desea eliminar.");
            return;
        }

        try {

            Document order = controller.findOrder(numero);

            if (order == null) {

                mostrarError("La orden no existe.");
                return;
            }

            String aviso = "Desea eliminar definitivamente la orden "
                    + numero + " de MongoDB?\n\n"
                    + "Los repuestos usados se devolveran al inventario.";

            if (order.get("warranty") != null) {

                aviso += "\nTambien se eliminara su garantia.";
            }

            int confirmacion = JOptionPane.showConfirmDialog(
                    this,
                    aviso,
                    "Confirmar eliminacion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }

            controller.deleteOrder(numero);

            JOptionPane.showMessageDialog(
                    this,
                    "Orden eliminada correctamente."
            );

            cargarOrdenes();
            limpiarCampos();

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo eliminar la orden.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== LIMPIAR ====================

    private void limpiarCampos() {

        tabla.clearSelection();

        txtOrden.setText("");
        txtCliente.setText("");
        txtSerie.setText("");
        technicianField.setText("");
        diagnosisField.setText("");

        cmbEstado.setSelectedIndex(0);

        deliveryDatePicker.setMinimumDate(LocalDate.now());
        deliveryDatePicker.clear();

        chkUnderWarranty.setSelected(false);
        chkPhysicalDamage.setSelected(false);
        chkAccessories.setSelected(false);
        setIntakeEditable(true);
        showCoverage();

        showNextOrderNumber();

        txtCliente.requestFocus();
    }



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
                "TecniZoneApp - Ordenes",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
