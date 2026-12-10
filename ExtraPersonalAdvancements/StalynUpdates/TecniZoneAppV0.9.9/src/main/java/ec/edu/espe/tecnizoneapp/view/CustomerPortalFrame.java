package ec.edu.espe.tecnizoneapp.view;

import ec.edu.espe.tecnizoneapp.utils.AppConstants;

import javax.swing.JFrame;

/**
 * PB-08: public window where customers check the status of their device
 * with the order number only. It does not require login and is read-only.
 *
 * @author CodeX3Team, @ESPE
 */
public class CustomerPortalFrame extends JFrame {

    private static final int WIDTH = 1050;
    private static final int HEIGHT = 640;

    public CustomerPortalFrame() {

        setTitle("Consulta de estado de su equipo - " + AppConstants.COMPANY_NAME);
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new CustomerPortalPanel(true));
    }
}
