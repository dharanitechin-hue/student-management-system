package ui;

import dao.AttendanceDAO;
import dao.StudentDAO;
import model.Attendance;
import model.Student;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class AttendanceFrame extends JFrame {
    private JComboBox<String> cbStudents;
    private JTextField txtDate;
    private JRadioButton rbPresent, rbAbsent;
    private JTable table;
    private DefaultTableModel tableModel;
    private AttendanceDAO attendanceDAO;
    private StudentDAO studentDAO;

    public AttendanceFrame() {
        attendanceDAO = new AttendanceDAO();
        studentDAO = new StudentDAO();

        setTitle("Attendance Management");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Mark Attendance"));

        formPanel.add(new JLabel("Select Student:"));
        cbStudents = new JComboBox<>();
        formPanel.add(cbStudents);

        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        txtDate = new JTextField(LocalDate.now().toString());
        formPanel.add(txtDate);

        formPanel.add(new JLabel("Status:"));
        rbPresent = new JRadioButton("Present", true);
        rbAbsent = new JRadioButton("Absent");
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbPresent);
        bg.add(rbAbsent);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(rbPresent);
        statusPanel.add(rbAbsent);
        formPanel.add(statusPanel);

        JButton btnSubmit = new JButton("Save Attendance");
        JButton btnBack = new JButton("Back to Dashboard");

        formPanel.add(btnSubmit);
        formPanel.add(btnBack);

        add(formPanel, BorderLayout.NORTH);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"Student ID", "Roll No", "Name", "Total Classes", "Present", "Absent", "Attendance %"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSubmit.addActionListener(e -> saveAttendance());
        btnBack.addActionListener(e -> { new DashboardFrame().setVisible(true); this.dispose(); });

        loadStudentsDropdown();
        loadAttendanceSummary();
    }

    private void loadStudentsDropdown() {
        try {
            List<Student> list = studentDAO.getAllStudents();
            cbStudents.removeAllItems();
            for (Student s : list) {
                cbStudents.addItem(s.getStudentId() + " - " + s.getName());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students dropdown: " + ex.getMessage());
        }
    }

    private void saveAttendance() {
        String selected = (String) cbStudents.getSelectedItem();
        String dateStr = txtDate.getText().trim();

        if (selected == null || !ValidationUtil.isValidDate(dateStr)) {
            JOptionPane.showMessageDialog(this, "Invalid student or date format (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String studentId = selected.split(" - ")[0];
        String status = rbPresent.isSelected() ? "Present" : "Absent";

        try {
            Attendance att = new Attendance(0, studentId, Date.valueOf(dateStr), status);
            if (attendanceDAO.markAttendance(att)) {
                JOptionPane.showMessageDialog(this, "Attendance recorded!");
                loadAttendanceSummary();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving attendance: " + ex.getMessage());
        }
    }

    private void loadAttendanceSummary() {
        try {
            tableModel.setRowCount(0);
            List<Object[]> list = attendanceDAO.getAttendanceSummary();
            for (Object[] row : list) {
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading attendance summary: " + ex.getMessage());
        }
    }
}