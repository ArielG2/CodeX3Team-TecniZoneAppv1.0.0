package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.UiTask;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Modal dialog allowing the owner to change their password securely in MongoDB.
 *
 * @author CodeX3Team, @ESPE
 */
public class ChangePasswordDialog extends JDialog {

    private final String username;
    private final MongoUserController userController = new MongoUserController();

    private final JPasswordField txtCurrent = new JPasswordField(16);
    private final JPasswordField txtNew = new JPasswordField(16);
    private final JPasswordField txtConfirm = new JPasswordField(16);
    private final JButton btnSave = new JButton("Actualizar");
    private final JButton btnCancel = new JButton("Cancelar");

    public ChangePasswordDialog(JFrame parent, String username) {
        super(parent, "Cambiar contrasena - " + AppConstants.OWNER_FULL_NAME, true);
        this.username = username;
        initComponents();
    }

    private void initComponents() {
        setSize(420, 290);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Contrasena actual :", txtCurrent);
        addRow(form, gbc, 1, "Nueva contrasena :", txtNew);
        addRow(form, gbc, 2, "Confirmar nueva :", txtConfirm);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        footer.setBackground(AppConstants.COLOR_BACKGROUND);

        btnSave.setBackground(AppConstants.COLOR_PRIMARY);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(e -> updatePassword());

        btnCancel.setBackground(Color.GRAY);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());

        footer.add(btnSave);
        footer.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnSave);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JPasswordField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AppConstants.COLOR_PRIMARY);
        field.setPreferredSize(new Dimension(180, 28));

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.45;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.55;
        panel.add(field, gbc);
    }

    private void updatePassword() {
        String current = new String(txtCurrent.getPassword());
        String next = new String(txtNew.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (!next.equals(confirm)) {
            JOptionPane.showMessageDialog(this,
                    "La nueva contrasena y su confirmacion no coinciden.",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UiTask.run(this,
                () -> {
                    userController.changePassword(username, current, next);
                    return Boolean.TRUE;
                },
                ok -> {
                    JOptionPane.showMessageDialog(this,
                            "Contrasena actualizada correctamente en MongoDB.",
                            "Listo", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                },
                ex -> JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE),
                btnSave, btnCancel);
    }
}
