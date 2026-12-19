package com.lab11.db;

import com.lab11.model.Employee;
import com.lab11.model.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// усі запити до бази даних
public class CompanyDao {

    private static final String EMPLOYEE_SELECT =
            "SELECT e.emp_id, e.last_name, e.first_name, e.position, e.dept_id, d.name AS dept_name "
            + "FROM employees e JOIN departments d ON e.dept_id = d.dept_id ";

    private Connection connection;

    public CompanyDao(Connection connection) {
        this.connection = connection;
    }

    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(EMPLOYEE_SELECT + "ORDER BY e.emp_id")) {
            while (rs.next()) {
                list.add(readEmployee(rs));
            }
        }
        return list;
    }

    public List<Task> getAllTasks() throws SQLException {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT t.task_id, t.description, t.emp_id, e.last_name, e.first_name "
                + "FROM tasks t JOIN employees e ON t.emp_id = e.emp_id ORDER BY t.task_id";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(readTask(rs));
            }
        }
        return list;
    }

    public List<Employee> getEmployeesByDepartment(int deptId) throws SQLException {
        List<Employee> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(EMPLOYEE_SELECT + "WHERE e.dept_id = ? ORDER BY e.emp_id")) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readEmployee(rs));
                }
            }
        }
        return list;
    }

    // повертає назву відділу або null, якщо такого відділу немає
    public String getDepartmentName(int deptId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT name FROM departments WHERE dept_id = ?")) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("name").trim() : null;
            }
        }
    }

    public List<String> getDepartments() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT dept_id, name, phone FROM departments ORDER BY dept_id")) {
            while (rs.next()) {
                String phone = rs.getString("phone");
                list.add(rs.getInt("dept_id") + " - " + rs.getString("name").trim()
                        + " (тел. " + (phone == null ? "немає" : phone.trim()) + ")");
            }
        }
        return list;
    }

    public Employee getEmployee(int empId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(EMPLOYEE_SELECT + "WHERE e.emp_id = ?")) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readEmployee(rs) : null;
            }
        }
    }

    // додає завдання і повертає його номер
    public int addTask(int empId, String description) throws SQLException {
        String sql = "INSERT INTO tasks (description, emp_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, description);
            ps.setInt(2, empId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Task> getTasksOfEmployee(int empId) throws SQLException {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT t.task_id, t.description, t.emp_id, e.last_name, e.first_name "
                + "FROM tasks t JOIN employees e ON t.emp_id = e.emp_id WHERE t.emp_id = ? ORDER BY t.task_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readTask(rs));
                }
            }
        }
        return list;
    }

    // завдання співробітника видаляються автоматично (ON DELETE CASCADE)
    public boolean deleteEmployee(int empId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM employees WHERE emp_id = ?")) {
            ps.setInt(1, empId);
            return ps.executeUpdate() > 0;
        }
    }

    private Employee readEmployee(ResultSet rs) throws SQLException {
        return new Employee(rs.getInt("emp_id"), rs.getString("last_name"), rs.getString("first_name"),
                rs.getString("position"), rs.getInt("dept_id"), rs.getString("dept_name").trim());
    }

    private Task readTask(ResultSet rs) throws SQLException {
        return new Task(rs.getInt("task_id"), rs.getString("description"), rs.getInt("emp_id"),
                rs.getString("last_name") + " " + rs.getString("first_name"));
    }
}
