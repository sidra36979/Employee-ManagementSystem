import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class Employee {
    int id;
    String name, designation, department;
    double salary;
    Employee next;

    Employee(int id, String name, String designation,
             String department, double salary) {
        this.id = id;
        this.name = name;
        this.designation = designation;
        this.department = department;
        this.salary = salary;
        next = null;
    }
}

class EmployeeList {
    Employee head = null;

    boolean add(Employee e) {
        if (search(e.id) != null)
            return false;

        if (head == null) {
            head = e;
        } else {
            Employee temp = head;
            while (temp.next != null)
                temp = temp.next;
            temp.next = e;
        }
        return true;
    }

    Employee search(int id) {
        Employee temp = head;

        while (temp != null) {
            if (temp.id == id)
                return temp;
            temp = temp.next;
        }
        return null;
    }

    boolean delete(int id) {
        if (head == null)
            return false;

        if (head.id == id) {
            head = head.next;
            return true;
        }

        Employee temp = head;

        while (temp.next != null) {
            if (temp.next.id == id) {
                temp.next = temp.next.next;
                return true;
            }
            temp = temp.next;
        }
        return false;
    }

    boolean update(int id, String name, String designation,
                   String department, double salary) {
        Employee e = search(id);

        if (e == null)
            return false;

        e.name = name;
        e.designation = designation;
        e.department = department;
        e.salary = salary;

        return true;
    }
}

public class EmployeeManagementSystem extends JFrame {

    EmployeeList employees = new EmployeeList();

    JTextField idField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField designationField = new JTextField();
    JTextField departmentField = new JTextField();
    JTextField salaryField = new JTextField();

    DefaultTableModel model;
    JTable table;

    EmployeeManagementSystem() {
        setTitle("Employee Management System");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("EMPLOYEE MANAGEMENT SYSTEM");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setHorizontalAlignment(JLabel.CENTER);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Employee Details"));

        form.add(new JLabel("Employee ID:"));
        form.add(idField);

        form.add(new JLabel("Name:"));
        form.add(nameField);

        form.add(new JLabel("Designation:"));
        form.add(designationField);

        form.add(new JLabel("Department:"));
        form.add(departmentField);

        form.add(new JLabel("Salary:"));
        form.add(salaryField);

        JButton addButton = new JButton("Add Employee");
        JButton viewButton = new JButton("View Employees");
        JButton searchButton = new JButton("Search");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear Fields");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(viewButton);
        buttons.add(searchButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Designation",
                         "Department", "Salary"}, 0
        );

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> addEmployee());
        viewButton.addActionListener(e -> viewEmployees());
        searchButton.addActionListener(e -> searchEmployee());
        updateButton.addActionListener(e -> updateEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        clearButton.addActionListener(e -> clearFields());

        setVisible(true);
    }

    void addEmployee() {
        try {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText().trim();
            String designation = designationField.getText().trim();
            String department = departmentField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText());

            if (name.isEmpty() || designation.isEmpty()
                    || department.isEmpty() || salary < 0) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid employee details.");
                return;
            }

            Employee e = new Employee(id, name, designation,
                                      department, salary);

            if (employees.add(e)) {
                JOptionPane.showMessageDialog(this,
                    "Employee added successfully!");
                viewEmployees();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Employee ID already exists!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid ID and salary.");
        }
    }

    void viewEmployees() {
        model.setRowCount(0);

        Employee temp = employees.head;

        while (temp != null) {
            model.addRow(new Object[]{
                temp.id, temp.name, temp.designation,
                temp.department, temp.salary
            });

            temp = temp.next;
        }
    }

    void searchEmployee() {
        try {
            int id = Integer.parseInt(idField.getText());
            Employee e = employees.search(id);

            if (e != null) {
                nameField.setText(e.name);
                designationField.setText(e.designation);
                departmentField.setText(e.department);
                salaryField.setText(String.valueOf(e.salary));

                viewEmployees();

                for (int i = 0; i < model.getRowCount(); i++) {
                    if ((int) model.getValueAt(i, 0) == id) {
                        table.setRowSelectionInterval(i, i);
                        break;
                    }
                }

                JOptionPane.showMessageDialog(this,
                    "Employee found!");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Employee not found!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid Employee ID.");
        }
    }

    void updateEmployee() {
        try {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText().trim();
            String designation = designationField.getText().trim();
            String department = departmentField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText());

            if (name.isEmpty() || designation.isEmpty()
                    || department.isEmpty() || salary < 0) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid employee details.");
                return;
            }

            if (employees.update(id, name, designation,
                                 department, salary)) {
                JOptionPane.showMessageDialog(this,
                    "Employee updated successfully!");
                viewEmployees();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Employee not found!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid ID and salary.");
        }
    }

    void deleteEmployee() {
        try {
            int id = Integer.parseInt(idField.getText());

            if (employees.delete(id)) {
                JOptionPane.showMessageDialog(this,
                    "Employee deleted successfully!");
                viewEmployees();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Employee not found!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid Employee ID.");
        }
    }

    void clearFields() {
        idField.setText("");
        nameField.setText("");
        designationField.setText("");
        departmentField.setText("");
        salaryField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new EmployeeManagementSystem()
        );
    }
}
