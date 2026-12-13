import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Simple Swing Login window that opens RentalGUI on successful login
public class LoginGUI extends JFrame {
    private final RentalManager manager;
    private JTextField usernameField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);

    public LoginGUI() {
        this(null);
    }

    public LoginGUI(RentalManager manager) {
        this.manager = manager;
        setTitle("Vehicle Rental System - Login");
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 20, 20));

        JLabel heading = new JLabel("GD Vehicle Rentals", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 25f));
        heading.setForeground(new Color(31, 41, 59));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton clearBtn = new JButton("Clear");
        panel.add(loginBtn);
        panel.add(clearBtn);

        panel.add(new JLabel("Default: admin / 1234"));
        panel.add(new JLabel(""));

        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loginAction();
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                usernameField.setText("");
                passwordField.setText("");
            }
        });

        JPanel content = new JPanel(new BorderLayout());
        JPanel headingArea = new JPanel(new BorderLayout());
        headingArea.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        headingArea.add(heading, BorderLayout.CENTER);
        content.add(headingArea, BorderLayout.NORTH);
        content.add(panel, BorderLayout.CENTER);
        add(content);
    }

    private void loginAction() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.equals("admin") && pass.equals("1234")) {
            dispose(); // Close login window
            RentalManager activeManager = manager == null ? new RentalManager() : manager;
            RentalGUI dashboard = new RentalGUI(activeManager);
            dashboard.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password!");
        }
    }
}
