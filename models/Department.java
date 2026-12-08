package models;

/**
 * Represents a Department entity in the HRIS system.
 * Integrated from the assigned DepartmentDAO-integration module.
 *
 * <p>
 * OOP Pillars Demonstrated:
 * - Encapsulation: Private fields (id, department_name, description) accessed via getters/setters.
 * - Polymorphism: Overrides {@link Object#toString()} for readable formatting.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Department {

    // Encapsulated fields
    private int id;
    private String department_name;
    private String description;

    /**
     * Constructs a Department with a name and description.
     *
     * @param department_name name of the department
     * @param description description of the department
     */
    public Department(String department_name, String description) {
        this.department_name = department_name;
        this.description = description;
    }

    // Getters

    /**
     * Gets the department database ID.
     *
     * @return department ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the department name.
     *
     * @return department name
     */
    public String getDepartmentName() {
        return department_name;
    }

    /**
     * Gets the department description.
     *
     * @return department description
     */
    public String getDescription() {
        return description;
    }

    // Setters

    /**
     * Sets the department database ID.
     *
     * @param id department ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Sets the department name.
     *
     * @param departmentName department name
     */
    public void setDepartmentName(String departmentName) {
        this.department_name = departmentName;
    }

    /**
     * Sets the department description.
     *
     * @param description department description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Runtime Polymorphism: Overrides Object.toString() for readable display.
     */
    @Override
    public String toString() {
        return "[" + id + "] " + department_name + " - " + (description != null ? description : "");
    }
}
