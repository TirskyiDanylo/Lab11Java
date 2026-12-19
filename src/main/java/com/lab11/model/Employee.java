package com.lab11.model;

public class Employee {

    private int id;
    private String lastName;
    private String firstName;
    private String position;
    private int deptId;
    private String deptName;

    public Employee(int id, String lastName, String firstName, String position, int deptId, String deptName) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.position = position;
        this.deptId = deptId;
        this.deptName = deptName;
    }

    public int getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    @Override
    public String toString() {
        // посада необов'язкова (може бути NULL)
        String pos = position == null ? "-" : position;
        return String.format("%3d | %-12s %-9s | %-17s | %s", id, lastName, firstName, pos, deptName);
    }
}
