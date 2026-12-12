
package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoWarrantyController;

import org.bson.Document;

import java.awt.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelGarantias extends JPanel {

    private final Color COLOR_PRIMARIO =
            new Color(27, 54, 93);

    private final Color COLOR_SECUNDARIO =
            new Color(74, 141, 183);

    private final Color COLOR_ROJO =
            new Color(200, 55, 45);

    private final MongoWarrantyController controller =
            new MongoWarrantyController();

    private final JTextField txtOrden = new JTextField();

    private final JTextField txtDias = new JTextField("30");

    private final JCheckBox chkDanos =
            new JCheckBox("Presenta danos fisicos");

    private final JCheckBox chkAccesorios =
            new JCheckBox("Incluye accesorios");

    private final JTextArea txtObservaciones =
            new JTextArea(5, 20);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Orden",
                        "Cliente",
                        "Inicio",
                        "Vencimiento",
                        "Estado"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {

            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    public PanelGarantias() {

        initComponents();

        SwingUtilities.invokeLater(this::cargarGarantias);
    }

    // ==================== INTERFAZ ====================

    private void initComponents() {

        setLayout(new GridLayout(1, 2, 16, 0));

        setBackground(Color.WHITE);

        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel leftPanel =
                new JPanel(new BorderLayout(8, 8));

        leftPanel.setBackground(Color.WHITE);

        leftPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(210, 215, 222)),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JPanel fieldsPanel =
                new JPanel(new GridBagLayout());

        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets = new Insets(6, 4, 6, 4);

        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel titulo =
                new JLabel("REGISTRO DE GARANTIAS");

        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        titulo.setForeground(COLOR_PRIMARIO);

        fieldsPanel.add(titulo, gbc);

        gbc.gridwidth = 1;

        agregarCampo(
                fieldsPanel, gbc,
                "ID Orden", txtOrden, 1
        );

        agregarCampo(
                fieldsPanel, gbc,
                "Duracion en dias", txtDias, 2
        );

        chkDanos.setBackground(Color.WHITE);

        chkAccesorios.setBackground(Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;

        fieldsPanel.add(chkDanos, gbc);

        gbc.gridy = 4;

        fieldsPanel.add(chkAccesorios, gbc);

        gbc.gridy = 5;

        fieldsPanel.add(
                new JLabel("Observaciones"), gbc);

        txtObservaciones.setLineWrap(true);

        txtObservaciones.setWrapStyleWord(true);

        gbc.gridy = 6;

        fieldsPanel.add(
                new JScrollPane(txtObservaciones), gbc);

        // ==================== BOTONES ====================

        JPanel botones =
                new JPanel(new GridLayout(3, 2, 8, 8));

        botones.setBackground(Color.WHITE);

        JButton btnRegistrar = crearBoton(
                "Registrar", COLOR_PRIMARIO);

        JButton btnConsultar = crearBoton(
                "Consultar", COLOR_SECUNDARIO);

        JButton btnActualizar = crearBoton(
                "Actualizar", COLOR_PRIMARIO);

        JButton btnEliminar = crearBoton(
                "Eliminar", COLOR_ROJO);

        JButton btnDetalles = crearBoton(
                "Ver detalles", COLOR_PRIMARIO);

        JButton btnLimpiar = crearBoton(
                "Limpiar", COLOR_ROJO);

        btnRegistrar.addActionListener(
                e -> registrarGarantia());

        btnConsultar.addActionListener(
                e -> cargarGarantias());

        btnActualizar.addActionListener(
                e -> actualizarGarantia());

        btnEliminar.addActionListener(
                e -> eliminarGarantia());

        btnDetalles.addActionListener(
                e -> mostrarDetalles());

        btnLimpiar.addActionListener(
                e -> limpiarCampos());

        botones.add(btnRegistrar);
        botones.add(btnConsultar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnDetalles);
        botones.add(btnLimpiar);

        leftPanel.add(
                new JScrollPane(fieldsPanel),
                BorderLayout.CENTER);

        leftPanel.add(botones, BorderLayout.SOUTH);

        // ==================== TABLA ====================

        JPanel rightPanel =
                new JPanel(new BorderLayout(8, 8));

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(210, 215, 222)),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JLabel tituloTabla =
                new JLabel("GARANTIAS REGISTRADAS");

        tituloTabla.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        tituloTabla.setForeground(COLOR_PRIMARIO);

        tabla.setRowHeight(26);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.getTableHeader()
                .setBackground(COLOR_PRIMARIO);

        tabla.getTableHeader()
                .setForeground(Color.WHITE);

        tabla.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() >= 0) {

                seleccionarGarantia();
            }
        });

        JLabel lblInfo = new JLabel(
                "Garantias almacenadas en MongoDB Atlas"
        );

        lblInfo.setFont(
                new Font("Segoe UI", Font.PLAIN, 11));

        lblInfo.setForeground(COLOR_PRIMARIO);

        rightPanel.add(
                tituloTabla, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla),
                BorderLayout.CENTER);

        rightPanel.add(
                lblInfo, BorderLayout.SOUTH);

        add(leftPanel);

        add(rightPanel);
    }

    // ==================== REGISTRAR ====================

    private void registrarGarantia() {

        try {

            controller.saveWarranty(
                    txtOrden.getText().trim(),
                    Integer.parseInt(
                            txtDias.getText().trim()),
                    chkDanos.isSelected(),
                    chkAccesorios.isSelected(),
                    txtObservaciones.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Garantia registrada correctamente."
            );

            cargarGarantias();

            limpiarCampos();

        } catch (NumberFormatException ex) {

            mostrarError(
                    "Ingrese una cantidad valida de dias."
            );

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "Error al registrar la garantia: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== SELECCIONAR ====================

    private void seleccionarGarantia() {

        int row = tabla.getSelectedRow();

        if (row < 0) {
            return;
        }

        try {

            String numero = model.getValueAt(row, 0).toString();

            Document order = controller.findWarranty(numero);

            if (order == null) {

                mostrarError("La garantia ya no existe.");
                cargarGarantias();
                return;
            }

            Document warranty =
                    order.get("warranty", Document.class);

            Object dias = warranty.get("durationDays");

            txtOrden.setText(numero);

            txtDias.setText(dias == null ? "30" : dias.toString());

            chkDanos.setSelected(
                    warranty.getBoolean("hasPhysicalDamage", false));

            chkAccesorios.setSelected(
                    warranty.getBoolean("includesAccessories", false));

            String observaciones = warranty.getString("observations");

            txtObservaciones.setText(
                    observaciones == null ? "" : observaciones);

        } catch (Exception ex) {

            mostrarError(
                    "No se pudo consultar la garantia: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== ACTUALIZAR ====================

    private void actualizarGarantia() {

        try {

            controller.updateWarranty(
                    txtOrden.getText().trim(),
                    Integer.parseInt(
                            txtDias.getText().trim()),
                    chkDanos.isSelected(),
                    chkAccesorios.isSelected(),
                    txtObservaciones.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Garantia actualizada correctamente."
            );

            cargarGarantias();

            limpiarCampos();

        } catch (NumberFormatException ex) {

            mostrarError(
                    "Ingrese una cantidad valida de dias."
            );

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());

        } catch (Exception ex) {

            mostrarError(
                    "Error al actualizar la garantia: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== ELIMINAR ====================

    private void eliminarGarantia() {

        String numero = txtOrden.getText().trim();

        if (numero.isEmpty()) {

            mostrarError(
                    "Seleccione la garantia que desea eliminar."
            );

            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "Desea eliminar la garantia de la orden "
                + numero + "?\nLa orden se conservara.",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (!controller.deleteWarranty(numero)) {

                mostrarError(
                        "No existe una garantia para esa orden."
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Garantia eliminada correctamente."
            );

            cargarGarantias();

            limpiarCampos();

        } catch (Exception ex) {

            mostrarError(
                    "Error al eliminar la garantia: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== CONSULTAR ====================

    private void cargarGarantias() {

        try {

            java.util.ArrayList<Document> orders =
                    controller.loadWarranties();

            model.setRowCount(0);

            for (Document order : orders) {

                Document warranty =
                        order.get("warranty", Document.class);

                if (warranty == null) {

                    continue;
                }

                model.addRow(new Object[]{
                    order.getString("orderNumber"),
                    order.getString("clientName"),
                    warranty.getString("startDate"),
                    warranty.getString("expirationDate"),
                    MongoWarrantyController
                            .getWarrantyStatus(order)
                });
            }

        } catch (Exception ex) {

            mostrarError(
                    "No se pudieron cargar las garantias: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== DETALLES ====================

    private void mostrarDetalles() {

        try {

            Document order = controller.findWarranty(
                    txtOrden.getText().trim());

            if (order == null) {

                mostrarError(
                        "No existe una garantia para esa orden."
                );

                return;
            }

            Document warranty =
                    order.get("warranty", Document.class);

            String details =
                    "===== TECNIZONE APP =====\n\n"
                    + "Garantia: "
                    + warranty.getString("checklistId") + "\n"
                    + "Orden: "
                    + order.getString("orderNumber") + "\n"
                    + "Cliente: "
                    + order.getString("clientName") + "\n"
                    + "Equipo: "
                    + warranty.getString("serialNumber") + "\n"
                    + "Duracion: "
                    + warranty.getInteger("durationDays")
                    + " dias\n"
                    + "Inicio: "
                    + warranty.getString("startDate") + "\n"
                    + "Vencimiento: "
                    + warranty.getString("expirationDate") + "\n"
                    + "Danos fisicos: "
                    + (warranty.getBoolean(
                            "hasPhysicalDamage", false)
                            ? "Si" : "No") + "\n"
                    + "Accesorios: "
                    + (warranty.getBoolean(
                            "includesAccessories", false)
                            ? "Si" : "No") + "\n"
                    + "Estado: "
                    + MongoWarrantyController
                            .getWarrantyStatus(order)
                    + "\n\nObservaciones:\n"
                    + warranty.getString("observations");

            JTextArea area =
                    new JTextArea(details, 18, 35);

            area.setEditable(false);

            area.setLineWrap(true);

            area.setWrapStyleWord(true);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Detalles de garantia",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            mostrarError(
                    "Error al consultar la garantia: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage()
            );
        }
    }

    // ==================== LIMPIAR ====================

    private void limpiarCampos() {

        tabla.clearSelection();

        txtOrden.setText("");

        txtDias.setText("30");

        chkDanos.setSelected(false);

        chkAccesorios.setSelected(false);

        txtObservaciones.setText("");

        txtOrden.requestFocus();
    }

    // ==================== COMPONENTES ====================

    private JButton crearBoton(
            String texto, Color color) {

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

        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        campo.setPreferredSize(
                new Dimension(180, 26));

        panel.add(campo, gbc);
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "TecniZoneApp - Garantias",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
