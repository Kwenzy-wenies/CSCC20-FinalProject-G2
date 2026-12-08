package models;

import java.time.LocalDate;

/**
 * Teacher subclass representing academic, teaching, and research personnel.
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
public class Teacher extends Personnel {

    /** Specific subject area or research specialization of the teacher. */
    private String subjectSpecialization;

    /** Academic rank or faculty classification. */
    private String academicRank;

    /**
     * Creates a Teacher instance with full personnel and academic details.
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
     * @param subjectSpecialization subject or research specialization
     * @param academicRank academic rank
     */
    public Teacher(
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
            String subjectSpecialization, String academicRank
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
        this.subjectSpecialization = subjectSpecialization;
        this.academicRank = academicRank;
    }

    /**
     * Converts an existing {@link Personnel} object into a {@link Teacher} instance.
     *
     * @param p base personnel record
     * @return a Teacher object preserving all fields and ID
     */
    public static Teacher fromPersonnel(Personnel p) {
        Teacher teacher = new Teacher(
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
        teacher.setId(p.getId());
        return teacher;
    }

    /**
     * Gets the subject specialization.
     *
     * @return subject specialization
     */
    public String getSubjectSpecialization() {
        return subjectSpecialization;
    }

    /**
     * Sets the subject specialization.
     *
     * @param subjectSpecialization subject specialization
     */
    public void setSubjectSpecialization(String subjectSpecialization) {
        this.subjectSpecialization = subjectSpecialization;
    }

    /**
     * Gets the academic rank.
     *
     * @return academic rank
     */
    public String getAcademicRank() {
        return academicRank;
    }

    /**
     * Sets the academic rank.
     *
     * @param academicRank academic rank
     */
    public void setAcademicRank(String academicRank) {
        this.academicRank = academicRank;
    }

    /**
     * Runtime Polymorphism: Overrides displayInformation() to include academic details.
     */
    @Override
    public void displayInformation() {
        super.displayInformation();
        System.out.println("CATEGORY: Teacher / Academic Personnel");
        System.out.println("Subject Specialization: " + subjectSpecialization);
        System.out.println("Academic Rank: " + academicRank);
        System.out.println("==========================================");
    }
}
