package services;

import models.Personnel;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface defining core operations for the Employee Management module.
 *
 * <p>
 * OOP Pillar Demonstrated:
 * - Abstraction: Defines WHAT operations Employee Management supports
 *   without exposing HOW database queries or validations are performed.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public interface EmployeeOperations {

    /**
     * Retrieves all employees from the database.
     *
     * @return list of Personnel (as Teacher or AdminStaff subclasses)
     * @throws SQLException if a database error occurs
     */
    List<Personnel> getAllEmployees() throws SQLException;

    /**
     * Searches employees by keyword.
     *
     * @param keyword search text
     * @return matching employees
     * @throws SQLException if a database error occurs
     */
    List<Personnel> searchEmployees(String keyword) throws SQLException;

    /**
     * Searches employees by keyword, department, and active status.
     *
     * @param keyword search text
     * @param department department filter
     * @param activeStatus active status filter ("All", "Active", "Inactive")
     * @return matching employees
     * @throws SQLException if a database error occurs
     */
    List<Personnel> searchEmployees(String keyword, String department, String activeStatus) throws SQLException;

    /**
     * Adds a new employee record.
     *
     * @param personnel employee to insert
     * @return true if inserted
     * @throws SQLException if a database error occurs
     */
    boolean addEmployee(Personnel personnel) throws SQLException;

    /**
     * Updates an existing employee record.
     *
     * @param personnel employee to update
     * @return true if updated
     * @throws SQLException if a database error occurs
     */
    boolean updateEmployee(Personnel personnel) throws SQLException;

    /**
     * Deletes an employee record by ID.
     *
     * @param id database primary key
     * @return true if deleted
     * @throws SQLException if a database error occurs
     */
    boolean deleteEmployee(int id) throws SQLException;
}
