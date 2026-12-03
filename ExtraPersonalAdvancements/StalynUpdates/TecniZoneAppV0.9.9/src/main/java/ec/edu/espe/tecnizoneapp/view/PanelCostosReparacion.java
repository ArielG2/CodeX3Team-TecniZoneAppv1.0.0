
package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoRepairCostController;
import ec.edu.espe.tecnizoneapp.utils.CostCalculator;

import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import org.bson.Document;

/**
 * Panel para gestionar los costos de una orden de reparacion:
 * repuestos utilizados y mano de obra.
 *
 * @author CodeX3Team, @ESPE
 */
public class PanelCostosReparacion extends JPanel {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_SECUNDARIO = new Color(74, 141, 183);
    private final Color COLOR_ROJO = new Color(200, 55, 45);

    private final MongoRepairCostController controller =
            new MongoRepairCostController();

    private final JTextField txtOrden = new JTextField();
    private final JTextField txtCodigoRepuesto = new JTextField();
    private final JTextField txtCantidad = new JTextField();
    private final JTextField txtManoObra = new JTextField();

    private final JLabel lblResumen = new JLabel(
            "Consulte una orden para ver sus costos.");

    // Total calculado automaticamente mientras se escribe (PB-07)
    private final JLabel lblTotalVivo = new JLabel(" ");

    // Costos guardados de la orden consultada
    private BigDecimal manoObraGuardada = BigDecimal.ZERO;
    private BigDecimal repuestosGuardados = BigDecimal.ZERO;
    private String ordenCargada = null;

    // detailId de cada fila de la tabla (mismo orden que las filas)
    private final ArrayList<String> detailIds = new ArrayList<>();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Codigo",
                        "Repuesto",
                        "Cantidad",
                        "Precio unit.",
                        "Subtotal"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    public PanelCostosReparacion() {
        initComponents();
    }

    // ==================== INTERFAZ GRAFICA ====================

    private void initComponents() {

        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(crearPanelFormulario());
        add(crearPanelTabla());
    }

    private JPanel crearPanelFormulario() {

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

        int row = 0;

        agregarSubtitulo(fieldsPanel, gbc, "ORDEN DE REPARACION", row++);
        agregarCampo(fieldsPanel, gbc, "No. de orden", txtOrden, row++);

        agregarSubtitulo(fieldsPanel, gbc, "AGREGAR REPUESTO", row++);
        agregarCampo(fieldsPanel, gbc, "Codigo repuesto",
                txtCodigoRepuesto, row++);
        agregarCampo(fieldsPanel, gbc, "Cantidad", txtCantidad, row++);

        agregarSubtitulo(fieldsPanel, gbc, "MANO DE OBRA", row++);
        agregarCampo(fieldsPanel, gbc, "Costo mano de obra ($)",
                txtManoObra, row++);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        lblTotalVivo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalVivo.setForeground(COLOR_PRIMARIO);
        lblTotalVivo.setBorder(new EmptyBorder(8, 0, 0, 0));

        fieldsPanel.add(lblTotalVivo, gbc);

        gbc.gridwidth = 1;

        // El total se recalcula al escribir la mano de obra
        txtManoObra.getDocument().addDocumentListener(
                new CambioTexto(this::actualizarTotalEnVivo));

        // Si cambia el numero de orden, los costos mostrados ya no aplican
        txtOrden.getDocument().addDocumentListener(
                new CambioTexto(() -> {
                    if (ordenCargada != null
                            && !ordenCargada.equals(
                                    txtOrden.getText().trim())) {
                        ordenCargada = null;
                        actualizarTotalEnVivo();
                    }
                }));

        actualizarTotalEnVivo();

        JPanel btnBar = new JPanel(new GridLayout(3, 2, 8, 8));

        btnBar.setBackground(Color.WHITE);

        JButton btnConsultar = crearBoton("Consultar orden", COLOR_SECUNDARIO);
        JButton btnAgregar = crearBoton("Agregar repuesto", COLOR_PRIMARIO);
        JButton btnCantidad = crearBoton("Modificar cantidad", COLOR_PRIMARIO);
        JButton btnManoObra = crearBoton("Guardar mano de obra", COLOR_PRIMARIO);
        JButton btnLimpiar = crearBoton("Limpiar", COLOR_ROJO);

        btnConsultar.addActionListener(e -> consultarOrden());
        btnAgregar.addActionListener(e -> agregarRepuesto());
        btnCantidad.addActionListener(e -> modificarCantidad());
        btnManoObra.addActionListener(e -> guardarManoObra());
        btnLimpiar.addActionListener(e -> limpiar());

        btnBar.add(btnConsultar);
        btnBar.add(btnAgregar);
        btnBar.add(btnCantidad);
        btnBar.add(btnManoObra);
        btnBar.add(btnLimpiar);

        leftPanel.add(fieldsPanel, BorderLayout.NORTH);
        leftPanel.add(btnBar, BorderLayout.SOUTH);

        return leftPanel;
    }

