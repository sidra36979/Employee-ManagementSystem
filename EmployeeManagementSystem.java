import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class Employee {
    int id;
    String name, designation, department;
    double salary;
    int leaveBalance = 20;

    Employee(int id, String name, String designation, String department, double salary) {
        this.id = id; this.name = name; this.designation = designation;
        this.department = department; this.salary = salary;
    }
    Employee copy() {
        Employee e = new Employee(id, name, designation, department, salary);
        e.leaveBalance = leaveBalance;
        return e;
    }
    String toFileLine() {
        return id + "|" + clean(name) + "|" + clean(designation) + "|" + clean(department) + "|" + salary + "|" + leaveBalance;
    }
    static String clean(String s) { return s.replace("|", "/").replace("\n", " "); }
}

class EmployeeNode {
    Employee data;
    EmployeeNode left, right;
    EmployeeNode(Employee e) { data = e; }
}

class EmployeeTree {
    EmployeeNode root;
    Employee search(int id) {
        EmployeeNode p = root;
        while (p != null) {
            if (id == p.data.id) return p.data;
            p = id < p.data.id ? p.left : p.right;
        }
        return null;
    }
    boolean add(Employee e) {
        if (search(e.id) != null) return false;
        root = insert(root, e); return true;
    }
    EmployeeNode insert(EmployeeNode p, Employee e) {
        if (p == null) return new EmployeeNode(e);
        if (e.id < p.data.id) p.left = insert(p.left, e);
        else if (e.id > p.data.id) p.right = insert(p.right, e);
        return p;
    }
    void delete(int id) { root = remove(root, id); }
    EmployeeNode remove(EmployeeNode p, int id) {
        if (p == null) return null;
        if (id < p.data.id) p.left = remove(p.left, id);
        else if (id > p.data.id) p.right = remove(p.right, id);
        else {
            if (p.left == null) return p.right;
            if (p.right == null) return p.left;
            EmployeeNode s = p.right;
            while (s.left != null) s = s.left;
            p.data = s.data;
            p.right = remove(p.right, s.data.id);
        }
        return p;
    }
    void inOrder(EmployeeNode p, Employee[] a, int[] index) {
        if (p == null) return;
        inOrder(p.left, a, index); a[index[0]++] = p.data; inOrder(p.right, a, index);
    }
    Employee[] toArray() {
        Employee[] a = new Employee[count(root)];
        inOrder(root, a, new int[]{0}); return a;
    }
    int count(EmployeeNode p) { return p == null ? 0 : 1 + count(p.left) + count(p.right); }
    void clear() { root = null; }
    void buildBalanced(Employee[] a, int low, int high) {
        if (low > high) return;
        int mid = (low + high) / 2; add(a[mid]);
        buildBalanced(a, low, mid - 1); buildBalanced(a, mid + 1, high);
    }
}

class DepartmentEmployee {
    int employeeId;
    DepartmentEmployee next;
    DepartmentEmployee(int id) { employeeId = id; }
}
class DepartmentNode {
    String name;
    DepartmentEmployee employees;
    DepartmentNode next;
    DepartmentNode(String name) { this.name = name; }
}
class DepartmentList {
    DepartmentNode head;
    DepartmentNode find(String name) {
        DepartmentNode p = head;
        while (p != null) { if (p.name.equalsIgnoreCase(name)) return p; p = p.next; }
        return null;
    }
    boolean add(String name) {
        if (name.trim().isEmpty() || find(name) != null) return false;
        DepartmentNode n = new DepartmentNode(name.trim());
        if (head == null) head = n;
        else { DepartmentNode p = head; while (p.next != null) p = p.next; p.next = n; }
        return true;
    }
    void ensure(String name) { if (find(name) == null) add(name); }
    void assign(String department, int id) {
        ensure(department); removeEmployee(id);
        DepartmentNode d = find(department);
        DepartmentEmployee n = new DepartmentEmployee(id); n.next = d.employees; d.employees = n;
    }
    void removeEmployee(int id) {
        DepartmentNode d = head;
        while (d != null) {
            DepartmentEmployee p = d.employees, prev = null;
            while (p != null) {
                if (p.employeeId == id) { if (prev == null) d.employees = p.next; else prev.next = p.next; break; }
                prev = p; p = p.next;
            }
            d = d.next;
        }
    }
    void rebuild(Employee[] employees) {
        DepartmentNode d = head;
        while (d != null) { d.employees = null; d = d.next; }
        for (Employee e : employees) assign(e.department, e.id);
    }
    int count(String department) {
        DepartmentNode d = find(department); int c = 0;
        if (d != null) { DepartmentEmployee p = d.employees; while (p != null) { c++; p = p.next; } }
        return c;
    }
    void deleteIfEmpty(String name) {
        DepartmentNode p = head, prev = null;
        while (p != null) {
            if (p.name.equalsIgnoreCase(name) && p.employees == null) {
                if (prev == null) head = p.next; else prev.next = p.next; return;
            }
            prev = p; p = p.next;
        }
    }
}

