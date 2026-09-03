package ui;

import dao.AttendanceDAO;
import dao.StudentDAO;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private JLabel lblTotalStudents;
    private JLabel lblTotalDepartments;
    private JLabel lblAttendanceSummary;
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;

    public DashboardFrame() {
        studentDAO = new StudentDAO();
        attendanceDAO = new AttendanceDAO();

        setTitle("Student Management System - Dashboard");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel lblHeader = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 22));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(lblHeader, BorderLayout.NORTH);

        // Summary Cards Panel
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        lblTotalStudents = createCard("Total Students", "0", Color.LIGHT_GRAY);
        lblTotalDepartments = createCard("Total Departments", "0", Color.LIGHT_GRAY);
        lblAttendanceSummary = createCard("Avg Attendance", "0.0%", Color.LIGHT_GRAY);

        cardsPanel.add(lblTotalStudents);
        cardsPanel.add(lblTotalDepartments);
        cardsPanel.add(lblAttendanceSummary);

        add(cardsPanel, BorderLayout.CENTER);

        // Navigation Menu Panel
        JPanel navPanel = new JPanel(new GridLayout(1, 6, 10, 10));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton btnStudents = new JButton("Students");
        JButton btnAttendance = new JButton("Attendance");
        JButton btnMarks = new JButton("Marks");
        JButton btnReports = new JButton("Reports");
        JButton btnLogout = new JButton("Logout");
        JButton btnExit = new JButton("Exit");

        btnStudents.addActionListener(e -> { new StudentFrame().setVisible(true); this.dispose(); });
        btnAttendance.addActionListener(e -> { new AttendanceFrame().setVisible(true); this.dispose(); });
        btnMarks.addActionListener(e -> { new MarksFrame().setVisible(true); this.dispose(); });
        btnReports.addActionListener(e -> { new ReportsFrame().setVisible(true); this.dispose(); });
        btnLogout.addActionListener(e -> { new LoginFrame().setVisible(true); this.dispose(); });
        btnExit.addActionListener(e -> System.exit(0));

        navPanel.add(btnStudents);
        navPanel.add(btnAttendance);
        navPanel.add(btnMarks);
        navPanel.add(btnReports);
        navPanel.add(btnLogout);
        navPanel.add(btnExit);

        add(navPanel, BorderLayout.SOUTH);

        loadMetrics();
    }

    private JLabel createCard(String title, String defaultValue, Color bg) {
        JLabel label = new JLabel("<html><center><b>" + title + "</b><br><br><font size='6'>" + defaultValue + "</font></center></html>", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(bg);
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        return label;
    }

    private void loadMetrics() {
        try {
            int students = studentDAO.getTotalStudents();
            int depts = studentDAO.getTotalDepartments();
            double att = attendanceDAO.getOverallAttendancePercentage();

            lblTotalStudents.setText("<html><center><b>Total Students</b><br><br><font size='6'>" + students + "</font></center></html>");
            lblTotalDepartments.setText("<html><center><b>Total Departments</b><br><br><font size='6'>" + depts + "</font></center></html>");
            lblAttendanceSummary.setText("<html><center><b>Avg Attendance</b><br><br><font size='6'>" + String.format("%.1f%%", att) + "</font></center></html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading dashboard summary: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}