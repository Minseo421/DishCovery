// DishCoveryApp.java

import javax.swing.*;
import java.awt.*;

public class DishCoveryApp {
    public static void main(String[] args) {
        // Create the main application frame
        JFrame frame = new JFrame("DishCovery - Application of Recipes");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 850); // Adjust size to match mobile-like aspect ratio

        // Show the initial loading screen
        JPanel loading = new LoadingPage();
        frame.setContentPane(loading);
        frame.setVisible(true);

        // Switch to the main page after a few seconds (e.g., 2 seconds)
        Timer timer = new Timer(2000, e -> {
            JPanel main = new MainPage();
            frame.setContentPane(main);
            frame.revalidate(); // Refresh the frame with the new content
        });
        timer.setRepeats(false);
        timer.start();
    }
}
