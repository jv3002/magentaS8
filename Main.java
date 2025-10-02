package magenta;

import magenta.ui.MovieUI;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            MovieUI ui = new MovieUI();
            ui.setVisible(true);
        });
    }
}
