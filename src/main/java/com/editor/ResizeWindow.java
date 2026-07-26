package com.editor;

import javax.swing.*;
import java.awt.*;

public class ResizeWindow extends JFrame {
    private static final int MAX_CANVAS_WIDTH = 1920;
    private static final int MAX_CANVAS_HEIGHT = 1080;

    private Window parent;

    private JPanel mainPanel;
    private JPanel spinnerPanel;
    private JPanel confirmPanel;

    private JSpinner widthSpinner;
    private JSpinner heightSpinner;
    private JButton confirmButton;
    private JButton cancelButton;

    /**
     * Makes a new window to change the canvas size
     * Calls 'resizeCanvas(int width, int height)' on its parent to set the new canvas dimensions
     * @param parent
     * @param width of this window
     * @param height of this window
     * @param canvasWidth the current canvas width - this is the initial spinner value
     * @param canvasHeight the current canvas height - this is the initial spinner value
     */
    public ResizeWindow(Window parent, int canvasWidth, int canvasHeight) {
        this.parent = parent;
        setTitle("Resize Canvas");
        setSize(300,100);
        setLocationRelativeTo(null);
        setResizable(false);
    
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        spinnerPanel = new JPanel(new FlowLayout());
        confirmPanel = new JPanel(new FlowLayout());

        widthSpinner = new JSpinner(new SpinnerNumberModel(canvasWidth, 1, MAX_CANVAS_WIDTH, 10));
        heightSpinner = new JSpinner(new SpinnerNumberModel(canvasHeight, 1, MAX_CANVAS_HEIGHT, 10));
        spinnerPanel.add(widthSpinner);
        spinnerPanel.add(heightSpinner);

        confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(e -> resizeCanvas());
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        confirmPanel.add(cancelButton);
        confirmPanel.add(confirmButton);

        mainPanel.add(spinnerPanel, BorderLayout.NORTH);
        mainPanel.add(confirmPanel, BorderLayout.SOUTH);
        add(mainPanel);
    
        setVisible(true);
    }

    /**
     * Called when the confirm button is clicked
     * Resizes the canvas to the values in the spinners
     */
    private void resizeCanvas(){
        int width = Integer.parseInt(String.valueOf(widthSpinner.getValue()));
        int height = Integer.parseInt(String.valueOf(heightSpinner.getValue()));
        parent.resizeCanvas(width,height);
        dispose();
    }

    public static void createDialog(Window parent, int width, int height){
        ResizeWindow resizer = new ResizeWindow(parent, width, height);
    }
}
