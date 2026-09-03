package dao;

import database.DatabaseConnection;
import model.Attendance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public boolean markAttendance(Attendance attendance) throws SQLException {
        String query = "INSERT INTO attendance (student_id, attendance_date, status) VALUES (?, ?, ?) " +
                       "ON DUPLICATE KEY UPDATE status = VALUES(status)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, attendance.getStudentId());
            pstmt.setDate(2, attendance.getAttendanceDate());
            pstmt.setString(3, attendance.getStatus());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Object[]> getAttendanceSummary() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String query = "SELECT s.student_id, s.roll_number, s.name, " +
                       "COUNT(a.attendance_id) as total_classes, " +
                       "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) as present_count, " +
                       "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) as absent_count " +
                       "FROM students s LEFT JOIN attendance a ON s.student_id = a.student_id " +
                       "GROUP BY s.student_id, s.roll_number, s.name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String id = rs.getString("student_id");
                String roll = rs.getString("roll_number");
                String name = rs.getString("name");
                int total = rs.getInt("total_classes");
                int present = rs.getInt("present_count");
                int absent = rs.getInt("absent_count");
                double pct = total > 0 ? ((double) present / total) * 100.0 : 0.0;

                list.add(new Object[]{id, roll, name, total, present, absent, String.format("%.2f%%", pct)});
            }
        }
        return list;
    }

    public double getOverallAttendancePercentage() throws SQLException {
        String query = "SELECT COUNT(*), SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) FROM attendance";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                int total = rs.getInt(1);
                int present = rs.getInt(2);
                return total > 0 ? ((double) present / total) * 100.0 : 0.0;
            }
        }
        return 0.0;
    }
}