    private JPanel crearPanelTabla() {

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 215, 222), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitulo = new JLabel("REPUESTOS USADOS EN LA ORDEN");

        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(COLOR_PRIMARIO);

        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabla.getSelectionModel().addListSelectionListener(e -> {

            int fila = tabla.getSelectedRow();

            if (!e.getValueIsAdjusting() && fila >= 0) {

                txtCodigoRepuesto.setText(
                        String.valueOf(model.getValueAt(fila, 0)));

                txtCantidad.setText(
                        String.valueOf(model.getValueAt(fila, 2)));
            }
        });

        lblResumen.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblResumen.setForeground(COLOR_PRIMARIO);

        JButton btnRetirar =
                crearBoton("Retirar repuesto seleccionado", COLOR_ROJO);

        btnRetirar.addActionListener(e -> retirarRepuesto());

        JPanel south = new JPanel(new BorderLayout(6, 6));

        south.setBackground(Color.WHITE);
        south.add(lblResumen, BorderLayout.CENTER);
        south.add(btnRetirar, BorderLayout.SOUTH);

        rightPanel.add(lblTitulo, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        rightPanel.add(south, BorderLayout.SOUTH);

        return rightPanel;
    }

    // ==================== ACCIONES ====================

    private void consultarOrden() {

        String numero = txtOrden.getText().trim();

        if (numero.isEmpty()) {

            mostrarAdvertencia("Ingrese el numero de la orden.");
            txtOrden.requestFocus();
            return;
        }

        try {

            if (!cargarOrden(numero)) {

                mostrarError("La orden no existe.");
            }

        } catch (Exception ex) {

            mostrarError("No se pudo consultar la orden.\n"
                    + ex.getMessage());
        }
    }

