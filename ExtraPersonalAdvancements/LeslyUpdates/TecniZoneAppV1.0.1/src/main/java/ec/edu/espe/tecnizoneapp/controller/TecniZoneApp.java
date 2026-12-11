package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.view.FrmSplash;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class TecniZoneApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            new FrmSplash().setVisible(true);
        });
    }
}
