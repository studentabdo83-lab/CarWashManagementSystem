import javax.swing.SwingUtilities;

import gui.LoginFrame;
import gui.Theme;
import service.DemoDataService;

/**
 * Entry point of the Car Wash Management System.
 *
 * The first time the program runs, the demo week is written into the data folder
 * so the dashboard and the reports are never empty. After that the files are
 * only changed by the program itself.
 */
public class Main {

    public static void main(String[] args) {
        DemoDataService.seedIfEmpty();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Theme.install();
                new LoginFrame().setVisible(true);
            }
        });
    }
}
