package ec.edu.espe.tecnizoneapp.view.components;

import java.awt.CardLayout;
import java.awt.Component;
import javax.swing.JPanel;

/**
 * Shows one page at a time. Replaces the old tabbed pane: the pages are
 * now chosen from the {@link SidebarMenu} instead of from tabs.
 *
 * @author CodeX3Team, @ESPE
 */
public class PageSwitcher extends JPanel {

    private final CardLayout cards = new CardLayout();
    private int pageCount = 0;

    public PageSwitcher() {
        setLayout(cards);
    }

    /** Adds a page and returns its index. */
    public int addPage(Component page) {
        add(page, String.valueOf(pageCount));
        return pageCount++;
    }

    public void showPage(int index) {
        if (index < 0 || index >= pageCount) {
            throw new IllegalArgumentException("Página inexistente: " + index);
        }
        cards.show(this, String.valueOf(index));
    }
}
