// File: src/main/java/com/poweranalyzer/gui/AppliancePanel.java
package com.poweranalyzer.gui;

import com.poweranalyzer.models.Appliance;
import com.poweranalyzer.services.PowerCalculator;
import com.poweranalyzer.services.ReportGenerator;
import com.poweranalyzer.firebase.FirebaseService; // Import FirebaseService

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.api.core.ApiFuture;
import com.google.firebase.FirebaseException; // Import for general Firebase exceptions
import com.google.cloud.firestore.WriteResult; // Import WriteResult

/**
 * JPanel for managing and displaying household appliances, including input, calculations,
 * and interaction with Firebase for data persistence.
 */
public class AppliancePanel extends JPanel {

    private static final Logger LOGGER = Logger.getLogger(AppliancePanel.class.getName());
    private static final String REPORT_FILENAME = "power_usage_report.txt";

    private JTextField applianceNameField;
    private JTextField powerRatingField;
    private JTextField dailyUsageField;
    private JTextField costPerKWhField;
    private JTable applianceTable;
    private DefaultTableModel tableModel;
    private JTextArea reportTextArea;

    private List<Appliance> appliances;
    private double currentCostPerKWh = PowerCalculator.DEFAULT_COST_PER_KWH;

    public AppliancePanel() {
        // Initialize Firebase when the panel is created.
        // This should ideally be called once at application start, e.g., in Main.
        // Calling it here ensures it's initialized before any Firebase operations on this panel.
        FirebaseService.initializeFirebase();
        appliances = new ArrayList<>();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add New Appliance"));

        inputPanel.add(new JLabel("Appliance Name:"));
        applianceNameField = new JTextField(20);
        inputPanel.add(applianceNameField);

        inputPanel.add(new JLabel("Power Rating (Watts):"));
        powerRatingField = new JTextField(20);
        inputPanel.add(powerRatingField);

        inputPanel.add(new JLabel("Daily Usage (Hours):"));
        dailyUsageField = new JTextField(20);
        inputPanel.add(dailyUsageField);

        inputPanel.add(new JLabel("Cost per kWh (₹):"));
        costPerKWhField = new JTextField(String.format("%.2f", currentCostPerKWh));
        inputPanel.add(costPerKWhField);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addApplianceButton = new JButton("Add Appliance");
        JButton calculateReportButton = new JButton("Generate Report");
        JButton exportReportButton = new JButton("Export Report to TXT");
        JButton refreshDataButton = new JButton("Refresh Data from Cloud");
        JButton deleteSelectedButton = new JButton("Delete Selected Appliance"); // New button
        JButton clearAllButton = new JButton("Clear All Appliances"); // New button

        buttonPanel.add(addApplianceButton);
        buttonPanel.add(calculateReportButton);
        buttonPanel.add(exportReportButton);
        buttonPanel.add(refreshDataButton);
        buttonPanel.add(deleteSelectedButton); // Add new button
        buttonPanel.add(clearAllButton); // Add new button

        // --- Table Panel ---
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Your Appliances"));

        String[] columnNames = {"ID", "Name", "Power (W)", "Usage (H/D)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        applianceTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(applianceTable);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // --- Report Panel ---
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBorder(BorderFactory.createTitledBorder("Analysis Report"));
        reportTextArea = new JTextArea(15, 60);
        reportTextArea.setEditable(false);
        reportTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Monospaced for table alignment
        JScrollPane reportScrollPane = new JScrollPane(reportTextArea);
        reportPanel.add(reportScrollPane, BorderLayout.CENTER);

        // Add components to the main panel
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.WEST); // Place table on the left
        add(reportPanel, BorderLayout.EAST); // Place report on the right

        // --- Action Listeners ---
        addApplianceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addAppliance();
            }
        });

        calculateReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateAndDisplayReport();
            }
        });

        exportReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportReport();
            }
        });

        refreshDataButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAppliancesFromFirebase();
            }
        });

        deleteSelectedButton.addActionListener(new ActionListener() { // New listener
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedAppliance();
            }
        });

        clearAllButton.addActionListener(new ActionListener() { // New listener
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAllAppliances();
            }
        });

        // Load existing appliances from Firebase on startup
        loadAppliancesFromFirebase();
    }

    /**
     * Adds a new appliance based on user input from the GUI fields.
     * Validates input and saves to Firebase.
     */
    private void addAppliance() {
        String name = applianceNameField.getText().trim();
        String powerStr = powerRatingField.getText().trim();
        String usageStr = dailyUsageField.getText().trim();

        if (name.isEmpty() || powerStr.isEmpty() || usageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all appliance fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double power = Double.parseDouble(powerStr);
            double usage = Double.parseDouble(usageStr);

            if (power < 0 || usage < 0 || usage > 24) {
                JOptionPane.showMessageDialog(this, "Power rating must be non-negative. Daily usage must be between 0 and 24 hours.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Appliance newAppliance = new Appliance(name, power, usage);
            saveApplianceToFirebase(newAppliance); // Save to Firebase

            // Clear fields after successful addition
            applianceNameField.setText("");
            powerRatingField.setText("");
            dailyUsageField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Power Rating and Daily Usage.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Saves an appliance object to Firestore.
     * @param appliance The Appliance object to save.
     */
    private void saveApplianceToFirebase(Appliance appliance) {
        try {
            String userId = FirebaseService.getCurrentUserId();
            DocumentReference docRef = FirebaseService.getFirestoreDb()
                    .collection("users")
                    .document(userId)
                    .collection("appliances")
                    .document(); // Let Firestore generate a new ID

            appliance.setId(docRef.getId()); // Set the ID in the local object

            // Changed ApiFuture<Void> to ApiFuture<WriteResult>
            ApiFuture<WriteResult> result = docRef.set(appliance);
            result.get(); // Blocks until write is complete

            JOptionPane.showMessageDialog(this, "Appliance added and saved to cloud!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadAppliancesFromFirebase(); // Refresh the table after saving
        } catch (ExecutionException e) {
            // Unpack the cause of the ExecutionException
            Throwable cause = e.getCause();
            String errorMessage = "Error saving appliance to cloud. ";
            if (cause instanceof FirebaseException) {
                errorMessage += "Firebase Error: " + cause.getMessage();
            } else {
                errorMessage += "Details: " + cause.getMessage();
            }
            LOGGER.log(Level.SEVERE, errorMessage, e);
            JOptionPane.showMessageDialog(this, errorMessage, "Firebase Save Error", JOptionPane.ERROR_MESSAGE);
        } catch (InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Operation interrupted while saving appliance to Firebase.", e);
            JOptionPane.showMessageDialog(this, "Operation interrupted while saving appliance to cloud.", "Firebase Save Error", JOptionPane.ERROR_MESSAGE);
            Thread.currentThread().interrupt(); // Restore the interrupted status
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Firebase not initialized or user not authenticated: " + e.getMessage(), e);
            JOptionPane.showMessageDialog(this, "Firebase not ready or user not authenticated. Please check your Firebase setup and 'serviceAccountKey.json'.", "Firebase Setup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads appliances from Firebase Firestore and updates the table model.
     */
    private void loadAppliancesFromFirebase() {
        try {
            String userId = FirebaseService.getCurrentUserId();
            ApiFuture<QuerySnapshot> future = FirebaseService.getFirestoreDb()
                    .collection("users")
                    .document(userId)
                    .collection("appliances")
                    .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            appliances.clear(); // Clear existing list
            tableModel.setRowCount(0); // Clear table

            for (QueryDocumentSnapshot document : documents) {
                Appliance app = document.toObject(Appliance.class);
                app.setId(document.getId()); // Ensure the ID is set from the document ID
                appliances.add(app);
                tableModel.addRow(new Object[]{app.getId(), app.getName(), app.getPowerRatingWatts(), app.getDailyUsageHours()});
            }
            LOGGER.info("Appliances loaded from Firebase successfully. Count: " + appliances.size());

            // Update cost per kWh if user changed it in the field
            try {
                double newCost = Double.parseDouble(costPerKWhField.getText().trim());
                if (newCost >= 0) {
                    currentCostPerKWh = newCost;
                }
            } catch (NumberFormatException ex) {
                // If invalid, keep default/previous cost
                costPerKWhField.setText(String.format("%.2f", currentCostPerKWh));
            }

            generateAndDisplayReport(); // Also update report after loading
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            String errorMessage = "Error loading appliances from cloud. ";
            if (cause instanceof FirebaseException) {
                errorMessage += "Firebase Error: " + cause.getMessage();
            } else {
                errorMessage += "Details: " + cause.getMessage();
            }
            LOGGER.log(Level.SEVERE, errorMessage, e);
            JOptionPane.showMessageDialog(this, errorMessage, "Firebase Load Error", JOptionPane.ERROR_MESSAGE);
        } catch (InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Operation interrupted while loading appliances from Firebase.", e);
            JOptionPane.showMessageDialog(this, "Operation interrupted while loading appliances from cloud.", "Firebase Load Error", JOptionPane.ERROR_MESSAGE);
            Thread.currentThread().interrupt(); // Restore the interrupted status
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Firebase not initialized or user not authenticated: " + e.getMessage(), e);
            JOptionPane.showMessageDialog(this, "Firebase not ready or user not authenticated. Please check your Firebase setup and 'serviceAccountKey.json'.", "Firebase Setup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Deletes the currently selected appliance from the table and Firebase.
     */
    private void deleteSelectedAppliance() {
        int selectedRow = applianceTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appliance from the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String applianceIdToDelete = (String) tableModel.getValueAt(selectedRow, 0); // Get ID from the first column

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the selected appliance?", "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (FirebaseService.deleteAppliance(applianceIdToDelete)) {
                JOptionPane.showMessageDialog(this, "Appliance deleted successfully!", "Deletion Complete", JOptionPane.INFORMATION_MESSAGE);
                loadAppliancesFromFirebase(); // Refresh the table and report
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete appliance.", "Deletion Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Deletes all appliances for the current user from Firebase.
     */
    private void clearAllAppliances() {
        if (appliances.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No appliances to clear.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete ALL your appliances? This action cannot be undone.", "Confirm Clear All",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean allDeleted = true;
            for (Appliance app : new ArrayList<>(appliances)) { // Iterate over a copy to avoid ConcurrentModificationException
                if (!FirebaseService.deleteAppliance(app.getId())) {
                    allDeleted = false;
                    // Log or show specific error for this appliance if needed
                }
            }

            if (allDeleted) {
                JOptionPane.showMessageDialog(this, "All appliances cleared successfully!", "Clear Complete", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Some appliances could not be cleared. Check console for details.", "Clear Error", JOptionPane.ERROR_MESSAGE);
            }
            loadAppliancesFromFirebase(); // Refresh the table and report
        }
    }

    /**
     * Generates the power usage report and displays it in the report text area.
     */
    private void generateAndDisplayReport() {
        if (appliances.isEmpty()) {
            reportTextArea.setText("No appliances added yet. Please add some to generate a report.");
            return;
        }
        try {
            currentCostPerKWh = Double.parseDouble(costPerKWhField.getText().trim());
            if (currentCostPerKWh < 0) {
                JOptionPane.showMessageDialog(this, "Cost per kWh cannot be negative. Using default.", "Input Error", JOptionPane.WARNING_MESSAGE);
                currentCostPerKWh = PowerCalculator.DEFAULT_COST_PER_KWH;
                costPerKWhField.setText(String.format("%.2f", currentCostPerKWh));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid cost per kWh. Using default.", "Input Error", JOptionPane.WARNING_MESSAGE);
            currentCostPerKWh = PowerCalculator.DEFAULT_COST_PER_KWH;
            costPerKWhField.setText(String.format("%.2f", currentCostPerKWh));
        }

        String report = ReportGenerator.generateReportContent(appliances, currentCostPerKWh);
        reportTextArea.setText(report);
    }

    /**
     * Exports the current report to a text file.
     */
    private void exportReport() {
        if (appliances.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No appliances to export a report for.", "Export Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report As");
        fileChooser.setSelectedFile(new File(REPORT_FILENAME)); // Suggest default filename

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            // Ensure .txt extension
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }
            ReportGenerator.exportTextReport(appliances, currentCostPerKWh, fileToSave.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Report exported successfully to: " + fileToSave.getAbsolutePath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
