package ui;

import dao.StudentDAO;
import model.Student;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class StudentFrame extends JFrame {
    private JTextField txtId, txtRoll, txtName, txtDob, txtPhone, txtEmail, txtAddress, txtSearch;
    private JComboBox<String> cbGender, cbDept, cbYear;
    private JTable table;
    private DefaultTableModel tableModel;
    private StudentDAO studentDAO;

    public StudentFrame() {
        studentDAO = new StudentDAO();
        setTitle("Student Management");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(10, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        formPanel.add(new JLabel("Student ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Roll Number:"));
        txtRoll = new JTextField();
        formPanel.add(txtRoll);

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("DOB (YYYY-MM-DD):"));
        txtDob = new JTextField();
        formPanel.add(txtDob);

        formPanel.add(new JLabel("Gender:"));
        cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        formPanel.add(cbGender);

        formPanel.add(new JLabel("Department:"));
        cbDept = new JComboBox<>(new String[]{"Information Technology", "Computer Science", "Electronics", "Mechanical", "Civil"});
        formPanel.add(cbDept);

        formPanel.add(new JLabel("Year:"));
        cbYear = new JComboBox<>(new String[]{"1", "2", "3", "4"});
        formPanel.add(cbYear);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Address:"));
        txtAddress = new JTextField();
        formPanel.add(txtAddress);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnBack = new JButton("Back to Dashboard");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnBack);

        JPanel leftContainer = new JPanel(new BorderLayout());
        leftContainer.add(formPanel, BorderLayout.CENTER);
        leftContainer.add(btnPanel, BorderLayout.SOUTH);

        add(leftContainer, BorderLayout.WEST);

        // Table & Search Panel
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Student Records"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        rightPanel.add(searchPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Roll", "Name", "DOB", "Gender", "Dept", "Year", "Phone", "Email", "Address"}, 0);
        table = new JTable(tableModel);
        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(rightPanel, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchStudents());
        btnRefresh.addActionListener(e -> loadAllStudents());
        btnBack.addActionListener(e -> { new DashboardFrame().setVisible(true); this.dispose(); });

        table.getSelectionModel().addListSelectionListener(e -> populateFieldsFromTable());

        loadAllStudents();
    }

    private void loadAllStudents() {
        try {
            tableModel.setRowCount(0);
            List<Student> list = studentDAO.getAllStudents();
            for (Student s : list) {
                tableModel.addRow(new Object[]{
                    s.getStudentId(), s.getRollNumber(), s.getName(), s.getDob(),
                    s.getGender(), s.getDepartment(), s.getYear(), s.getPhone(),
                    s.getEmail(), s.getAddress()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private Student extractFormInput() {
        String id = txtId.getText().trim();
        String roll = txtRoll.getText().trim();
        String name = txtName.getText().trim();
        String dobStr = txtDob.getText().trim();
        String gender = (String) cbGender.getSelectedItem();
        String dept = (String) cbDept.getSelectedItem();
        int year = Integer.parseInt((String) cbYear.getSelectedItem());
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();

        if (ValidationUtil.isEmpty(id) || ValidationUtil.isEmpty(roll) || ValidationUtil.isEmpty(name) ||
            ValidationUtil.isEmpty(address)) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (!ValidationUtil.isValidDate(dobStr)) {
            JOptionPane.showMessageDialog(this, "Invalid Date format. Use YYYY-MM-DD.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Phone must be exactly 10 digits.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        return new Student(id, roll, name, Date.valueOf(dobStr), gender, dept, year, phone, email, address);
    }

    private void addStudent() {
        Student s = extractFormInput();
        if (s != null) {
            try {
                if (studentDAO.addStudent(s)) {
                    JOptionPane.showMessageDialog(this, "Student added successfully!");
                    loadAllStudents();
                    clearFields();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding student (check for duplicate ID/Roll): " + ex.getMessage());
            }
        }
    }

    private void updateStudent() {
        Student s = extractFormInput();
        if (s != null) {
            try {
                if (studentDAO.updateStudent(s)) {
                    JOptionPane.showMessageDialog(this, "Student updated successfully!");
                    loadAllStudents();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Student ID not found.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage());
            }
        }
    }

    private void deleteStudent() {
        String id = txtId.getText().trim();
        if (ValidationUtil.isEmpty(id)) {
            JOptionPane.showMessageDialog(this, "Select or enter Student ID to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete student ID: " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (studentDAO.deleteStudent(id)) {
                    JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                    loadAllStudents();
                    clearFields();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage());
            }
        }
    }

    private void searchStudents() {
        String q = txtSearch.getText().trim();
        if (q.isEmpty()) {
            loadAllStudents();
            return;
        }
        try {
            tableModel.setRowCount(0);
            List<Student> list = studentDAO.searchStudents(q);
            for (Student s : list) {
                tableModel.addRow(new Object[]{
                    s.getStudentId(), s.getRollNumber(), s.getName(), s.getDob(),
                    s.getGender(), s.getDepartment(), s.getYear(), s.getPhone(),
                    s.getEmail(), s.getAddress()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error searching students: " + ex.getMessage());
        }
    }

    private void populateFieldsFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(tableModel.getValueAt(row, 0).toString());
            txtRoll.setText(tableModel.getValueAt(row, 1).toString());
            txtName.setText(tableModel.getValueAt(row, 2).toString());
            txtDob.setText(tableModel.getValueAt(row, 3).toString());
            cbGender.setSelectedItem(tableModel.getValueAt(row, 4).toString());
            cbDept.setSelectedItem(tableModel.getValueAt(row, 5).toString());
            cbYear.setSelectedItem(tableModel.getValueAt(row, 6).toString());
            txtPhone.setText(tableModel.getValueAt(row, 7).toString());
            txtEmail.setText(tableModel.getValueAt(row, 8).toString());
            txtAddress.setText(tableModel.getValueAt(row, 9).toString());
            txtId.setEditable(false);
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtRoll.setText("");
        txtName.setText("");
        txtDob.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtSearch.setText("");
        txtId.setEditable(true);
        table.clearSelection();
    }
}