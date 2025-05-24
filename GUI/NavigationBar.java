// NavigationBar.java

import javax.swing.*;
import java.awt.*;

public class NavigationBar extends JPanel {
    public NavigationBar() {
        setLayout(new GridLayout(1, 3));
        setBackground(new Color(255, 240, 220));

        JButton homeButton = new JButton("Home");
        JButton searchButton = new JButton("Search");
        JButton likedButton = new JButton("Liked");

        homeButton.setFocusable(false);
        searchButton.setFocusable(false);
        likedButton.setFocusable(false);

        add(homeButton);
        add(searchButton);
        add(likedButton);
    }
}