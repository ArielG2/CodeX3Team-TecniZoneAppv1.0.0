package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.utils.MongoInvoiceController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.InvoicePdfExporter;
import ec.edu.espe.tecnizoneapp.utils.UniversalReportExporter;
import java.text.SimpleDateFormat;
import java.util.Date;
import ec.edu.espe.tecnizoneapp.utils.UiTask;

import org.bson.Document;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */

public class InvoicesPanel extends JPanel {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_SECUNDARIO = new Color(74, 141, 183);
    private final Color COLOR_ROJO = new Color(200, 55, 45);

    private final MongoInvoiceController controller =
            new MongoInvoiceController();

    private final JTextField txtFactura = new JTextField();
    private final JTextField txtCliente = new JTextField();
    private final JTextField txtOrden = new JTextField();
    private final JTextField txtRepuesto = new JTextField();
    private final JTextField txtCantidad = new JTextField("1");
    private final JTextField txtSubtotal = new JTextField("0.00");
    private final JTextField txtIva = new JTextField();
    private final JTextField txtTotal = new JTextField("0.00");

    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[]{
                "Reparacion",
                "Venta directa"
            });

    private final JComboBox<String> cmbPago =
            new JComboBox<>(new String[]{
                "Efectivo",
                "Transferencia",
                "Tarjeta",
                "Pendiente"
            });

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Factura",
                        "Cliente",
                        "Concepto",
                        "Total",
                        "Estado"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {

            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    public InvoicesPanel() {

        initComponents();

        actualizarTipo();

        SwingUtilities.invokeLater(this::cargarFacturas);
    }

    // ==================== INTERFAZ ====================

    private void initComponents() {

        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));

        leftPanel.setBackground(Color.WHITE);

        leftPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222)),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JPanel fieldsPanel = new JPanel(new GridBagLayout());

        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel titulo = new JLabel(
                "EMISION DE FACTURAS Y VENTA DIRECTA"
        );

        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(COLOR_PRIMARIO);

        fieldsPanel.add(titulo, gbc);

        gbc.gridwidth = 1;

        agregarCampo(fieldsPanel, gbc,
                "No. Factura", txtFactura, 1);

        agregarCampo(fieldsPanel, gbc,
                "ID Cliente", txtCliente, 2);

        agregarCampo(fieldsPanel, gbc,
                "Tipo de factura", cmbTipo, 3);

        agregarCampo(fieldsPanel, gbc,
                "ID Orden", txtOrden, 4);

        agregarCampo(fieldsPanel, gbc,
                "Codigo Repuesto", txtRepuesto, 5);

        agregarCampo(fieldsPanel, gbc,
                "Cantidad", txtCantidad, 6);

        agregarCampo(fieldsPanel, gbc,
                "Subtotal ($)", txtSubtotal, 7);

        agregarCampo(fieldsPanel, gbc,
                "IVA (%)", txtIva, 8);

        agregarCampo(fieldsPanel, gbc,
                "Total ($)", txtTotal, 9);

        agregarCampo(fieldsPanel, gbc,
                "Metodo de pago", cmbPago, 10);

        txtTotal.setEditable(false);

        cmbTipo.addActionListener(e -> actualizarTipo());

        // ==================== BOTONES ====================

        JPanel botones = new JPanel(new GridLayout(4, 2, 8, 8));

        botones.setBackground(Color.WHITE);

        JButton btnCalcular = crearBoton(
                "Calcular", COLOR_SECUNDARIO);

        JButton btnRegistrar = crearBoton(
                "Generar factura", COLOR_PRIMARIO);

        JButton btnConsultar = crearBoton(
                "Consultar", COLOR_SECUNDARIO);

        JButton btnRecibo = crearBoton(
                "Ver recibo", COLOR_PRIMARIO);

        JButton btnActualizar = crearBoton(
                "Actualizar", COLOR_PRIMARIO);

        JButton btnEliminar = crearBoton(
                "Eliminar", COLOR_ROJO);

        JButton btnGeneratePdf = crearBoton(
                "Generar PDF", COLOR_PRIMARIO);

        JButton btnLimpiar = crearBoton(
                "Limpiar", COLOR_ROJO);

        btnCalcular.addActionListener(e -> {

            try {

                calcular();

            } catch (Exception ex) {

                mostrarError(ex);
            }
        });

        btnRegistrar.addActionListener(e -> registrarFactura());

        btnConsultar.addActionListener(e -> cargarFacturas());

        btnRecibo.addActionListener(e -> mostrarRecibo());

        btnActualizar.addActionListener(e -> actualizarFactura());

        btnEliminar.addActionListener(e -> eliminarFactura());

        btnGeneratePdf.addActionListener(e -> generatePdf());

        btnLimpiar.addActionListener(e -> limpiarCampos());

        botones.add(btnCalcular);
        botones.add(btnRegistrar);
        botones.add(btnConsultar);
        botones.add(btnRecibo);
        botones.add(btnActualizar);
        botones.add(btnGeneratePdf);
        botones.add(btnLimpiar);
        botones.add(btnEliminar);

        JScrollPane scrollForm = new JScrollPane(fieldsPanel);

        scrollForm.setBorder(null);

        leftPanel.add(scrollForm, BorderLayout.CENTER);
        leftPanel.add(botones, BorderLayout.SOUTH);

        // ==================== TABLA ====================

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222)),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JLabel tituloTabla = new JLabel(
                "HISTORIAL DE FACTURACION"
        );

        tituloTabla.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        tituloTabla.setForeground(COLOR_PRIMARIO);

        tabla.setRowHeight(26);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() >= 0) {

                seleccionarFactura();
            }
        });

        JLabel lblInfo = new JLabel(
                "Datos almacenados en MongoDB Atlas - invoices"
        );

        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(COLOR_PRIMARIO);

        rightPanel.add(tituloTabla, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        rightPanel.add(lblInfo, BorderLayout.SOUTH);

        add(leftPanel);
        add(rightPanel);
    }

    // ==================== TIPO DE FACTURA ====================

    private void actualizarTipo() {

        boolean venta = cmbTipo.getSelectedIndex() == 1;

        txtOrden.setEnabled(!venta);
        txtRepuesto.setEnabled(venta);
        txtCantidad.setEnabled(venta);

        // El subtotal siempre se calcula: en reparacion es el total de la
        // orden (PB-07) y en venta directa es precio x cantidad.
        txtSubtotal.setEditable(false);

        txtSubtotal.setText("0.00");
        txtTotal.setText("0.00");
    }

    // ==================== CALCULAR ====================

    private BigDecimal calcular() {

        BigDecimal subtotal;

        BigDecimal iva = new BigDecimal(
                txtIva.getText().trim());

        if (iva.signum() < 0
                || iva.compareTo(
                        BigDecimal.valueOf(100)) > 0) {

            throw new IllegalArgumentException(
                    "Ingrese un porcentaje de IVA valido."
            );
        }

        if (cmbTipo.getSelectedIndex() == 1) {

            Document part = controller.findPart(
                    txtRepuesto.getText().trim());

            if (part == null) {

                throw new IllegalArgumentException(
                        "El repuesto no existe."
                );
            }

            int cantidad = Integer.parseInt(
                    txtCantidad.getText().trim());

            if (cantidad <= 0) {

                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor que cero."
                );
            }

            int stock = ((Number)
                    part.get("currentStock")).intValue();

            if (cantidad > stock) {

                throw new IllegalArgumentException(
                        "Stock insuficiente."
                );
            }

            subtotal = MongoInvoiceController
                    .readMoney(part, "price")
                    .multiply(BigDecimal.valueOf(cantidad));

        } else {

            // PB-07: el subtotal es el total calculado de la orden
            subtotal = controller.getRepairOrderTotal(
                    txtOrden.getText().trim());
        }

        if (subtotal.signum() < 0) {

            throw new IllegalArgumentException(
                    "El subtotal no puede ser negativo."
            );
        }

        subtotal = subtotal.setScale(
                2, java.math.RoundingMode.HALF_UP);

        BigDecimal total =
                controller.calculateTotal(subtotal, iva);

        txtSubtotal.setText(subtotal.toPlainString());
        txtTotal.setText(total.toPlainString());

        return subtotal;
    }

    // ==================== REGISTRAR ====================

    private void registrarFactura() {

        try {

            BigDecimal subtotal = calcular();

            String numero = txtFactura.getText().trim();
            String cliente = txtCliente.getText().trim();

            BigDecimal iva = new BigDecimal(
                    txtIva.getText().trim());

            String pago = String.valueOf(
                    cmbPago.getSelectedItem());

            if (cmbTipo.getSelectedIndex() == 0) {

                controller.saveRepairInvoice(
                        numero,
                        cliente,
                        txtOrden.getText().trim(),
                        subtotal,
                        iva,
                        pago
                );

            } else {

                controller.saveDirectSale(
                        numero,
                        cliente,
                        txtRepuesto.getText().trim(),
                        Integer.parseInt(
                                txtCantidad.getText().trim()),
                        iva,
                        pago
                );
            }

            String autoMsg = autoExportInvoiceFiles(numero, cliente,
                    cmbTipo.getSelectedIndex() == 0 ? "Reparacion" : "Venta directa",
                    pago, subtotal, iva);

            JOptionPane.showMessageDialog(
                    this,
                    "Factura registrada correctamente en MongoDB.\n" + autoMsg,
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarFacturas();
            limpiarCampos();

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // ==================== CARGAR FACTURAS ====================

    private void cargarFacturas() {

        try {

            java.util.ArrayList<Document> invoices =
                    controller.loadInvoices();

            model.setRowCount(0);

            for (Document invoice : invoices) {

                model.addRow(new Object[]{
                    invoice.getString("invoiceNumber"),
                    invoice.getString("clientName"),
                    AppConstants.toInvoiceTypeLabel(invoice.getString("type")),
                    "$" + MongoInvoiceController.readMoney(
                            invoice, "finalTotal"),
                    invoice.getString("status")
                });
            }

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // ==================== SELECCIONAR ====================

    private void seleccionarFactura() {

        int row = tabla.getSelectedRow();

        if (row < 0) {
            return;
        }

        try {

            String numero = model.getValueAt(row, 0).toString();

            Document invoice = controller.findInvoice(numero);

            if (invoice == null) {

                throw new IllegalArgumentException(
                        "La factura ya no existe."
                );
            }

            boolean venta =
                    AppConstants.isDirectSaleInvoice(invoice.getString("type"));

            // Cambiar el tipo reinicia subtotal y total,
            // por eso se hace antes de llenar el resto.
            cmbTipo.setSelectedIndex(venta ? 1 : 0);
            actualizarTipo();

            txtFactura.setText(numero);
            txtCliente.setText(invoice.getString("clientId"));

            txtOrden.setText(venta
                    ? ""
                    : invoice.getString("repairOrderNumber"));

            txtRepuesto.setText(venta
                    ? invoice.getString("partCode")
                    : "");

            txtCantidad.setText(venta
                    ? String.valueOf(invoice.get("quantity"))
                    : "1");

            txtSubtotal.setText(MongoInvoiceController
                    .readMoney(invoice, "subtotal").toPlainString());

            txtIva.setText(MongoInvoiceController
                    .readMoney(invoice, "taxRate")
                    .stripTrailingZeros().toPlainString());

            txtTotal.setText(MongoInvoiceController
                    .readMoney(invoice, "finalTotal").toPlainString());

            cmbPago.setSelectedItem(invoice.getString("paymentMethod"));

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // ==================== ACTUALIZAR ====================

    private void actualizarFactura() {

        String numero = txtFactura.getText().trim();

        if (numero.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione la factura que desea actualizar."
            );

            return;
        }

        try {

            BigDecimal iva = new BigDecimal(
                    txtIva.getText().trim());

            // El subtotal no se edita a mano: en reparacion se toma del
            // total calculado de la orden y en venta directa no cambia.
            BigDecimal subtotal = null;

            controller.updateInvoice(
                    numero,
                    subtotal,
                    iva,
                    String.valueOf(cmbPago.getSelectedItem())
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Factura actualizada correctamente en MongoDB.",
                    "Actualizacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarFacturas();
            limpiarCampos();

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // ==================== ELIMINAR ====================

    private void eliminarFactura() {

        String numero = txtFactura.getText().trim();

        if (numero.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione la factura que desea eliminar."
            );

            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "Desea eliminar definitivamente la factura "
                + numero + " de MongoDB?\n\n"
                + "Si es una venta directa, el stock vendido "
                + "se devolvera al inventario.",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            controller.deleteInvoice(numero);

            JOptionPane.showMessageDialog(
                    this,
                    "Factura eliminada correctamente.",
                    "Eliminacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarFacturas();
            limpiarCampos();

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // ==================== RECIBO ====================

    private void mostrarRecibo() {

        int row = tabla.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una factura de la tabla."
            );

            return;
        }

        try {

            String numero = model.getValueAt(row, 0).toString();

            Document invoice = controller.findInvoice(numero);

            if (invoice == null) {

                throw new IllegalArgumentException(
                        "La factura no existe."
                );
            }

            SimpleDateFormat formato =
                    new SimpleDateFormat("dd/MM/yyyy HH:mm");

            String fecha = formato.format(
                    invoice.getDate("issueDate"));

            String referencia =
                    AppConstants.isRepairInvoice(invoice.getString("type"))
                    ? "Orden: "
                        + invoice.getString("repairOrderNumber")
                    : "Repuesto: "
                        + invoice.getString("partName")
                        + "\nCantidad: "
                        + invoice.get("quantity");

            String recibo =
                    "===== TECNIZONE APP =====\n"
                    + "COMPROBANTE INTERNO\n\n"
                    + "Factura: " + numero + "\n"
                    + "Fecha: " + fecha + "\n"
                    + "Cliente: "
                    + invoice.getString("clientName") + "\n"
                    + "Tipo: "
                    + AppConstants.toInvoiceTypeLabel(invoice.getString("type")) + "\n"
                    + referencia + "\n\n"
                    + "Subtotal: $"
                    + MongoInvoiceController.readMoney(
                            invoice, "subtotal") + "\n"
                    + "IVA: $"
                    + MongoInvoiceController.readMoney(
                            invoice, "taxAmount") + "\n"
                    + "TOTAL: $"
                    + MongoInvoiceController.readMoney(
                            invoice, "finalTotal") + "\n\n"
                    + "Metodo de pago: "
                    + invoice.getString("paymentMethod") + "\n"
                    + "========================";

            JTextArea area = new JTextArea(recibo, 20, 35);

            area.setEditable(false);

            area.setFont(
                    new Font("Monospaced", Font.PLAIN, 12));

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Recibo de factura",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // ==================== LIMPIAR ====================

    private void limpiarCampos() {

        tabla.clearSelection();

        txtFactura.setText("");
        txtCliente.setText("");
        txtOrden.setText("");
        txtRepuesto.setText("");
        txtCantidad.setText("1");
        txtIva.setText("");

        cmbTipo.setSelectedIndex(0);
        cmbPago.setSelectedIndex(0);

        // Reinicia subtotal, total y los campos habilitados
        actualizarTipo();

        txtFactura.requestFocus();
    }

    // ==================== COMPONENTES ====================

    // ==================== PDF DE LA FACTURA ====================

    private void generatePdf() {

        String invoiceNumber = selectedInvoiceNumber();

        if (invoiceNumber == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una factura de la tabla."
            );

            return;
        }

        File file = choosePdfFile(invoiceNumber);

        if (file == null) {

            return;
        }

        UiTask.run(
                this,
                () -> {
                    InvoicePdfExporter.export(
                            controller.loadPrintData(invoiceNumber),
                            file);
                    return file;
                },
                this::showGeneratedPdf,
                this::mostrarError
        );
    }

    private String selectedInvoiceNumber() {

        int row = tabla.getSelectedRow();

        return row < 0
                ? null
                : model.getValueAt(row, 0).toString();
    }

    private File choosePdfFile(String invoiceNumber) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Guardar factura en PDF");
        chooser.setFileFilter(
                new FileNameExtensionFilter("Documento PDF", "pdf"));
        chooser.setSelectedFile(
                new File("Factura_" + invoiceNumber + ".pdf"));

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {

            return null;
        }

        File file = withPdfExtension(chooser.getSelectedFile());

        boolean replace = !file.exists()
                || JOptionPane.showConfirmDialog(
                        this,
                        "El archivo ya existe. ¿Desea reemplazarlo?",
                        "Confirmar",
                        JOptionPane.YES_NO_OPTION)
                        == JOptionPane.YES_OPTION;

        return replace ? file : null;
    }

    private static File withPdfExtension(File file) {

        return file.getName().toLowerCase().endsWith(".pdf")
                ? file
                : new File(file.getParentFile(), file.getName() + ".pdf");
    }

    private void showGeneratedPdf(File file) {

        int option = JOptionPane.showConfirmDialog(
                this,
                "Factura generada en:\n" + file.getAbsolutePath()
                + "\n\n¿Desea abrirla ahora?",
                "PDF generado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {

            openFile(file);
        }
    }

    private void openFile(File file) {

        try {

            Desktop.getDesktop().open(file);

        } catch (IOException | UnsupportedOperationException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo abrir el PDF automaticamente.\n"
                    + "Abralo desde: " + file.getAbsolutePath()
            );
        }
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
        gbc.gridy = row;
        gbc.weightx = 0.65;

        campo.setPreferredSize(new Dimension(180, 26));

        panel.add(campo, gbc);
    }

    private void mostrarError(Exception ex) {

        String mensaje;

        if (ex instanceof NumberFormatException) {

            mensaje = "Ingrese valores numericos validos.";

        } else if (ex instanceof IllegalArgumentException) {

            mensaje = ex.getMessage();

        } else if (ex instanceof com.mongodb.MongoException mongo
                && mongo.getCode() == 11000) {

            mensaje = "La factura o la orden ya fue registrada.";

        } else {

            mensaje = "Error de almacenamiento o consulta: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage();
        }

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "TecniZoneApp - Facturacion",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private String autoExportInvoiceFiles(
            String invoiceNumber,
            String clientId,
            String type,
            String paymentMethod,
            BigDecimal subtotal,
            BigDecimal vatRate) {
        try {
            File invoicesDir = AppConstants.getInvoicesDir();
            File pdfFile = new File(invoicesDir, "Factura_" + invoiceNumber + ".pdf");
            InvoicePdfExporter.export(controller.loadPrintData(invoiceNumber), pdfFile);

            BigDecimal tax = controller.calculateTax(subtotal, vatRate);
            BigDecimal total = controller.calculateTotal(subtotal, tax);

            File csvFile = new File(invoicesDir, "Registro_Facturas.csv");
            String[] headers = {
                "Numero Factura", "Fecha", "Cliente ID", "Tipo",
                "Metodo Pago", "Subtotal ($)", "IVA ($)", "Total ($)", "Archivo PDF"
            };
            String[] row = {
                invoiceNumber,
                new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()),
                clientId,
                type,
                paymentMethod,
                String.format("%.2f", subtotal.doubleValue()),
                String.format("%.2f", tax.doubleValue()),
                String.format("%.2f", total.doubleValue()),
                pdfFile.getAbsolutePath()
            };
            UniversalReportExporter.appendCsvRow(csvFile, headers, row);

            openFile(pdfFile);
            return "PDF guardado y abierto: " + pdfFile.getAbsolutePath()
                    + "\nCSV actualizado: " + csvFile.getAbsolutePath();
        } catch (Exception ex) {
            return "Aviso: la factura se guardo en MongoDB, pero fallo la exportacion automatica: "
                    + ex.getMessage();
        }
    }
}