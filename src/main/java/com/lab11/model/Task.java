package com.lab11.model;

public class Task {

    private int id;
    private String description;
    private int empId;
    private String employeeName;

    public Task(int id, String description, int empId, String employeeName) {
        this.id = id;
        this.description = description;
        this.empId = empId;
        this.employeeName = employeeName;
    }

    @Override
    public String toString() {
        return String.format("%3d | %-38s | %d %s", id, description, empId, employeeName);
    }
}
