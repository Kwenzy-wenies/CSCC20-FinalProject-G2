package ui;

import models.Personnel;
import services.EmployeeManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Modal dialog for adding or editing a {@link Personnel} record.
 *
 * <p>
 * OOP Pillars Demonstrated:
 * - Inheritance: Extends {@link JDialog}.
 * - Encapsulation: Private form fields with controlled validation before saving.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class EmployeeFormDialog extends JDialog {

    /** Service manager handling validation and persistence. */
    private final EmployeeManager manager;

    /** Existing personnel record when editing, or null when adding. */
    private final Personnel existingEmployee;

    /** Tracks whether the user successfully saved changes. */
    private boolean saved = false;

    // Tab 1: Personal Info
    private final JTextField txtPrefix = new JTextField();
    private final JTextField txtFirstName = new JTextField();
    private final JTextField txtMiddleName = new JTextField();
    private final JTextField txtLastName = new JTextField();
    private final JTextField txtSuffix = new JTextField();
    private final JComboBox<String> cmbSex = new JComboBox<>(new String[]{"Male", "Female"});
    private final JTextField txtBirthDate = new JTextField();
    private final JComboBox<String> cmbCivilStatus = new JComboBox<>(
            new String[]{"Single", "Married", "Widowed", "Divorced", "Separated"}
    );

    // Tab 2: Contact & Address
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPrimaryContact = new JTextField();
    private final JTextField txtSecondaryContact = new JTextField();
    private final JTextField txtAddress1 = new JTextField();
    private final JTextField txtAddress2 = new JTextField();
    private final JTextField txtCity = new JTextField();

    // Tab 3: Employment Details
    private final JTextField txtEmpNumber = new JTextField();
    private final JTextField txtPosition = new JTextField();
    private final JComboBox<String> cmbDepartment = new JComboBox<>();
    private final JTextField txtHireDate = new JTextField();
    private final JComboBox<String> cmbEmpStatus = new JComboBox<>(
            new String[]{"Permanent", "Full-time", "Part-time", "Contractual", "Probationary"}
    );
    private final JCheckBox chkActive = new JCheckBox("Currently Active Employee", true);

    // Tab 4: Government IDs & Emergency Contact
    private final JTextField txtSss = new JTextField();
    private final JTextField txtTin = new JTextField();
    private final JTextField txtPhilHealth = new JTextField();
    private final JTextField txtPagibig = new JTextField();
    private final JTextField txtGovId = new JTextField();
    private final JTextField txtEmergencyName = new JTextField();
    private final JTextField txtEmergencyRel = new JTextField();
    private final JTextField txtEmergencyNum = new JTextField();
    private final JTextArea txtNotes = new JTextArea(3, 18);

    /**
     * Constructs the Add/Edit Employee dialog.
     *
     * @param parent parent frame
     * @param manager employee service manager
     * @param existingEmployee employee to edit, or null to add a new employee
     */
    public EmployeeFormDialog(JFrame parent, EmployeeManager manager, Personnel existingEmployee) {
        super(parent, existingEmployee == null ? "Add New Employee" : "Edit Employee", true);
        this.manager = manager;
        this.existingEmployee = existingEmployee;

        setSize(540, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        cmbEmpStatus.setEditable(true);
        cmbCivilStatus.setEditable(true);
        cmbDepartment.setEditable(true);
        loadDepartmentOptions();

        // Header banner
        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setBackground(new Color(30, 58, 95));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel(existingEmployee == null
                ? "Add New Employee Record"
                : "Update Employee: " + existingEmployee.getEmployeeNumber());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblHint = new JLabel("Fields marked with * are required. Date format: YYYY-MM-DD");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(new Color(203, 213, 225));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblHint, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Form Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        tabs.addTab("1. Personal", buildPersonalTab());
        tabs.addTab("2. Contact & Address", buildContactTab());
        tabs.addTab("3. Employment", buildEmploymentTab());
        tabs.addTab("4. Gov't IDs & Emergency", buildGovEmergencyTab());
        add(tabs, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 224, 230)));

        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton(existingEmployee == null ? "Save Employee" : "Save Changes");
        btnSave.setBackground(new Color(37, 99, 235));
        btnSave.setForeground(Color.WHITE);
        btnSave.setOpaque(true);
        btnSave.setBorderPainted(false);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        footerPanel.add(btnCancel);
        footerPanel.add(btnSave);
        add(footerPanel, BorderLayout.SOUTH);

        if (existingEmployee != null) {
            populateFields(existingEmployee);
        } else {
            txtHireDate.setText(LocalDate.now().toString());
        }
    }

    /**
     * Indicates whether the employee record was saved.
     *
     * @return true if saved
     */
    public boolean isSaved() {
        return saved;
    }

    private JPanel buildPersonalTab() {
        JPanel panel = createGridPanel(8);
        panel.add(new JLabel("Prefix (Mr./Ms./Dr.):"));
        panel.add(txtPrefix);
        panel.add(new JLabel("First Name *:"));
        panel.add(txtFirstName);
        panel.add(new JLabel("Middle Name:"));
        panel.add(txtMiddleName);
        panel.add(new JLabel("Last Name *:"));
        panel.add(txtLastName);
        panel.add(new JLabel("Suffix (Jr./Sr./III):"));
        panel.add(txtSuffix);
        panel.add(new JLabel("Sex *:"));
        panel.add(cmbSex);
        panel.add(new JLabel("Birth Date (YYYY-MM-DD) *:"));
        panel.add(txtBirthDate);
        panel.add(new JLabel("Civil Status *:"));
        panel.add(cmbCivilStatus);
        return wrapTop(panel);
    }

    private JPanel buildContactTab() {
        JPanel panel = createGridPanel(6);
        panel.add(new JLabel("Email Address:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Primary Contact # *:"));
        panel.add(txtPrimaryContact);
        panel.add(new JLabel("Secondary Contact #:"));
        panel.add(txtSecondaryContact);
        panel.add(new JLabel("Address Line 1 *:"));
        panel.add(txtAddress1);
        panel.add(new JLabel("Address Line 2 / Brgy:"));
        panel.add(txtAddress2);
        panel.add(new JLabel("City / Municipality *:"));
        panel.add(txtCity);
        return wrapTop(panel);
    }

    private JPanel buildEmploymentTab() {
        JPanel panel = createGridPanel(6);
        panel.add(new JLabel("Employee Number *:"));
        panel.add(txtEmpNumber);
        panel.add(new JLabel("Position *:"));
        panel.add(txtPosition);
        panel.add(new JLabel("Department *:"));
        panel.add(cmbDepartment);
        panel.add(new JLabel("Hire Date (YYYY-MM-DD) *:"));
        panel.add(txtHireDate);
        panel.add(new JLabel("Employment Status *:"));
        panel.add(cmbEmpStatus);
        panel.add(new JLabel("Employee Status:"));
        panel.add(chkActive);
        return wrapTop(panel);
    }

    private JScrollPane buildGovEmergencyTab() {
        JPanel main = new JPanel(new BorderLayout(0, 8));
        main.setBackground(Color.WHITE);
        main.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel grid = new JPanel(new GridLayout(8, 2, 10, 8));
        grid.setBackground(Color.WHITE);
        grid.add(new JLabel("SSS Number:"));
        grid.add(txtSss);
        grid.add(new JLabel("TIN Number:"));
        grid.add(txtTin);
        grid.add(new JLabel("PhilHealth Number:"));
        grid.add(txtPhilHealth);
        grid.add(new JLabel("Pag-IBIG Number:"));
        grid.add(txtPagibig);
        grid.add(new JLabel("Government ID #:"));
        grid.add(txtGovId);
        grid.add(new JLabel("Emergency Contact Name:"));
        grid.add(txtEmergencyName);
        grid.add(new JLabel("Relationship:"));
        grid.add(txtEmergencyRel);
        grid.add(new JLabel("Emergency Contact #:"));
        grid.add(txtEmergencyNum);

        JPanel notesPanel = new JPanel(new BorderLayout(0, 4));
        notesPanel.setBackground(Color.WHITE);
        notesPanel.add(new JLabel("Additional Notes:"), BorderLayout.NORTH);
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        notesPanel.add(new JScrollPane(txtNotes), BorderLayout.CENTER);

        main.add(grid, BorderLayout.NORTH);
        main.add(notesPanel, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        return scroll;
    }

    private JPanel createGridPanel(int rows) {
        JPanel panel = new JPanel(new GridLayout(rows, 2, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return panel;
    }

    private JPanel wrapTop(JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(content, BorderLayout.NORTH);
        return wrapper;
    }

    private void loadDepartmentOptions() {
        try {
            cmbDepartment.removeAllItems();
            for (String dept : manager.getDepartments()) {
                cmbDepartment.addItem(dept);
            }
        } catch (SQLException ignored) {
            // Fallback: user can still type department into editable combo box
        }
    }

    private void populateFields(Personnel p) {
        txtPrefix.setText(nullSafe(p.getPrefix()));
        txtFirstName.setText(nullSafe(p.getFirstName()));
        txtMiddleName.setText(nullSafe(p.getMiddleName()));
        txtLastName.setText(nullSafe(p.getLastName()));
        txtSuffix.setText(nullSafe(p.getSuffix()));
        if (p.getSex() != null) cmbSex.setSelectedItem(p.getSex());
        txtBirthDate.setText(p.getBirthDate() != null ? p.getBirthDate().toString() : "");
        if (p.getCivilStatus() != null) cmbCivilStatus.setSelectedItem(p.getCivilStatus());

        txtEmail.setText(nullSafe(p.getEmail()));
        txtPrimaryContact.setText(nullSafe(p.getPrimaryContactNumber()));
        txtSecondaryContact.setText(nullSafe(p.getSecondaryContactNumber()));
        txtAddress1.setText(nullSafe(p.getAddress1()));
        txtAddress2.setText(nullSafe(p.getAddress2()));
        txtCity.setText(nullSafe(p.getCityMunicipality()));

        txtEmpNumber.setText(nullSafe(p.getEmployeeNumber()));
        txtPosition.setText(nullSafe(p.getPosition()));
        if (p.getDepartment() != null) cmbDepartment.setSelectedItem(p.getDepartment());
        txtHireDate.setText(p.getHireDate() != null ? p.getHireDate().toString() : "");
        if (p.getEmploymentStatus() != null) cmbEmpStatus.setSelectedItem(p.getEmploymentStatus());
        chkActive.setSelected(p.getIsActive());

        txtSss.setText(nullSafe(p.getSssNumber()));
        txtTin.setText(nullSafe(p.getTinNumber()));
        txtPhilHealth.setText(nullSafe(p.getPhilHealthNumber()));
        txtPagibig.setText(nullSafe(p.getPagibigNumber()));
        txtGovId.setText(nullSafe(p.getGovernmentIdNumber()));
        txtEmergencyName.setText(nullSafe(p.getEmergencyContactName()));
        txtEmergencyRel.setText(nullSafe(p.getEmergencyContactRelationship()));
        txtEmergencyNum.setText(nullSafe(p.getEmergencyContactNumber()));
        txtNotes.setText(nullSafe(p.getNotes()));
    }

    private void onSave() {
        try {
            LocalDate birthDate = parseRequiredDate(txtBirthDate.getText(), "Birth Date");
            LocalDate hireDate = parseRequiredDate(txtHireDate.getText(), "Hire Date");
            LocalDate lastActive = chkActive.isSelected() ? null : LocalDate.now();

            Personnel p = new Personnel(
                    txtFirstName.getText().trim(),
                    txtLastName.getText().trim(),
                    emptyToNull(txtMiddleName.getText()),
                    emptyToNull(txtSuffix.getText()),
                    emptyToNull(txtPrefix.getText()),
                    String.valueOf(cmbSex.getSelectedItem()),
                    birthDate,
                    String.valueOf(cmbCivilStatus.getSelectedItem()),
                    emptyToNull(txtEmail.getText()),
                    txtPrimaryContact.getText().trim(),
                    emptyToNull(txtSecondaryContact.getText()),
                    txtAddress1.getText().trim(),
                    emptyToNull(txtAddress2.getText()),
                    txtCity.getText().trim(),
                    txtEmpNumber.getText().trim(),
                    txtPosition.getText().trim(),
                    cmbDepartment.getSelectedItem() != null ? String.valueOf(cmbDepartment.getSelectedItem()).trim() : "",
                    hireDate,
                    String.valueOf(cmbEmpStatus.getSelectedItem()),
                    emptyToNull(txtSss.getText()),
                    emptyToNull(txtTin.getText()),
                    emptyToNull(txtPhilHealth.getText()),
                    emptyToNull(txtPagibig.getText()),
                    emptyToNull(txtGovId.getText()),
                    emptyToNull(txtEmergencyName.getText()),
                    emptyToNull(txtEmergencyRel.getText()),
                    emptyToNull(txtEmergencyNum.getText()),
                    chkActive.isSelected(),
                    lastActive,
                    emptyToNull(txtNotes.getText())
            );

            if (existingEmployee == null) {
                manager.addEmployee(p);
            } else {
                p.setId(existingEmployee.getId());
                manager.updateEmployee(p);
            }

            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Warning", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate parseRequiredDate(String value, String label) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(label + " is required (YYYY-MM-DD).");
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(label + " must follow YYYY-MM-DD format (e.g., 1995-08-20).");
        }
    }

    private String emptyToNull(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        return s.trim();
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
