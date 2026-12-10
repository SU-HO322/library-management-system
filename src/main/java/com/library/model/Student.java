package com.library.model;

/**
 * Represents a student/member of the library.
 */
public class Student {
    private int id;
    private String usn;
    private String name;
    private String department;
    private String email;
    private String phone;
    private String password;

    public Student() {}

    public Student(int id, String usn, String name, String department, String email, String phone) {
        this(id, usn, name, department, email, phone, null);
    }

    public Student(int id, String usn, String name, String department, String email, String phone, String password) {
        this.id = id;
        this.usn = usn;
        this.name = name;
        this.department = department;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsn() { return usn; }
    public void setUsn(String usn) { this.usn = usn; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return name + " (" + usn + ")";
    }
}
