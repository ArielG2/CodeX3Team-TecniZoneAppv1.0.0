package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.UiTask;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Owner password recovery screen backed by MongoDB.
 *
 * @author CodeX3Team, @ESPE
 */
public class AccountRecoveryFrame extends JFrame {

    private final MongoUserController userController = new MongoUserController();

    private JTextField txtUsuario;
    private JTextField txtRecuperacion;
    private JPasswordField txtNueva;
    private JPasswordField txtConfirmar;
    private JButton btnVerificar;
    private JButton btnActualizar;
    private JButton btnVolver;

    public AccountRecoveryFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Recuperar acceso - " + AppConstants.APP_NAME);
        setSize(470, 520);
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

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 16));
        headerPanel.setBackground(AppConstants.COLOR_PRIMARY);
        headerPanel.setPreferredSize(new Dimension(470, 75));

        JLabel lblMiniLogo = new JLabel();
        URL imgUrl = getClass().getResource("/images/logo.png");
        if (imgUrl != null) {
            ImageIcon raw = new ImageIcon(imgUrl);
            Image scaled = raw.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            lblMiniLogo.setIcon(new ImageIcon(scaled));
        }

        JLabel lblHeader = new JLabel("RECUPERAR ACCESO");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblHeader.setForeground(Color.WHITE);

        headerPanel.add(lblMiniLogo);
        headerPanel.add(lblHeader);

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

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titulo("1. Verifica tu identidad (" + AppConstants.OWNER_FULL_NAME + ")"), gbc);

        agregarFila(formPanel, gbc, 1, "Usuario :", txtUsuario);
        agregarFila(formPanel, gbc, 2, "Palabra de recuperacion :", txtRecuperacion);

        btnVerificar = boton("Verificar", AppConstants.COLOR_PRIMARY, 130);
        btnVerificar.addActionListener(e -> verificar());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(btnVerificar, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(titulo("2. Define tu nueva contrasena"), gbc);

        agregarFila(formPanel, gbc, 5, "Nueva contrasena :", txtNueva);
        agregarFila(formPanel, gbc, 6, "Confirmar :", txtConfirmar);

        JLabel lblAyuda = new JLabel(
                "<html>Contrasena: 4 a 32 caracteres sin espacios (se guarda con hash PBKDF2).</html>");
        lblAyuda.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAyuda.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        formPanel.add(lblAyuda, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 14));
        buttonPanel.setBackground(AppConstants.COLOR_BACKGROUND);

        btnActualizar = boton("Actualizar contrasena", AppConstants.COLOR_PRIMARY, 185);
        btnActualizar.addActionListener(e -> actualizar());

        btnVolver = boton("Volver", Color.GRAY, 100);
        btnVolver.addActionListener(e -> volver());

        buttonPanel.add(btnActualizar);
        buttonPanel.add(btnVolver);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        activarPaso2(false);
        getRootPane().setDefaultButton(btnVerificar);
    }

    private JLabel titulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(AppConstants.COLOR_PRIMARY);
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
        lbl.setForeground(AppConstants.COLOR_PRIMARY);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(180, 30));

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.4;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(campo, gbc);
    }

    private void activarPaso2(boolean activo) {
        txtNueva.setEnabled(activo);
        txtConfirmar.setEnabled(activo);
        btnActualizar.setEnabled(activo);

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
                    "Ingrese el usuario y la palabra de recuperacion.",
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
                    "Ingrese y confirme la nueva contrasena.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!nueva.equals(confirmar)) {
            JOptionPane.showMessageDialog(this,
                    "Las contrasenas no coinciden.",
                    "Contrasena", JOptionPane.WARNING_MESSAGE);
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
                            "Contrasena actualizada correctamente.\nYa puedes iniciar sesion.",
                            "Listo", JOptionPane.INFORMATION_MESSAGE);
                    volver();
                },
                this::mostrarError,
                btnActualizar, btnVolver);
    }

    private void mostrarError(Exception ex) {
        if (ex instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Recuperar cuenta", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo completar la operacion: " + ex.getMessage(),
                    "Error de conexion", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void volver() {
        new FrmLogin().setVisible(true);
        this.dispose();
    }
}
