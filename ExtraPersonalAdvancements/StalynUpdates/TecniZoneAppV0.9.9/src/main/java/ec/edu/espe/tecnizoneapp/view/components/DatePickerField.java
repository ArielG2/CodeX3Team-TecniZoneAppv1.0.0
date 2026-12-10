package ec.edu.espe.tecnizoneapp.view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * PB-03: read-only date field with a button that opens a visual monthly
 * calendar. Days before the minimum date cannot be selected.
 *
 * @author CodeX3Team, @ESPE
 */
public class DatePickerField extends JPanel {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale SPANISH = Locale.forLanguageTag("es-EC");
    private static final Color HEADER_COLOR = new Color(27, 54, 93);
    private static final Color TODAY_COLOR = new Color(74, 141, 183);
    private static final int DAYS_PER_WEEK = 7;
    private static final int CALENDAR_ROWS = 6;

    private final JTextField txtDate = new JTextField();
    private final JButton btnOpen = new JButton("Calendario");

    private LocalDate selectedDate;
    private LocalDate minimumDate = LocalDate.now();

    public DatePickerField() {

        super(new BorderLayout(4, 0));

        setOpaque(false);

        txtDate.setEditable(false);
        txtDate.setBackground(Color.WHITE);

        btnOpen.setFocusPainted(false);
        btnOpen.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnOpen.addActionListener(e -> openCalendar());

        add(txtDate, BorderLayout.CENTER);
        add(btnOpen, BorderLayout.EAST);
    }

    public LocalDate getDate() {

        return selectedDate;
    }

    public void setDate(LocalDate date) {

        selectedDate = date;
        txtDate.setText(date == null ? "" : DISPLAY_FORMAT.format(date));
    }

    public void setMinimumDate(LocalDate date) {

        minimumDate = date;
    }

    public void clear() {

        setDate(null);
    }

    @Override
    public void setEnabled(boolean enabled) {

        super.setEnabled(enabled);
        btnOpen.setEnabled(enabled);
    }

    // ==================== CALENDAR POPUP ====================

    private void openCalendar() {

        Window owner = SwingUtilities.getWindowAncestor(this);

        JDialog dialog = new JDialog(
                owner, "Seleccione la fecha", JDialog.ModalityType.APPLICATION_MODAL);

        YearMonth initialMonth = YearMonth.from(
                selectedDate != null ? selectedDate : LocalDate.now());

        dialog.setContentPane(new MonthView(initialMonth, dialog));
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void selectDate(LocalDate date, JDialog dialog) {

        setDate(date);
        dialog.dispose();
    }

    /** Grid of the days of one month with previous/next navigation. */
    private class MonthView extends JPanel {

        private final JDialog dialog;
        private final JLabel lblMonth = new JLabel("", SwingConstants.CENTER);
        private final JPanel daysGrid =
                new JPanel(new GridLayout(CALENDAR_ROWS + 1, DAYS_PER_WEEK, 2, 2));

        private YearMonth month;

        MonthView(YearMonth month, JDialog dialog) {

            super(new BorderLayout(6, 6));

            this.month = month;
            this.dialog = dialog;

            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            setBackground(Color.WHITE);
            daysGrid.setBackground(Color.WHITE);

            add(createNavigation(), BorderLayout.NORTH);
            add(daysGrid, BorderLayout.CENTER);

            showMonth();
        }

        private JPanel createNavigation() {

            JButton btnPrevious = new JButton("<");
            JButton btnNext = new JButton(">");

            btnPrevious.addActionListener(e -> moveMonth(-1));
            btnNext.addActionListener(e -> moveMonth(1));

            lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblMonth.setForeground(HEADER_COLOR);

            JPanel navigation = new JPanel(new BorderLayout());
            navigation.setOpaque(false);
            navigation.add(btnPrevious, BorderLayout.WEST);
            navigation.add(lblMonth, BorderLayout.CENTER);
            navigation.add(btnNext, BorderLayout.EAST);

            return navigation;
        }

        private void moveMonth(int months) {

            month = month.plusMonths(months);
            showMonth();
        }

        private void showMonth() {

            lblMonth.setText(capitalize(month.getMonth()
                    .getDisplayName(TextStyle.FULL, SPANISH))
                    + " " + month.getYear());

            daysGrid.removeAll();

            addWeekdayHeaders();
            addDayButtons();

            daysGrid.revalidate();
            daysGrid.repaint();
        }

        private void addWeekdayHeaders() {

            for (DayOfWeek day : DayOfWeek.values()) {

                JLabel header = new JLabel(
                        day.getDisplayName(TextStyle.SHORT, SPANISH),
                        SwingConstants.CENTER);

                header.setFont(new Font("Segoe UI", Font.BOLD, 11));
                header.setForeground(HEADER_COLOR);

                daysGrid.add(header);
            }
        }

        private void addDayButtons() {

            int leadingBlanks = month.atDay(1).getDayOfWeek().getValue() - 1;
            int totalCells = CALENDAR_ROWS * DAYS_PER_WEEK;

            for (int cell = 0; cell < totalCells; cell++) {

                int dayNumber = cell - leadingBlanks + 1;

                daysGrid.add(dayNumber >= 1 && dayNumber <= month.lengthOfMonth()
                        ? createDayButton(month.atDay(dayNumber))
                        : new JLabel());
            }
        }

        private JButton createDayButton(LocalDate date) {

            JButton button = new JButton(String.valueOf(date.getDayOfMonth()));

            button.setMargin(new java.awt.Insets(2, 2, 2, 2));
            button.setPreferredSize(new Dimension(42, 30));
            button.setFocusPainted(false);
            button.setEnabled(minimumDate == null || !date.isBefore(minimumDate));

            if (date.equals(selectedDate)) {

                button.setBackground(HEADER_COLOR);
                button.setForeground(Color.WHITE);

            } else if (date.equals(LocalDate.now())) {

                button.setForeground(TODAY_COLOR);
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            }

            button.addActionListener(e -> selectDate(date, dialog));

            return button;
        }

        private String capitalize(String text) {

            return text.substring(0, 1).toUpperCase(SPANISH) + text.substring(1);
        }
    }
}
