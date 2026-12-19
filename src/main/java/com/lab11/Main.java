package com.lab11;

import com.lab11.db.CompanyDao;
import com.lab11.db.DBConnection;
import com.lab11.model.Employee;
import com.lab11.model.Task;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static CompanyDao dao;

    public static void main(String[] args) {
        DBConnection db;
        try {
            db = new DBConnection();
        } catch (IOException e) {
            System.out.println("Помилка читання параметрів з'єднання: " + e.getMessage());
            return;
        }

        try (Connection connection = db.getConnection()) {
            System.out.println("З'єднання з базою даних встановлено: " + db.getUrl());
            dao = new CompanyDao(connection);

            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine();
                try {
                    switch (choice) {
                        case "1":
                            printEmployees(dao.getAllEmployees(), "Усі співробітники");
                            break;
                        case "2":
                            printTasks(dao.getAllTasks(), "Усі завдання");
                            break;
                        case "3":
                            employeesOfDepartment();
                            break;
                        case "4":
                            addTask();
                            break;
                        case "5":
                            tasksOfEmployee();
                            break;
                        case "6":
                            deleteEmployee();
                            break;
                        case "0":
                            running = false;
                            System.out.println("Роботу програми завершено.");
                            break;
                        default:
                            System.out.println("Невірний вибір. Спробуйте ще раз.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Помилка: потрібно ввести ціле число.");
                } catch (SQLException e) {
                    System.out.println("Помилка виконання запиту: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Не вдалося підключитися до бази даних: " + e.getMessage());
            System.out.println("Перевірте, що сервер MySQL запущено і параметри в db.properties правильні.");
        }
    }

    private static void printMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1. Список всіх співробітників");
        System.out.println("2. Список всіх завдань");
        System.out.println("3. Співробітники зазначеного відділу");
        System.out.println("4. Додати завдання співробітнику");
        System.out.println("5. Завдання зазначеного співробітника");
        System.out.println("6. Видалити співробітника");
        System.out.println("0. Вихід");
        System.out.print("Оберіть дію: ");
    }

    private static int readInt(String message) {
        System.out.print(message);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static void employeesOfDepartment() throws SQLException {
        System.out.println("Відділи:");
        for (String d : dao.getDepartments()) {
            System.out.println("  " + d);
        }
        int deptId = readInt("Введіть номер відділу: ");
        String name = dao.getDepartmentName(deptId);
        if (name == null) {
            System.out.println("Відділу з номером " + deptId + " не існує.");
            return;
        }
        printEmployees(dao.getEmployeesByDepartment(deptId), "Співробітники відділу \"" + name + "\"");
    }

    private static void addTask() throws SQLException {
        int empId = readInt("Введіть номер співробітника: ");
        Employee employee = dao.getEmployee(empId);
        if (employee == null) {
            System.out.println("Співробітника з номером " + empId + " не існує.");
            return;
        }
        System.out.print("Введіть опис завдання: ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty() || description.length() > 50) {
            System.out.println("Помилка: опис має містити від 1 до 50 символів.");
            return;
        }
        int taskId = dao.addTask(empId, description);
        System.out.println("Завдання №" + taskId + " додано співробітнику "
                + employee.getLastName() + " " + employee.getFirstName() + ".");
    }

    private static void tasksOfEmployee() throws SQLException {
        int empId = readInt("Введіть номер співробітника: ");
        Employee employee = dao.getEmployee(empId);
        if (employee == null) {
            System.out.println("Співробітника з номером " + empId + " не існує.");
            return;
        }
        printTasks(dao.getTasksOfEmployee(empId),
                "Завдання співробітника " + employee.getLastName() + " " + employee.getFirstName());
    }

    private static void deleteEmployee() throws SQLException {
        int empId = readInt("Введіть номер співробітника для видалення: ");
        Employee employee = dao.getEmployee(empId);
        if (employee == null) {
            System.out.println("Співробітника з номером " + empId + " не існує.");
            return;
        }
        int tasks = dao.getTasksOfEmployee(empId).size();
        if (dao.deleteEmployee(empId)) {
            System.out.println("Співробітника " + employee.getLastName() + " " + employee.getFirstName()
                    + " видалено (разом з його завданнями: " + tasks + ").");
        }
    }

    private static void printEmployees(List<Employee> list, String title) {
        System.out.println("\n=== " + title + " ===");
        if (list.isEmpty()) {
            System.out.println("Співробітників не знайдено.");
            return;
        }
        System.out.println("  № | Прізвище     Ім'я      | Посада            | Відділ");
        for (Employee e : list) {
            System.out.println(e);
        }
    }

    private static void printTasks(List<Task> list, String title) {
        System.out.println("\n=== " + title + " ===");
        if (list.isEmpty()) {
            System.out.println("Завдань не знайдено.");
            return;
        }
        System.out.println("  № | Опис завдання                          | Співробітник");
        for (Task t : list) {
            System.out.println(t);
        }
    }
}
