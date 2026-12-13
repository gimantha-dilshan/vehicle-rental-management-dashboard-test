import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Theme.install();
                LoginGUI login = new LoginGUI();
                login.setVisible(true);
            }
        });
    }
}
