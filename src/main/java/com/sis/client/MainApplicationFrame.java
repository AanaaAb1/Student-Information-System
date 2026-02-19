package com.sis.client;

import com.sis.shared.Student;
import com.sis.shared.Exceptions.*;
import com.sis.utils.SISLogger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

/**
 * Main Application Frame for Student Information System
 * Provides the main interface after successful login
 */
public class MainApplicationFrame extends JFrame {
    
    private static final long serialVersionUID = 1L;
    
    private String currentUser;
    private String userRole;
    
    // UI Components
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
    private JTextArea addressField;
    
    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton searchButton;
    private JButton refreshButton;
    
    // Status components
    private JLabel statusLabel;
    private JLabel userLabel;
    
    public MainApplicationFrame(String username, String role) {
        this.currentUser = username;
        this.userRole = role;
        
        initializeUI();
        setupEventHandlers();
        loadAllStudents();
        updateUIBasedOnRole();
    }
    
    private void initializeUI() {
        setTitle("Student Information System - Main Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 249, 250));
        
        // Create components
        JPanel headerPanel = createHeaderPanel();
        JPanel contentPanel = createContentPanel();
        JPanel statusPanel = createStatusPanel();
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 73, 94));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        // Title and user info
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Student Information System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        userLabel = new JLabel("Welcome, " + currentUser + " (" + userRole + ")");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(new Color(189, 195, 199));
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createHorizontalStrut(30));
        titlePanel.add(userLabel);
        
        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> performLogout());
        
        JButton aboutButton = new JButton("About");
        aboutButton.setBackground(new Color(52, 152, 219));
        aboutButton.setForeground(Color.WHITE);
        aboutButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        aboutButton.setFocusPainted(false);
        aboutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aboutButton.addActionListener(e -> showAboutDialog());
        
        actionPanel.add(aboutButton);
        actionPanel.add(Box.createHorizontalStrut(10));
        actionPanel.add(logoutButton);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(new Color(248, 249, 250));
        
        // Search panel
        JPanel searchPanel = createSearchPanel();
        
        // Main content with form and table
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(createFormPanel());
        splitPane.setRightComponent(createTablePanel());
        splitPane.setResizeWeight(0.35);
        splitPane.setDividerSize(8);
        
        contentPanel.add(searchPanel, BorderLayout.NORTH);
        contentPanel.add(splitPane, BorderLayout.CENTER);
        
        return contentPanel;
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel searchLabel = new JLabel("Search Students:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        
        searchTypeCombo = new JComboBox<>(new String[]{"By Name", "By Course", "By Email"});
        searchTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        
        searchButton = new JButton("Search");
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        searchButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        searchButton.setFocusPainted(false);
        
        refreshButton = new JButton("Show All");
        refreshButton.setBackground(new Color(46, 204, 113));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        refreshButton.setFocusPainted(false);
        
        searchPanel.add(searchLabel);
        searchPanel.add(Box.createHorizontalStrut(10));
        searchPanel.add(searchField);
        searchPanel.add(Box.createHorizontalStrut(10));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(Box.createHorizontalStrut(10));
        searchPanel.add(searchButton);
        searchPanel.add(Box.createHorizontalStrut(5));
        searchPanel.add(refreshButton);
        
        return searchPanel;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        // Form title
        JLabel formTitle = new JLabel("Student Information");
        formTitle.setFont(new Font("Arial", Font.BOLD, 18));
        formTitle.setForeground(new Color(52, 73, 94));
        
        // Form fields
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // ID field (read-only)
        gbc.gridx = 0; gbc.gridy = 0;
        fieldsPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        idField.setEditable(false);
        idField.setBackground(new Color(245, 245, 245));
        fieldsPanel.add(idField, gbc);
        
        // Name field
        gbc.gridx = 0; gbc.gridy = 1;
        fieldsPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(15);
        fieldsPanel.add(nameField, gbc);
        
        // Email field
        gbc.gridx = 0; gbc.gridy = 2;
        fieldsPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(15);
        fieldsPanel.add(emailField, gbc);
        
        // Course field
        gbc.gridx = 0; gbc.gridy = 3;
        fieldsPanel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1;
        courseField = new JTextField(15);
        fieldsPanel.add(courseField, gbc);
        
        // Phone field
        gbc.gridx = 0; gbc.gridy = 4;
        fieldsPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(15);
        fieldsPanel.add(phoneField, gbc);
        
        // Address field
        gbc.gridx = 0; gbc.gridy = 5;
        fieldsPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        addressField = new JTextArea(3, 15);
        addressField.setLineWrap(true);
        addressField.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressField);
        fieldsPanel.add(addressScroll, gbc);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add", new Color(46, 204, 113));
        updateButton = createStyledButton("Update", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete", new Color(231, 76, 60));
        clearButton = createStyledButton("Clear", new Color(149, 165, 166));
        
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);
        
        formPanel.add(formTitle, BorderLayout.NORTH);
        formPanel.add(fieldsPanel, BorderLayout.CENTER);
        formPanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        return formPanel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        // Table title
        JLabel tableTitle = new JLabel("Students List");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(new Color(52, 73, 94));
        
        // Create table
        String[] columnNames = {"ID", "Name", "Email", "Course", "Phone"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setBackground(new Color(52, 73, 94));
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        
        // Table selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(236, 240, 241));
        statusPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(127, 140, 141));
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        
        return statusPanel;
    }
    
    private void setupEventHandlers() {
        // Search functionality
        searchButton.addActionListener(e -> performSearch());
        refreshButton.addActionListener(e -> loadAllStudents());
        
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                }
            }
        });
        
        // Form buttons
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
    }
    
    private void updateUIBasedOnRole() {
        boolean isAdmin = "ADMIN".equals(userRole);
        
        addButton.setEnabled(isAdmin);
        updateButton.setEnabled(isAdmin);
        deleteButton.setEnabled(isAdmin);
        
        if (!isAdmin) {
            nameField.setEditable(false);
            emailField.setEditable(false);
            courseField.setEditable(false);
            phoneField.setEditable(false);
            addressField.setEditable(false);
            
            // Change background color for read-only fields
            Color readOnlyColor = new Color(245, 245, 245);
            nameField.setBackground(readOnlyColor);
            emailField.setBackground(readOnlyColor);
            courseField.setBackground(readOnlyColor);
            phoneField.setBackground(readOnlyColor);
            addressField.setBackground(readOnlyColor);
        }
        
        setStatus(isAdmin ? "Admin mode - Full access" : "Student mode - Read only access");
    }
    
    // Student operations methods (similar to original ClientUI but with better error handling)
    private void loadAllStudents() {
        try {
            List<Student> students = ClientMain.getStudentService().getAllStudents();
            updateTable(students);
            setStatus("Loaded " + students.size() + " students");
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    private void performSearch() {
        try {
            String searchText = searchField.getText().trim();
            if (searchText.isEmpty()) {
                loadAllStudents();
                return;
            }
            
            List<Student> students = new ArrayList<>();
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
                    if (student != null) {
                        students.add(student);
                    }
                    break;
            }
            
            updateTable(students);
            setStatus("Found " + students.size() + " students");
            
        } catch (InvalidStudentException e) {
            showError("Invalid search input: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    private void addStudent() {
        if (!"ADMIN".equals(userRole)) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            Student student = createStudentFromForm();
            Student addedStudent = ClientMain.getStudentService().addStudent(student);
            
            loadAllStudents();
            clearForm();
            setStatus("Student added successfully: " + addedStudent.getName());
            
        } catch (StudentAlreadyExistsException e) {
            showError("Student with this email already exists");
        } catch (InvalidStudentException e) {
            showError("Invalid input: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        }
    }
    
    private void updateStudent() {
        if (!"ADMIN".equals(userRole)) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            if (idField.getText().isEmpty()) {
                showError("Please select a student to update");
                return;
            }
            
            Student student = createStudentFromForm();
            student.setId(Integer.parseInt(idField.getText()));
            
            Student updatedStudent = ClientMain.getStudentService().updateStudent(student);
            
            loadAllStudents();
            setStatus("Student updated successfully: " + updatedStudent.getName());
            
        } catch (StudentNotFoundException e) {
            showError("Student not found");
        } catch (InvalidStudentException e) {
            showError("Invalid input: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Invalid student ID");
        }
    }
    
    private void deleteStudent() {
        if (!"ADMIN".equals(userRole)) {
            showError("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            if (idField.getText().isEmpty()) {
                showError("Please select a student to delete");
                return;
            }
            
            int studentId = Integer.parseInt(idField.getText());
            String studentName = nameField.getText();
            
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete student: " + studentName + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean deleted = ClientMain.getStudentService().deleteStudent(studentId);
                
                if (deleted) {
                    loadAllStudents();
                    clearForm();
                    setStatus("Student deleted successfully: " + studentName);
                } else {
                    showError("Failed to delete student");
                }
            }
            
        } catch (StudentNotFoundException e) {
            showError("Student not found");
        } catch (InvalidStudentException e) {
            showError("Invalid student data: " + e.getDetails());
        } catch (RemoteException e) {
            showError("Connection error: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Invalid student ID");
        }
    }
    
    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            idField.setText(tableModel.getValueAt(selectedRow, 0).toString());
            nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
            emailField.setText(tableModel.getValueAt(selectedRow, 2).toString());
            courseField.setText(tableModel.getValueAt(selectedRow, 3).toString());
            phoneField.setText(tableModel.getValueAt(selectedRow, 4).toString());
            
            // Load full student details including address
            try {
                int studentId = Integer.parseInt(idField.getText());
                Student student = ClientMain.getStudentService().getStudent(studentId);
                addressField.setText(student.getAddress());
            } catch (Exception e) {
                // Handle silently
            }
        }
    }
    
    private Student createStudentFromForm() {
        Student student = new Student();
        student.setName(nameField.getText().trim());
        student.setEmail(emailField.getText().trim());
        student.setCourse(courseField.getText().trim());
        student.setPhone(phoneField.getText().trim());
        student.setAddress(addressField.getText().trim());
        return student;
    }
    
    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            Object[] row = {
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getCourse(),
                student.getPhone()
            };
            tableModel.addRow(row);
        }
    }
    
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        courseField.setText("");
        phoneField.setText("");
        addressField.setText("");
        studentTable.clearSelection();
    }
    
    private void setStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        setStatus("Error: " + message);
    }
    
    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            SISLogger.info("User logged out: " + currentUser);
            
            // Close current frame
            dispose();
            
            // Show login frame again
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });
        }
    }
    
    private void showAboutDialog() {
        String message = "<html><center>" +
            "<h2>Student Information System</h2>" +
            "<p>Version 1.0.0</p>" +
            "<p>A distributed application using Java RMI and PostgreSQL</p>" +
            "<br>" +
            "<p>Current User: " + currentUser + " (" + userRole + ")</p>" +
            "</center></html>";
        
        JOptionPane.showMessageDialog(this, message, "About", JOptionPane.INFORMATION_MESSAGE);
    }
}