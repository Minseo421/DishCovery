// LoadingPage.java

import javax.swing.*;
import java.awt.*;

public class LoadingPage extends JPanel {
    public LoadingPage() {
        setLayout(new BorderLayout());
        setBackground(new Color(255, 248, 235));

        JLabel logo = new JLabel("DishCovery", JLabel.CENTER);
        logo.setFont(new Font("SansSerif", Font.BOLD, 32));
        logo.setForeground(new Color(110, 60, 30));

        JLabel subtitle = new JLabel("APPLICATION OF RECIPES", JLabel.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        centerPanel.setBackground(new Color(255, 248, 235));
        centerPanel.add(logo);
        centerPanel.add(subtitle);

        add(centerPanel, BorderLayout.CENTER);
    }
}
