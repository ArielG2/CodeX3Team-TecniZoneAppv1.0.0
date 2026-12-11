
package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.utils.MongoInventoryController;
import ec.edu.espe.tecnizoneapp.model.Part;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.CatalogController;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class InventoryPanel extends JPanel {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_SECUNDARIO = new Color(74, 141, 183);
    private final Color COLOR_ROJO = new Color(200, 55, 45);

    private final MongoInventoryController controller =
            new MongoInventoryController();

    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final CatalogField supplierField = new CatalogField();
    private final CatalogController catalogController = new CatalogController();
    private final JTextField txtStock = new JTextField();
    private final JTextField txtStockMinimo = new JTextField();
    private final JTextField txtPrecio = new JTextField();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Codigo",
                        "Repuesto",
                        "Stock",
                        "Precio",
                        "Alerta"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    // PB-06: warning shown when any part has fewer than 3 units
    private final JLabel lblLowStockWarning = new JLabel(" ");

    public InventoryPanel() {

        initComponents();

        SwingUtilities.invokeLater(this::cargarInventario);

        // Recarga el inventario cada vez que se abre la pestana, para
        // reflejar el stock descontado desde Costos o Facturas.
        addComponentListener(new java.awt.event.ComponentAdapter() {

            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                cargarInventario();
            }
        });
    }

    // ==================== INTERFAZ GRAFICA ====================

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
                "GESTION DE REPUESTOS E INVENTARIO"
        );

        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(COLOR_PRIMARIO);

        fieldsPanel.add(titulo, gbc);

        gbc.gridwidth = 1;

        agregarCampo(fieldsPanel, gbc,
                "Codigo Repuesto", txtCodigo, 1);

        agregarCampo(fieldsPanel, gbc,
                "Nombre / Descripcion", txtNombre, 2);

        agregarCampo(fieldsPanel, gbc,
                "Proveedor", supplierField, 3);

        agregarCampo(fieldsPanel, gbc,
                "Stock Actual", txtStock, 4);

        agregarCampo(fieldsPanel, gbc,
                "Stock Minimo", txtStockMinimo, 5);

        agregarCampo(fieldsPanel, gbc,
                "Precio Unitario ($)", txtPrecio, 6);

        // ==================== BOTONES ====================

        JPanel botones = new JPanel(new GridLayout(4, 2, 8, 8));

        botones.setBackground(Color.WHITE);

        JButton btnRegistrar = crearBoton(
                "Registrar", COLOR_PRIMARIO);

        JButton btnConsultar = crearBoton(
                "Consultar", COLOR_SECUNDARIO);

        JButton btnActualizar = crearBoton(
                "Actualizar", COLOR_PRIMARIO);

        JButton btnAumentar = crearBoton(
                "Aumentar stock", COLOR_PRIMARIO);

        JButton btnReducir = crearBoton(
                "Reducir stock", COLOR_SECUNDARIO);

        JButton btnEliminar = crearBoton(
                "Eliminar", COLOR_ROJO);

        JButton btnLimpiar = crearBoton(
                "Limpiar", COLOR_ROJO);

        btnRegistrar.addActionListener(e -> registrarRepuesto());

        btnConsultar.addActionListener(e -> cargarInventario());

        btnActualizar.addActionListener(e -> actualizarRepuesto());

        btnAumentar.addActionListener(e -> modificarStock(true));

        btnReducir.addActionListener(e -> modificarStock(false));

        btnEliminar.addActionListener(e -> eliminarRepuesto());

        btnLimpiar.addActionListener(e -> limpiarCampos());

        botones.add(btnRegistrar);
        botones.add(btnConsultar);
        botones.add(btnActualizar);
        botones.add(btnAumentar);
        botones.add(btnReducir);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        leftPanel.add(fieldsPanel, BorderLayout.NORTH);
        leftPanel.add(botones, BorderLayout.SOUTH);

        // ==================== TABLA ====================

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(210, 215, 222), 1),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JLabel tituloTabla = new JLabel(
                "INVENTARIO Y ALERTAS DE STOCK"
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

        tabla.getColumnModel()
                .getColumn(4)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                String estado = String.valueOf(value);

                if (!isSelected) {

                    component.setBackground(Color.WHITE);

                    switch (estado) {

                        case "Agotado" ->
                            component.setForeground(COLOR_ROJO);

                        case "Stock bajo" ->
                            component.setForeground(
                                    new Color(190, 120, 0));

                        default ->
                            component.setForeground(
                                    new Color(0, 130, 70));
                    }
                }

                return component;
            }
        });

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() >= 0) {

                seleccionarRepuesto();
            }
        });

        JLabel lblInfo = new JLabel(
                "Datos almacenados en MongoDB Atlas - parts"
        );

        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(COLOR_PRIMARIO);

        rightPanel.add(tituloTabla, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        lblLowStockWarning.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLowStockWarning.setForeground(COLOR_ROJO);

        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 4));
        footer.setBackground(Color.WHITE);
        footer.add(lblLowStockWarning);
        footer.add(lblInfo);

        rightPanel.add(footer, BorderLayout.SOUTH);

        add(leftPanel);
        add(rightPanel);
    }

    // ==================== LEER FORMULARIO ====================

    /**
     * Construye un repuesto con los datos del formulario.
     *
     * @throws NumberFormatException si el stock o el precio no son numeros
     * @throws IllegalArgumentException si falta algun dato o es invalido
     */
    private Part construirRepuesto() {

        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String proveedor = supplierField.getText().trim();

        if (codigo.isEmpty()
                || nombre.isEmpty()
                || proveedor.isEmpty()) {

            throw new IllegalArgumentException(
                    "Complete todos los campos obligatorios."
            );
        }

        int stock = Integer.parseInt(
                txtStock.getText().trim());

        int stockMinimo = Integer.parseInt(
                txtStockMinimo.getText().trim());

        double precio = Double.parseDouble(
                txtPrecio.getText().trim());

        if (stock < 0
                || stockMinimo < 0
                || precio < 0
                || !Double.isFinite(precio)) {

            throw new IllegalArgumentException(
                    "El stock y el precio deben ser valores validos."
            );
        }

        return new Part(
                codigo,
                nombre,
                stock,
                stockMinimo,
                precio
        );
    }

    // ==================== REGISTRAR ====================

    private void registrarRepuesto() {

        try {

            Part part = construirRepuesto();

            if (controller.findPart(part.getCode()) != null) {

                mostrarError(
                        "Ya existe un repuesto con ese codigo.\n"
                        + "Seleccionelo en la tabla y use Actualizar."
                );

                return;
            }

            controller.savePart(part, supplierField.getText().trim());

            JOptionPane.showMessageDialog(
                    this,
                    "Repuesto guardado correctamente en MongoDB.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarInventario();
            limpiarCampos();

        } catch (NumberFormatException ex) {

            mostrarError(
                    "Ingrese valores numericos validos para stock y precio."
            );

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo guardar el repuesto.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== ACTUALIZAR ====================

    private void actualizarRepuesto() {

        try {

            Part part = construirRepuesto();

            if (controller.findPart(part.getCode()) == null) {

                mostrarError(
                        "El repuesto no existe.\n"
                        + "El codigo no se puede cambiar: seleccione un "
                        + "repuesto de la tabla o use Registrar."
                );

                return;
            }

            controller.updatePart(part, supplierField.getText().trim());

            JOptionPane.showMessageDialog(
                    this,
                    "Repuesto actualizado correctamente en MongoDB.",
                    "Actualizacion exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cargarInventario();
            limpiarCampos();

        } catch (NumberFormatException ex) {

            mostrarError(
                    "Ingrese valores numericos validos para stock y precio."
            );

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo actualizar el repuesto.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== CONSULTAR ====================

    private void showLowStockWarning(List<Part> parts) {

        List<String> lowStockNames = parts.stream()
                .filter(part -> part.getCurrentStock()
                        < AppConstants.LOW_STOCK_THRESHOLD)
                .map(Part::getName)
                .toList();

        lblLowStockWarning.setText(lowStockNames.isEmpty()
                ? " "
                : "<html>ALERTA: stock menor a "
                        + AppConstants.LOW_STOCK_THRESHOLD
                        + " unidades en: "
                        + String.join(", ", lowStockNames)
                        + "</html>");
    }

    private void cargarInventario() {

        try {

            ArrayList<Part> parts = controller.loadParts();
            supplierField.loadValues(catalogController.loadSupplierNames());

            model.setRowCount(0);

            showLowStockWarning(parts);

            for (Part part : parts) {

                model.addRow(new Object[]{
                    part.getCode(),
                    part.getName(),
                    part.getCurrentStock(),
                    part.getPrice(),
                    controller.getStockAlert(part)
                });
            }

            System.out.println(
                    ">> Tabla de inventario actualizada desde MongoDB."
            );

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo cargar el inventario.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== SELECCIONAR ====================

    private void seleccionarRepuesto() {

        int row = tabla.getSelectedRow();

        if (row < 0) {
            return;
        }

        String codigo = model.getValueAt(row, 0).toString();

        try {

            Part part = controller.findPart(codigo);

            if (part == null) {

                mostrarError("El repuesto ya no existe.");
                cargarInventario();

                return;
            }

            txtCodigo.setText(part.getCode());
            txtNombre.setText(part.getName());

            supplierField.setText(
                    controller.getSupplier(codigo));

            txtStock.setText(
                    String.valueOf(part.getCurrentStock()));

            txtStockMinimo.setText(
                    String.valueOf(part.getMinStock()));

            txtPrecio.setText(
                    String.valueOf(part.getPrice()));

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo consultar el repuesto.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== MODIFICAR STOCK ====================

    private void modificarStock(boolean aumentar) {

        String codigo = txtCodigo.getText().trim();

        if (codigo.isEmpty()) {

            mostrarError(
                    "Seleccione un repuesto o ingrese su codigo."
            );

            return;
        }

        String cantidadTexto = JOptionPane.showInputDialog(
                this,
                aumentar
                        ? "Cantidad de unidades a aumentar:"
                        : "Cantidad de unidades a reducir:"
        );

        if (cantidadTexto == null) {
            return;
        }

        try {

            int cantidad = Integer.parseInt(
                    cantidadTexto.trim());

            if (cantidad <= 0) {

                mostrarError(
                        "La cantidad debe ser mayor que cero."
                );

                return;
            }

            boolean resultado;

            if (aumentar) {

                resultado = controller.increaseStock(
                        codigo, cantidad);

            } else {

                resultado = controller.decreaseStock(
                        codigo, cantidad);
            }

            if (!resultado) {

                mostrarError(
                        "No se pudo modificar el stock.\n"
                        + "Verifique el codigo y las existencias."
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Stock actualizado correctamente en MongoDB."
            );

            cargarInventario();
            limpiarCampos();

        } catch (NumberFormatException ex) {

            mostrarError(
                    "Ingrese una cantidad entera valida."
            );

        } catch (Exception ex) {

            mostrarError(
                    "Error al modificar el stock.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== ELIMINAR ====================

    private void eliminarRepuesto() {

        String codigo = txtCodigo.getText().trim();

        if (codigo.isEmpty()) {

            mostrarError(
                    "Seleccione el repuesto que desea eliminar."
            );

            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "Desea eliminar definitivamente el repuesto "
                + codigo + " de MongoDB?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean eliminado = controller.deletePart(codigo);

            if (eliminado) {

                JOptionPane.showMessageDialog(
                        this,
                        "Repuesto eliminado correctamente."
                );

                cargarInventario();
                limpiarCampos();

            } else {

                mostrarError("El repuesto no existe.");
            }

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo eliminar el repuesto.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== LIMPIAR ====================

    private void limpiarCampos() {

        tabla.clearSelection();

        txtCodigo.setText("");
        txtNombre.setText("");
        supplierField.setText("");
        txtStock.setText("");
        txtStockMinimo.setText("");
        txtPrecio.setText("");

        txtCodigo.requestFocus();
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
                "TecniZoneApp - Inventario",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
