package model;

import java.sql.Date;

public class Student {
    private String studentId;
    private String rollNumber;
    private String name;
    private Date dob;
    private String gender;
    private String department;
    private int year;
    private String phone;
    private String email;
    private String address;

    public Student() {}

    public Student(String studentId, String rollNumber, String name, Date dob, String gender, 
                   String department, int year, String phone, String email, String address) {
        this.studentId = studentId;
        this.rollNumber = rollNumber;
        this.name = name;
        this.dob = dob;
        this.gender = gender;
        this.department = department;
        this.year = year;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Date getDob() { return dob; }
    public void setDob(Date dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}