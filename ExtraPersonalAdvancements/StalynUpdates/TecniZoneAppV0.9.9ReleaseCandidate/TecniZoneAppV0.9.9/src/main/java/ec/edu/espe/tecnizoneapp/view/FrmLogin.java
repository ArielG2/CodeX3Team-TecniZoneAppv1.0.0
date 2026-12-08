package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.UiTask;
import java.awt.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Owner-only login form (David Oquendo). Public registration has been removed.
 *
 * @author CodeX3Team, @ESPE
 */
public class FrmLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;
    private final MongoUserController userController = new MongoUserController();

    public FrmLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Acceso Propietario - " + AppConstants.APP_NAME);
        setSize(430, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 16));
        headerPanel.setBackground(AppConstants.COLOR_PRIMARY);
        headerPanel.setPreferredSize(new Dimension(430, 75));

        JLabel lblMiniLogo = new JLabel();
        URL imgUrl = getClass().getResource("/images/logo.png");
        if (imgUrl != null) {
            ImageIcon raw = new ImageIcon(imgUrl);
            Image scaled = raw.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            lblMiniLogo.setIcon(new ImageIcon(scaled));
        }

        JLabel lblHeader = new JLabel("ACCESO PROPIETARIO");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblHeader.setForeground(Color.WHITE);

        headerPanel.add(lblMiniLogo);
        headerPanel.add(lblHeader);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(18, 35, 10, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 8, 9, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblOwner = new JLabel("Propietario autorizado: " + AppConstants.OWNER_FULL_NAME);
        lblOwner.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblOwner.setForeground(AppConstants.COLOR_SECONDARY);
        lblOwner.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(lblOwner, gbc);

        JLabel lblUser = new JLabel("Usuario       :");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(AppConstants.COLOR_PRIMARY);

        txtUsuario = new JTextField(16);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsuario.setPreferredSize(new Dimension(200, 30));

        JLabel lblPass = new JLabel("Contrasena :");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(AppConstants.COLOR_PRIMARY);

        txtPassword = new JPasswordField(16);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(200, 30));

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(lblUser, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        formPanel.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        formPanel.add(lblPass, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.7;
        formPanel.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 1;
        gbc.insets = new Insets(4, 8, 2, 8);
        formPanel.add(crearEnlace("Olvidaste tu contrasena? Recuperar acceso",
                () -> {
                    new AccountRecoveryFrame().setVisible(true);
                    this.dispose();
                }), gbc);

        gbc.gridy = 4;
        formPanel.add(crearEnlace("Cliente? Consultar el estado de mi equipo",
                () -> new CustomerPortalFrame().setVisible(true)), gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 14));
        buttonPanel.setBackground(AppConstants.COLOR_BACKGROUND);

        btnLogin = new JButton("Ingresar");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(AppConstants.COLOR_PRIMARY);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(115, 32));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> autenticar());

        btnCancel = new JButton("Salir");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.setBackground(AppConstants.COLOR_ACCENT_RED);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(115, 32));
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
        enlace.setForeground(AppConstants.COLOR_PRIMARY);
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
                    "Ingrese usuario y contrasena.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }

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
