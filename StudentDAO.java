package dao;

import database.DatabaseConnection;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean addStudent(Student student) throws SQLException {
        String query = "INSERT INTO students (student_id, roll_number, name, dob, gender, department, year, phone, email, address) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getRollNumber());
            pstmt.setString(3, student.getName());
            pstmt.setDate(4, student.getDob());
            pstmt.setString(5, student.getGender());
            pstmt.setString(6, student.getDepartment());
            pstmt.setInt(7, student.getYear());
            pstmt.setString(8, student.getPhone());
            pstmt.setString(9, student.getEmail());
            pstmt.setString(10, student.getAddress());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateStudent(Student student) throws SQLException {
        String query = "UPDATE students SET roll_number=?, name=?, dob=?, gender=?, department=?, year=?, phone=?, email=?, address=? " +
                       "WHERE student_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, student.getRollNumber());
            pstmt.setString(2, student.getName());
            pstmt.setDate(3, student.getDob());
            pstmt.setString(4, student.getGender());
            pstmt.setString(5, student.getDepartment());
            pstmt.setInt(6, student.getYear());
            pstmt.setString(7, student.getPhone());
            pstmt.setString(8, student.getEmail());
            pstmt.setString(9, student.getAddress());
            pstmt.setString(10, student.getStudentId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(String studentId) throws SQLException {
        String query = "DELETE FROM students WHERE student_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String query = "SELECT * FROM students ORDER BY student_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
        }
        return list;
    }

    public List<Student> searchStudents(String criteria) throws SQLException {
        List<Student> list = new ArrayList<>();
        String query = "SELECT * FROM students WHERE student_id LIKE ? OR roll_number LIKE ? OR name LIKE ? OR department LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            String pattern = "%" + criteria + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToStudent(rs));
                }
            }
        }
        return list;
    }

    public int getTotalStudents() throws SQLException {
        String query = "SELECT COUNT(*) FROM students";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int getTotalDepartments() throws SQLException {
        String query = "SELECT COUNT(DISTINCT department) FROM students";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        return new Student(
            rs.getString("student_id"),
            rs.getString("roll_number"),
            rs.getString("name"),
            rs.getDate("dob"),
            rs.getString("gender"),
            rs.getString("department"),
            rs.getInt("year"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("address")
        );
    }
}