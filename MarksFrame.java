package ui;

import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MarksFrame extends JFrame {
    private JTextField txtStudentId, txtSubject, txtMarks;
    private JTable table;
    private DefaultTableModel model;

    public MarksFrame() {
        setTitle("Marks Management");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Student ID:"));
        txtStudentId = new JTextField();
        inputPanel.add(txtStudentId);

        inputPanel.add(new JLabel("Subject:"));
        txtSubject = new JTextField();
        inputPanel.add(txtSubject);

        inputPanel.add(new JLabel("Marks:"));
        txtMarks = new JTextField();
        inputPanel.add(txtMarks);

        JButton btnAdd = new JButton("Add Marks");
        btnAdd.addActionListener(e -> addMarks());
        inputPanel.add(btnAdd);

        JButton btnBack = new JButton("Back to Dashboard");
        btnBack.addActionListener(e -> {
            new DashboardFrame().setVisible(true);
            this.dispose();
        });
        inputPanel.add(btnBack);

        add(inputPanel, BorderLayout.NORTH);

        // Table Panel
        model = new DefaultTableModel(new String[]{"ID", "Student ID", "Subject", "Marks"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        ensureTableExists();
        loadMarksData();
    }

    private void ensureTableExists() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create table if it doesn't exist at all
            stmt.execute("CREATE TABLE IF NOT EXISTS marks (id INT AUTO_INCREMENT PRIMARY KEY, student_id VARCHAR(50), subject VARCHAR(100), marks INT)");
            
            // Try adding the marks column if table existed previously without it
            try {
                stmt.execute("ALTER TABLE marks ADD COLUMN marks INT");
            } catch (SQLException ignored) {
                // Column already exists, ignore exception
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addMarks() {
        String studentId = txtStudentId.getText();
        String subject = txtSubject.getText();
        String marksStr = txtMarks.getText();

        if (studentId.isEmpty() || subject.isEmpty() || marksStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO marks (student_id, subject, marks) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            pstmt.setString(2, subject);
            pstmt.setInt(3, Integer.parseInt(marksStr));
            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Marks Added Successfully!");
            txtStudentId.setText("");
            txtSubject.setText("");
            txtMarks.setText("");
            loadMarksData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadMarksData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM marks")) {
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getObject(1), 
                    rs.getObject(2), 
                    rs.getObject(3), 
                    rs.getObject(4)
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
