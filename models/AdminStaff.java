package models;

import java.time.LocalDate;

/**
 * AdminStaff subclass representing administrative, operations, and support personnel.
 *
 * <p>
 * OOP Pillars Demonstrated:
 * - Inheritance: Extends {@link Personnel} (which extends {@link Person}).
 * - Encapsulation: Private fields with public getters and setters.
 * - Polymorphism: Overrides {@link Personnel#displayInformation()}.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class AdminStaff extends Personnel {

    /** Assigned administrative office or operational unit. */
    private String officeUnit;

    /** Administrative role responsibility level. */
    private String roleClassification;

    /**
     * Creates an AdminStaff instance with full personnel and administrative details.
     *
     * @param firstName first name
     * @param lastName last name
     * @param middleName middle name
     * @param suffix name suffix
     * @param prefix name prefix
     * @param sex biological sex
     * @param birthDate birth date
     * @param civilStatus civil status
     * @param email email address
     * @param primaryContactNumber primary contact number
     * @param secondaryContactNumber secondary contact number
     * @param address1 primary address
     * @param address2 secondary address
     * @param cityMunicipality city or municipality
     * @param employeeNumber employee ID number
     * @param position job position
     * @param department assigned department
     * @param hireDate date hired
     * @param employmentStatus employment status
     * @param sssNumber SSS number
     * @param tinNumber TIN number
     * @param philHealthNumber PhilHealth number
     * @param pagibigNumber Pag-IBIG number
     * @param governmentIdNumber government ID number
     * @param emergencyContactName emergency contact name
     * @param emergencyContactRelationship relationship to employee
     * @param emergencyContactNumber emergency contact number
     * @param isActive active status
     * @param lastActiveDate last active date
     * @param notes additional notes
     * @param officeUnit administrative office unit
     * @param roleClassification administrative role classification
     */
    public AdminStaff(
            String firstName, String lastName, String middleName, String suffix, String prefix,
            String sex, LocalDate birthDate, String civilStatus,
            String email, String primaryContactNumber, String secondaryContactNumber,
            String address1, String address2, String cityMunicipality,
            String employeeNumber, String position, String department,
            LocalDate hireDate, String employmentStatus,
            String sssNumber, String tinNumber, String philHealthNumber,
            String pagibigNumber, String governmentIdNumber,
            String emergencyContactName, String emergencyContactRelationship, String emergencyContactNumber,
            boolean isActive, LocalDate lastActiveDate, String notes,
            String officeUnit, String roleClassification
    ) {
        super(
                firstName, lastName, middleName, suffix, prefix,
                sex, birthDate, civilStatus,
                email, primaryContactNumber, secondaryContactNumber,
                address1, address2, cityMunicipality,
                employeeNumber, position, department,
                hireDate, employmentStatus,
                sssNumber, tinNumber, philHealthNumber,
                pagibigNumber, governmentIdNumber,
                emergencyContactName, emergencyContactRelationship, emergencyContactNumber,
                isActive, lastActiveDate, notes
        );
        this.officeUnit = officeUnit;
        this.roleClassification = roleClassification;
    }

    /**
     * Converts an existing {@link Personnel} object into an {@link AdminStaff} instance.
     *
     * @param p base personnel record
     * @return an AdminStaff object preserving all fields and ID
     */
    public static AdminStaff fromPersonnel(Personnel p) {
        AdminStaff staff = new AdminStaff(
                p.getFirstName(), p.getLastName(), p.getMiddleName(), p.getSuffix(), p.getPrefix(),
                p.getSex(), p.getBirthDate(), p.getCivilStatus(),
                p.getEmail(), p.getPrimaryContactNumber(), p.getSecondaryContactNumber(),
                p.getAddress1(), p.getAddress2(), p.getCityMunicipality(),
                p.getEmployeeNumber(), p.getPosition(), p.getDepartment(),
                p.getHireDate(), p.getEmploymentStatus(),
                p.getSssNumber(), p.getTinNumber(), p.getPhilHealthNumber(),
                p.getPagibigNumber(), p.getGovernmentIdNumber(),
                p.getEmergencyContactName(), p.getEmergencyContactRelationship(), p.getEmergencyContactNumber(),
                p.getIsActive(), p.getLastActiveDate(), p.getNotes(),
                p.getDepartment(),
                p.getPosition()
        );
        staff.setId(p.getId());
        return staff;
    }

    /**
     * Gets the administrative office unit.
     *
     * @return office unit
     */
    public String getOfficeUnit() {
        return officeUnit;
    }

    /**
     * Sets the administrative office unit.
     *
     * @param officeUnit office unit
     */
    public void setOfficeUnit(String officeUnit) {
        this.officeUnit = officeUnit;
    }

    /**
     * Gets the administrative role classification.
     *
     * @return role classification
     */
    public String getRoleClassification() {
        return roleClassification;
    }

    /**
     * Sets the administrative role classification.
     *
     * @param roleClassification role classification
     */
    public void setRoleClassification(String roleClassification) {
        this.roleClassification = roleClassification;
    }

    /**
     * Runtime Polymorphism: Overrides displayInformation() to include admin details.
     */
    @Override
    public void displayInformation() {
        super.displayInformation();
        System.out.println("CATEGORY: Administrative & Support Staff");
        System.out.println("Office Unit: " + officeUnit);
        System.out.println("Role Classification: " + roleClassification);
        System.out.println("==========================================");
    }
}
