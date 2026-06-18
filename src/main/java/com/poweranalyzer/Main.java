// File: src/main/java/com/poweranalyzer/Main.java
package com.poweranalyzer;

import com.poweranalyzer.gui.AppliancePanel; // Import the GUI panel

import javax.swing.*;
import java.awt.*;

/**
 * Main class for the Intelligent Power Usage Analyzer for Homes project.
 * This class serves as the entry point for the GUI application.
 */
public class Main {
    public static void main(String[] args) {
        // Ensure GUI updates are done on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }

    /**
     * Creates and displays the main application window (JFrame) and the AppliancePanel.
     */
    private static void createAndShowGUI() {
        // Create the main application frame
        JFrame frame = new JFrame("Intelligent Power Usage Analyzer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close application on window close
        frame.setPreferredSize(new Dimension(1200, 700)); // Set preferred window size

        // Create an instance of our AppliancePanel
        AppliancePanel appliancePanel = new AppliancePanel();

        // Add the AppliancePanel to the frame's content pane
        frame.getContentPane().add(appliancePanel, BorderLayout.CENTER);

        // Pack the frame to size its components
        frame.pack();
        // Center the window on the screen
        frame.setLocationRelativeTo(null);
        // Make the frame visible
        frame.setVisible(true);
    }
}
