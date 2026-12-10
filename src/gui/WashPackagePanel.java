package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import gui.components.Forms;
import gui.components.PackageImages;
import gui.components.PagePanel;
import gui.components.RoundedButton;
import gui.components.Tables;
import model.WashPackage;
import service.WashPackageService;

/** The wash packages with their price and expected duration. Admin only. */
public class WashPackagePanel extends PagePanel {

    private final WashPackageService packageService = new WashPackageService();

    private final DefaultTableModel model = Tables.model("Photo", "ID", "Package", "Description",
            "Price (EGP)", "Duration (min)");
    private final JTable table = new JTable(model);
    private final List<WashPackage> rows = new ArrayList<>();
    private final RoundedButton editButton = RoundedButton.secondary("Edit");
    private final RoundedButton deleteButton = RoundedButton.danger("Delete");

    public WashPackagePanel() {
        super("Wash packages", "The services the wash sells, with their price and expected duration");
        body().add(buildToolbar(), BorderLayout.NORTH);

        JPanel card = Theme.whiteCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(Theme.muted("  A package that is used in a booking cannot be deleted."), BorderLayout.SOUTH);
        body().add(card, BorderLayout.CENTER);

        Theme.styleTable(table);
        Tables.zebra(table);
        Tables.widths(table, 104, 60, 180, 320, 105, 120);
        table.setRowHeight(64);
        table.getColumnModel().getColumn(0).setCellRenderer(new Tables.IconCell());
        table.getColumnModel().getColumn(4).setCellRenderer(Theme.moneyCell());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() >= 0;
                editButton.setEnabled(selected);
                deleteButton.setEnabled(selected);
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openForm(selected());
                }
            }
        });
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        RoundedButton addButton = RoundedButton.primary("New package");
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> openForm(selected()));
        deleteButton.addActionListener(e -> deletePackage());
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        return toolbar;
    }

    @Override
    public void refresh() {
        rows.clear();
        rows.addAll(packageService.getAllPackages());
        model.setRowCount(0);
        for (WashPackage pkg : rows) {
            model.addRow(new Object[]{PackageImages.of(pkg.getId(), 88, 48), pkg.getId(), pkg.getName(),
                pkg.getDescription(), pkg.getPrice(), pkg.getDurationMinutes()});
        }
    }

    private WashPackage selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    private void openForm(WashPackage existing) {
        JTextField name = Theme.field(existing == null ? "" : existing.getName());
        JTextField description = Theme.field(existing == null ? "" : existing.getDescription());
        JTextField price = Theme.field(existing == null ? "" : String.valueOf(existing.getPrice()));
        JTextField duration = Theme.field(existing == null ? "" : String.valueOf(existing.getDurationMinutes()));

        JPanel form = Forms.panel();
        Forms.row(form, "Package name", name);
        Forms.row(form, "Description", description);
        Forms.row(form, "Price (EGP)", price);
        Forms.row(form, "Duration (minutes)", duration);

        String title = existing == null ? "New package" : "Edit package " + existing.getId();
        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            WashPackage pkg = new WashPackage();
            pkg.setId(existing == null ? packageService.nextPackageId() : existing.getId());
            pkg.setName(name.getText().trim());
            pkg.setDescription(description.getText().trim());
            pkg.setPrice(parseNumber(price.getText(), "The price"));
            pkg.setDurationMinutes((int) parseNumber(duration.getText(), "The duration"));
            if (existing == null) {
                packageService.addPackage(pkg);
            } else {
                packageService.updatePackage(pkg);
            }
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private double parseNumber(String text, String what) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a number.");
        }
    }

    private void deletePackage() {
        WashPackage pkg = selected();
        if (pkg == null) {
            Theme.error(this, "Pick a package from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Delete the package " + pkg.getName() + "?")) {
            return;
        }
        try {
            packageService.deletePackage(pkg.getId());
            refresh();
        } catch (RuntimeException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
