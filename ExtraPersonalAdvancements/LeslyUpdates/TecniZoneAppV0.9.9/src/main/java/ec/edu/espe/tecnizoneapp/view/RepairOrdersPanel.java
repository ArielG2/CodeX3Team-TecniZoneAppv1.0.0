package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoRepairOrderController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;

import org.bson.Document;

import java.awt.*;
import java.util.ArrayList;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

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
    private final JTextField txtTecnico = new JTextField();
    private final JTextField txtDiagnostico = new JTextField();

    private final JComboBox<String> cmbEstado =
            new JComboBox<>(MongoRepairOrderController.STATES);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "ID Orden",
                        "Cliente",
                        "Equipo",
                        "Tecnico",
                        "Estado"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    public RepairOrdersPanel() {

        initComponents();

        SwingUtilities.invokeLater(this::cargarOrdenes);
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
                "Tecnico Asignado", txtTecnico, 4);

        agregarCampo(fieldsPanel, gbc,
                "Diagnostico", txtDiagnostico, 5);

        agregarCampo(fieldsPanel, gbc,
                "Estado", cmbEstado, 6);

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

        leftPanel.add(fieldsPanel, BorderLayout.NORTH);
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

        rightPanel.add(tituloTabla, BorderLayout.NORTH);

        rightPanel.add(
                new JScrollPane(tabla), BorderLayout.CENTER);

        rightPanel.add(lblInfo, BorderLayout.SOUTH);

        add(leftPanel);
        add(rightPanel);
    }


    private void registrarOrden() {

        try {

            controller.saveOrder(
                    txtOrden.getText().trim(),
                    txtCliente.getText().trim(),
                    txtSerie.getText().trim(),
                    txtTecnico.getText().trim(),
                    txtDiagnostico.getText().trim(),
                    String.valueOf(cmbEstado.getSelectedItem())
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

            model.setRowCount(0);

            for (Document order : orders) {

                model.addRow(new Object[]{
                    order.getString("orderNumber"),
                    order.getString("clientName"),
                    order.getString("serialNumber"),
                    order.getString("assignedTechnician"),
                    AppConstants.toOrderStatusLabel(order.getString("currentStatus"))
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

        String numero = model.getValueAt(row, 0).toString();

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

            txtTecnico.setText(
                    order.getString("assignedTechnician"));

            txtDiagnostico.setText(
                    order.getString("diagnosis"));

            cmbEstado.setSelectedItem(
                    AppConstants.toOrderStatusLabel(order.getString("currentStatus")));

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
                    txtDiagnostico.getText().trim(),
                    txtTecnico.getText().trim()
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
        txtTecnico.setText("");
        txtDiagnostico.setText("");

        cmbEstado.setSelectedIndex(0);

        txtOrden.requestFocus();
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
