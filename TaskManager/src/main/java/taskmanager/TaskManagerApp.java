package taskmanager;

import taskmanager.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class TaskManagerApp {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager
                                .getSystemLookAndFeelClassName()
                );

            } catch (Exception ignored) {

                // Fall back to the default
                // Swing look and feel.
            }

            new MainFrame()
                    .setVisible(true);
        });
    }
}