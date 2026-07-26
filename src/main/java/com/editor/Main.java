package com.editor;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Enables AA for text
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            Window window = new Window();
            window.setVisible(true);
        });
    }
}