class LeaveRequest {
    int employeeId, days;
    String date, reason;
    LeaveRequest next;
    LeaveRequest(int id, String date, int days, String reason) {
        employeeId = id; this.date = date; this.days = days; this.reason = reason;
    }
}
class LeaveQueue {
    LeaveRequest front, rear;
    void enqueue(LeaveRequest r) {
        if (rear == null) front = rear = r;
        else { rear.next = r; rear = r; }
    }
    LeaveRequest dequeue() {
        if (front == null) return null;
        LeaveRequest r = front; front = front.next;
        if (front == null) rear = null;
        r.next = null; return r;
    }
}

class UndoAction {
    String type;
    Employee before, after;
    UndoAction next;
    UndoAction(String type, Employee before, Employee after) {
        this.type = type; this.before = before == null ? null : before.copy();
        this.after = after == null ? null : after.copy();
    }
}
class UndoStack {
    UndoAction top;
    void push(UndoAction a) { a.next = top; top = a; }
    UndoAction pop() { if (top == null) return null; UndoAction a = top; top = top.next; a.next = null; return a; }
}

public class EmployeeManagementSystem extends JFrame {
    EmployeeTree tree = new EmployeeTree();
    DepartmentList departments = new DepartmentList();
    LeaveQueue leaveQueue = new LeaveQueue();
    UndoStack undoStack = new UndoStack();
    final String EMPLOYEE_FILE = "employees.txt", DEPARTMENT_FILE = "departments.txt";
    CardLayout cards = new CardLayout();
    JPanel mainPanel = new JPanel(cards);
    Color navy = new Color(27, 43, 69), blue = new Color(48, 105, 180), pale = new Color(242, 246, 251);

    JTextField idField = new JTextField(), nameField = new JTextField(), designationField = new JTextField();
    JTextField departmentField = new JTextField(), salaryField = new JTextField();
    DefaultTableModel employeeModel, departmentModel, leaveModel;
    JTable employeeTable, departmentTable, leaveTable;
    JLabel totalEmployees = new JLabel("0"), totalDepartments = new JLabel("0"), averageSalary = new JLabel("0.00"), pendingLeaves = new JLabel("0");
    JTextField deptNameField = new JTextField(), assignIdField = new JTextField(), assignDeptField = new JTextField();
    JTextField leaveIdField = new JTextField(), leaveDateField = new JTextField(), leaveDaysField = new JTextField(), leaveReasonField = new JTextField();

