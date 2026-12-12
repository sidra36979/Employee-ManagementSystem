import java.io.*;
import java.util.Scanner;


public class EmployeeManagementSystem {
    private static final Scanner input = new Scanner(System.in);
    private static final String EMPLOYEE_FILE = "employees.txt";
    private static final String DEPARTMENT_FILE = "departments.txt";

    private static EmployeeBST employeeTree = new EmployeeBST();
    private static DepartmentList departments = new DepartmentList();
    private static LeaveQueue leaveQueue = new LeaveQueue();
    private static ActionStack undoStack = new ActionStack();

    public static void main(String[] args) {
        loadData();
        boolean running = true;

        while (running) {
            System.out.println("\n========== EMPLOYEE MANAGEMENT SYSTEM ==========");
            System.out.println("1. Employee Management");
            System.out.println("2. Department Management");
            System.out.println("3. Leave Management");
            System.out.println("4. Undo Last Operation");
            System.out.println("5. Reports");
            System.out.println("6. Performance Comparison");
            System.out.println("7. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: employeeMenu(); break;
                case 2: departmentMenu(); break;
                case 3: leaveMenu(); break;
                case 4: undoLastOperation(); break;
                case 5: reportsMenu(); break;
                case 6: PerformanceTest.run(); break;
                case 7:
                    saveData();
                    running = false;
                    System.out.println("Data saved. Goodbye!");
                    break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void employeeMenu() {
        while (true) {
            System.out.println("\n--- Employee Management ---");
            System.out.println("1. Add employee");
            System.out.println("2. Update employee");
            System.out.println("3. Delete employee");
            System.out.println("4. Search employee by ID");
            System.out.println("5. Display all employees");
            System.out.println("6. Back");
            int choice = readInt("Enter choice: ");

            if (choice == 1) addEmployee();
            else if (choice == 2) updateEmployee();
            else if (choice == 3) deleteEmployee();
            else if (choice == 4) searchEmployee();
            else if (choice == 5) displayAllEmployees();
            else if (choice == 6) return;
            else System.out.println("Invalid choice.");
        }
    }

    private static void addEmployee() {
        int id = readInt("Employee ID: ");
        if (employeeTree.search(id) != null) {
            System.out.println("An employee with this ID already exists.");
            return;
        }

        Employee employee = readEmployeeDetails(id);
        employeeTree.insert(employee);
        departments.addEmployeeToDepartment(employee);
        undoStack.push(new Action("ADD", null, employee.copy()));
        System.out.println("Employee added successfully.");
    }

    private static void updateEmployee() {
        int id = readInt("Enter employee ID to update: ");
        Employee oldEmployee = employeeTree.search(id);
        if (oldEmployee == null) {
            System.out.println("Employee not found.");
            return;
        }

        System.out.println("Enter the updated details:");
        Employee newEmployee = readEmployeeDetails(id);
        newEmployee.leaveBalance = oldEmployee.leaveBalance;

        departments.removeEmployee(id);
        employeeTree.delete(id);
        employeeTree.insert(newEmployee);
        departments.addEmployeeToDepartment(newEmployee);

        undoStack.push(new Action("UPDATE", oldEmployee.copy(), newEmployee.copy()));
        System.out.println("Employee updated successfully.");
    }

    private static void deleteEmployee() {
        int id = readInt("Enter employee ID to delete: ");
        Employee employee = employeeTree.search(id);
        if (employee == null) {
            System.out.println("Employee not found.");
            return;
        }

        employeeTree.delete(id);
        departments.removeEmployee(id);
        undoStack.push(new Action("DELETE", employee.copy(), null));
        System.out.println("Employee deleted successfully.");
    }

    private static void searchEmployee() {
        int id = readInt("Enter employee ID: ");
        Employee employee = employeeTree.search(id);
        if (employee == null) System.out.println("Employee not found.");
        else employee.display();
    }

    private static void displayAllEmployees() {
        Employee[] employees = employeeTree.toArray();
        if (employees.length == 0) {
            System.out.println("No employee records found.");
            return;
        }
        for (int i = 0; i < employees.length; i++) employees[i].display();
    }

    private static Employee readEmployeeDetails(int id) {
        System.out.print("Name: ");
        String name = input.nextLine();
        System.out.print("Designation: ");
        String designation = input.nextLine();
        System.out.print("Department: ");
        String department = input.nextLine();
        double salary = readDouble("Salary: ");
        System.out.print("Joining date (e.g. 12/12/2026): ");
        String joinDate = input.nextLine();
        int leaveBalance = readInt("Leave balance (days): ");
        return new Employee(id, name, designation, department, salary, joinDate, leaveBalance);
    }

    private static void departmentMenu() {
        while (true) {
            System.out.println("\n--- Department Management ---");
            System.out.println("1. Create department");
            System.out.println("2. Transfer employee");
            System.out.println("3. Display department employees");
            System.out.println("4. Display all departments");
            System.out.println("5. Back");
            int choice = readInt("Enter choice: ");

            if (choice == 1) {
                System.out.print("Department name: ");
                String name = input.nextLine().trim();
                if (name.length() == 0) System.out.println("Name cannot be empty.");
                else if (departments.departmentExists(name)) System.out.println("Department already exists.");
                else {
                    departments.addDepartment(name);
                    System.out.println("Department created.");
                }
            } else if (choice == 2) {
                int id = readInt("Employee ID: ");
                Employee employee = employeeTree.search(id);
                if (employee == null) {
                    System.out.println("Employee not found.");
                    continue;
                }
                System.out.print("New department: ");
                String name = input.nextLine().trim();
                if (!departments.departmentExists(name)) departments.addDepartment(name);
                employee.department = name;
                departments.removeEmployee(id);
                departments.addEmployeeToDepartment(employee);
                System.out.println("Employee transferred successfully.");
            } else if (choice == 3) {
                System.out.print("Department name: ");
                departments.displayEmployees(input.nextLine().trim());
            } else if (choice == 4) {
                departments.displayDepartments();
            } else if (choice == 5) return;
            else System.out.println("Invalid choice.");
        }
    }

    private static void leaveMenu() {
        while (true) {
            System.out.println("\n--- Leave Management ---");
            System.out.println("1. Submit leave request");
            System.out.println("2. Process next request");
            System.out.println("3. Display pending requests");
            System.out.println("4. Back");
            int choice = readInt("Enter choice: ");

            if (choice == 1) {
                int id = readInt("Employee ID: ");
                Employee employee = employeeTree.search(id);
                if (employee == null) {
                    System.out.println("Employee not found.");
                    continue;
                }
                System.out.print("From date: ");
                String date = input.nextLine();
                int days = readInt("Number of days: ");
                System.out.print("Reason: ");
                String reason = input.nextLine();
                if (days <= 0) {
                    System.out.println("Days must be greater than zero.");
                    continue;
                }
                leaveQueue.enqueue(new LeaveRequest(id, date, days, reason));
                System.out.println("Leave request submitted.");
            } else if (choice == 2) {
                LeaveRequest request = leaveQueue.dequeue();
                if (request == null) {
                    System.out.println("There are no pending requests.");
                    continue;
                }
                Employee employee = employeeTree.search(request.employeeId);
                if (employee == null) {
                    System.out.println("Request skipped: employee no longer exists.");
                    continue;
                }
                System.out.println("Request: Employee " + request.employeeId + ", " +
                        request.days + " day(s), from " + request.fromDate);
                System.out.print("Approve this request? (Y/N): ");
                String answer = input.nextLine();
                if (answer.equalsIgnoreCase("Y")) {
                    if (employee.leaveBalance >= request.days) {
                        employee.leaveBalance -= request.days;
                        System.out.println("Request approved. Remaining leave: " + employee.leaveBalance);
                    } else {
                        System.out.println("Request cannot be approved: insufficient leave balance.");
                    }
                } else {
                    System.out.println("Request rejected.");
                }
            } else if (choice == 3) leaveQueue.display();
            else if (choice == 4) return;
            else System.out.println("Invalid choice.");
        }
    }

    private static void undoLastOperation() {
        Action action = undoStack.pop();
        if (action == null) {
            System.out.println("There is no operation to undo.");
            return;
        }

        if (action.type.equals("ADD")) {
            employeeTree.delete(action.after.id);
            departments.removeEmployee(action.after.id);
        } else if (action.type.equals("DELETE")) {
            employeeTree.insert(action.before.copy());
            departments.addEmployeeToDepartment(action.before.copy());
        } else if (action.type.equals("UPDATE")) {
            employeeTree.delete(action.after.id);
            departments.removeEmployee(action.after.id);
            employeeTree.insert(action.before.copy());
            departments.addEmployeeToDepartment(action.before.copy());
        }
        System.out.println("Last " + action.type.toLowerCase() + " operation undone.");
    }

    private static void reportsMenu() {
        Employee[] employees = employeeTree.toArray();
        if (employees.length == 0) {
            System.out.println("No employee records available.");
            return;
        }

        System.out.println("\n--- Reports ---");
        System.out.println("1. Sort by name");
        System.out.println("2. Sort by salary");
        System.out.println("3. Employees by department");
        int choice = readInt("Enter choice: ");

        if (choice == 1) {
            SelectionSort.sortByName(employees);
            System.out.println("\nEmployees sorted by name:");
            for (int i = 0; i < employees.length; i++) employees[i].display();
        } else if (choice == 2) {
            SelectionSort.sortBySalary(employees);
            System.out.println("\nEmployees sorted by salary (lowest to highest):");
            for (int i = 0; i < employees.length; i++) employees[i].display();
        } else if (choice == 3) departments.displayDepartments();
        else System.out.println("Invalid choice.");
    }

    private static void loadData() {
        // Departments are loaded first so employee records can be linked to them.
        try (BufferedReader reader = new BufferedReader(new FileReader(DEPARTMENT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) departments.addDepartment(line.trim());
            }
        } catch (IOException e) {
            // The file is created when the program first saves its data.
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(EMPLOYEE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Employee employee = Employee.fromFileLine(line);
                if (employee != null && employeeTree.search(employee.id) == null) {
                    employeeTree.insert(employee);
                    departments.addEmployeeToDepartment(employee);
                }
            }
            System.out.println("Saved employee data loaded.");
        } catch (IOException e) {
            System.out.println("No previous employee file found. Starting with empty records.");
        }
    }

    private static void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EMPLOYEE_FILE))) {
            Employee[] employees = employeeTree.toArray();
            for (int i = 0; i < employees.length; i++) writer.println(employees[i].toFileLine());
        } catch (IOException e) {
            System.out.println("Could not save employees: " + e.getMessage());
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(DEPARTMENT_FILE))) {
            departments.saveNames(writer);
        } catch (IOException e) {
            System.out.println("Could not save departments: " + e.getMessage());
        }
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            System.out.print(message);
            try {
                double value = Double.parseDouble(input.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}

// Employee record used by the BST and other modules.
class Employee {
    int id;
    String name, designation, department, joinDate;
    double salary;
    int leaveBalance;

    Employee(int id, String name, String designation, String department,
             double salary, String joinDate, int leaveBalance) {
        this.id = id;
        this.name = name;
        this.designation = designation;
        this.department = department;
        this.salary = salary;
        this.joinDate = joinDate;
        this.leaveBalance = leaveBalance;
    }

    Employee copy() {
        return new Employee(id, name, designation, department, salary, joinDate, leaveBalance);
    }

    void display() {
        System.out.println("----------------------------------------");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Designation: " + designation);
        System.out.println("Department: " + department);
        System.out.println("Salary: " + salary);
        System.out.println("Joining Date: " + joinDate);
        System.out.println("Leave Balance: " + leaveBalance + " days");
    }

    String toFileLine() {
        return id + "|" + clean(name) + "|" + clean(designation) + "|" + clean(department)
                + "|" + salary + "|" + clean(joinDate) + "|" + leaveBalance;
    }

    static String clean(String value) {
        return value.replace("|", "/");
    }

    static Employee fromFileLine(String line) {
        try {
            String[] parts = line.split("\\|", -1);
            if (parts.length != 7) return null;
            return new Employee(Integer.parseInt(parts[0]), parts[1], parts[2], parts[3],
                    Double.parseDouble(parts[4]), parts[5], Integer.parseInt(parts[6]));
        } catch (Exception e) {
            System.out.println("Skipped an invalid employee record.");
            return null;
        }
    }
}

// Node and manually implemented Binary Search Tree (employee ID is the key).
class EmployeeTreeNode {
    Employee employee;
    EmployeeTreeNode left, right;
    EmployeeTreeNode(Employee employee) { this.employee = employee; }
}

class EmployeeBST {
    private EmployeeTreeNode root;

    void insert(Employee employee) { root = insertNode(root, employee); }

    private EmployeeTreeNode insertNode(EmployeeTreeNode node, Employee employee) {
        if (node == null) return new EmployeeTreeNode(employee);
        if (employee.id < node.employee.id) node.left = insertNode(node.left, employee);
        else if (employee.id > node.employee.id) node.right = insertNode(node.right, employee);
        return node;
    }

    Employee search(int id) {
        EmployeeTreeNode current = root;
        while (current != null) {
            if (id == current.employee.id) return current.employee;
            if (id < current.employee.id) current = current.left;
            else current = current.right;
        }
        return null;
    }

    void delete(int id) { root = deleteNode(root, id); }

    private EmployeeTreeNode deleteNode(EmployeeTreeNode node, int id) {
        if (node == null) return null;
        if (id < node.employee.id) node.left = deleteNode(node.left, id);
        else if (id > node.employee.id) node.right = deleteNode(node.right, id);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            EmployeeTreeNode successor = findMinimum(node.right);
            node.employee = successor.employee;
            node.right = deleteNode(node.right, successor.employee.id);
        }
        return node;
    }

    private EmployeeTreeNode findMinimum(EmployeeTreeNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    Employee[] toArray() {
        Employee[] result = new Employee[count(root)];
        fillInOrder(root, result, new int[]{0});
        return result;
    }

    private int count(EmployeeTreeNode node) {
        if (node == null) return 0;
        return 1 + count(node.left) + count(node.right);
    }

    private void fillInOrder(EmployeeTreeNode node, Employee[] result, int[] index) {
        if (node == null) return;
        fillInOrder(node.left, result, index);
        result[index[0]++] = node.employee.copy();
        fillInOrder(node.right, result, index);
    }
}

class DepartmentEmployeeNode {
    Employee employee;
    DepartmentEmployeeNode next;
    DepartmentEmployeeNode(Employee employee) { this.employee = employee; }
}

class Department {
    String name;
    DepartmentEmployeeNode head;
    Department(String name) { this.name = name; }

    void addEmployee(Employee employee) {
        removeEmployee(employee.id);
        DepartmentEmployeeNode node = new DepartmentEmployeeNode(employee);
        node.next = head;
        head = node;
    }

    void removeEmployee(int id) {
        DepartmentEmployeeNode current = head, previous = null;
        while (current != null) {
            if (current.employee.id == id) {
                if (previous == null) head = current.next;
                else previous.next = current.next;
                return;
            }
            previous = current;
            current = current.next;
        }
    }
}

class DepartmentNode {
    Department department;
    DepartmentNode next;
    DepartmentNode(Department department) { this.department = department; }
}

class DepartmentList {
    private DepartmentNode head;

    boolean departmentExists(String name) {
        DepartmentNode current = head;
        while (current != null) {
            if (current.department.name.equalsIgnoreCase(name)) return true;
            current = current.next;
        }
        return false;
    }

    void addDepartment(String name) {
        if (departmentExists(name)) return;
        DepartmentNode node = new DepartmentNode(new Department(name));
        node.next = head;
        head = node;
    }

    void addEmployeeToDepartment(Employee employee) {
        if (!departmentExists(employee.department)) addDepartment(employee.department);
        DepartmentNode current = head;
        while (current != null) {
            if (current.department.name.equalsIgnoreCase(employee.department)) {
                current.department.addEmployee(employee.copy());
                return;
            }
            current = current.next;
        }
    }

    void removeEmployee(int id) {
        DepartmentNode current = head;
        while (current != null) {
            current.department.removeEmployee(id);
            current = current.next;
        }
    }

    void displayDepartments() {
        if (head == null) {
            System.out.println("No departments found.");
            return;
        }
        DepartmentNode current = head;
        while (current != null) {
            System.out.println("\nDepartment: " + current.department.name);
            displayDepartmentEmployees(current.department);
            current = current.next;
        }
    }

    void displayEmployees(String name) {
        DepartmentNode current = head;
        while (current != null) {
            if (current.department.name.equalsIgnoreCase(name)) {
                displayDepartmentEmployees(current.department);
                return;
            }
            current = current.next;
        }
        System.out.println("Department not found.");
    }

    private void displayDepartmentEmployees(Department department) {
        DepartmentEmployeeNode employeeNode = department.head;
        if (employeeNode == null) {
            System.out.println("No employees assigned.");
            return;
        }
        while (employeeNode != null) {
            System.out.println(employeeNode.employee.id + " - " + employeeNode.employee.name
                    + " (" + employeeNode.employee.designation + ")");
            employeeNode = employeeNode.next;
        }
    }

    void saveNames(PrintWriter writer) {
        DepartmentNode current = head;
        while (current != null) {
            writer.println(current.department.name);
            current = current.next;
        }
    }
}

class LeaveRequest {
    int employeeId, days;
    String fromDate, reason;
    LeaveRequest(int employeeId, String fromDate, int days, String reason) {
        this.employeeId = employeeId;
        this.fromDate = fromDate;
        this.days = days;
        this.reason = reason;
    }
}

class LeaveNode {
    LeaveRequest request;
    LeaveNode next;
    LeaveNode(LeaveRequest request) { this.request = request; }
}

class LeaveQueue {
    private LeaveNode front, rear;

    void enqueue(LeaveRequest request) {
        LeaveNode node = new LeaveNode(request);
        if (rear == null) front = rear = node;
        else { rear.next = node; rear = node; }
    }

    LeaveRequest dequeue() {
        if (front == null) return null;
        LeaveRequest request = front.request;
        front = front.next;
        if (front == null) rear = null;
        return request;
    }

    void display() {
        if (front == null) {
            System.out.println("No pending leave requests.");
            return;
        }
        LeaveNode current = front;
        while (current != null) {
            System.out.println("Employee ID: " + current.request.employeeId
                    + ", Days: " + current.request.days + ", Date: " + current.request.fromDate
                    + ", Reason: " + current.request.reason);
            current = current.next;
        }
    }
}

class Action {
    String type;
    Employee before, after;
    Action(String type, Employee before, Employee after) {
        this.type = type;
        this.before = before;
        this.after = after;
    }
}

class ActionNode {
    Action action;
    ActionNode next;
    ActionNode(Action action) { this.action = action; }
}

class ActionStack {
    private ActionNode top;

    void push(Action action) {
        ActionNode node = new ActionNode(action);
        node.next = top;
        top = node;
    }

    Action pop() {
        if (top == null) return null;
        Action action = top.action;
        top = top.next;
        return action;
    }
}

class SelectionSort {
    static void sortByName(Employee[] employees) {
        for (int i = 0; i < employees.length - 1; i++) {
            int minimum = i;
            for (int j = i + 1; j < employees.length; j++) {
                if (employees[j].name.compareToIgnoreCase(employees[minimum].name) < 0)
                    minimum = j;
            }
            swap(employees, i, minimum);
        }
    }

    static void sortBySalary(Employee[] employees) {
        for (int i = 0; i < employees.length - 1; i++) {
            int minimum = i;
            for (int j = i + 1; j < employees.length; j++) {
                if (employees[j].salary < employees[minimum].salary) minimum = j;
            }
            swap(employees, i, minimum);
        }
    }

    private static void swap(Employee[] employees, int a, int b) {
        Employee temp = employees[a];
        employees[a] = employees[b];
        employees[b] = temp;
    }
}

class PerformanceTest {
    static void run() {
        testSize(1000);
        testSize(10000);
    }

    private static void testSize(int size) {
        Employee[] list = new Employee[size];
        EmployeeBST tree = new EmployeeBST();

        for (int i = 0; i < size; i++) {
            int id = (i * 37) % (size * 10) + 1;
            Employee employee = new Employee(id, "Test" + i, "Staff", "Testing",
                    30000 + i, "01/01/2026", 20);
            list[i] = employee;
            tree.insert(employee);
        }

        int target = list[size - 1].id;
        long startLinear = System.nanoTime();
        Employee foundLinear = null;
        for (int i = 0; i < list.length; i++) {
            if (list[i].id == target) {
                foundLinear = list[i];
                break;
            }
        }
        long linearTime = System.nanoTime() - startLinear;

        long startTree = System.nanoTime();
        Employee foundTree = tree.search(target);
        long treeTime = System.nanoTime() - startTree;

        System.out.println("\nRecords: " + size);
        System.out.println("Linear search: " + linearTime + " ns"
                + (foundLinear != null ? " (record found)" : ""));
        System.out.println("BST search: " + treeTime + " ns"
                + (foundTree != null ? " (record found)" : ""));
        System.out.println("Note: timings vary between runs and computers.");
    }
}
