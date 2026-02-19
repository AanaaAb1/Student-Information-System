import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TestLoginGUI {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Simple Login Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(350, 200);
            frame.setLocationRelativeTo(null);
            
            JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JLabel titleLabel = new JLabel("Login Test", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
            
            JLabel userLabel = new JLabel("Username:");
            JTextField userField = new JTextField();
            
            JLabel passLabel = new JLabel("Password:");
            JPasswordField passField = new JPasswordField();
            
            JButton loginBtn = new JButton("Login");
            JButton exitBtn = new JButton("Exit");
            
            loginBtn.addActionListener(e -> {
                String user = userField.getText();
                String pass = new String(passField.getPassword());
                JOptionPane.showMessageDialog(frame, "Username: " + user + "\nPassword: " + pass);
            });
            
            exitBtn.addActionListener(e -> System.exit(0));
            
            panel.add(titleLabel);
            panel.add(new JLabel(""));
            panel.add(userLabel);
            panel.add(userField);
            panel.add(passLabel);
            panel.add(passField);
            panel.add(loginBtn);
            panel.add(exitBtn);
            
            frame.add(panel);
            frame.setVisible(true);
            
            System.out.println("Simple login GUI is now visible!");
        });
    }
}