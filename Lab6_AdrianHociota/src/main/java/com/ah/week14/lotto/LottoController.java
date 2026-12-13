
package com.ah.week14.lotto;

import java.util.Hashtable;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class LottoController {

    // Input fields
    private TextField minimumField;
    private TextField maximumField;
    private TextField quantityField;

    // Display areas
    private Label latestResultLabel;
    private TextArea historyArea;
    private Label statusLabel;
    private Label runCountLabel;

    // Generate button
    private Button generateButton;

    // Store completed runs
    private final Hashtable<Integer, String> runResults =
            new Hashtable<>();

    // Track successful runs
    private int completedRuns = 0;

    // Track whether a draw is currently running
    private boolean running = false;

    // Build the JavaFX interface
    public Parent createContent() {

        Label title = new Label("Lotto Number Generator");
        title.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;");

        Label subtitle = new Label(
                "Generate unique lottery numbers and save your results.");

        // Input fields
        minimumField = new TextField("1");
        maximumField = new TextField("42");
        quantityField = new TextField("6");

        minimumField.setPromptText("Minimum Number");
        maximumField.setPromptText("Maximum Number");
        quantityField.setPromptText("Quantity of Balls");

        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(15);
        inputGrid.setVgap(12);

        inputGrid.add(new Label("Minimum Number:"), 0, 0);
        inputGrid.add(minimumField, 1, 0);

        inputGrid.add(new Label("Maximum Number:"), 0, 1);
        inputGrid.add(maximumField, 1, 1);

        inputGrid.add(new Label("Quantity of Balls:"), 0, 2);
        inputGrid.add(quantityField, 1, 2);

        // Generate button
        generateButton = new Button("Generate Lotto Numbers");
        generateButton.setStyle(
                "-fx-font-size: 14px; -fx-padding: 10px 20px;");

        generateButton.setOnAction(event -> generateLottoNumbers());

        // Latest result
        Label latestTitle = new Label("Latest Result:");

        latestResultLabel = new Label("No results generated yet.");
        latestResultLabel.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold;");

        // Run history
        Label historyTitle = new Label("Run History:");

        historyArea = new TextArea();
        historyArea.setEditable(false);
        historyArea.setWrapText(true);
        historyArea.setPrefRowCount(6);

        // Run counter
        runCountLabel = new Label("Successful Runs: 0 / 5");

        // Status message
        Label statusTitle = new Label("Status Message:");

        statusLabel = new Label("Ready to generate lottery numbers.");
        statusLabel.setWrapText(true);

        // Main layout
        VBox layout = new VBox(
                15,
                title,
                subtitle,
                inputGrid,
                generateButton,
                latestTitle,
                latestResultLabel,
                historyTitle,
                historyArea,
                runCountLabel,
                statusTitle,
                statusLabel
        );

        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: #f4f4f4;");

        return layout;
    }

    // Validate inputs and start background thread
    private void generateLottoNumbers() {

        if (running) {
            return;
        }

        if (completedRuns >= 5) {
            statusLabel.setText(
                    "Maximum of five successful runs reached.");
            generateButton.setDisable(true);
            return;
        }

        int minimum;
        int maximum;
        int quantity;

        try {

            // Reject blank input
            if (minimumField.getText().isBlank()
                    || maximumField.getText().isBlank()
                    || quantityField.getText().isBlank()) {

                throw new IllegalArgumentException(
                        "Please complete all input fields.");
            }

            // Convert input into integers
            minimum = Integer.parseInt(minimumField.getText().trim());
            maximum = Integer.parseInt(maximumField.getText().trim());
            quantity = Integer.parseInt(quantityField.getText().trim());

        } catch (NumberFormatException exception) {

            statusLabel.setText(
                    "Please enter valid whole numbers only.");
            return;

        } catch (IllegalArgumentException exception) {

            statusLabel.setText(exception.getMessage());
            return;
        }

        // Validate number range
        if (minimum < 0 || minimum > 100
                || maximum < 0 || maximum > 100) {

            statusLabel.setText(
                    "Minimum and maximum must be between 0 and 100.");
            return;
        }

        if (minimum > maximum) {

            statusLabel.setText(
                    "Minimum number cannot exceed maximum number.");
            return;
        }

        // Validate quantity
        if (quantity <= 0) {

            statusLabel.setText(
                    "Quantity must be a positive whole number.");
            return;
        }

        int availableNumbers = maximum - minimum + 1;

        if (quantity > availableNumbers) {

            statusLabel.setText(
                    "Quantity cannot exceed the available unique numbers.");
            return;
        }

        // Start background processing
        running = true;
        generateButton.setDisable(true);

        int runNumber = completedRuns + 1;

        statusLabel.setText(
                "Generating numbers and saving to database...");

        LottoTask task = new LottoTask(
                minimum,
                maximum,
                quantity,
                runNumber,
                runResults,
                this
        );

        Thread workerThread = new Thread(
                task,
                "Lotto-Worker-" + runNumber
        );

        workerThread.setDaemon(true);
        workerThread.start();
    }

    // Called after successful database insertion
    public void runCompleted(
            int runNumber,
            int databaseId,
            String formattedNumbers) {

        completedRuns++;

        latestResultLabel.setText(formattedNumbers);

        runCountLabel.setText(
                "Successful Runs: " + completedRuns + " / 5");

        updateHistory();

        running = false;

        statusLabel.setText(
                "Run " + runNumber
                + " saved successfully! Database ID: "
                + databaseId);

        if (completedRuns >= 5) {

            generateButton.setDisable(true);

            statusLabel.setText(
                    "Run 5 saved successfully. Maximum of five runs reached.");

        } else {

            generateButton.setDisable(false);
        }
    }

    // Called if generation or database storage fails
    public void runFailed(int runNumber, String errorMessage) {

        running = false;

        generateButton.setDisable(false);

        statusLabel.setText(
                "Run " + runNumber + " failed: " + errorMessage
                + ". The run was not counted.");
    }

    // Display stored Hashtable results
    private void updateHistory() {

        StringBuilder history = new StringBuilder();

        synchronized (runResults) {

            for (int i = 1; i <= completedRuns; i++) {

                String result = runResults.get(i);

                if (result != null) {

                    history.append("Run ")
                           .append(i)
                           .append(": ")
                           .append(result)
                           .append("\n");
                }
            }
        }

        historyArea.setText(history.toString());
    }
}
