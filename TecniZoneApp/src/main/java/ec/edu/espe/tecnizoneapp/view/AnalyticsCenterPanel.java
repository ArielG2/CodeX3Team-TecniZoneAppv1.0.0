package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.controller.AnalyticsController;
import ec.edu.espe.tecnizoneapp.controller.AnalyticsController.OrderMarginRow;
import ec.edu.espe.tecnizoneapp.controller.AnalyticsController.PerformanceSummary;
import ec.edu.espe.tecnizoneapp.controller.AnalyticsController.ReplenishmentRow;
import ec.edu.espe.tecnizoneapp.controller.AnalyticsController.TechnicianRankRow;
import ec.edu.espe.tecnizoneapp.utils.AppConstants;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Analytics Center module integrating:
 * 1) Smart Inventory Replenishment (daily consumption, stock days, reorder point,
 *    suggested purchase order in CSV + MongoDB purchaseOrders/suppliers/stockAlerts).
 * 2) Profitability & Performance (order margins, average repair time, late
 *    delivery %, technician ranking, and 3-month moving average revenue forecast).
 *
 * @author CodeX3Team, @ESPE
 */
public class AnalyticsCenterPanel extends JPanel {

    private final AnalyticsController controller = new AnalyticsController();
    private final String activeUser;

    // Tab 1: Replenishment
    private final JComboBox<Integer> cmbPeriodDays = new JComboBox<>(new Integer[]{30, 60, 90});
    private final JSpinner spLeadDays = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));
    private final JSpinner spSafetyDays = new JSpinner(new SpinnerNumberModel(4, 0, 30, 1));
    private final DefaultTableModel replenishmentModel = new DefaultTableModel(
            new String[]{
                "Codigo", "Repuesto", "Proveedor", "Stock", "Consumo Periodo",
                "Consumo/Dia", "Dias Stock", "Punto Reorden", "Pedir", "Costo Est. ($)", "Estado"
            }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private List<ReplenishmentRow> lastReplenishment = new ArrayList<>();

    // Tab 2: Profitability & Performance
    private final JLabel lblKpiRevenue = createKpiValue("$0.00");
    private final JLabel lblKpiMargin = createKpiValue("$0.00");
    private final JLabel lblKpiAvgHours = createKpiValue("0.0 h");
    private final JLabel lblKpiLatePct = createKpiValue("0.0 %");
    private final JLabel lblKpiProjection = createKpiValue("$0.00");
    private final JLabel lblProjectionDetail = new JLabel("Promedio movil de los ultimos 3 meses.");

    private final DefaultTableModel marginsModel = new DefaultTableModel(
            new String[]{
                "Orden", "Cliente", "Tecnico", "Estado",
                "Ingreso ($)", "Repuestos ($)", "Margen ($)", "Margen %", "Horas", "Atrasada"
            }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final DefaultTableModel techRankModel = new DefaultTableModel(
            new String[]{
                "Tecnico", "Ordenes Totales", "Completadas",
                "Horas Promedio", "Ingresos ($)", "Margen Total ($)"
            }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public AnalyticsCenterPanel(String activeUser) {
        this.activeUser = activeUser;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("CENTRO DE ANALISIS INTELIGENTE");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(AppConstants.COLOR_PRIMARY);
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("Reposicion Inteligente de Inventario", buildReplenishmentTab());
        tabs.addTab("Rentabilidad y Rendimiento", buildPerformanceTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildReplenishmentTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.setBackground(AppConstants.COLOR_BACKGROUND);

        controls.add(new JLabel("Ventana historica (dias):"));
        controls.add(cmbPeriodDays);
        controls.add(new JLabel("Tiempo entrega proveedor (dias):"));
        controls.add(spLeadDays);
        controls.add(new JLabel("Stock seguridad (dias):"));
        controls.add(spSafetyDays);

        JButton btnCalc = createButton("Calcular Reposicion", AppConstants.COLOR_PRIMARY);
        btnCalc.addActionListener(e -> loadReplenishment());

        JButton btnPo = createButton("Generar Orden de Compra (CSV + Mongo)", AppConstants.COLOR_SUCCESS);
        btnPo.addActionListener(e -> createPurchaseOrder());

        controls.add(btnCalc);
        controls.add(btnPo);

        JTable table = new JTable(replenishmentModel);
        table.setRowHeight(24);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPerformanceTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBackground(Color.WHITE);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.setBackground(AppConstants.COLOR_BACKGROUND);
        JButton btnRefresh = createButton("Calcular Rentabilidad y Proyeccion", AppConstants.COLOR_PRIMARY);
        btnRefresh.addActionListener(e -> loadPerformance());
        bar.add(btnRefresh);
        bar.add(lblProjectionDetail);
        top.add(bar, BorderLayout.NORTH);

        JPanel kpis = new JPanel(new GridLayout(1, 5, 10, 10));
        kpis.setBackground(Color.WHITE);
        kpis.add(createKpiCard("Ingresos Ordenes", lblKpiRevenue));
        kpis.add(createKpiCard("Margen Neto", lblKpiMargin));
        kpis.add(createKpiCard("Tiempo Prom. Rep.", lblKpiAvgHours));
        kpis.add(createKpiCard("% Entregas Atrasadas", lblKpiLatePct));
        kpis.add(createKpiCard("Proyeccion Mes", lblKpiProjection));
        top.add(kpis, BorderLayout.CENTER);

        JTable tblMargins = new JTable(marginsModel);
        tblMargins.setRowHeight(22);
        JTable tblTechs = new JTable(techRankModel);
        tblTechs.setRowHeight(22);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                wrapTable("Margen por Orden de Reparacion", tblMargins),
                wrapTable("Ranking de Tecnicos", tblTechs));
        split.setResizeWeight(0.6);

        panel.add(top, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel wrapTable(String title, JTable table) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(AppConstants.COLOR_PRIMARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(AppConstants.COLOR_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 232)),
                new EmptyBorder(8, 10, 8, 10)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(Color.DARK_GRAY);
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static JLabel createKpiValue(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(AppConstants.COLOR_PRIMARY);
        return lbl;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadReplenishment() {
        try {
            int period = (Integer) cmbPeriodDays.getSelectedItem();
            int lead = (Integer) spLeadDays.getValue();
            int safety = (Integer) spSafetyDays.getValue();

            lastReplenishment = controller.calculateReplenishment(period, lead, safety);
            replenishmentModel.setRowCount(0);
            for (ReplenishmentRow r : lastReplenishment) {
                String daysText = r.daysOfStockLeft >= 999.0
                        ? ">999"
                        : String.format("%.1f", r.daysOfStockLeft);
                replenishmentModel.addRow(new Object[]{
                    r.partCode, r.partName, r.supplier, r.currentStock,
                    r.consumedInPeriod, String.format("%.2f", r.avgDailyConsumption),
                    daysText, r.reorderPoint, r.suggestedOrderQty,
                    String.format("%.2f", r.estimatedOrderCost.doubleValue()),
                    r.alertLevel
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al calcular reposicion: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createPurchaseOrder() {
        if (lastReplenishment.isEmpty()) {
            loadReplenishment();
        }
        try {
            File csv = controller.generatePurchaseOrder(lastReplenishment, activeUser);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(csv);
            }
            JOptionPane.showMessageDialog(this,
                    "Orden de compra registrada en MongoDB (purchaseOrders + suppliers)\n"
                    + "y exportada a CSV en:\n" + csv.getAbsolutePath(),
                    "Orden de compra generada", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Reposicion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadPerformance() {
        try {
            PerformanceSummary s = controller.calculatePerformance();

            lblKpiRevenue.setText(String.format("$%.2f", s.totalRevenue.doubleValue()));
            lblKpiMargin.setText(String.format("$%.2f", s.totalMargin.doubleValue()));
            lblKpiAvgHours.setText(String.format("%.1f h", s.avgRepairHours));
            lblKpiLatePct.setText(String.format("%.1f %%", s.lateDeliveryPercent));
            lblKpiProjection.setText(String.format("$%.2f", s.projectedMonthlyRevenue.doubleValue()));
            lblProjectionDetail.setText("Base promedio movil: " + s.projectionDetail);

            marginsModel.setRowCount(0);
            for (OrderMarginRow r : s.orderMargins) {
                marginsModel.addRow(new Object[]{
                    r.orderNumber, r.clientName, r.technician, r.statusLabel,
                    String.format("%.2f", r.revenue.doubleValue()),
                    String.format("%.2f", r.partsCost.doubleValue()),
                    String.format("%.2f", r.margin.doubleValue()),
                    String.format("%.1f%%", r.marginPercent),
                    String.format("%.1f", r.repairHours),
                    r.delayed ? "SI" : "NO"
                });
            }

            techRankModel.setRowCount(0);
            for (TechnicianRankRow t : s.technicianRanking) {
                techRankModel.addRow(new Object[]{
                    t.technician, t.totalOrders, t.completedOrders,
                    String.format("%.1f h", t.avgRepairHours),
                    String.format("%.2f", t.totalRevenue.doubleValue()),
                    String.format("%.2f", t.totalMargin.doubleValue())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al calcular rendimiento: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
