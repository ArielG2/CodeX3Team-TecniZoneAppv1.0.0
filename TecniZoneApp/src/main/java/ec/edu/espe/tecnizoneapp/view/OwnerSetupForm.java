package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.UiTask;
import java.awt.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * One-time setup window displayed on first launch when no owner account exists
 * in MongoDB. Creates the sole owner account for David Oquendo.
 *
 * @author CodeX3Team, @ESPE
 */
public class OwnerSetupForm extends JFrame {

    private final MongoUserController userController = new MongoUserController();

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirm;
    private JTextField txtRecovery;
    private JButton btnCreate;
    private JButton btnExit;

    public OwnerSetupForm() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Configuracion Inicial del Propietario - " + AppConstants.APP_NAME);
        setSize(480, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 16));
        headerPanel.setBackground(AppConstants.COLOR_PRIMARY);
        headerPanel.setPreferredSize(new Dimension(480, 75));

        JLabel lblLogo = new JLabel();
        URL imgUrl = getClass().getResource("/images/logo.png");
        if (imgUrl != null) {
            ImageIcon raw = new ImageIcon(imgUrl);
            Image scaled = raw.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(scaled));
        }

        JLabel lblHeader = new JLabel("CONFIGURAR PROPIETARIO");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeader.setForeground(Color.WHITE);

        headerPanel.add(lblLogo);
        headerPanel.add(lblHeader);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(18, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblInfo = new JLabel(
                "<html><b>Propietario unico:</b> " + AppConstants.OWNER_FULL_NAME
                + "<br>Crea las credenciales de acceso inicial. Esta pantalla solo aparece una vez.</html>");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblInfo.setForeground(AppConstants.COLOR_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(lblInfo, gbc);

        txtUsername = new JTextField("david.oquendo", 16);
        txtPassword = new JPasswordField(16);
        txtConfirm = new JPasswordField(16);
        txtRecovery = new JTextField(16);

        addRow(formPanel, gbc, 1, "Usuario :", txtUsername);
        addRow(formPanel, gbc, 2, "Contrasena :", txtPassword);
        addRow(formPanel, gbc, 3, "Confirmar :", txtConfirm);
        addRow(formPanel, gbc, 4, "Palabra recuperacion :", txtRecovery);

        JLabel lblHint = new JLabel(
                "<html>Contrasena: 4 a 32 caracteres sin espacios (se guarda con hash PBKDF2).<br>"
                + "Guarda tu palabra de recuperacion en un lugar seguro.</html>");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(lblHint, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 14));
        buttonPanel.setBackground(AppConstants.COLOR_BACKGROUND);

        btnCreate = new JButton("Crear propietario");
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCreate.setBackground(AppConstants.COLOR_PRIMARY);
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFocusPainted(false);
        btnCreate.setPreferredSize(new Dimension(160, 34));
        btnCreate.addActionListener(e -> registerOwner());

        btnExit = new JButton("Salir");
        btnExit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExit.setBackground(AppConstants.COLOR_ACCENT_RED);
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        btnExit.setPreferredSize(new Dimension(110, 34));
        btnExit.addActionListener(e -> System.exit(0));

        buttonPanel.add(btnCreate);
        buttonPanel.add(btnExit);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnCreate);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AppConstants.COLOR_PRIMARY);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(190, 30));

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(field, gbc);
    }

    private void registerOwner() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String confirm = new String(txtConfirm.getPassword());
        String recovery = txtRecovery.getText().trim();

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this,
                    "Las contrasenas no coinciden.",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            txtConfirm.setText("");
            txtConfirm.requestFocus();
            return;
        }

        UiTask.run(this,
                () -> {
                    userController.registerOwner(user, pass, recovery);
                    return user;
                },
                createdUser -> {
                    JOptionPane.showMessageDialog(this,
                            "Cuenta del propietario (" + AppConstants.OWNER_FULL_NAME
                            + ") creada correctamente.\nAhora puedes iniciar sesion.",
                            "Configuracion completada", JOptionPane.INFORMATION_MESSAGE);
                    new FrmLogin().setVisible(true);
                    dispose();
                },
                ex -> JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE),
                btnCreate, btnExit);
    }
}
