package ec.edu.espe.tecnizoneapp.view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Collapsible side menu: a title bar with a hamburger button, plain items
 * and groups that unfold to show sub items.
 *
 * @author CodeX3Team, @ESPE
 */
public class SidebarMenu extends JPanel {

    private static final Color NAVY = new Color(27, 54, 93);
    private static final Color NAVY_HOVER = new Color(40, 76, 125);
    private static final Color NAVY_DEEP = new Color(15, 32, 58);
    private static final Color RED = new Color(200, 55, 45);
    private static final Color DIVIDER = new Color(255, 255, 255, 45);

    private static final int EXPANDED_WIDTH = 240;
    private static final int COLLAPSED_WIDTH = 56;
    private static final int ROW_HEIGHT = 42;
    private static final int ANIMATION_STEP = 28;
    private static final int SCROLLBAR_WIDTH = 8;

    private final IntConsumer onPageSelected;
    private final JPanel body = new JPanel();
    private final JPanel footer = new JPanel();
    private final JScrollPane scroll;
    private final Map<Integer, Row> rowsByPage = new HashMap<>();
    private final Map<Integer, Group> groupsByPage = new HashMap<>();

    private Row activeRow;
    private boolean collapsed = false;
    private int currentWidth = EXPANDED_WIDTH;

    public SidebarMenu(String title, IntConsumer onPageSelected) {
        this.onPageSelected = onPageSelected;

        setLayout(new BorderLayout());
        setBackground(NAVY);
        setPreferredSize(new Dimension(EXPANDED_WIDTH, 0));

        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(NAVY);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(NAVY);

        ScrollBody scrollContent = new ScrollBody();
        scrollContent.setBackground(NAVY);
        scrollContent.add(body, BorderLayout.NORTH);

        // The scroll bar only shows up when the items do not fit.
        scroll = new JScrollPane(scrollContent,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.setOpaque(true);
        scroll.setBackground(NAVY);
        scroll.getViewport().setBackground(NAVY);
        scroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT / 2);
        scroll.getVerticalScrollBar().setBlockIncrement(ROW_HEIGHT * 3);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setOpaque(true);
        scroll.getVerticalScrollBar().setBackground(NAVY);

        add(buildHeader(title), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    // ==================== BUILDING ====================

    public void addItem(String text, int pageIndex) {
        Row row = new Row(text, Kind.ITEM);
        row.onClick(() -> select(pageIndex, true));
        rowsByPage.put(pageIndex, row);
        body.add(row);
    }

    public Group addGroup(String text) {
        Group group = new Group(text);
        body.add(group.headerRow);
        body.add(group.subPanel);
        return group;
    }

    /** Item pinned to the bottom (log out, exit, about). */
    public void addFooterItem(String text, Runnable action) {
        Row row = new Row(text, Kind.ITEM);
        row.onClick(action);
        if (footer.getComponentCount() == 0) {
            footer.add(new Divider());
        }
        footer.add(row);
    }

    /** Marks a page as active, unfolding its group if it has one. */
    public void select(int pageIndex) {
        select(pageIndex, false);
    }

    private void select(int pageIndex, boolean notify) {
        Row row = rowsByPage.get(pageIndex);
        if (row == null) {
            return;
        }
        if (activeRow != null) {
            activeRow.setActive(false);
        }
        activeRow = row;
        row.setActive(true);

        groupsByPage.forEach((page, group) -> group.refreshHighlight(activeRow));
        Group owner = groupsByPage.get(pageIndex);
        if (owner != null) {
            owner.setExpanded(true);
        }
        if (notify) {
            onPageSelected.accept(pageIndex);
        }
    }

    private JPanel buildHeader(String title) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(RED);
        header.setPreferredSize(new Dimension(EXPANDED_WIDTH, 50));
        header.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 8));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTitle.setForeground(Color.WHITE);

