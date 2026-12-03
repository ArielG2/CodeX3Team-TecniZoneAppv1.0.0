package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoReportController;
import ec.edu.espe.tecnizoneapp.controller.MongoReportController.MonthlySummary;

import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.YearMonth;
import java.time.ZoneId;
import java.math.BigDecimal;
import java.math.RoundingMode;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class PanelReportes extends JPanel {

    private final Color COLOR_PRIMARIO =
            new Color(27, 54, 93);

    private final Color COLOR_SECUNDARIO =
            new Color(74, 141, 183);

    private final Color COLOR_ROJO =
            new Color(200, 55, 45);

    private final Color COLOR_VERDE =
            new Color(0, 130, 70);

    private final Color COLOR_FONDO =
            new Color(244, 246, 249);

    private final MongoReportController controller =
            new MongoReportController();

    private MonthlySummary currentReport;

    private final JComboBox<String> cmbMes =
            new JComboBox<>(new String[]{
                "Enero",
                "Febrero",
                "Marzo",
                "Abril",
                "Mayo",
                "Junio",
                "Julio",
                "Agosto",
                "Septiembre",
                "Octubre",
                "Noviembre",
                "Diciembre"
            });

    private final JSpinner spnAnio =
            new JSpinner(
                    new SpinnerNumberModel(
                            YearMonth.now(
                                    ZoneId.of("America/Guayaquil")
                            ).getYear(),
                            2000,
                            2100,
                            1
                    )
            );

    private final JLabel lblTotal = new JLabel("$0.00");
    private final JLabel lblReparaciones = new JLabel("$0.00");
    private final JLabel lblVentas = new JLabel("$0.00");
    private final JLabel lblPendiente = new JLabel("$0.00");

    private final JLabel lblPeriodo =
            new JLabel("Seleccione un periodo");

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Indicador",
                        "Resultado"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {

            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    public PanelReportes() {

        initComponents();

        cmbMes.setSelectedIndex(
                YearMonth.now(
                        ZoneId.of("America/Guayaquil")
                ).getMonthValue() - 1
        );

        cmbMes.addActionListener(e -> invalidarReporte());

        spnAnio.addChangeListener(e -> invalidarReporte());

        SwingUtilities.invokeLater(this::generarReporte);
    }

    // ==================== INTERFAZ GRAFICA ====================

    private void initComponents() {

        setLayout(new BorderLayout(12, 12));

        setBackground(Color.WHITE);

        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== FILTROS ====================

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));

        topPanel.setBackground(Color.WHITE);

        JLabel titulo = new JLabel(
                "GENERACION DE REPORTES MENSUALES"
        );

        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 16));

        titulo.setForeground(COLOR_PRIMARIO);

        JPanel filtros =
                new JPanel(new FlowLayout(
                        FlowLayout.LEFT, 10, 8));

        filtros.setBackground(Color.WHITE);

        cmbMes.setPreferredSize(new Dimension(130, 28));

        spnAnio.setPreferredSize(new Dimension(80, 28));

        JButton btnGenerar = crearBoton(
                "Generar reporte", COLOR_PRIMARIO);

        JButton btnExportar = crearBoton(
                "Exportar CSV", COLOR_SECUNDARIO);

        JButton btnLimpiar = crearBoton(
                "Limpiar", COLOR_ROJO);

        btnGenerar.addActionListener(e -> generarReporte());

        btnExportar.addActionListener(e -> exportarReporte());

        btnLimpiar.addActionListener(e -> limpiarReporte());

        filtros.add(new JLabel("Mes:"));
        filtros.add(cmbMes);

        filtros.add(new JLabel("Anio:"));
        filtros.add(spnAnio);

        filtros.add(btnGenerar);
        filtros.add(btnExportar);
        filtros.add(btnLimpiar);

        topPanel.add(titulo, BorderLayout.NORTH);
        topPanel.add(filtros, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // ==================== TARJETAS ====================

        JPanel centerPanel =
                new JPanel(new BorderLayout(10, 10));

        centerPanel.setBackground(Color.WHITE);

        JPanel cardsPanel =
                new JPanel(new GridLayout(1, 4, 10, 0));

        cardsPanel.setBackground(Color.WHITE);

        cardsPanel.add(crearTarjeta(
                "TOTAL FACTURADO",
                lblTotal,
                COLOR_VERDE
        ));

        cardsPanel.add(crearTarjeta(
                "REPARACIONES",
                lblReparaciones,
                COLOR_PRIMARIO
        ));

        cardsPanel.add(crearTarjeta(
                "VENTAS DIRECTAS",
                lblVentas,
                COLOR_SECUNDARIO
        ));

        cardsPanel.add(crearTarjeta(
                "PAGOS PENDIENTES",
                lblPendiente,
                COLOR_ROJO
        ));

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        // ==================== TABLA ====================

        JPanel tablePanel =
                new JPanel(new BorderLayout(8, 8));

        tablePanel.setBackground(Color.WHITE);

        tablePanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(210, 215, 222)),
                        new EmptyBorder(10, 10, 10, 10)
                )
        );

        lblPeriodo.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        lblPeriodo.setForeground(COLOR_PRIMARIO);

        tabla.setRowHeight(27);

        tabla.getTableHeader()
                .setBackground(COLOR_PRIMARIO);

        tabla.getTableHeader()
                .setForeground(Color.WHITE);

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        tabla.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(400);

        tabla.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(150);

        tablePanel.add(lblPeriodo, BorderLayout.NORTH);

        tablePanel.add(
                new JScrollPane(tabla),
                BorderLayout.CENTER
        );

        centerPanel.add(tablePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ==================== PIE DE PAGINA ====================

        JLabel lblInfo = new JLabel(
                "Fuente: MongoDB Atlas | invoices y repairOrders"
        );

        lblInfo.setFont(
                new Font("Segoe UI", Font.PLAIN, 11));

        lblInfo.setForeground(COLOR_PRIMARIO);

        add(lblInfo, BorderLayout.SOUTH);
    }

    // ==================== GENERAR REPORTE ====================

    private void generarReporte() {

        invalidarReporte();

        try {

            int mes = cmbMes.getSelectedIndex() + 1;

            int anio = (Integer) spnAnio.getValue();

            MonthlySummary report =
                    controller.generateMonthlyReport(
                            anio, mes);

            model.setRowCount(0);

            for (String[] row :
                    controller.getReportRows(report)) {

                model.addRow(row);
            }

            currentReport = report;

            lblTotal.setText(
                    money(currentReport.totalIncome));

            lblReparaciones.setText(
                    money(currentReport.repairIncome));

            lblVentas.setText(
                    money(currentReport.salesIncome));

            lblPendiente.setText(
                    money(currentReport.pendingIncome));

            lblPeriodo.setText(
                    "RESUMEN MENSUAL - "
                    + cmbMes.getSelectedItem()
                    + " " + anio
            );

        } catch (Exception ex) {

            invalidarReporte();

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo generar el reporte.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage(),
                    "Error de consulta",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==================== EXPORTAR CSV ====================

    private void exportarReporte() {

        if (currentReport == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Primero debe generar un reporte."
            );

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Guardar reporte mensual"
        );

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "Archivo CSV", "csv"
                )
        );

        chooser.setSelectedFile(
                new File(
                        "TecniZoneApp_Reporte_"
                        + currentReport.period
                        + ".csv"
                )
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {

            file = new File(
                    file.getAbsolutePath() + ".csv"
            );
        }

        if (file.exists()) {

            int confirmacion =
                    JOptionPane.showConfirmDialog(
                            this,
                            "El archivo ya existe. Desea reemplazarlo?",
                            "Confirmar reemplazo",
                            JOptionPane.YES_NO_OPTION
                    );

            if (confirmacion != JOptionPane.YES_OPTION) {

                return;
            }
        }

        try (BufferedWriter writer =
                Files.newBufferedWriter(
                        file.toPath(),
                        StandardCharsets.UTF_8)) {

            writer.write("\uFEFF");

            writer.write("Periodo;Indicador;Resultado");

            writer.newLine();

            for (String[] row :
                    controller.getReportRows(currentReport)) {

                writer.write(
                        currentReport.period
                        + ";"
                        + row[0]
                        + ";"
                        + row[1].replace('.', ',')
                );

                writer.newLine();
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo exportar el reporte.\n"
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage(),
                    "Error de exportacion",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Reporte exportado correctamente.\n"
                + file.getAbsolutePath(),
                "Exportacion exitosa",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==================== LIMPIAR ====================

    private void invalidarReporte() {

        currentReport = null;

        model.setRowCount(0);

        lblTotal.setText("$0.00");
        lblReparaciones.setText("$0.00");
        lblVentas.setText("$0.00");
        lblPendiente.setText("$0.00");

        lblPeriodo.setText(
                "Genere un reporte para el periodo seleccionado"
        );
    }

    private void limpiarReporte() {

        YearMonth now = YearMonth.now(
                ZoneId.of("America/Guayaquil"));

        cmbMes.setSelectedIndex(
                now.getMonthValue() - 1);

        spnAnio.setValue(now.getYear());

        invalidarReporte();
    }

    // ==================== COMPONENTES ====================

    private JPanel crearTarjeta(
            String titulo,
            JLabel valor,
            Color color) {

        JPanel card =
                new JPanel(new BorderLayout(5, 5));

        card.setBackground(COLOR_FONDO);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(color, 1, true),
                        new EmptyBorder(12, 12, 12, 12)
                )
        );

        JLabel label = new JLabel(titulo);

        label.setFont(
                new Font("Segoe UI", Font.BOLD, 11));

        label.setForeground(COLOR_PRIMARIO);

        valor.setFont(
                new Font("Segoe UI", Font.BOLD, 23));

        valor.setForeground(color);

        card.add(label, BorderLayout.NORTH);
        card.add(valor, BorderLayout.CENTER);

        return card;
    }

    private JButton crearBoton(
            String texto, Color color) {

        JButton boton = new JButton(texto);

        boton.setBackground(color);

        boton.setForeground(Color.WHITE);

        boton.setFocusPainted(false);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    private String money(BigDecimal amount) {

        return "$" + amount.setScale(
                2, RoundingMode.HALF_UP
        ).toPlainString();
    }
}
