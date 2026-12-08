package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.MongoReportController;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import ec.edu.espe.tecnizoneapp.utils.UniversalReportExporter;
import java.awt.*;
import java.io.File;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Unified reporting panel supporting 9 operational reports with one-click
 * export to Excel-friendly UTF-8 BOM CSV and formatted PDF.
 *
 * @author CodeX3Team, @ESPE
 */
public class ReportsPanel extends JPanel {

    private static final String[] REPORT_LABELS = {
        "Resumen Mensual General",
        "Clientes Registrados",
        "Equipos por Marca y Estado",
        "Inventario Valorizado y Bajo Stock",
        "Facturas por Mes y Metodo de Pago",
        "Ordenes por Tecnico",
        "Garantias Registradas",
        "Cuentas Pendientes de Cobro",
        "Ventas Directas"
    };

    private static final String[] REPORT_KEYS = {
        "MONTHLY_SUMMARY",
        "CLIENTS",
        "EQUIPMENTS",
        "INVENTORY",
        "INVOICES_BY_MONTH",
        "ORDERS_BY_TECH",
        "WARRANTIES",
        "PENDING_ACCOUNTS",
        "DIRECT_SALES"
    };

    private final MongoReportController controller = new MongoReportController();

    private final JComboBox<String> cmbReportType = new JComboBox<>(REPORT_LABELS);
    private final JComboBox<String> monthComboBox = new JComboBox<>(new String[]{
        "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"
    });
    private final JTextField yearTextField = new JTextField(String.valueOf(YearMonth.now().getYear()), 4);

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable reportTable = new JTable(model);
    private final JLabel lblStatus = new JLabel("Seleccione un reporte y haga clic en Generar.");

    private MongoReportController.ReportTable currentReport;

    public ReportsPanel() {
        monthComboBox.setSelectedIndex(YearMonth.now().getMonthValue() - 1);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBackground(Color.WHITE);

        JLabel title = new JLabel("CENTRO DE REPORTES (CSV, TXT Y PDF)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(AppConstants.COLOR_PRIMARY);
        top.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        controls.setBackground(AppConstants.COLOR_BACKGROUND);
        controls.setBorder(new EmptyBorder(6, 8, 6, 8));

        controls.add(new JLabel("Tipo:"));
        cmbReportType.setPreferredSize(new Dimension(205, 26));
        controls.add(cmbReportType);

        controls.add(new JLabel("Mes:"));
        monthComboBox.setPreferredSize(new Dimension(52, 26));
        controls.add(monthComboBox);

        controls.add(new JLabel("Anio:"));
        yearTextField.setPreferredSize(new Dimension(56, 26));
        controls.add(yearTextField);

        JButton btnGenerar = createButton("Generar", AppConstants.COLOR_PRIMARY);
        btnGenerar.addActionListener(e -> generateReport());

        JButton btnCsv = createButton("Exportar CSV", AppConstants.COLOR_SUCCESS);
        btnCsv.addActionListener(e -> exportReport(ExportFormat.CSV));

        JButton btnTxt = createButton("Exportar TXT", AppConstants.COLOR_SECONDARY);
        btnTxt.addActionListener(e -> exportReport(ExportFormat.TXT));

        JButton btnPdf = createButton("Exportar PDF", AppConstants.COLOR_ACCENT_RED);
        btnPdf.addActionListener(e -> exportReport(ExportFormat.PDF));

        controls.add(btnGenerar);
        controls.add(btnCsv);
        controls.add(btnTxt);
        controls.add(btnPdf);

        top.add(controls, BorderLayout.CENTER);

        reportTable.setRowHeight(24);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(Color.DARK_GRAY);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setMargin(new Insets(4, 9, 4, 9));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private YearMonth selectedPeriod() {
        int year = Integer.parseInt(yearTextField.getText().trim());
        int month = monthComboBox.getSelectedIndex() + 1;
        return YearMonth.of(year, month);
    }

    private void generateReport() {
        currentReport = null;
        try {
            YearMonth period = selectedPeriod();
            int idx = cmbReportType.getSelectedIndex();
            String key = REPORT_KEYS[Math.max(0, idx)];

            currentReport = controller.buildReport(key, period);
            model.setRowCount(0);
            model.setColumnIdentifiers(currentReport.headers);
            for (String[] row : currentReport.rows) {
                model.addRow(row);
            }
            lblStatus.setText(currentReport.title + " - Registros encontrados: " + currentReport.rows.size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al generar reporte: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private enum ExportFormat {

        CSV(".csv"), TXT(".txt"), PDF(".pdf");

        private final String extension;

        ExportFormat(String extension) {
            this.extension = extension;
        }
    }

    private void exportReport(ExportFormat format) {
        generateReport();
        if (currentReport == null) return;
        try {
            String safeName = currentReport.title.replaceAll("[^A-Za-z0-9_-]", "_");
            File file = new File(AppConstants.getReportsDir(), safeName + format.extension);
            String subtitle = "Propietario: " + AppConstants.OWNER_FULL_NAME;

            switch (format) {
                case CSV -> UniversalReportExporter.exportCsv(
                        file, currentReport.headers, currentReport.rows);
                case TXT -> UniversalReportExporter.exportText(
                        file, currentReport.title, subtitle,
                        currentReport.headers, currentReport.rows);
                case PDF -> UniversalReportExporter.exportPdf(
                        file, currentReport.title, subtitle,
                        currentReport.headers, currentReport.rows);
            }

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
            JOptionPane.showMessageDialog(this,
                    "Reporte exportado correctamente en:\n" + file.getAbsolutePath(),
                    "Exportacion exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo exportar el reporte: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}