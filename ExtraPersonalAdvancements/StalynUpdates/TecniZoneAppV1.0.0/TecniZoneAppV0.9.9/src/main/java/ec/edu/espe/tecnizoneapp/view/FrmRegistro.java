package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.UiTask;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FrmRegistro extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_ROJO = new Color(200, 55, 45);

    private final MongoUserController userController = new MongoUserController();

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmar;
    private JTextField txtRecuperacion;
    private JButton btnRegistrar;
    private JButton btnVolver;

    public FrmRegistro() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Registro - TecniZoneApp");
        setSize(450, 470);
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

        // Franja superior azul con logo y título REGISTRO
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 16));
        headerPanel.setBackground(COLOR_PRIMARIO);
        headerPanel.setPreferredSize(new Dimension(450, 75));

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

        JLabel lblHeader = new JLabel("REGISTRO");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(Color.WHITE);

        headerPanel.add(lblMiniLogo);
        headerPanel.add(lblHeader);

        // Panel central blanco con los campos
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 30, 5, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsuario = new JTextField(16);
        txtPassword = new JPasswordField(16);
        txtConfirmar = new JPasswordField(16);
        txtRecuperacion = new JTextField(16);

        agregarFila(formPanel, gbc, 0, "Usuario :", txtUsuario);
        agregarFila(formPanel, gbc, 1, "Contraseña :", txtPassword);
        agregarFila(formPanel, gbc, 2, "Confirmar :", txtConfirmar);
        agregarFila(formPanel, gbc, 3, "Palabra de recuperación :", txtRecuperacion);

        JLabel lblAyuda = new JLabel(
                "<html>La contraseña: 4 a 20 caracteres, solo letras y números.<br>"
                + "La palabra de recuperación te servirá si olvidas tu contraseña "
                + "(ej. nombre de tu primera mascota).</html>");
        lblAyuda.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAyuda.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(lblAyuda, gbc);

        // Panel inferior con botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 14));
        buttonPanel.setBackground(new Color(244, 246, 249));

        btnRegistrar = new JButton("Registrarse");
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegistrar.setBackground(COLOR_PRIMARIO);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setPreferredSize(new Dimension(120, 32));
        btnRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegistrar.addActionListener(e -> registrar());

        btnVolver = new JButton("Volver");
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVolver.setBackground(COLOR_ROJO);
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setPreferredSize(new Dimension(120, 32));
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(e -> volver());

        buttonPanel.add(btnRegistrar);
        buttonPanel.add(btnVolver);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnRegistrar);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc,
            int fila, String texto, JTextField campo) {

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_PRIMARIO);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(190, 30));

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.4;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(campo, gbc);
    }

    private void registrar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());
        String recuperacion = txtRecuperacion.getText().trim();

        if (user.isEmpty() || pass.isEmpty() || confirmar.isEmpty()
                || recuperacion.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Complete todos los campos.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!pass.equals(confirmar)) {
            JOptionPane.showMessageDialog(this,
                    "Las contraseñas no coinciden.",
                    "Contraseña", JOptionPane.WARNING_MESSAGE);
            txtConfirmar.setText("");
            txtConfirmar.requestFocus();
            return;
        }

        UiTask.run(this,
                () -> {
                    userController.register(user, pass, recuperacion);
                    return Boolean.TRUE;
                },
                ok -> {
                    JOptionPane.showMessageDialog(this,
                            "Cuenta creada correctamente.\nYa puedes iniciar sesión.",
                            "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
                    volver();
                },
                this::mostrarError,
                btnRegistrar, btnVolver);
    }

    private void mostrarError(Exception ex) {
        if (ex instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Registro", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo registrar la cuenta: " + ex.getMessage(),
                    "Error de conexion", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void volver() {
        new FrmLogin().setVisible(true);
        this.dispose();
    }
}
