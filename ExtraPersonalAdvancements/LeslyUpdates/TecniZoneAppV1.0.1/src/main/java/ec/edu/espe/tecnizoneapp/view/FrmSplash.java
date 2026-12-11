package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.utils.MongoMigrationController;
import ec.edu.espe.tecnizoneapp.utils.MongoUserController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import java.awt.*;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Welcome screen with a loading bar that fills in 5 seconds while running
 * MongoDB collection/status migration in the background, then opens either
 * {@link OwnerSetupForm} (first run) or {@link FrmLogin}.
 *
 * @author CodeX3Team, @ESPE
 */
public class FrmSplash extends JFrame {

    private static final int SPLASH_DELAY_MS = 5000;
    private static final int TICK_MS = 40;

    private static final String[] STAGES = {
        "Iniciando aplicacion...",
        "Verificando colecciones y migracion en MongoDB...",
        "Preparando modulos de gestion y analisis...",
        "Cargando recursos...",
        "Listo!"
    };

    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel lblStage = new JLabel(STAGES[0]);
    private final AtomicBoolean ownerExists = new AtomicBoolean(true);
    private final AtomicBoolean initializationFinished = new AtomicBoolean(false);
    private volatile Exception initializationError;

    private Timer splashTimer;
    private long startNanos;

    public FrmSplash() {
        initComponents();
        startBackgroundInit();
        startLoading();
    }

    private void startBackgroundInit() {
        Thread initThread = new Thread(() -> {
            try {
                MongoMigrationController.runIfNeeded();
                MongoUserController userController = new MongoUserController();
                ownerExists.set(userController.hasOwner());
            } catch (Exception ex) {
                initializationError = ex;
            } finally {
                initializationFinished.set(true);
            }
        }, "TecniZone-Init");
        initThread.setDaemon(true);
        initThread.start();
    }

    private void initComponents() {
        setTitle(AppConstants.APP_NAME + " - Tecnizone");
        setSize(480, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(AppConstants.COLOR_BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(AppConstants.COLOR_BACKGROUND);

        JLabel lblTitle = new JLabel(AppConstants.APP_NAME + " - Tecnizone");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(AppConstants.COLOR_PRIMARY);

        JLabel lblVersion = new JLabel("Version " + AppConstants.APP_VERSION);
        lblVersion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblVersion.setForeground(AppConstants.COLOR_SECONDARY);

        topPanel.add(lblTitle);
        topPanel.add(Box.createVerticalStrut(5));
        topPanel.add(lblVersion);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(AppConstants.COLOR_BACKGROUND);

        JLabel lblLogo = new JLabel();
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        URL imgUrl = getClass().getResource("/images/logo.png");
        if (imgUrl != null) {
            ImageIcon raw = new ImageIcon(imgUrl);
            Image scaled = raw.getImage().getScaledInstance(95, 95, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(scaled));
        } else {
            lblLogo.setText("[ TECNI-ZONE ]");
            lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
            lblLogo.setForeground(AppConstants.COLOR_PRIMARY);
        }

        JLabel lblCopyright = new JLabel("(C) 2026");
        lblCopyright.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCopyright.setForeground(Color.DARK_GRAY);
        lblCopyright.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTeam = new JLabel("CodeX3Team | Propietario: " + AppConstants.OWNER_FULL_NAME);
        lblTeam.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTeam.setForeground(AppConstants.COLOR_PRIMARY);
        lblTeam.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(lblLogo);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(lblCopyright);
        centerPanel.add(Box.createVerticalStrut(3));
        centerPanel.add(lblTeam);
        centerPanel.add(Box.createVerticalGlue());

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buildLoadingPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel buildLoadingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(AppConstants.COLOR_BACKGROUND);

        progressBar.setStringPainted(true);
        progressBar.setString("0 %");
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        progressBar.setForeground(AppConstants.COLOR_ACCENT_RED);
        progressBar.setBackground(new Color(222, 227, 234));
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setPreferredSize(new Dimension(0, 20));

        lblStage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStage.setForeground(Color.DARK_GRAY);
        lblStage.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(progressBar, BorderLayout.CENTER);
        panel.add(lblStage, BorderLayout.SOUTH);
        return panel;
    }

    private void startLoading() {
        startNanos = System.nanoTime();

        splashTimer = new Timer(TICK_MS, e -> {
            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
            int percent = (int) Math.min(100, elapsedMs * 100 / SPLASH_DELAY_MS);

            progressBar.setValue(percent);
            progressBar.setString(percent + " %");
            lblStage.setText(STAGES[Math.min(STAGES.length - 1,
                    percent * (STAGES.length - 1) / 100)]);

            if (elapsedMs >= SPLASH_DELAY_MS && !initializationFinished.get()) {
                lblStage.setText("Esperando conexion con MongoDB...");
                return;
            }
            if (elapsedMs >= SPLASH_DELAY_MS) {
                splashTimer.stop();
                if (initializationError != null) {
                    JOptionPane.showMessageDialog(this,
                            "No se pudo conectar con MongoDB. Revise la conexion y vuelva a iniciar.",
                            "Error de conexion", JOptionPane.ERROR_MESSAGE);
                    dispose();
                    return;
                }
                if (ownerExists.get()) {
                    new FrmLogin().setVisible(true);
                } else {
                    new OwnerSetupForm().setVisible(true);
                }
                dispose();
            }
        });
        splashTimer.start();
    }

    @Override
    public void dispose() {
        if (splashTimer != null && splashTimer.isRunning()) {
            splashTimer.stop();
        }
        super.dispose();
    }
}
