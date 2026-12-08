package ui;

import models.Department;
import models.Personnel;
import services.EmployeeManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Modal dialog for managing {@link Department} records using the integrated
 * {@code DepartmentDAO} CRUD operations (insert, getAll, update, delete).
 *
 * <p>
 * OOP Pillars Demonstrated:
 * - Inheritance: Extends {@link JDialog}.
 * - Encapsulation: Private controls and state; delegates CRUD to {@link EmployeeManager}.
 * - Polymorphism: Calls {@link Department#toString()} overridden from {@link Object}.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class DepartmentDialog extends JDialog {

    private final EmployeeManager manager;
    private List<Department> departmentList = new ArrayList<>();
    private boolean changed = false;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtName = new JTextField();
    private final JTextField txtDescription = new JTextField();

    /**
     * Constructs the Manage Departments dialog.
     *
     * @param parent parent JFrame
     * @param manager employee and department manager
     */
    public DepartmentDialog(JFrame parent, EmployeeManager manager) {
        super(parent, "Department Management (DepartmentDAO Integration)", true);
        this.manager = manager;

        setSize(620, 460);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(0, 8));

        // Header
        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setBackground(new Color(30, 58, 95));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel("Manage Departments (DepartmentDAO)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Uses DepartmentDAO: insert(), getAll(), update(), and delete()");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));

        header.add(lblTitle, BorderLayout.NORTH);
        header.add(lblSub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Center: Table + Input Form
        String[] cols = {"ID", "Department Name", "Description", "Assigned Employees"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(230);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < departmentList.size()) {
                    Department d = departmentList.get(row);
                    txtName.setText(d.getDepartmentName());
                    txtDescription.setText(d.getDescription() != null ? d.getDescription() : "");
                    System.out.println("Selected Department: " + d.toString());
                }
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(8, 14, 4, 14));
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Department Details"));
        formPanel.add(new JLabel("Department Name *:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(txtDescription);
        centerPanel.add(formPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        JButton btnAdd = new JButton("Add New");
        btnAdd.setBackground(new Color(22, 163, 74));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setOpaque(true);
        btnAdd.setBorderPainted(false);

        JButton btnUpdate = new JButton("Update Selected");
        btnUpdate.setBackground(new Color(37, 99, 235));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setOpaque(true);
        btnUpdate.setBorderPainted(false);

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBackground(new Color(220, 38, 38));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setOpaque(true);
        btnDelete.setBorderPainted(false);

        JButton btnClear = new JButton("Clear Fields");
        JButton btnClose = new JButton("Close");

        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> {
            table.clearSelection();
            txtName.setText("");
            txtDescription.setText("");
        });
        btnClose.addActionListener(e -> dispose());

        footer.add(btnAdd);
        footer.add(btnUpdate);
        footer.add(btnDelete);
        footer.add(btnClear);
        footer.add(btnClose);
        add(footer, BorderLayout.SOUTH);

        refreshTable();
    }

    /**
     * Returns true if departments were added, updated, or deleted.
     *
     * @return true if modified
     */
    public boolean isChanged() {
        return changed;
    }

    private void refreshTable() {
        try {
            departmentList = manager.getAllDepartmentRecords();
            List<Personnel> employees = manager.getAllEmployees();

            tableModel.setRowCount(0);
            for (Department d : departmentList) {
                int count = 0;
                for (Personnel p : employees) {
                    if (p.getDepartment() != null && p.getDepartment().equalsIgnoreCase(d.getDepartmentName())) {
                        count++;
                    }
                }
                tableModel.addRow(new Object[]{
                        d.getId(),
                        d.getDepartmentName(),
                        d.getDescription() != null ? d.getDescription() : "",
                        count
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading departments: " + ex.getMessage());
        }
    }

    private void onAdd() {
        try {
            manager.addDepartment(txtName.getText(), txtDescription.getText());
            changed = true;
            txtName.setText("");
            txtDescription.setText("");
            refreshTable();
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Add Department", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a department from the table to update.");
            return;
        }
        Department selected = departmentList.get(row);
        Department updated = new Department(txtName.getText().trim(), txtDescription.getText().trim());
        updated.setId(selected.getId());

        try {
            manager.updateDepartment(updated);
            changed = true;
            refreshTable();
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Department", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a department from the table to delete.");
            return;
        }
        Department selected = departmentList.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete department '" + selected.getDepartmentName() + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                manager.deleteDepartment(selected.getId());
                changed = true;
                txtName.setText("");
                txtDescription.setText("");
                refreshTable();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Delete error: " + ex.getMessage());
            }
        }
    }
}
