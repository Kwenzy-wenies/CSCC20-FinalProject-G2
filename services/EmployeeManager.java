package services;

import dao.DepartmentDAO;
import dao.PersonnelDAO;
import models.AdminStaff;
import models.Department;
import models.Personnel;
import models.Teacher;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class implementing {@link EmployeeOperations} for Employee Management,
 * integrating both {@link PersonnelDAO} and the assigned {@link DepartmentDAO}.
 *
 * <p>
 * All 4 OOP Pillars Demonstrated:
 * 1. Abstraction: Implements {@link EmployeeOperations} and hides JDBC/SQL details.
 * 2. Encapsulation: Keeps {@link PersonnelDAO} and {@link DepartmentDAO} private.
 * 3. Inheritance: Instantiates {@link Teacher} and {@link AdminStaff} subclasses of {@link Personnel}.
 * 4. Polymorphism: Overloads {@code searchEmployees()} (compile-time) and returns subclass
 *    instances through {@link Personnel} references (runtime).
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class EmployeeManager implements EmployeeOperations {

    /** Encapsulation: private DAO fields hidden from UI classes. */
    private final PersonnelDAO dao;
    private final DepartmentDAO departmentDAO;

    /**
     * Constructs an EmployeeManager backed by {@link PersonnelDAO} and {@link DepartmentDAO}.
     */
    public EmployeeManager() {
        this.dao = new PersonnelDAO();
        this.departmentDAO = new DepartmentDAO();
    }

    /**
     * Synchronizes any departments found in existing personnel records into the
     * {@code department} table via {@link DepartmentDAO} so all existing records are linked.
     *
     * @throws SQLException if a database error occurs
     */
    public void syncDepartmentsFromPersonnel() throws SQLException {
        List<Department> existingDepts = getAllDepartmentRecords();
        List<String> existingNames = new ArrayList<>();
        for (Department d : existingDepts) {
            if (d.getDepartmentName() != null) {
                existingNames.add(d.getDepartmentName().trim());
            }
        }

        Personnel[] allPersonnel = dao.getAll();
        for (Personnel p : allPersonnel) {
            if (p != null && !isBlank(p.getDepartment())) {
                String deptName = p.getDepartment().trim();
                if (!containsIgnoreCase(existingNames, deptName)) {
                    departmentDAO.insert(new Department(deptName, deptName + " Department"));
                    existingNames.add(deptName);
                }
            }
        }

        // Also seed standard HR and Finance departments if not yet present
        String[][] defaults = {
                {"Human Resources", "Personnel and HR Operations"},
                {"Finance", "Accounting and Payroll Operations"}
        };
        for (String[] def : defaults) {
            if (!containsIgnoreCase(existingNames, def[0])) {
                departmentDAO.insert(new Department(def[0], def[1]));
                existingNames.add(def[0]);
            }
        }
    }

    @Override
    public List<Personnel> getAllEmployees() throws SQLException {
        Personnel[] rawArray = dao.getAll();
        List<Personnel> employees = new ArrayList<>();

        for (int i = 0; i < rawArray.length; i++) {
            if (rawArray[i] != null) {
                // Polymorphism: store Teacher or AdminStaff subclass as Personnel
                employees.add(classifyPersonnel(rawArray[i]));
            }
        }
        return employees;
    }

    /**
     * Compile-time Polymorphism (Method Overloading #1):
     * Searches employees using only a keyword.
     */
    @Override
    public List<Personnel> searchEmployees(String keyword) throws SQLException {
        return searchEmployees(keyword, "All Departments", "All Status");
    }

    /**
     * Compile-time Polymorphism (Method Overloading #2):
     * Searches employees using keyword, department, and active status filters.
     */
    @Override
    public List<Personnel> searchEmployees(String keyword, String department, String activeStatus) throws SQLException {
        List<Personnel> all = getAllEmployees();
        List<Personnel> matches = new ArrayList<>();
        String query = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (Personnel p : all) {
            boolean matchKeyword = query.isEmpty()
                    || containsText(p.getEmployeeNumber(), query)
                    || containsText(p.getFullName(), query)
                    || containsText(p.getPosition(), query)
                    || containsText(p.getDepartment(), query)
                    || containsText(getCategoryName(p), query);

            boolean matchDept = (department == null)
                    || department.equals("All Departments")
                    || (p.getDepartment() != null && p.getDepartment().equalsIgnoreCase(department));

            boolean matchActive = true;
            if ("Active Only".equals(activeStatus)) {
                matchActive = p.getIsActive();
            } else if ("Inactive Only".equals(activeStatus)) {
                matchActive = !p.getIsActive();
            }

            if (matchKeyword && matchDept && matchActive) {
                matches.add(p);
            }
        }
        return matches;
    }

    /**
     * Retrieves all {@link Department} objects using {@link DepartmentDAO#getAll()}.
     *
     * @return list of Department entities
     * @throws SQLException if a database error occurs
     */
    public List<Department> getAllDepartmentRecords() throws SQLException {
        Department[] arr = departmentDAO.getAll();
        List<Department> list = new ArrayList<>();
        for (Department d : arr) {
            if (d != null) {
                list.add(d);
            }
        }
        return list;
    }

    /**
     * Finds a {@link Department} object by name from {@link DepartmentDAO}.
     *
     * @param departmentName name to look up
     * @return matching Department or null if not found
     * @throws SQLException if a database error occurs
     */
    public Department findDepartmentByName(String departmentName) throws SQLException {
        if (isBlank(departmentName)) {
            return null;
        }
        for (Department d : getAllDepartmentRecords()) {
            if (d.getDepartmentName() != null && d.getDepartmentName().equalsIgnoreCase(departmentName.trim())) {
                return d;
            }
        }
        return null;
    }

    /**
     * Adds a new department using {@link DepartmentDAO#insert(Department)}.
     *
     * @param name department name
     * @param description department description
     * @return true if inserted
     * @throws SQLException if a database error occurs
     */
    public boolean addDepartment(String name, String description) throws SQLException {
        if (isBlank(name)) {
            throw new IllegalArgumentException("Department Name is required.");
        }
        if (findDepartmentByName(name) != null) {
            throw new IllegalArgumentException("Department '" + name.trim() + "' already exists.");
        }
        Department dept = new Department(name.trim(), description == null ? "" : description.trim());
        return departmentDAO.insert(dept);
    }

    /**
     * Updates an existing department using {@link DepartmentDAO#update(Department)}.
     *
     * @param dept department to update
     * @return true if updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateDepartment(Department dept) throws SQLException {
        if (dept == null || isBlank(dept.getDepartmentName())) {
            throw new IllegalArgumentException("Department Name is required.");
        }
        Department existing = findDepartmentByName(dept.getDepartmentName());
        if (existing != null && existing.getId() != dept.getId()) {
            throw new IllegalArgumentException("Another department already uses that name.");
        }
        return departmentDAO.update(dept);
    }

    /**
     * Deletes a department by ID using {@link DepartmentDAO#delete(int)}.
     *
     * @param id department primary key
     * @return true if deleted
     * @throws SQLException if a database error occurs
     */
    public boolean deleteDepartment(int id) throws SQLException {
        return departmentDAO.delete(id);
    }

    /**
     * Returns unique department names sorted alphabetically (combining {@link DepartmentDAO}
     * and existing personnel records).
     *
     * @return list of department names
     * @throws SQLException if a database error occurs
     */
    public List<String> getDepartments() throws SQLException {
        List<String> departments = new ArrayList<>();

        for (Department d : getAllDepartmentRecords()) {
            if (!isBlank(d.getDepartmentName())) {
                String trimmed = d.getDepartmentName().trim();
                if (!containsIgnoreCase(departments, trimmed)) {
                    departments.add(trimmed);
                }
            }
        }

        for (Personnel p : getAllEmployees()) {
            String dept = p.getDepartment();
            if (!isBlank(dept)) {
                String trimmed = dept.trim();
                if (!containsIgnoreCase(departments, trimmed)) {
                    departments.add(trimmed);
                }
            }
        }

        departments.sort(String.CASE_INSENSITIVE_ORDER);
        return departments;
    }

    @Override
    public boolean addEmployee(Personnel p) throws SQLException {
        validatePersonnel(p);
        Personnel existing = dao.getByEmployeeNumber(p.getEmployeeNumber().trim());
        if (existing != null) {
            throw new IllegalArgumentException("Employee Number '" + p.getEmployeeNumber() + "' already exists.");
        }
        ensureDepartmentRegistered(p.getDepartment());
        return dao.insert(p);
    }

    @Override
    public boolean updateEmployee(Personnel p) throws SQLException {
        validatePersonnel(p);
        Personnel existing = dao.getByEmployeeNumber(p.getEmployeeNumber().trim());
        if (existing != null && existing.getId() != p.getId()) {
            throw new IllegalArgumentException("Employee Number '" + p.getEmployeeNumber() + "' belongs to another employee.");
        }
        ensureDepartmentRegistered(p.getDepartment());
        return dao.update(p);
    }

    /**
     * Toggles an employee's active state and updates lastActiveDate.
     *
     * @param p employee to toggle
     * @return true if updated
     * @throws SQLException if a database error occurs
     */
    public boolean toggleActiveStatus(Personnel p) throws SQLException {
        boolean nextActive = !p.getIsActive();
        p.setIsActive(nextActive);
        p.setLastActiveDate(nextActive ? null : LocalDate.now());
        return dao.update(p);
    }

    @Override
    public boolean deleteEmployee(int id) throws SQLException {
        return dao.delete(id);
    }

    /**
     * Determines whether a Personnel record belongs to {@link Teacher} or {@link AdminStaff}
     * based on department and position.
     *
     * @param p base personnel record
     * @return Teacher or AdminStaff instance
     */
    public Personnel classifyPersonnel(Personnel p) {
        String text = ((p.getDepartment() != null ? p.getDepartment() : "") + " "
                + (p.getPosition() != null ? p.getPosition() : "")).toLowerCase();

        String[] academicKeywords = {
                "teacher", "faculty", "professor", "instructor", "lecturer", "academic",
                "physics", "physicist", "biology", "biologist", "microbiology", "microbiologist",
                "astronomy", "astrophysicist", "engineering", "engineer", "science", "math", "research"
        };

        for (String kw : academicKeywords) {
            if (text.contains(kw)) {
                return Teacher.fromPersonnel(p);
            }
        }
        return AdminStaff.fromPersonnel(p);
    }

    /**
     * Returns a readable category label based on the runtime subclass type.
     *
     * @param p personnel instance
     * @return "Teacher" or "Admin Staff"
     */
    public String getCategoryName(Personnel p) {
        if (p instanceof Teacher) {
            return "Teacher";
        } else if (p instanceof AdminStaff) {
            return "Admin Staff";
        }
        return "Personnel";
    }

    private void ensureDepartmentRegistered(String departmentName) throws SQLException {
        if (!isBlank(departmentName) && findDepartmentByName(departmentName) == null) {
            departmentDAO.insert(new Department(departmentName.trim(), departmentName.trim() + " Department"));
        }
    }

    private void validatePersonnel(Personnel p) {
        if (isBlank(p.getEmployeeNumber())) throw new IllegalArgumentException("Employee Number is required.");
        if (isBlank(p.getFirstName())) throw new IllegalArgumentException("First Name is required.");
        if (isBlank(p.getLastName())) throw new IllegalArgumentException("Last Name is required.");
        if (isBlank(p.getSex())) throw new IllegalArgumentException("Sex is required.");
        if (p.getBirthDate() == null) throw new IllegalArgumentException("Birth Date is required.");
        if (p.getBirthDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Birth Date cannot be in the future.");
        }
        if (isBlank(p.getCivilStatus())) throw new IllegalArgumentException("Civil Status is required.");
        if (isBlank(p.getPrimaryContactNumber())) throw new IllegalArgumentException("Primary Contact Number is required.");
        if (isBlank(p.getAddress1())) throw new IllegalArgumentException("Address 1 is required.");
        if (isBlank(p.getCityMunicipality())) throw new IllegalArgumentException("City / Municipality is required.");
        if (isBlank(p.getPosition())) throw new IllegalArgumentException("Position is required.");
        if (isBlank(p.getDepartment())) throw new IllegalArgumentException("Department is required.");
        if (p.getHireDate() == null) throw new IllegalArgumentException("Hire Date is required.");
        if (isBlank(p.getEmploymentStatus())) throw new IllegalArgumentException("Employment Status is required.");
    }

    private boolean containsText(String field, String query) {
        return field != null && field.toLowerCase().contains(query);
    }

    private boolean containsIgnoreCase(List<String> list, String target) {
        for (String item : list) {
            if (item.equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