        JComponent burger = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                for (int i = -1; i <= 1; i++) {
                    g2.drawLine(cx - 9, cy + i * 6, cx + 9, cy + i * 6);
                }
                g2.dispose();
            }
        };
        burger.setPreferredSize(new Dimension(40, 40));
        burger.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        burger.setToolTipText("Mostrar u ocultar el menú");
        burger.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleCollapsed(lblTitle);
            }
        });

        header.add(lblTitle, BorderLayout.WEST);
        header.add(burger, BorderLayout.EAST);
        return header;
    }

    // ==================== COLLAPSE ANIMATION ====================

    private void toggleCollapsed(JLabel lblTitle) {
        collapsed = !collapsed;
        int target = collapsed ? COLLAPSED_WIDTH : EXPANDED_WIDTH;

        if (collapsed) {
            lblTitle.setVisible(false);
            scroll.setVisible(false);
            body.setVisible(false);
            footer.setVisible(false);
        }

        Timer timer = new Timer(10, null);
        timer.addActionListener(e -> {
            int step = currentWidth < target ? ANIMATION_STEP : -ANIMATION_STEP;
            currentWidth += step;
            boolean done = step > 0 ? currentWidth >= target : currentWidth <= target;
            if (done) {
                currentWidth = target;
                timer.stop();
                if (!collapsed) {
                    lblTitle.setVisible(true);
                    scroll.setVisible(true);
                    body.setVisible(true);
                    footer.setVisible(true);
                }
            }
            setPreferredSize(new Dimension(currentWidth, 0));
            revalidate();
            repaint();
        });
        timer.start();
    }

    // ==================== SCROLL ====================

    /** Content panel that follows the width of the viewport (no horizontal scroll). */
    private static final class ScrollBody extends JPanel implements Scrollable {

        ScrollBody() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return ROW_HEIGHT / 2;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(ROW_HEIGHT, visibleRect.height - ROW_HEIGHT);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            // Fill the viewport when everything fits, scroll when it does not.
            return getParent() instanceof JViewport viewport
                    && viewport.getHeight() > getPreferredSize().height;
        }
    }

    /** Thin scroll bar that matches the navy side menu. */
    private static final class SlimScrollBarUI extends BasicScrollBarUI {

        private static final Color THUMB = new Color(255, 255, 255, 90);
        private static final Color THUMB_HOVER = new Color(255, 255, 255, 150);

        @Override
        protected void configureScrollBarColors() {
            trackColor = NAVY;
            thumbColor = THUMB;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private static JButton zeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(NAVY);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() || isDragging ? THUMB_HOVER : THUMB);
            g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 2,
                    thumbBounds.width - 2, thumbBounds.height - 4, 6, 6);
            g2.dispose();
        }
    }

    // ==================== GROUP ====================

    public final class Group {

        private final Row headerRow;
        private final JPanel subPanel = new JPanel();

        private Group(String text) {
            headerRow = new Row(text, Kind.GROUP);
            subPanel.setLayout(new BoxLayout(subPanel, BoxLayout.Y_AXIS));
            subPanel.setBackground(NAVY_DEEP);
            subPanel.setVisible(false);
            headerRow.onClick(() -> setExpanded(!headerRow.expanded));
        }

        public void addSubItem(String text, int pageIndex) {
            Row row = new Row(text, Kind.SUB);
            row.onClick(() -> select(pageIndex, true));
            rowsByPage.put(pageIndex, row);
            groupsByPage.put(pageIndex, this);
            subPanel.add(row);
        }

        /** Adds an action (not a page navigation) inside a collapsible group. */
        public void addSubAction(String text, Runnable action) {
            Row row = new Row(text, Kind.SUB);
            row.onClick(action);
            subPanel.add(row);
        }

        private void setExpanded(boolean expanded) {
            headerRow.expanded = expanded;
            subPanel.setVisible(expanded);
            refreshHighlight(activeRow);
            SidebarMenu.this.revalidate();
            SidebarMenu.this.repaint();
        }

        private void refreshHighlight(Row active) {
            boolean ownsActive = false;
            for (Component c : subPanel.getComponents()) {
                if (c == active) {
                    ownsActive = true;
                }
            }
            headerRow.setActive(headerRow.expanded || ownsActive);
        }
    }

    // ==================== ROWS ====================

    private enum Kind { ITEM, GROUP, SUB }

    private static final class Row extends JComponent {

        private final String text;
        private final Kind kind;
        private boolean active;
        private boolean hover;
        private boolean expanded;
        private Runnable action = () -> { };

        Row(String text, Kind kind) {
            this.text = text;
            this.kind = kind;
            setPreferredSize(new Dimension(EXPANDED_WIDTH, ROW_HEIGHT));
            setMinimumSize(new Dimension(0, ROW_HEIGHT));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    Row.this.action.run();
                }
            });
        }

        void onClick(Runnable action) {
            this.action = action;
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color background = kind == Kind.SUB ? NAVY_DEEP : NAVY;
            if (active && kind != Kind.SUB) {
                background = RED;
            } else if (hover) {
                background = kind == Kind.SUB ? NAVY : NAVY_HOVER;
            }
            g2.setColor(background);
            g2.fillRect(0, 0, w, h);

            g2.setColor(DIVIDER);
            g2.drawLine(0, h - 1, w, h - 1);

            boolean activeSub = active && kind == Kind.SUB;
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI",
                    activeSub ? Font.BOLD : Font.PLAIN, 14));
            FontMetrics fm = g2.getFontMetrics();
            int textX = kind == Kind.SUB ? 38 : 20;
            g2.drawString(text, textX, (h + fm.getAscent() - fm.getDescent()) / 2);

            if (kind == Kind.GROUP) {
                paintChevron(g2, w - 28, h / 2, expanded);
            } else if (kind == Kind.SUB) {
                int d = activeSub ? 9 : 6;
                g2.setColor(activeSub ? RED : Color.WHITE);
                g2.fillOval(w - 28 - d / 2, h / 2 - d / 2, d, d);
            }
            g2.dispose();
        }

        private static void paintChevron(Graphics2D g2, int cx, int cy, boolean up) {
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            int dy = up ? 3 : -3;
            g2.drawLine(cx - 6, cy + dy, cx, cy - dy);
            g2.drawLine(cx, cy - dy, cx + 6, cy + dy);
        }
    }

    private static final class Divider extends JComponent {
        Divider() {
            setPreferredSize(new Dimension(EXPANDED_WIDTH, 1));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(DIVIDER);
            g.fillRect(0, 0, getWidth(), 1);
        }
    }
}
