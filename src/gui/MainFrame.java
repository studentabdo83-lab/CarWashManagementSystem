package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

import gui.components.Refreshable;
import model.User;
import service.AuthService;

/**
 * The main window. The pages an account may open are chosen from its role:
 * an admin gets the management pages and the reports, an employee gets only the
 * daily work. The service layer checks the role again, so this menu is not the
 * only protection.
 */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private Sidebar sidebar;

    public MainFrame() {
        User user = AuthService.getCurrentUser();
        setTitle("SparkleWash - Car Wash Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        content.setBackground(Theme.BG);

        sidebar = new Sidebar(user, new Sidebar.Listener() {
            @Override
            public void navigate(String key) {
                show(key);
            }

            @Override
            public void logout() {
                logOut();
            }
        });

        addPage("dashboard", "Dashboard", new DashboardPanel());
        addPage("bookings", "Bookings", new BookingPanel());
        addPage("customers", "Customers", new CustomerPanel());
        addPage("vehicles", "Vehicles", new VehiclePanel());
        addPage("payments", "Payments", new PaymentPanel());
        if (AuthService.hasRole(model.Role.ADMIN)) {
            addPage("packages", "Packages", new WashPackagePanel());
            addPage("employees", "Employees", new EmployeePanel());
            addPage("users", "Users", new UserPanel());
            addPage("reports", "Reports", new ReportPanel());
        }
        addPage("profile", "Profile", new ProfilePanel());

        add(sidebar, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        show("dashboard");
    }

    private void addPage(String key, String label, JComponent page) {
        pages.put(key, page);
        content.add(page, key);
        sidebar.addItem(key, label);
    }

    private void show(String key) {
        cards.show(content, key);
        sidebar.setActive(key);
        JComponent page = pages.get(key);
        if (page instanceof Refreshable) {
            ((Refreshable) page).refresh();
        }
    }

    private void logOut() {
        AuthService.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