    EmployeeManagementSystem() {
        loadData();
        setTitle("Employee Management System"); setSize(1120, 720);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() { public void windowClosing(WindowEvent e) { saveData(); dispose(); } });
        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        mainPanel.add(dashboardPage(), "Dashboard");
        mainPanel.add(employeePage(), "Employees");
        mainPanel.add(departmentPage(), "Departments");
        mainPanel.add(leavePage(), "Leaves");
        mainPanel.add(reportPage(), "Reports");
        add(mainPanel, BorderLayout.CENTER);
        refreshAll(); setVisible(true);
    }

    JPanel createSidebar() {
        JPanel side = new JPanel(); side.setBackground(navy); side.setPreferredSize(new Dimension(205, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("  EMS  |  ADMIN"); brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 21)); brand.setBorder(BorderFactory.createEmptyBorder(28, 8, 30, 5)); side.add(brand);
        String[] names = {"Dashboard", "Employees", "Departments", "Leave Management", "Reports"};
        String[] keys = {"Dashboard", "Employees", "Departments", "Leaves", "Reports"};
        for (int i = 0; i < names.length; i++) {
            final String key = keys[i]; JButton b = new JButton(names[i]);
            b.setMaximumSize(new Dimension(190, 45)); b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setForeground(Color.WHITE); b.setBackground(navy); b.setFocusPainted(false); b.setBorderPainted(false);
            b.setFont(new Font("Arial", Font.PLAIN, 15)); b.addActionListener(e -> { cards.show(mainPanel, key); refreshAll(); });
            side.add(b); side.add(Box.createVerticalStrut(7));
        }
        side.add(Box.createVerticalGlue());
        JButton undo = new JButton("Undo Last Action"); undo.addActionListener(e -> undo());
        JButton exit = new JButton("Save & Exit"); exit.addActionListener(e -> { saveData(); dispose(); });
        for (JButton b : new JButton[]{undo, exit}) { b.setMaximumSize(new Dimension(190, 42)); b.setAlignmentX(Component.CENTER_ALIGNMENT); side.add(b); side.add(Box.createVerticalStrut(10)); }
        side.setBorder(BorderFactory.createEmptyBorder(0, 7, 15, 7)); return side;
    }

    JPanel page(String title) {
        JPanel p = new JPanel(new BorderLayout(15, 15)); p.setBackground(pale); p.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
        JLabel h = new JLabel(title); h.setFont(new Font("Arial", Font.BOLD, 25)); h.setForeground(navy); p.add(h, BorderLayout.NORTH); return p;
    }
    JPanel dashboardPage() {
        JPanel p = page("Dashboard"); JPanel body = new JPanel(new BorderLayout(15, 20)); body.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 15)); stats.setOpaque(false);
        stats.add(statCard("Total Employees", totalEmployees)); stats.add(statCard("Departments", totalDepartments));
        stats.add(statCard("Average Salary", averageSalary)); stats.add(statCard("Pending Leaves", pendingLeaves));
        JPanel welcome = new JPanel(new BorderLayout()); welcome.setBackground(Color.WHITE); welcome.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JLabel msg = new JLabel("Welcome to the Employee Management System"); msg.setFont(new Font("Arial", Font.BOLD, 20));
        JLabel sub = new JLabel("Use the navigation menu to manage employees, departments, leave requests and reports.");
        sub.setFont(new Font("Arial", Font.PLAIN, 14)); JPanel text = new JPanel(new GridLayout(2, 1, 5, 5)); text.setOpaque(false); text.add(msg); text.add(sub); welcome.add(text, BorderLayout.NORTH);
        JButton add = new JButton("Add New Employee"); add.addActionListener(e -> { cards.show(mainPanel, "Employees"); });
        welcome.add(add, BorderLayout.SOUTH); body.add(stats, BorderLayout.NORTH); body.add(welcome, BorderLayout.CENTER); p.add(body, BorderLayout.CENTER); return p;
    }
    JPanel statCard(String title, JLabel value) {
        JPanel c = new JPanel(new GridLayout(2, 1, 5, 5)); c.setBackground(Color.WHITE); c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,230,237)), BorderFactory.createEmptyBorder(18,18,18,18)));
        JLabel t = new JLabel(title); t.setForeground(Color.GRAY); t.setFont(new Font("Arial", Font.PLAIN, 14)); value.setFont(new Font("Arial", Font.BOLD, 25)); value.setForeground(blue); c.add(t); c.add(value); return c;
    }

    JPanel employeePage() {
        JPanel p = page("Employee Management"); JPanel body = new JPanel(new BorderLayout(12, 12)); body.setOpaque(false);
        JPanel form = new JPanel(new GridLayout(5, 4, 8, 8)); form.setBackground(Color.WHITE); form.setBorder(BorderFactory.createTitledBorder("Employee Details"));
        form.add(new JLabel("Employee ID")); form.add(idField); form.add(new JLabel("Full Name")); form.add(nameField);
        form.add(new JLabel("Designation")); form.add(designationField); form.add(new JLabel("Department")); form.add(departmentField);
        form.add(new JLabel("Salary")); form.add(salaryField);
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete"), search = new JButton("Search ID"), clear = new JButton("Clear"), view = new JButton("View All");
        add.addActionListener(e -> addEmployee()); update.addActionListener(e -> updateEmployee()); delete.addActionListener(e -> deleteEmployee());
        search.addActionListener(e -> searchEmployee()); clear.addActionListener(e -> clearEmployeeFields()); view.addActionListener(e -> refreshEmployees());
        form.add(add); form.add(update); form.add(delete); form.add(search); form.add(clear); form.add(view);
        employeeModel = new DefaultTableModel(new String[]{"ID", "Name", "Designation", "Department", "Salary", "Leave Balance"}, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        employeeTable = new JTable(employeeModel); employeeTable.setRowHeight(25); employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && employeeTable.getSelectedRow() >= 0) fillEmployeeFields(); });
        body.add(form, BorderLayout.NORTH); body.add(new JScrollPane(employeeTable), BorderLayout.CENTER); p.add(body, BorderLayout.CENTER); return p;
    }

    JPanel departmentPage() {
        JPanel p = page("Department Management"); JPanel body = new JPanel(new BorderLayout(12, 12)); body.setOpaque(false);
        JPanel controls = new JPanel(new GridLayout(2, 4, 8, 8)); controls.setBackground(Color.WHITE); controls.setBorder(BorderFactory.createTitledBorder("Department Actions"));
        JButton add = new JButton("Add Department"), assign = new JButton("Assign / Transfer Employee"), show = new JButton("Refresh Departments");
        controls.add(new JLabel("New Department")); controls.add(deptNameField); controls.add(add); controls.add(show);
        controls.add(new JLabel("Employee ID")); controls.add(assignIdField); controls.add(new JLabel("Department Name")); controls.add(assignDeptField);
        add.addActionListener(e -> addDepartment()); assign.addActionListener(e -> assignDepartment()); show.addActionListener(e -> refreshDepartments());
        JButton assignButton = assign; JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT)); bottom.setOpaque(false); bottom.add(assignButton);
        departmentModel = new DefaultTableModel(new String[]{"Department", "Number of Employees", "Employee IDs"}, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        departmentTable = new JTable(departmentModel); departmentTable.setRowHeight(25);
        body.add(controls, BorderLayout.NORTH); body.add(new JScrollPane(departmentTable), BorderLayout.CENTER); body.add(bottom, BorderLayout.SOUTH); p.add(body, BorderLayout.CENTER); return p;
    }

    JPanel leavePage() {
        JPanel p = page("Leave Management"); JPanel body = new JPanel(new BorderLayout(12, 12)); body.setOpaque(false);
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8)); form.setBackground(Color.WHITE); form.setBorder(BorderFactory.createTitledBorder("New Leave Request"));
        form.add(new JLabel("Employee ID")); form.add(leaveIdField); form.add(new JLabel("Date")); form.add(leaveDateField);
        form.add(new JLabel("Number of Days")); form.add(leaveDaysField); form.add(new JLabel("Reason")); form.add(leaveReasonField);
        JButton submit = new JButton("Submit Request"), approve = new JButton("Approve Next"), reject = new JButton("Reject Next"), refresh = new JButton("Refresh Queue");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT)); actions.setOpaque(false); actions.add(submit); actions.add(approve); actions.add(reject); actions.add(refresh);
        submit.addActionListener(e -> submitLeave()); approve.addActionListener(e -> processLeave(true)); reject.addActionListener(e -> processLeave(false)); refresh.addActionListener(e -> refreshLeaves());
        leaveModel = new DefaultTableModel(new String[]{"Employee ID", "Date", "Days", "Reason", "Status"}, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        leaveTable = new JTable(leaveModel); leaveTable.setRowHeight(25);
        JPanel north = new JPanel(new BorderLayout()); north.setOpaque(false); north.add(form, BorderLayout.CENTER); north.add(actions, BorderLayout.SOUTH);
        body.add(north, BorderLayout.NORTH); body.add(new JScrollPane(leaveTable), BorderLayout.CENTER); p.add(body, BorderLayout.CENTER); return p;
    }

    JPanel reportPage() {
        JPanel p = page("Reports & Performance"); JPanel body = new JPanel(new BorderLayout(15, 15)); body.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT)); buttons.setBackground(Color.WHITE);
        JButton nameSort = new JButton("Sort by Name"), salarySort = new JButton("Sort by Salary"), performance = new JButton("Performance Comparison");
        buttons.add(nameSort); buttons.add(salarySort); buttons.add(performance);
        nameSort.addActionListener(e -> showSortedReport(true)); salarySort.addActionListener(e -> showSortedReport(false)); performance.addActionListener(e -> performanceTest());
        JTextArea info = new JTextArea("Reports use Selection Sort. Performance Comparison measures Linear Search against Binary Search Tree search for 1,000 and 10,000 records.\n\nSelect an option above to display its results.");
        info.setEditable(false); info.setFont(new Font("Monospaced", Font.PLAIN, 14)); info.setBackground(Color.WHITE); info.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        body.add(buttons, BorderLayout.NORTH); body.add(new JScrollPane(info), BorderLayout.CENTER); p.add(body, BorderLayout.CENTER);
        reportArea = info; return p;
    }
    JTextArea reportArea;

    void addEmployee() {
        Employee e = readEmployee(); if (e == null) return;
        if (!tree.add(e)) { message("Employee ID already exists."); return; }
        departments.assign(e.department, e.id); undoStack.push(new UndoAction("ADD", null, e));
        refreshAll(); clearEmployeeFields(); message("Employee added successfully.");
    }
    Employee readEmployee() {
        try {
            int id = Integer.parseInt(idField.getText().trim()); String name = nameField.getText().trim();
            String designation = designationField.getText().trim(), department = departmentField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());
            if (id <= 0 || name.isEmpty() || designation.isEmpty() || department.isEmpty() || salary < 0 || !Double.isFinite(salary)) throw new Exception();
            return new Employee(id, name, designation, department, salary);
        } catch (Exception ex) { message("Enter a positive ID, valid salary and complete employee details."); return null; }
    }
    void updateEmployee() {
        try {
            int id = Integer.parseInt(idField.getText().trim()); Employee old = tree.search(id); if (old == null) { message("Employee not found."); return; }
            Employee fresh = readEmployee(); if (fresh == null) return; fresh.id = id; fresh.leaveBalance = old.leaveBalance;
            undoStack.push(new UndoAction("UPDATE", old, fresh)); tree.delete(id); tree.add(fresh); departments.assign(fresh.department, id);
            refreshAll(); clearEmployeeFields(); message("Employee updated successfully.");
        } catch (Exception ex) { message("Enter a valid Employee ID."); }
    }
    void deleteEmployee() {
        try {
            int id = Integer.parseInt(idField.getText().trim()); Employee old = tree.search(id);
            if (old == null) { message("Employee not found."); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete employee " + old.name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            undoStack.push(new UndoAction("DELETE", old, null)); tree.delete(id); departments.removeEmployee(id); refreshAll(); clearEmployeeFields(); message("Employee deleted.");
        } catch (Exception ex) { message("Enter a valid Employee ID."); }
    }
    void searchEmployee() {
        try {
            int id = Integer.parseInt(idField.getText().trim()); Employee e = tree.search(id);
            if (e == null) { message("Employee not found."); return; }
            showEmployee(e); refreshEmployees();
            for (int i = 0; i < employeeModel.getRowCount(); i++) if ((int)employeeModel.getValueAt(i,0) == id) { employeeTable.setRowSelectionInterval(i,i); break; }
        } catch (Exception ex) { message("Enter a valid Employee ID."); }
    }
    void showEmployee(Employee e) {
        idField.setText(String.valueOf(e.id)); nameField.setText(e.name); designationField.setText(e.designation);
        departmentField.setText(e.department); salaryField.setText(String.valueOf(e.salary));
    }
    void fillEmployeeFields() {
        int r = employeeTable.getSelectedRow(); if (r < 0) return;
        Employee e = tree.search((int)employeeModel.getValueAt(r, 0)); if (e != null) showEmployee(e);
    }
    void clearEmployeeFields() { idField.setText(""); nameField.setText(""); designationField.setText(""); departmentField.setText(""); salaryField.setText(""); employeeTable.clearSelection(); }

    void addDepartment() {
        String name = deptNameField.getText().trim();
        if (departments.add(name)) { deptNameField.setText(""); refreshAll(); message("Department added."); }
        else message("Enter a department name that does not already exist.");
    }
    void assignDepartment() {
        try {
            int id = Integer.parseInt(assignIdField.getText().trim()); String dept = assignDeptField.getText().trim();
            Employee e = tree.search(id); if (e == null) { message("Employee not found."); return; }
            if (dept.isEmpty()) { message("Enter a department name."); return; }
            Employee old = e.copy(), fresh = e.copy(); fresh.department = dept;
            undoStack.push(new UndoAction("UPDATE", old, fresh)); e.department = dept; departments.assign(dept, id);
            refreshAll(); message("Employee department updated.");
        } catch (Exception ex) { message("Enter a valid employee ID and department."); }
    }
    void submitLeave() {
        try {
            int id = Integer.parseInt(leaveIdField.getText().trim()), days = Integer.parseInt(leaveDaysField.getText().trim());
            String date = leaveDateField.getText().trim(), reason = leaveReasonField.getText().trim(); Employee e = tree.search(id);
            if (e == null || days <= 0 || date.isEmpty() || reason.isEmpty()) { message("Enter a valid employee ID, date, days and reason."); return; }
            leaveQueue.enqueue(new LeaveRequest(id, date, days, reason));
            leaveIdField.setText(""); leaveDateField.setText(""); leaveDaysField.setText(""); leaveReasonField.setText(""); refreshAll(); message("Leave request added to the queue.");
        } catch (Exception ex) { message("Enter valid leave request details."); }
    }
    void processLeave(boolean approve) {
        LeaveRequest r = leaveQueue.dequeue(); if (r == null) { message("There are no pending leave requests."); return; }
        Employee e = tree.search(r.employeeId); String status;
        if (approve && e != null && e.leaveBalance >= r.days) { e.leaveBalance -= r.days; status = "Approved"; }
        else status = approve ? "Rejected (insufficient balance)" : "Rejected";
        refreshLeaves(); refreshDashboard();
        message("Request processed: " + status);
    }
    void undo() {
        UndoAction a = undoStack.pop(); if (a == null) { message("There is no action to undo."); return; }
        if (a.type.equals("ADD")) { tree.delete(a.after.id); departments.removeEmployee(a.after.id); }
        else if (a.type.equals("DELETE")) { tree.add(a.before.copy()); departments.assign(a.before.department, a.before.id); }
        else if (a.type.equals("UPDATE")) { tree.delete(a.after.id); tree.add(a.before.copy()); departments.assign(a.before.department, a.before.id); }
        refreshAll(); message("Last employee operation has been undone.");
    }

    void refreshAll() { refreshEmployees(); refreshDepartments(); refreshLeaves(); refreshDashboard(); }
    void refreshEmployees() {
        if (employeeModel == null) return; employeeModel.setRowCount(0);
        for (Employee e : tree.toArray()) employeeModel.addRow(new Object[]{e.id,e.name,e.designation,e.department,String.format("%.2f",e.salary),e.leaveBalance});
    }
    void refreshDepartments() {
        if (departmentModel == null) return; departmentModel.setRowCount(0);
        DepartmentNode d = departments.head;
        while (d != null) {
            StringBuilder ids = new StringBuilder(); DepartmentEmployee p = d.employees;
            while (p != null) { if (ids.length() > 0) ids.append(", "); ids.append(p.employeeId); p = p.next; }
            departmentModel.addRow(new Object[]{d.name, departments.count(d.name), ids.toString()}); d = d.next;
        }
    }
    void refreshLeaves() {
        if (leaveModel == null) return;
        leaveModel.setRowCount(0);
        LeaveRequest r = leaveQueue.front;
        while (r != null) {
            leaveModel.addRow(new Object[]{r.employeeId, r.date, r.days, r.reason, "Pending"});
            r = r.next;
        }
    }
    void refreshDashboard() {
        if (totalEmployees == null) return; Employee[] a = tree.toArray(); double total = 0;
        for (Employee e : a) total += e.salary;
        int dCount = 0; DepartmentNode d = departments.head; while (d != null) { dCount++; d = d.next; }
        int lCount = 0; LeaveRequest r = leaveQueue.front; while (r != null) { lCount++; r = r.next; }
        totalEmployees.setText(String.valueOf(a.length)); totalDepartments.setText(String.valueOf(dCount));
        averageSalary.setText(a.length == 0 ? "0.00" : String.format("%.2f", total / a.length)); pendingLeaves.setText(String.valueOf(lCount));
    }
    void showSortedReport(boolean byName) {
        Employee[] a = tree.toArray();
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                int cmp = byName ? a[j].name.compareToIgnoreCase(a[min].name) : Double.compare(a[j].salary, a[min].salary);
                if (cmp < 0) min = j;
            }
            Employee temp = a[i]; a[i] = a[min]; a[min] = temp;
        }
        StringBuilder out = new StringBuilder("EMPLOYEE REPORT - SORTED BY " + (byName ? "NAME" : "SALARY") + "\n\n");
        for (Employee e : a) out.append(e.id).append(" | ").append(e.name).append(" | ").append(e.department).append(" | ").append(String.format("%.2f",e.salary)).append("\n");
        reportArea.setText(out.toString());
    }
    void performanceTest() {
        StringBuilder out = new StringBuilder("LINEAR SEARCH vs BST SEARCH\nTimes are measured in nanoseconds and vary by computer.\n\n");
        for (int n : new int[]{1000, 10000}) {
            Employee[] data = new Employee[n];
            for (int i = 0; i < n; i++) data[i] = new Employee(i + 1, "Test " + (i + 1), "Staff", "Test", 30000 + i);
            EmployeeTree testTree = new EmployeeTree(); testTree.buildBalanced(data, 0, n - 1);
            int target = n;
            long start = System.nanoTime(); Employee found = null;
            for (Employee e : data) if (e.id == target) { found = e; break; }
            long linear = System.nanoTime() - start;
            start = System.nanoTime(); Employee bstFound = testTree.search(target); long bst = System.nanoTime() - start;
            out.append("Records: ").append(n).append("\nLinear Search: ").append(linear).append(" ns\nBST Search: ").append(bst).append(" ns\n\n");
        }
        reportArea.setText(out.toString());
    }
    void message(String s) { JOptionPane.showMessageDialog(this, s); }

    void loadData() {
        try (BufferedReader br = new BufferedReader(new FileReader(DEPARTMENT_FILE))) {
            String line; while ((line = br.readLine()) != null) departments.add(line.trim());
        } catch (IOException ignored) { }
        try (BufferedReader br = new BufferedReader(new FileReader(EMPLOYEE_FILE))) {
            String line; while ((line = br.readLine()) != null) {
                String[] x = line.split("\\|", -1);
                if (x.length >= 5) {
                    Employee e = new Employee(Integer.parseInt(x[0]), x[1], x[2], x[3], Double.parseDouble(x[4]));
                    if (x.length >= 6) e.leaveBalance = Integer.parseInt(x[5]);
                    tree.add(e);
                }
            }
        } catch (Exception ex) { System.out.println("Could not load employee data: " + ex.getMessage()); }
        departments.rebuild(tree.toArray());
    }
    void saveData() {
        try (PrintWriter w = new PrintWriter(new FileWriter(EMPLOYEE_FILE))) {
            for (Employee e : tree.toArray()) w.println(e.toFileLine());
        } catch (IOException ex) { message("Could not save employees: " + ex.getMessage()); }
        try (PrintWriter w = new PrintWriter(new FileWriter(DEPARTMENT_FILE))) {
            DepartmentNode d = departments.head; while (d != null) { w.println(d.name); d = d.next; }
        } catch (IOException ex) { message("Could not save departments: " + ex.getMessage()); }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeManagementSystem());
    }
}
