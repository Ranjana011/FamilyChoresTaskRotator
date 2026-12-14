import com.choreapp.services.DatabaseHelper;
import com.choreapp.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

public class MainApp {
    public static void main(String[] args) {
        // Initialize database connection
        DatabaseHelper.connect();

        // Show welcome popup
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 248, 255)); // AliceBlue
        panel.setLayout(new BorderLayout(10, 10));

        JLabel welcomeLabel = new JLabel(
                "<html><div style='text-align: center;'>"
                        + "<h2>👋 Welcome to <b>Family Chores & Task Rotator</b> 🌟</h2>"
                        + "<p>✨ Add family members<br>"
                        + "🧹 Add chores<br>"
                        + "🔄 Rotate tasks automatically<br>"
                        + "🏆 Earn points for completion</p>"
                        + "<h3>Let’s get started 🚀</h3>"
                        + "</div></html>"
        );

        welcomeLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(welcomeLabel, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
                null,
                panel,
                "Welcome",
                JOptionPane.PLAIN_MESSAGE
        );

        // Launch main frame
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            // Add a demo button to add members
            JButton addMemberButton = new JButton("Add Member");
            addMemberButton.addActionListener(e -> {
                String name = JOptionPane.showInputDialog(frame, "Enter member name:");
                if (name != null && !name.trim().isEmpty()) {
                    DatabaseHelper.addUser(name.trim());
                    JOptionPane.showMessageDialog(frame, "Member added to database: " + name);
                }
            });

            frame.getContentPane().add(addMemberButton, BorderLayout.NORTH);
        });
    }
}
