import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Simple Swing Login window that opens RentalGUI on successful login
public class LoginGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private final RentalManager manager;
    private JTextField usernameField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);

    public LoginGUI() {
        this(null);
    }

    public LoginGUI(RentalManager manager) {
        this.manager = manager;
        setTitle("Vehicle Rental System - Login");
        setSize(460, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 12));

        JLabel heading = Theme.label("GD Vehicle Rentals", 25f, true, Color.WHITE);
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton loginBtn = Theme.primaryButton("Login");
        getRootPane().setDefaultButton(loginBtn); // Enter key logs in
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
        headingArea.setBackground(Theme.NAVY);
        headingArea.setBorder(BorderFactory.createEmptyBorder(22, 20, 22, 20));
        headingArea.add(heading, BorderLayout.CENTER);
        content.add(headingArea, BorderLayout.NORTH);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 32, 20, 32));
        content.add(panel, BorderLayout.CENTER);
        add(content);
    }

    private void loginAction() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.equals("admin") && pass.equals("1234")) {
            try {
                RentalManager activeManager = manager == null
                        ? new RentalManager(StorageFactory.open("db-admin.properties")) : manager;
                RentalGUI dashboard = new RentalGUI(activeManager);
                dispose(); // Close login window
                dashboard.setVisible(true);
            } catch (StorageException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot open", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password!");
        }
    }
}
