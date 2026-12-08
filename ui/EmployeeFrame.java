package ui;

import models.AdminStaff;
import models.Department;
import models.Person;
import models.Personnel;
import models.Teacher;
import services.EmployeeManager;
import services.EmployeeOperations;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Main Swing JFrame for the HRIS Employee Management Department.
 *
 * <p>
 * Summary of the 4 OOP Pillars Used in this Class:
 * 1. Inheritance   - {@code EmployeeFrame extends JFrame}; displays {@link Teacher}
 *                    and {@link AdminStaff} subclasses of {@link Personnel} / {@link Person}.
 * 2. Abstraction   - Uses {@link EmployeeOperations} interface and abstract {@link Person}.
 * 3. Encapsulation - Private state and UI components; delegates logic to {@link EmployeeManager}.
 * 4. Polymorphism  - Calls overloaded {@code searchEmployees()} methods and invokes
 *                    overridden {@code person.displayInformation()} at runtime.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class EmployeeFrame extends JFrame {

    // Theme colors
    private static final Color NAVY_HEADER = new Color(30, 58, 95);
    private static final Color BG_LIGHT = new Color(243, 246, 250);
    private static final Color BLUE_ACCENT = new Color(37, 99, 235);
    private static final Color GREEN_ACCENT = new Color(22, 163, 74);
    private static final Color PURPLE_ACCENT = new Color(124, 58, 237);
    private static final Color AMBER_ACCENT = new Color(217, 119, 6);
    private static final Color RED_ACCENT = new Color(220, 38, 38);

    // Abstraction: programmed against the EmployeeOperations interface
    private final EmployeeOperations employeeOps;
    private final EmployeeManager manager;

    private List<Personnel> allEmployees = new ArrayList<>();
    private List<Personnel> displayedEmployees = new ArrayList<>();
    private boolean updatingDropdown = false;

    // Dashboard KPI labels
    private final JLabel lblTotalCount = new JLabel("0");
    private final JLabel lblActiveCount = new JLabel("0");
    private final JLabel lblTeacherCount = new JLabel("0");
    private final JLabel lblAdminCount = new JLabel("0");

    // Search & filter controls
    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cmbDepartment = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[]{"All Status", "Active Only", "Inactive Only"}
    );

    // Table and right-hand profile view
    private final DefaultTableModel tableModel;
    private final JTable employeeTable;
    private final JLabel lblProfileHeader = new JLabel("Select an Employee");
    private final JLabel lblCategoryBadge = new JLabel("OOP Subclass");
    private final JTextArea txtProfileDetails = new JTextArea();
    private final JLabel lblFooterStatus = new JLabel("Ready");

    /**
     * Constructs and initializes the Employee Management JFrame.
     */
    public EmployeeFrame() {
        this.manager = new EmployeeManager();
        this.employeeOps = this.manager;

        setTitle("HRIS - Employee Management System (CSCC20 OOP Final Project)");
        setSize(1140, 680);
        setMinimumSize(new Dimension(940, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_LIGHT);

        String[] columns = {
                "Emp #", "Full Name", "OOP Category", "Position", "Department", "Emp. Status", "Active"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        setupTableAppearance();

        add(buildHeaderBanner(), BorderLayout.NORTH);
        add(buildMainCenter(), BorderLayout.CENTER);
        add(buildBottomActions(), BorderLayout.SOUTH);

        loadAllData("Loaded employee records from SQLite database (hris.db).");
    }

    private JPanel buildHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(NAVY_HEADER);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel titleGroup = new JPanel(new BorderLayout(0, 3));
        titleGroup.setOpaque(false);

        JLabel lblTitle = new JLabel("Employee Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Human Resource Information System  |  Encapsulation - Inheritance - Abstraction - Polymorphism");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(203, 213, 225));

        titleGroup.add(lblTitle, BorderLayout.NORTH);
        titleGroup.add(lblSubtitle, BorderLayout.SOUTH);

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerButtons.setOpaque(false);

        JButton btnManageDepts = createStyledButton("Manage Departments", PURPLE_ACCENT);
        btnManageDepts.addActionListener(e -> openDepartmentDialog());

        JButton btnQuickAdd = createStyledButton("+ Add Employee", GREEN_ACCENT);
        btnQuickAdd.addActionListener(e -> openAddDialog());

        headerButtons.add(btnManageDepts);
        headerButtons.add(btnQuickAdd);

        banner.add(titleGroup, BorderLayout.WEST);
        banner.add(headerButtons, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildMainCenter() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(BG_LIGHT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));

        // Top section: 4 KPI cards + Search/Filter bar
        JPanel topArea = new JPanel(new BorderLayout(0, 10));
        topArea.setOpaque(false);
        topArea.add(buildKpiCards(), BorderLayout.NORTH);
        topArea.add(buildFilterBar(), BorderLayout.SOUTH);

        // Center section: Table on Left, Profile Card on Right
        JScrollPane tableScroll = new JScrollPane(employeeTable);
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(218, 224, 232)));

        JPanel profileCard = buildProfilePanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, profileCard);
        splitPane.setDividerLocation(710);
        splitPane.setResizeWeight(0.66);
        splitPane.setBorder(null);

        wrapper.add(topArea, BorderLayout.NORTH);
        wrapper.add(splitPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildKpiCards() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);

        grid.add(createSummaryCard("Total Personnel", lblTotalCount, BLUE_ACCENT));
        grid.add(createSummaryCard("Active Employees", lblActiveCount, GREEN_ACCENT));
        grid.add(createSummaryCard("Teacher Subclass", lblTeacherCount, PURPLE_ACCENT));
        grid.add(createSummaryCard("AdminStaff Subclass", lblAdminCount, AMBER_ACCENT));
        return grid;
    }

    private JPanel createSummaryCard(String caption, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(224, 228, 235)),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)
                )
        ));

        JLabel lblCaption = new JLabel(caption);
        lblCaption.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCaption.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(new Color(15, 23, 42));

        card.add(lblCaption, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createLineBorder(new Color(224, 228, 235)));

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtSearch.setToolTipText("Type name, employee number, position, or department");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { performSearch(); }
            @Override public void removeUpdate(DocumentEvent e) { performSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { performSearch(); }
        });

        cmbDepartment.addActionListener(e -> {
            if (!updatingDropdown) performSearch();
        });
        cmbStatus.addActionListener(e -> {
            if (!updatingDropdown) performSearch();
        });

        JButton btnReset = new JButton("Reset Filters");
        btnReset.addActionListener(e -> {
            updatingDropdown = true;
            txtSearch.setText("");
            if (cmbDepartment.getItemCount() > 0) cmbDepartment.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            updatingDropdown = false;
            performSearch();
        });

        bar.add(lblSearch);
        bar.add(txtSearch);
        bar.add(new JLabel("Department:"));
        bar.add(cmbDepartment);
        bar.add(new JLabel("Status:"));
        bar.add(cmbStatus);
        bar.add(btnReset);
        return bar;
    }

    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 224, 232)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JPanel topHeader = new JPanel(new BorderLayout(8, 4));
        topHeader.setBackground(Color.WHITE);
        topHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 234, 240)));

        lblProfileHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblProfileHeader.setForeground(NAVY_HEADER);

        lblCategoryBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCategoryBadge.setOpaque(true);
        lblCategoryBadge.setBackground(new Color(226, 232, 240));
        lblCategoryBadge.setForeground(new Color(51, 65, 85));
        lblCategoryBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        badgeWrap.setOpaque(false);
        badgeWrap.add(lblCategoryBadge);

        topHeader.add(lblProfileHeader, BorderLayout.CENTER);
        topHeader.add(badgeWrap, BorderLayout.EAST);

        txtProfileDetails.setEditable(false);
        txtProfileDetails.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtProfileDetails.setMargin(new Insets(8, 6, 8, 6));
        txtProfileDetails.setText("Click any employee row in the table\nto inspect their full HR record.");

        JScrollPane scroll = new JScrollPane(txtProfileDetails);
        scroll.setBorder(null);

        panel.add(topHeader, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomActions() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 224, 230)));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        buttonRow.setOpaque(false);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        JButton btnEdit = createStyledButton("Edit Selected", BLUE_ACCENT);
        btnEdit.addActionListener(e -> openEditDialog());

        JButton btnToggle = new JButton("Toggle Active / Inactive");
        btnToggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnToggle.addActionListener(e -> toggleSelectedActive());

        JButton btnDelete = createStyledButton("Delete Selected", RED_ACCENT);
        btnDelete.addActionListener(e -> deleteSelectedEmployee());

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadAllData("Refreshed employee directory."));

        buttonRow.add(btnEdit);
        buttonRow.add(btnToggle);
        buttonRow.add(btnDelete);
        buttonRow.add(btnRefresh);

        lblFooterStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooterStatus.setForeground(new Color(100, 116, 139));
        lblFooterStatus.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 16));

        bottom.add(buttonRow, BorderLayout.WEST);
        bottom.add(lblFooterStatus, BorderLayout.EAST);
        return bottom;
    }

    private void setupTableAppearance() {
        employeeTable.setRowHeight(28);
        employeeTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setAutoCreateRowSorter(true);
        employeeTable.setShowVerticalLines(false);
        employeeTable.setGridColor(new Color(238, 242, 246));
        employeeTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        employeeTable.getTableHeader().setPreferredSize(new Dimension(0, 32));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col
            ) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                cell.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    cell.setForeground(new Color(15, 23, 42));
                }

                if (col == 6) {
                    cell.setHorizontalAlignment(SwingConstants.CENTER);
                    cell.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    if (!isSelected) {
                        cell.setForeground("Active".equals(value) ? GREEN_ACCENT : RED_ACCENT);
                    }
                } else {
                    cell.setHorizontalAlignment(SwingConstants.LEFT);
                    cell.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                }
                return cell;
            }
        };

        for (int i = 0; i < employeeTable.getColumnCount(); i++) {
            employeeTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        int[] widths = {105, 190, 95, 165, 145, 95, 70};
        for (int i = 0; i < widths.length; i++) {
            employeeTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedProfile();
            }
        });

        employeeTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && employeeTable.getSelectedRow() != -1) {
                    openEditDialog();
                }
            }
        });
    }

    private void loadAllData(String statusMsg) {
        try {
            manager.syncDepartmentsFromPersonnel();
            allEmployees = employeeOps.getAllEmployees();
            populateDepartmentDropdown();
            updateSummaryCounters();
            performSearch();
            lblFooterStatus.setText(statusMsg + "  |  Showing " + displayedEmployees.size() + " of " + allEmployees.size());
            if (!displayedEmployees.isEmpty()) {
                employeeTable.setRowSelectionInterval(0, 0);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateDepartmentDropdown() throws SQLException {
        updatingDropdown = true;
        String currentSelection = (String) cmbDepartment.getSelectedItem();
        cmbDepartment.removeAllItems();
        cmbDepartment.addItem("All Departments");

        for (String dept : manager.getDepartments()) {
            cmbDepartment.addItem(dept);
        }
        if (currentSelection != null) {
            cmbDepartment.setSelectedItem(currentSelection);
        }
        updatingDropdown = false;
    }

    private void updateSummaryCounters() {
        int total = allEmployees.size();
        int active = 0;
        int teachers = 0;
        int adminStaff = 0;

        for (Personnel p : allEmployees) {
            if (p.getIsActive()) active++;
            if (p instanceof Teacher) {
                teachers++;
            } else if (p instanceof AdminStaff) {
                adminStaff++;
            }
        }

        lblTotalCount.setText(String.valueOf(total));
        lblActiveCount.setText(String.valueOf(active));
        lblTeacherCount.setText(String.valueOf(teachers));
        lblAdminCount.setText(String.valueOf(adminStaff));
    }

    private void performSearch() {
        try {
            String keyword = txtSearch.getText();
            String dept = (String) cmbDepartment.getSelectedItem();
            String status = (String) cmbStatus.getSelectedItem();

            // Compile-time Polymorphism: calling overloaded searchEmployees() methods
            if ((dept == null || "All Departments".equals(dept))
                    && (status == null || "All Status".equals(status))) {
                displayedEmployees = employeeOps.searchEmployees(keyword);
            } else {
                displayedEmployees = employeeOps.searchEmployees(keyword, dept, status);
            }

            tableModel.setRowCount(0);
            for (Personnel p : displayedEmployees) {
                tableModel.addRow(new Object[]{
                        p.getEmployeeNumber(),
                        p.getFullName(),
                        manager.getCategoryName(p),
                        p.getPosition(),
                        p.getDepartment(),
                        p.getEmploymentStatus(),
                        p.getIsActive() ? "Active" : "Inactive"
                });
            }
            lblFooterStatus.setText("Showing " + displayedEmployees.size() + " of " + allEmployees.size() + " employees");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }

    private Personnel getSelectedEmployee() {
        int viewRow = employeeTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = employeeTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= displayedEmployees.size()) {
            return null;
        }
        return displayedEmployees.get(modelRow);
    }

    private void displaySelectedProfile() {
        Personnel selected = getSelectedEmployee();
        if (selected == null) {
            return;
        }

        // Runtime Polymorphism: Upcasting subclass (Teacher or AdminStaff) to abstract Person
        Person person = selected;
        person.displayInformation(); // Executes overridden Teacher or AdminStaff method in console

        lblProfileHeader.setText(person.getFullName());

        if (selected instanceof Teacher) {
            lblCategoryBadge.setText("Teacher");
            lblCategoryBadge.setBackground(new Color(237, 233, 254));
            lblCategoryBadge.setForeground(PURPLE_ACCENT);
        } else {
            lblCategoryBadge.setText("Admin Staff");
            lblCategoryBadge.setBackground(new Color(254, 243, 199));
            lblCategoryBadge.setForeground(AMBER_ACCENT);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[PERSONAL INFORMATION]\n");
        sb.append("Full Name     : ").append(person.getFullName()).append("\n");
        sb.append("Birth Date    : ").append(person.getBirthDate())
                .append(" (Age: ").append(person.getBirthDate() != null ? person.calculateAge() : "N/A").append(")\n");
        sb.append("Sex / Status  : ").append(person.getSex()).append(" / ").append(person.getCivilStatus()).append("\n\n");

        sb.append("[EMPLOYMENT & SUBCLASS DETAILS]\n");
        sb.append("Employee #    : ").append(selected.getEmployeeNumber()).append("\n");
        sb.append("Position      : ").append(selected.getPosition()).append("\n");
        sb.append("Department    : ").append(selected.getDepartment()).append("\n");
        try {
            Department deptObj = manager.findDepartmentByName(selected.getDepartment());
            if (deptObj != null && deptObj.getDescription() != null && !deptObj.getDescription().isBlank()) {
                sb.append("Dept. Info    : ").append(deptObj.getDescription()).append("\n");
            }
        } catch (SQLException ignored) {
        }
        if (selected instanceof Teacher) {
            Teacher t = (Teacher) selected;
            sb.append("Specialization: ").append(t.getSubjectSpecialization()).append("\n");
            sb.append("Academic Rank : ").append(t.getAcademicRank()).append("\n");
        } else if (selected instanceof AdminStaff) {
            AdminStaff a = (AdminStaff) selected;
            sb.append("Office Unit   : ").append(a.getOfficeUnit()).append("\n");
            sb.append("Classification: ").append(a.getRoleClassification()).append("\n");
        }
        sb.append("Emp. Status   : ").append(selected.getEmploymentStatus()).append("\n");
        sb.append("Hire Date     : ").append(selected.getHireDate()).append("\n");
        sb.append("Active Status : ").append(selected.getIsActive() ? "Active" : "Inactive").append("\n\n");

        sb.append("[CONTACT & ADDRESS]\n");
        sb.append("Email         : ").append(safe(person.getEmail())).append("\n");
        sb.append("Primary Phone : ").append(safe(person.getPrimaryContactNumber())).append("\n");
        sb.append("Backup Phone  : ").append(safe(person.getSecondaryContactNumber())).append("\n");
        sb.append("Address       : ").append(safe(person.getAddress1()));
        if (person.getAddress2() != null && !person.getAddress2().isBlank()) {
            sb.append(", ").append(person.getAddress2());
        }
        sb.append(", ").append(safe(person.getCityMunicipality())).append("\n\n");

        sb.append("[GOVERNMENT IDs]\n");
        sb.append("SSS           : ").append(safe(selected.getSssNumber())).append("\n");
        sb.append("TIN           : ").append(safe(selected.getTinNumber())).append("\n");
        sb.append("PhilHealth    : ").append(safe(selected.getPhilHealthNumber())).append("\n");
        sb.append("Pag-IBIG      : ").append(safe(selected.getPagibigNumber())).append("\n");
        sb.append("Gov't ID      : ").append(safe(selected.getGovernmentIdNumber())).append("\n\n");

        sb.append("[EMERGENCY CONTACT]\n");
        sb.append("Name          : ").append(safe(selected.getEmergencyContactName())).append("\n");
        sb.append("Relationship  : ").append(safe(selected.getEmergencyContactRelationship())).append("\n");
        sb.append("Contact #     : ").append(safe(selected.getEmergencyContactNumber())).append("\n");

        if (selected.getNotes() != null && !selected.getNotes().isBlank()) {
            sb.append("\n[NOTES]\n").append(selected.getNotes()).append("\n");
        }

        txtProfileDetails.setText(sb.toString());
        txtProfileDetails.setCaretPosition(0);
    }

    private void openDepartmentDialog() {
        DepartmentDialog dialog = new DepartmentDialog(this, manager);
        dialog.setVisible(true);
        if (dialog.isChanged()) {
            loadAllData("Updated departments via DepartmentDAO.");
        }
    }

    private void openAddDialog() {
        EmployeeFormDialog dialog = new EmployeeFormDialog(this, manager, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadAllData("Added new employee record.");
        }
    }

    private void openEditDialog() {
        Personnel selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee from the table first.");
            return;
        }
        EmployeeFormDialog dialog = new EmployeeFormDialog(this, manager, selected);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadAllData("Updated employee " + selected.getEmployeeNumber() + ".");
        }
    }

    private void toggleSelectedActive() {
        Personnel selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee from the table first.");
            return;
        }
        String action = selected.getIsActive() ? "deactivate" : "activate";
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to " + action + " " + selected.getFullName() + "?",
                "Confirm Status Change",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            try {
                manager.toggleActiveStatus(selected);
                loadAllData("Updated status for " + selected.getEmployeeNumber() + ".");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage());
            }
        }
    }

    private void deleteSelectedEmployee() {
        Personnel selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to permanently delete " + selected.getFullName()
                        + " (" + selected.getEmployeeNumber() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                employeeOps.deleteEmployee(selected.getId());
                txtProfileDetails.setText("Select an employee from the table.");
                lblProfileHeader.setText("Select an Employee");
                loadAllData("Deleted employee " + selected.getEmployeeNumber() + ".");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete: " + ex.getMessage());
            }
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return button;
    }

    private String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "N/A" : s.trim();
    }
}
