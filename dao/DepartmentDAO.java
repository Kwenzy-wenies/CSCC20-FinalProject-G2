package dao;

import models.Department;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object for {@link Department} CRUD operations.
 * Integrated from the assigned DepartmentDAO-integration repository.
 *
 * @author CSCC 20 class of 2026-2027 (DepartmentDAO by Xavier Llosa)
 * @version 1.0
 */
public class DepartmentDAO {

    /**
     * Insert a department into the database.
     *
     * @param department The department to insert.
     * @return true if insertion is successful, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean insert(Department department) throws SQLException {

        String sql = """
                INSERT INTO department (
                    department_name,
                    description
                )
                VALUES (
                    ?, ?
                )
                """;

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, department.getDepartmentName());
            stmt.setString(2, department.getDescription());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (var rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        department.setId(rs.getInt(1));
                    }
                }
                return true;
            }

            return false;
        }
    }

    /**
     * Retrieve all department records from the database.
     *
     * @return An array of Department objects.
     * @throws SQLException If a database access error occurs.
     */
    public Department[] getAll() throws SQLException {

        String countSQL = "SELECT COUNT(*) FROM department";
        int count = 0;

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(countSQL);
                ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                count = rs.getInt(1);
            }
        }

        Department[] departmentList = new Department[count];
        String sql = "SELECT * FROM department ORDER BY department_name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            int index = 0;
            while (rs.next()) {
                departmentList[index] = mapResultSetToDepartment(rs);
                index++;
            }
        }

        return departmentList;
    }

    /**
     * Update an existing department record in the database.
     *
     * @param department The Department object containing the updated information.
     * @return true if the update was successful, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean update(Department department) throws SQLException {

        String sql = """
                UPDATE department SET
                    department_name = ?,
                    description = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, department.getDepartmentName());
            stmt.setString(2, department.getDescription());
            stmt.setInt(3, department.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Delete a department record from the database based on the record ID.
     *
     * @param id The ID of the department record to delete.
     * @return true if the deletion was successful, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM department WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    private Department mapResultSetToDepartment(ResultSet rs) throws SQLException {
        Department dept = new Department(
                rs.getString("department_name"),
                rs.getString("description")
        );
        dept.setId(rs.getInt("id"));
        return dept;
    }
}
