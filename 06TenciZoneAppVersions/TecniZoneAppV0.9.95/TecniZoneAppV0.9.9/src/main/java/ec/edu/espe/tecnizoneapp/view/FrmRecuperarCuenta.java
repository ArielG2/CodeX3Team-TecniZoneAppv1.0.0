package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.UiTask;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FrmRecuperarCuenta extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_ROJO = new Color(200, 55, 45);

    private final MongoUserController userController = new MongoUserController();

    private JTextField txtUsuario;
    private JTextField txtRecuperacion;
    private JPasswordField txtNueva;
    private JPasswordField txtConfirmar;
    private JButton btnVerificar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnVolver;

    public FrmRecuperarCuenta() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Recuperar cuenta - TecniZoneApp");
        setSize(470, 570);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                volver();
            }
        });

        // Franja superior azul con logo y título
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 16));
        headerPanel.setBackground(COLOR_PRIMARIO);
        headerPanel.setPreferredSize(new Dimension(470, 75));

        JLabel lblMiniLogo = new JLabel();
        URL imgUrl = getClass().getResource("/images/logo.png");
        if (imgUrl != null) {
            ImageIcon raw = new ImageIcon(imgUrl);
            Image scaled = raw.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            lblMiniLogo.setIcon(new ImageIcon(scaled));
        } else {
            lblMiniLogo.setText("🔧");
            lblMiniLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
            lblMiniLogo.setForeground(Color.WHITE);
        }

        JLabel lblHeader = new JLabel("RECUPERAR CUENTA");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(Color.WHITE);

        headerPanel.add(lblMiniLogo);
        headerPanel.add(lblHeader);

        // Panel central
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 30, 5, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsuario = new JTextField(16);
        txtRecuperacion = new JTextField(16);
        txtNueva = new JPasswordField(16);
        txtConfirmar = new JPasswordField(16);

        JLabel lblPaso1 = titulo("1. Verifica tu identidad");
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(lblPaso1, gbc);

        agregarFila(formPanel, gbc, 1, "Usuario :", txtUsuario);
        agregarFila(formPanel, gbc, 2, "Palabra de recuperación :", txtRecuperacion);

        btnVerificar = boton("Verificar", COLOR_PRIMARIO, 120);
        btnVerificar.addActionListener(e -> verificar());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(btnVerificar, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblPaso2 = titulo("2. Elige qué hacer");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(lblPaso2, gbc);

        agregarFila(formPanel, gbc, 5, "Nueva contraseña :", txtNueva);
        agregarFila(formPanel, gbc, 6, "Confirmar :", txtConfirmar);

        JLabel lblAyuda = new JLabel(
                "<html>Contraseña: 4 a 20 caracteres, solo letras y números.<br>"
                + "También puedes eliminar la cuenta y crear una nueva.</html>");
        lblAyuda.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAyuda.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        formPanel.add(lblAyuda, gbc);

        // Panel inferior con botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));
        buttonPanel.setBackground(new Color(244, 246, 249));

        btnActualizar = boton("Actualizar contraseña", COLOR_PRIMARIO, 175);
        btnActualizar.addActionListener(e -> actualizar());

        btnEliminar = boton("Eliminar cuenta", COLOR_ROJO, 130);
        btnEliminar.addActionListener(e -> eliminar());

        btnVolver = boton("Volver", Color.GRAY, 85);
        btnVolver.addActionListener(e -> volver());

        buttonPanel.add(btnActualizar);
        buttonPanel.add(btnEliminar);
        buttonPanel.add(btnVolver);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        activarPaso2(false);
        getRootPane().setDefaultButton(btnVerificar);
    }

    private JLabel titulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(COLOR_PRIMARIO);
        return lbl;
    }

    private JButton boton(String texto, Color fondo, int ancho) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(ancho, 32));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc,
            int fila, String texto, JTextField campo) {

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_PRIMARIO);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(180, 30));

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.4;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(campo, gbc);
    }

    /** Habilita o bloquea las opciones que se usan después de verificar. */
    private void activarPaso2(boolean activo) {
        txtNueva.setEnabled(activo);
        txtConfirmar.setEnabled(activo);
        btnActualizar.setEnabled(activo);
        btnEliminar.setEnabled(activo);

        txtUsuario.setEditable(!activo);
        txtRecuperacion.setEditable(!activo);
        btnVerificar.setEnabled(!activo);

        if (activo) {
            getRootPane().setDefaultButton(btnActualizar);
            txtNueva.requestFocus();
        }
    }

    private void verificar() {
        String user = txtUsuario.getText().trim();
        String palabra = txtRecuperacion.getText().trim();

        if (user.isEmpty() || palabra.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese el usuario y la palabra de recuperación.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UiTask.run(this,
                () -> {
                    userController.verifyRecovery(user, palabra);
                    return Boolean.TRUE;
                },
                ok -> activarPaso2(true),
                this::mostrarError,
                btnVerificar, btnVolver);
    }

    private void actualizar() {
        String user = txtUsuario.getText().trim();
        String palabra = txtRecuperacion.getText().trim();
        String nueva = new String(txtNueva.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());

        if (nueva.isEmpty() || confirmar.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese y confirme la nueva contraseña.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!nueva.equals(confirmar)) {
            JOptionPane.showMessageDialog(this,
                    "Las contraseñas no coinciden.",
                    "Contraseña", JOptionPane.WARNING_MESSAGE);
            txtConfirmar.setText("");
            txtConfirmar.requestFocus();
            return;
        }

        UiTask.run(this,
                () -> {
                    userController.resetPassword(user, palabra, nueva);
                    return Boolean.TRUE;
                },
                ok -> {
                    JOptionPane.showMessageDialog(this,
                            "Contraseña actualizada correctamente.\nYa puedes iniciar sesión.",
                            "Listo", JOptionPane.INFORMATION_MESSAGE);
                    volver();
                },
                this::mostrarError,
                btnActualizar, btnEliminar, btnVolver);
    }

    private void eliminar() {
        String user = txtUsuario.getText().trim();
        String palabra = txtRecuperacion.getText().trim();

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar la cuenta \"" + user + "\"?\n"
                + "Esta acción no se puede deshacer.",
                "Eliminar cuenta", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        UiTask.run(this,
                () -> {
                    userController.deleteAccount(user, palabra);
                    return Boolean.TRUE;
                },
                ok -> {
                    JOptionPane.showMessageDialog(this,
                            "Cuenta eliminada.\nPuedes registrar una nueva.",
                            "Cuenta eliminada", JOptionPane.INFORMATION_MESSAGE);
                    new FrmRegistro().setVisible(true);
                    this.dispose();
                },
                this::mostrarError,
                btnActualizar, btnEliminar, btnVolver);
    }

    private void mostrarError(Exception ex) {
        if (ex instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Recuperar cuenta", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo completar la operación: " + ex.getMessage(),
                    "Error de conexion", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void volver() {
        new FrmLogin().setVisible(true);
        this.dispose();
    }
}
