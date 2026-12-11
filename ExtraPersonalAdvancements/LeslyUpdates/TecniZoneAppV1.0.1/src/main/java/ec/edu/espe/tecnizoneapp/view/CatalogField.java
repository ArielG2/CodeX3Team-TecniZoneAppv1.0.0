package ec.edu.espe.tecnizoneapp.view;

import java.util.List;
import javax.swing.JComboBox;

/**
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class CatalogField extends JComboBox<String> {

    public CatalogField() {
        setEditable(true);
    }

    public void loadValues(List<String> values) {
        String current = getText();
        removeAllItems();
        addItem("");
        for (String value : values) {
            addItem(value);
        }
        setText(current);
    }

    public String getText() {
        Object value = getEditor().getItem();
        return value == null ? "" : value.toString();
    }

    public void setText(String value) {
        setSelectedItem(value == null ? "" : value);
    }
}
