-- Створення та наповнення бази даних для ЛР11
DROP DATABASE IF EXISTS company;
CREATE DATABASE company CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE company;

-- Відділи
CREATE TABLE departments (
    dept_id   INTEGER  NOT NULL PRIMARY KEY,
    name      CHAR(30) NOT NULL,
    phone     CHAR(15) NULL
);

-- Співробітники
CREATE TABLE employees (
    emp_id     INTEGER     NOT NULL AUTO_INCREMENT PRIMARY KEY,
    last_name  VARCHAR(20) NOT NULL,
    first_name VARCHAR(10) NOT NULL,
    position   VARCHAR(20) NULL,
    dept_id    INTEGER     NOT NULL,
    CONSTRAINT departments_employees_fk FOREIGN KEY (dept_id) REFERENCES departments (dept_id)
);

-- Завдання (при видаленні співробітника його завдання видаляються разом з ним)
CREATE TABLE tasks (
    task_id     INTEGER     NOT NULL AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(50) NOT NULL,
    emp_id      INTEGER     NOT NULL,
    CONSTRAINT employees_tasks_fk FOREIGN KEY (emp_id) REFERENCES employees (emp_id) ON DELETE CASCADE
);

INSERT INTO departments (dept_id, name, phone) VALUES
    (1, 'Відділ розробки', '044-111-22-33'),
    (2, 'Відділ тестування', '044-111-22-44'),
    (3, 'Бухгалтерія', NULL);

INSERT INTO employees (last_name, first_name, position, dept_id) VALUES
    ('Коваленко', 'Олег', 'Java-розробник', 1),
    ('Шевченко', 'Ірина', 'Тімлід', 1),
    ('Бондаренко', 'Андрій', 'Junior-розробник', 1),
    ('Мельник', 'Олена', 'QA-інженер', 2),
    ('Ткаченко', 'Максим', NULL, 2),
    ('Кравчук', 'Наталія', 'Бухгалтер', 3);

INSERT INTO tasks (description, emp_id) VALUES
    ('Реалізувати авторизацію користувачів', 1),
    ('Виправити помилку в модулі звітів', 1),
    ('Провести code review', 2),
    ('Написати unit-тести для DAO', 3),
    ('Протестувати форму реєстрації', 4),
    ('Скласти тест-план для релізу 2.0', 4),
    ('Підготувати квартальний звіт', 6);
