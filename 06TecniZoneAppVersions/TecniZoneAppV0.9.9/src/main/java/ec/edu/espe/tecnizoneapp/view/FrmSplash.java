package ec.edu.espe.tecnizoneapp.view;

import java.awt.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FrmSplash extends JFrame {

    private final Color COLOR_PRIMARIO = new Color(27, 54, 93);
    private final Color COLOR_ACENTO = new Color(200, 55, 45);
    private final Color COLOR_FONDO = new Color(244, 246, 249);

    public FrmSplash() {
        initComponents();
    }

    private void initComponents() {
        setTitle("TecniZoneApp - Tecnizone");
        setSize(480, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(COLOR_FONDO);
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // Encabezado superior izquierdo (como en el diseño de referencia)
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(COLOR_FONDO);

        JLabel lblTitle = new JLabel("TecniZoneApp - Tecnizone");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_PRIMARIO);

        JLabel lblVersion = new JLabel("Versión 0.9.9");
        lblVersion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblVersion.setForeground(new Color(74, 141, 183));

        topPanel.add(lblTitle);
        topPanel.add(Box.createVerticalStrut(5));
        topPanel.add(lblVersion);

        // Centro: Logo + Copyright + Equipo
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(COLOR_FONDO);

        JLabel lblLogo = new JLabel();
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        URL imgUrl = getClass().getResource("/images/logo.png");
        if (imgUrl != null) {
            ImageIcon raw = new ImageIcon(imgUrl);
            Image scaled = raw.getImage().getScaledInstance(95, 95, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(scaled));
        } else {
            lblLogo.setText("🔧💻");
            lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        }

        JLabel lblCopyright = new JLabel("(C) 2026");
        lblCopyright.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCopyright.setForeground(Color.DARK_GRAY);
        lblCopyright.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTeam = new JLabel("CodeX3Team");
        lblTeam.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTeam.setForeground(COLOR_PRIMARIO);
        lblTeam.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(lblLogo);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(lblCopyright);
        centerPanel.add(Box.createVerticalStrut(3));
        centerPanel.add(lblTeam);
        centerPanel.add(Box.createVerticalGlue());

        // Botón Continuar inferior
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(COLOR_FONDO);

        JButton btnContinuar = new JButton("Continuar");
        btnContinuar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnContinuar.setBackground(COLOR_PRIMARIO);
        btnContinuar.setForeground(Color.WHITE);
        btnContinuar.setFocusPainted(false);
        btnContinuar.setPreferredSize(new Dimension(130, 34));
        btnContinuar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnContinuar.addActionListener(e -> {
            new FrmLogin().setVisible(true);
            this.dispose();
        });

        bottomPanel.add(btnContinuar);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        getRootPane().setDefaultButton(btnContinuar);
    }
}