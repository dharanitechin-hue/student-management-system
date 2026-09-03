package ui;

import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;

    public ReportsFrame() {
        setTitle("System Reports");
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        JButton btnStudentReport = new JButton("Student Summary");
        JButton btnMarksReport = new JButton("Marks Summary");
        JButton btnBack = new JButton("Back to Dashboard");

        topPanel.add(btnStudentReport);
        topPanel.add(btnMarksReport);
        topPanel.add(btnBack);

        add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel();
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnStudentReport.addActionListener(e -> loadReport("SELECT * FROM student", new String[]{"ID", "Name", "Email", "Course"}));
        btnMarksReport.addActionListener(e -> loadReport("SELECT * FROM marks", new String[]{"ID", "Student ID", "Subject", "Marks"}));

        btnBack.addActionListener(e -> {
            new DashboardFrame().setVisible(true);
            this.dispose();
        });

        // Default load
        loadReport("SELECT * FROM student", new String[]{"ID", "Name", "Email", "Course"});
    }

    private void loadReport(String query, String[] columns) {
        model.setDataVector(null, columns);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = new Object[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
        }
    }
}
