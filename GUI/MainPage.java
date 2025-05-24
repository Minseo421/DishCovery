// MainPage.java

import javax.swing.*;
import java.awt.*;

public class MainPage extends JPanel {
    public MainPage() {
        setLayout(new BorderLayout());
        setBackground(new Color(255, 248, 235));

        JPanel header = new JPanel();
        header.setBackground(new Color(255, 248, 235));
        JLabel title = new JLabel("DishCovery");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        header.add(title);

        JPanel categoryPanel = new JPanel(new FlowLayout());
        categoryPanel.add(new JButton("ITALIAN"));
        categoryPanel.add(new JButton("THAI"));
        categoryPanel.add(new JButton("KOREAN"));
        categoryPanel.add(new JButton("INDIAN"));
        categoryPanel.add(new JButton("DESSERT"));

        JPanel centerContent = new JPanel();
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));

        centerContent.add(new JLabel("Today’s Recommendation"));
        centerContent.add(new JLabel("Kimchi Fried Rice - Spicy stir-fried rice with kimchi"));
        centerContent.add(new JLabel("Fettuccine Alfredo - Creamy pasta with Parmesan cheese"));
        centerContent.add(new JLabel("Dumplings - Chinese style dumplings with prawn"));

        add(header, BorderLayout.NORTH);
        add(categoryPanel, BorderLayout.CENTER);
        add(centerContent, BorderLayout.SOUTH);
        add(new NavigationBar(), BorderLayout.PAGE_END);
    }
}
