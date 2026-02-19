package com.sis.client;

import com.sis.shared.Student;
import com.sis.shared.Exceptions.*;
import com.sis.utils.SISLogger;

import java.rmi.RemoteException;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Client UI Class
 * Swing-based graphical user interface for the Student Information System.
 * Provides a user-friendly interface for all CRUD operations.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class ClientUI extends JFrame {
    
    private static final long serialVersionUID = 1L;
    
    // UI Components
    private JPanel mainPanel;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;
    
    // Form fields
    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField courseField;
    private JTextField phoneField;
    private JTextField addressField;
    
    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton searchButton;
    private JButton refreshButton;
    private JButton loginButton;
    private JButton logoutButton;
    
    // Status label
    private JLabel statusLabel;
    
    // Login dialog
    private JDialog loginDialog;
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    /**
     * Constructor - Creates and initializes the UI
     */
    public ClientUI() {
        // Set frame properties
        setTitle("Student Information System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Create main panel
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        
        // Create UI components
        createMenuBar();
        createTopPanel();
        createCenterPanel();
        createBottomPanel();
        
        // Add main panel to frame
        add(mainPanel);
        
        // Load initial data
        loadAllStudents();
        
        // Update UI based on login status
        updateLoginStatus();
    }
    
    /**
     * Creates the menu bar
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        // Actions menu
        JMenu actionsMenu = new JMenu("Actions");
        JMenuItem refreshItem = new JMenuItem("Refresh Data");
        refreshItem.addActionListener(e -> loadAllStudents());
        JMenuItem clearItem = new JMenuItem("Clear Form");
        clearItem.addActionListener(e -> clearForm());
        actionsMenu.add(refreshItem);
        actionsMenu.add(clearItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        // Add menus to bar
        menuBar.add(fileMenu);
        menuBar.add(actionsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Creates the top panel with search and login
     */
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 245, 245));
        
        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                }
            }
        });
        
        searchTypeCombo = new JComboBox<>(new String[]{"By Name", "By Course", "By Email"});
        
        searchButton = new JButton("Search");
        searchButton.addActionListener(e -> performSearch());
        
        refreshButton = new JButton("Show All");
        refreshButton.addActionListener(e -> loadAllStudents());
        
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        
        // Login panel
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        loginPanel.setBackground(new Color(245, 245, 245));
        
        loginButton = new JButton("Login");
        loginButton.addActionListener(e -> showLoginDialog());
        
        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> performLogout());
        logoutButton.setVisible(false);
        
        loginPanel.add(loginButton);
        loginPanel.add(logoutButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(loginPanel, BorderLayout.EAST);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
    }
    
    /**
     * Creates the center panel with form and table
     */
    private void createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(245, 245, 245));
        
        // Form panel
        JPanel formPanel = createFormPanel();
        
        // Table panel
        JPanel tablePanel = createTablePanel();
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formPanel, tablePanel);
        splitPane.setResizeWeight(0.3);
        splitPane.setDividerLocation(200);
        splitPane.setBorder(null);
        
        centerPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
    }
    
    /**
     * Creates the form panel
     */
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), 
                "Student Details", 
                TitledBorder.LEFT, 
                TitledBorder.TOP
        ));
        formPanel.setBackground(new Color(245, 245, 245));
        
        // Form fields grid
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        fieldsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        fieldsPanel.setBackground(new Color(245, 245, 245));
        
        // ID field (read-only)
        JPanel idPanel = new JPanel(new BorderLayout());
        idPanel.setBackground(new Color(245, 245, 245));
        idPanel.add(new JLabel("ID:"), BorderLayout.WEST);
        idField = new JTextField();
        idField.setEditable(false);
        idField.setBackground(Color.LIGHT_GRAY);
        idPanel.add(idField, BorderLayout.CENTER);
        
        // Name field
        JPanel namePanel = new JPanel(new BorderLayout());
        namePanel.setBackground(new Color(245, 245, 245));
        namePanel.add(new JLabel("Name:*"), BorderLayout.WEST);
        nameField = new JTextField();
        namePanel.add(nameField, BorderLayout.CENTER);
        
        // Email field
        JPanel emailPanel = new JPanel(new BorderLayout());
        emailPanel.setBackground(new Color(245, 245, 245));
        emailPanel.add(new JLabel("Email:*"), BorderLayout.WEST);
        emailField = new JTextField();
        emailPanel.add(emailField, BorderLayout.CENTER);
        
        // Course field
        JPanel coursePanel = new JPanel(new BorderLayout());
        coursePanel.setBackground(new Color(245, 245, 245));
        coursePanel.add(new JLabel("Course:*"), BorderLayout.WEST);
        courseField = new JTextField();
        coursePanel.add(courseField, BorderLayout.CENTER);
        
        // Phone field
        JPanel phonePanel = new JPanel(new BorderLayout());
        phonePanel.setBackground(new Color(245, 245, 245));
        phonePanel.add(new JLabel("Phone:"), BorderLayout.WEST);
        phoneField = new JTextField();
        phonePanel.add(phoneField, BorderLayout.CENTER);
        
        // Address field
        JPanel addressPanel = new JPanel(new BorderLayout());
        addressPanel.setBackground(new Color(245, 245, 245));
        addressPanel.add(new JLabel("Address:"), BorderLayout.WEST);
        addressField = new JTextField();
        addressPanel.add(addressField, BorderLayout.CENTER);
        
        fieldsPanel.add(idPanel);
        fieldsPanel.add(namePanel);
        fieldsPanel.add(emailPanel);
        fieldsPanel.add(coursePanel);
        fieldsPanel.add(phonePanel);
        fieldsPanel.add(addressPanel);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(245, 245, 245));
        
        addButton = new JButton("Add Student");
        addButton.addActionListener(e -> addStudent());
        addButton.setBackground(new Color(100, 180, 100));
        addButton.setForeground(Color.WHITE);
        
        updateButton = new JButton("Update Student");
        updateButton.addActionListener(e -> updateStudent());
        updateButton.setBackground(new Color(100, 150, 220));
        updateButton.setForeground(Color.WHITE);
        updateButton.setEnabled(false);
        
        deleteButton = new JButton("Delete Student");
        deleteButton.addActionListener(e -> deleteStudent());
        deleteButton.setBackground(new Color(220, 100, 100));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setEnabled(false);
        
        clearButton = new JButton("Clear Form");
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        formPanel.add(fieldsPanel, BorderLayout.CENTER);
        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return formPanel;
    }
    
    /**
     * Creates the table panel
     */
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), 
                "Student Records", 
                TitledBorder.LEFT, 
                TitledBorder.TOP
        ));
        tablePanel.setBackground(new Color(245, 245, 245));
        
        // Table model with columns
        String[] columns = {"ID", "Name", "Email", "Course", "Phone", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setReorderingAllowed(false);
        
        // Add row selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectStudentFromTable();
            }
        });
        
        // Add double-click listener
        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = studentTable.getSelectedRow();
                    if (row >= 0) {
                        displayStudentDetails(row);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setPreferredSize(new Dimension(0, 250));
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    /**
     * Creates the bottom panel with status
     */
    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(230, 230, 230));
        bottomPanel.setBorder(new EtchedBorder());
        
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    // ==================== CRUD Operations ====================
    
    /**
     * Adds a new student
     */
    private void addStudent() {
        try {
            // Validate input
            if (!validateInput()) {
                return;
            }
            
            // Create student object
            Student student = new Student();
            student.setName(nameField.getText().trim());
            student.setEmail(emailField.getText().trim());
            student.setCourse(courseField.getText().trim());
            student.setPhone(phoneField.getText().trim());
            student.setAddress(addressField.getText().trim());
            
            // Call remote service
            Student addedStudent = ClientMain.getStudentService().addStudent(student);
            
            // Update table
            loadAllStudents();
            
            // Show success message
            JOptionPane.showMessageDialog(this,
                    "Student added successfully!\nID: " + addedStudent.getId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            setStatus("Student added: " + addedStudent.getName());
            
        } catch (StudentAlreadyExistsException e) {
            showError("Student with this email already exists!");
        } catch (InvalidStudentException e) {
            showError("Invalid input: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Updates an existing student
     */
    private void updateStudent() {
        try {
            String idText = idField.getText();
            if (idText.isEmpty()) {
                showError("Please select a student to update");
                return;
            }
            
            // Validate input
            if (!validateInput()) {
                return;
            }
            
            int studentId = Integer.parseInt(idText);
            
            // Create student object
            Student student = new Student();
            student.setId(studentId);
            student.setName(nameField.getText().trim());
            student.setEmail(emailField.getText().trim());
            student.setCourse(courseField.getText().trim());
            student.setPhone(phoneField.getText().trim());
            student.setAddress(addressField.getText().trim());
            
            // Call remote service
            Student updatedStudent = ClientMain.getStudentService().updateStudent(student);
            
            // Update table
            loadAllStudents();
            
            // Show success message
            JOptionPane.showMessageDialog(this,
                    "Student updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            
            clearForm();
            setStatus("Student updated: " + updatedStudent.getName());
            
        } catch (StudentNotFoundException e) {
            showError("Student not found!");
        } catch (InvalidStudentException e) {
            showError("Invalid input: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Deletes a student
     */
    private void deleteStudent() {
        try {
            String idText = idField.getText();
            if (idText.isEmpty()) {
                showError("Please select a student to delete");
                return;
            }
            
            int studentId = Integer.parseInt(idText);
            String studentName = nameField.getText();
            
            // Confirm deletion
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete student: " + studentName + "?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            // Call remote service
            boolean deleted = ClientMain.getStudentService().deleteStudent(studentId);
            
            if (deleted) {
                // Update table
                loadAllStudents();
                
                // Show success message
                JOptionPane.showMessageDialog(this,
                        "Student deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                
                clearForm();
                setStatus("Student deleted: " + studentName);
            } else {
                showError("Failed to delete student");
            }
            
        } catch (StudentNotFoundException e) {
            showError("Student not found!");
        } catch (InvalidStudentException e) {
            showError("Invalid student data: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Loads all students from the server
     */
    private void loadAllStudents() {
        try {
            List<Student> students = ClientMain.getStudentService().getAllStudents();
            updateTable(students);
            setStatus("Loaded " + students.size() + " students");
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Performs search operation
     */
    private void performSearch() {
        try {
            String searchText = searchField.getText().trim();
            List<Student> students;
            
            if (searchText.isEmpty()) {
                loadAllStudents();
                return;
            }
            
            String searchType = (String) searchTypeCombo.getSelectedItem();
            
            switch (searchType) {
                case "By Name":
                    students = ClientMain.getStudentService().searchStudentByName(searchText);
                    break;
                case "By Course":
                    students = ClientMain.getStudentService().searchStudentByCourse(searchText);
                    break;
                case "By Email":
                    Student student = ClientMain.getStudentService().getStudentByEmail(searchText);
                    students = student != null ? new ArrayList<Student>() {{
                        add(student);
                    }} : new ArrayList<>();
                    break;
                default:
                    students = ClientMain.getStudentService().getAllStudents();
            }
            
            updateTable(students);
            setStatus("Found " + students.size() + " students");
            
        } catch (InvalidStudentException e) {
            showError("Invalid search input: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Validates form input
     * 
     * @return boolean True if valid
     */
    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Name is required");
            nameField.requestFocus();
            return false;
        }
        
        if (emailField.getText().trim().isEmpty()) {
            showError("Email is required");
            emailField.requestFocus();
            return false;
        }
        
        if (courseField.getText().trim().isEmpty()) {
            showError("Course is required");
            courseField.requestFocus();
            return false;
        }
        
        // Basic email validation
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            showError("Invalid email format");
            emailField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Updates the table with student data
     * 
     * @param students List of students to display
     */
    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0);
        
        for (Student student : students) {
            Object[] row = {
                    student.getId(),
                    student.getName(),
                    student.getEmail(),
                    student.getCourse(),
                    student.getPhone() != null ? student.getPhone() : "",
                    student.getAddress() != null ? student.getAddress() : ""
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Selects a student from the table and fills the form
     */
    private void selectStudentFromTable() {
        int row = studentTable.getSelectedRow();
        if (row >= 0) {
            displayStudentDetails(row);
        }
    }
    
    /**
     * Displays student details in the form
     * 
     * @param row Row index
     */
    private void displayStudentDetails(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        emailField.setText(tableModel.getValueAt(row, 2).toString());
        courseField.setText(tableModel.getValueAt(row, 3).toString());
        phoneField.setText(tableModel.getValueAt(row, 4).toString());
        addressField.setText(tableModel.getValueAt(row, 5).toString());
        
        // Enable update and delete buttons
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }
    
    /**
     * Clears the form
     */
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        courseField.setText("");
        phoneField.setText("");
        addressField.setText("");
        
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        studentTable.clearSelection();
    }
    
    /**
     * Updates UI based on login status
     */
    private void updateLoginStatus() {
        boolean loggedIn = ClientMain.isLoggedIn();
        
        loginButton.setVisible(!loggedIn);
        logoutButton.setVisible(loggedIn);
        
        if (loggedIn) {
            loginButton.setText("Logged in as: " + ClientMain.getCurrentUser());
            loginButton.setEnabled(false);
        } else {
            loginButton.setText("Login");
            loginButton.setEnabled(true);
        }
    }
    
    /**
     * Shows the login dialog
     */
    private void showLoginDialog() {
        if (loginDialog == null) {
            createLoginDialog();
        }
        
        usernameField.setText("");
        passwordField.setText("");
        loginDialog.setVisible(true);
    }
    
    /**
     * Creates the login dialog
     */
    private void createLoginDialog() {
        loginDialog = new JDialog(this, "Login", true);
        loginDialog.setSize(350, 200);
        loginDialog.setLocationRelativeTo(this);
        loginDialog.setResizable(false);
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);
        
        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);
        
        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> performLogin());
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> loginDialog.setVisible(false));
        
        panel.add(loginBtn);
        panel.add(cancelBtn);
        
        loginDialog.add(panel);
        
        // Enter key support
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
    }
    
    /**
     * Performs login
     */
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password");
            return;
        }
        
        try {
            String role = ClientMain.getStudentService().login(username, password);
            
            ClientMain.setCurrentUser(username);
            ClientMain.setCurrentUserRole(role);
            
            loginDialog.setVisible(false);
            updateLoginStatus();
            
            setStatus("Logged in as: " + username + " (" + role + ")");
            
            JOptionPane.showMessageDialog(this,
                    "Welcome, " + username + "!\nRole: " + role,
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            
        } catch (AuthenticationException e) {
            showError("Invalid username or password");
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Performs logout
     */
    private void performLogout() {
        String username = ClientMain.getCurrentUser();
        ClientMain.logout();
        updateLoginStatus();
        setStatus("Logged out");
        
        JOptionPane.showMessageDialog(this,
                "Goodbye, " + username + "!",
                "Logged Out",
                JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Shows the about dialog
     */
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Student Information System\n\n" +
                        "Version: 1.0.0\n" +
                        "A distributed system using Java RMI\n\n" +
                        "Features:\n" +
                        "- Add, Update, Delete students\n" +
                        "- Search by name, course, or email\n" +
                        "- Role-based authentication\n" +
                        "- MySQL database storage",
                "About",
                JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Sets the status message
     * 
     * @param message Status message
     */
    private void setStatus(String message) {
        statusLabel.setText(message);
        SISLogger.info("UI Status: " + message);
    }
    
    /**
     * Shows an error message
     * 
     * @param message Error message
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
        setStatus("Error: " + message);
    }
}