    private void agregarRepuesto() {

        String numero = txtOrden.getText().trim();
        String codigo = txtCodigoRepuesto.getText().trim();
        String cantidadTxt = txtCantidad.getText().trim();

        if (numero.isEmpty() || codigo.isEmpty() || cantidadTxt.isEmpty()) {

            mostrarAdvertencia(
                    "Ingrese orden, codigo de repuesto y cantidad.");
            return;
        }

        int cantidad;

        try {

            cantidad = Integer.parseInt(cantidadTxt);

            if (cantidad <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            mostrarError("La cantidad debe ser un entero mayor a cero.");
            txtCantidad.requestFocus();
            return;
        }

        try {

            controller.addPart(numero, codigo, cantidad);

            txtCodigoRepuesto.setText("");
            txtCantidad.setText("");

            cargarOrden(numero);

            JOptionPane.showMessageDialog(this,
                    "Repuesto agregado y stock actualizado.",
                    "Operacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError("No se pudo agregar el repuesto.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void modificarCantidad() {

        String numero = txtOrden.getText().trim();
        String cantidadTxt = txtCantidad.getText().trim();
        int fila = tabla.getSelectedRow();

        if (numero.isEmpty()) {

            mostrarAdvertencia("Ingrese el numero de la orden.");
            return;
        }

        if (fila < 0 || fila >= detailIds.size()) {

            mostrarAdvertencia(
                    "Seleccione un repuesto de la tabla para modificarlo.");
            return;
        }

        int cantidad;

        try {

            cantidad = Integer.parseInt(cantidadTxt);

            if (cantidad <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            mostrarError("La cantidad debe ser un entero mayor a cero.");
            txtCantidad.requestFocus();
            return;
        }

        try {

            controller.updatePartQuantity(
                    numero, detailIds.get(fila), cantidad);

            txtCodigoRepuesto.setText("");
            txtCantidad.setText("");

            cargarOrden(numero);

            JOptionPane.showMessageDialog(this,
                    "Cantidad actualizada y stock ajustado.",
                    "Operacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError("No se pudo modificar la cantidad.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void guardarManoObra() {

        String numero = txtOrden.getText().trim();
        String costoTxt = txtManoObra.getText().trim();

        if (numero.isEmpty() || costoTxt.isEmpty()) {

            mostrarAdvertencia(
                    "Ingrese la orden y el costo de mano de obra.");
            return;
        }

        BigDecimal costo;

        try {

            costo = CostCalculator.parseAmount(costoTxt);

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());
            txtManoObra.requestFocus();
            return;
        }

        try {

            controller.updateLaborCost(numero, costo);

            txtManoObra.setText("");

            cargarOrden(numero);

            JOptionPane.showMessageDialog(this,
                    "Mano de obra actualizada correctamente.",
                    "Operacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError("No se pudo actualizar la mano de obra.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void retirarRepuesto() {

        String numero = txtOrden.getText().trim();
        int fila = tabla.getSelectedRow();

        if (numero.isEmpty()) {

            mostrarAdvertencia("Ingrese el numero de la orden.");
            return;
        }

        if (fila < 0 || fila >= detailIds.size()) {

            mostrarAdvertencia(
                    "Seleccione un repuesto de la tabla para retirarlo.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "Se retirara el repuesto y se devolvera al inventario.\n"
                + "Desea continuar?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            controller.removePart(numero, detailIds.get(fila));

            cargarOrden(numero);

            JOptionPane.showMessageDialog(this,
                    "Repuesto retirado y devuelto al inventario.",
                    "Operacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError("No se pudo retirar el repuesto.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void limpiar() {

        txtOrden.setText("");
        txtCodigoRepuesto.setText("");
        txtCantidad.setText("");
        txtManoObra.setText("");

        tabla.clearSelection();

        detailIds.clear();
        model.setRowCount(0);

        lblResumen.setText("Consulte una orden para ver sus costos.");

        ordenCargada = null;
        manoObraGuardada = BigDecimal.ZERO;
        repuestosGuardados = BigDecimal.ZERO;
        actualizarTotalEnVivo();

        txtOrden.requestFocus();
    }

    // ==================== CARGA DE DATOS ====================

    /**
     * Carga en la tabla los repuestos de la orden y actualiza el resumen.
     *
     * @return false si la orden no existe
     */
    private boolean cargarOrden(String numero) {

        Document order = controller.findOrder(numero);

        detailIds.clear();
        model.setRowCount(0);

        if (order == null) {

            lblResumen.setText("Consulte una orden para ver sus costos.");
            ordenCargada = null;
            actualizarTotalEnVivo();
            return false;
        }

        for (Document detail : controller.getUsedParts(order)) {

            detailIds.add(detail.getString("detailId"));

            model.addRow(new Object[]{
                detail.getString("partCode"),
                detail.getString("partName"),
                detail.get("quantityUsed"),
                formatoMoneda(MongoRepairCostController
                        .readCost(detail, "unitPrice")),
                formatoMoneda(MongoRepairCostController
                        .readCost(detail, "subtotal"))
            });
        }

        BigDecimal mano =
                MongoRepairCostController.readCost(order, "laborCost");

        BigDecimal repuestos =
                MongoRepairCostController.readCost(order, "partsCost");

        BigDecimal total =
                MongoRepairCostController.calculateOrderTotal(order);

        manoObraGuardada = mano;
        repuestosGuardados = repuestos;
        ordenCargada = numero;

        String estado = order.getString("currentStatus");

        lblResumen.setText("<html><b>Estado:</b> "
                + (estado == null ? "-" : estado)
                + "<br><b>Mano de obra:</b> " + formatoMoneda(mano)
                + "<br><b>Repuestos:</b> " + formatoMoneda(repuestos)
                + "<br><b>Total:</b> " + formatoMoneda(total)
                + "</html>");

        actualizarTotalEnVivo();

        return true;
    }

    // ==================== CALCULO AUTOMATICO (PB-07) ====================

    /**
     * Muestra en pantalla el total = mano de obra + repuestos.
     * Si el usuario esta escribiendo una nueva mano de obra, el total
     * se recalcula al instante (antes de guardar).
     */
    private void actualizarTotalEnVivo() {

        if (ordenCargada == null) {

            lblTotalVivo.setForeground(COLOR_PRIMARIO);
            lblTotalVivo.setText(
                    "Total a cobrar: consulte una orden");
            return;
        }

        String texto = txtManoObra.getText().trim();

        try {

            boolean editando = !texto.isEmpty();

            BigDecimal mano = editando
                    ? CostCalculator.parseAmount(texto)
                    : manoObraGuardada;

            BigDecimal total =
                    CostCalculator.total(mano, repuestosGuardados);

            lblTotalVivo.setForeground(COLOR_PRIMARIO);
            lblTotalVivo.setText("<html>Total a cobrar: "
                    + formatoMoneda(total)
                    + (editando && mano.compareTo(manoObraGuardada) != 0
                            ? " <font color='#C8372D'>(sin guardar)</font>"
                            : "")
                    + "<br><font size='-1'>Mano de obra "
                    + formatoMoneda(mano)
                    + " + Repuestos "
                    + formatoMoneda(repuestosGuardados)
                    + "</font></html>");

        } catch (IllegalArgumentException ex) {

            lblTotalVivo.setForeground(COLOR_ROJO);
            lblTotalVivo.setText(ex.getMessage());
        }
    }

    /** Ejecuta una accion cada vez que cambia el texto de un campo. */
    private static class CambioTexto implements DocumentListener {

        private final Runnable accion;

        CambioTexto(Runnable accion) {
            this.accion = accion;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            accion.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            accion.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            accion.run();
        }
    }

    // ==================== UTILIDADES ====================

    private String formatoMoneda(BigDecimal valor) {

        return CostCalculator.format(valor);
    }

    private JButton crearBoton(String texto, Color fondo) {

        JButton boton = new JButton(texto);

        boton.setBackground(fondo);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        return boton;
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAdvertencia(String mensaje) {

        JOptionPane.showMessageDialog(this,
                mensaje,
                "Validacion requerida",
                JOptionPane.WARNING_MESSAGE);
    }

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

        lbl.setBorder(new EmptyBorder(row == 0 ? 0 : 10, 0, 4, 0));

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
