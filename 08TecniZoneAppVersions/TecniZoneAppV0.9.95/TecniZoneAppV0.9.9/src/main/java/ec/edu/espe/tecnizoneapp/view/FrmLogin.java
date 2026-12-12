package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.UiTask;

import java.awt.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FrmLogin extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_ROJO = new Color(200, 55, 45);
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;
    private final MongoUserController userController = new MongoUserController();

    public FrmLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Login - TecniZoneApp");
        setSize(430, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Franja superior azul técnico con logo y título LOGIN
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 16));
        headerPanel.setBackground(COLOR_PRIMARIO);
        headerPanel.setPreferredSize(new Dimension(430, 75));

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

        JLabel lblHeader = new JLabel("LOGIN");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(Color.WHITE);

        headerPanel.add(lblMiniLogo);
        headerPanel.add(lblHeader);

        // Panel central blanco con campos Usuario y Contraseña
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 35, 10, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUser = new JLabel("Usuario       :");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(COLOR_PRIMARIO);

        txtUsuario = new JTextField(16);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsuario.setPreferredSize(new Dimension(200, 30));

        JLabel lblPass = new JLabel("Contraseña :");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(COLOR_PRIMARIO);

        txtPassword = new JPasswordField(16);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(200, 30));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(lblUser, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        formPanel.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(lblPass, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        formPanel.add(txtPassword, gbc);

        // Enlaces: crear cuenta y recuperar contraseña
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1;
        gbc.insets = new Insets(2, 8, 2, 8);
        formPanel.add(crearEnlace("¿No tienes cuenta? Regístrate",
                () -> {
                    new FrmRegistro().setVisible(true);
                    this.dispose();
                }), gbc);

        gbc.gridy = 3;
        formPanel.add(crearEnlace("¿Olvidaste tu contraseña?",
                () -> {
                    new FrmRecuperarCuenta().setVisible(true);
                    this.dispose();
                }), gbc);

        // Panel inferior con botones Login y Cancel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 14));
        buttonPanel.setBackground(new Color(244, 246, 249));

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(COLOR_PRIMARIO);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(110, 32));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> autenticar());

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.setBackground(COLOR_ROJO);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(110, 32));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.addActionListener(e -> System.exit(0));

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);
    }

    private JButton crearEnlace(String texto, Runnable accion) {
        JButton enlace = new JButton("<html><u>" + texto + "</u></html>");
        enlace.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        enlace.setForeground(COLOR_PRIMARIO);
        enlace.setBorderPainted(false);
        enlace.setContentAreaFilled(false);
        enlace.setFocusPainted(false);
        enlace.setCursor(new Cursor(Cursor.HAND_CURSOR));
        enlace.addActionListener(e -> accion.run());
        return enlace;
    }

    private void autenticar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese usuario y contraseña.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Se consulta MongoDB: la contraseña guardada se descifra y se compara
        UiTask.run(this,
                () -> userController.login(user, pass),
                usuarioRegistrado -> {
                    new FrmMenu(usuarioRegistrado).setVisible(true);
                    this.dispose();
                },
                ex -> {
                    if (ex instanceof IllegalArgumentException) {
                        JOptionPane.showMessageDialog(this,
                                ex.getMessage(),
                                "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                        txtPassword.setText("");
                        txtPassword.requestFocus();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "No se pudo conectar con la base de datos:\n"
                                + ex.getMessage(),
                                "Error de conexion", JOptionPane.ERROR_MESSAGE);
                    }
                },
                btnLogin, btnCancel);
    }
}
