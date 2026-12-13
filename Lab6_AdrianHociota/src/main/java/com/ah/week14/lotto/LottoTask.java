
package com.ah.week14.lotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.List;

import javafx.application.Platform;

public class LottoTask implements Runnable {

    private final int minimum;
    private final int maximum;
    private final int quantity;
    private final int runNumber;

    private final Hashtable<Integer, String> runResults;

    private final LottoController controller;

    public LottoTask(
            int minimum,
            int maximum,
            int quantity,
            int runNumber,
            Hashtable<Integer, String> runResults,
            LottoController controller) {

        this.minimum = minimum;
        this.maximum = maximum;
        this.quantity = quantity;
        this.runNumber = runNumber;
        this.runResults = runResults;
        this.controller = controller;
    }

    @Override
    public void run() {

        try {

            // Generate lottery numbers in the background
            List<Integer> numbers = LottoGenerator.generateNumbers(
                    minimum, maximum, quantity);

            String formattedNumbers =
                    LottoGenerator.formatNumbers(numbers);

            // Save the completed draw to MySQL
            String sql = """
                    INSERT INTO lotto_results
                    (minimum_number, maximum_number, quantity, generated_numbers)
                    VALUES (?, ?, ?, ?)
                    """;

            try (Connection connection =
                         DatabaseConnection.getConnection();

                 PreparedStatement statement =
                         connection.prepareStatement(
                                 sql,
                                 PreparedStatement.RETURN_GENERATED_KEYS)) {

                statement.setInt(1, minimum);
                statement.setInt(2, maximum);
                statement.setInt(3, quantity);
                statement.setString(4, formattedNumbers);

                int rowsInserted = statement.executeUpdate();

                if (rowsInserted != 1) {
                    throw new SQLException(
                            "The lottery result could not be saved.");
                }

                // Get the database-generated ID
                int databaseId;

                try (var keys = statement.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException(
                                "Could not retrieve the saved run ID.");
                    }

                    databaseId = keys.getInt(1);
                }

                // Only add successful database saves to the Hashtable
                synchronized (runResults) {
                    runResults.put(runNumber, formattedNumbers);
                }

                // Update JavaFX controls on the JavaFX Application Thread
                Platform.runLater(() -> {

                    controller.runCompleted(
                            runNumber,
                            databaseId,
                            formattedNumbers);

                });
            }

        } catch (Exception exception) {

            // Report failures without crashing the application
            Platform.runLater(() -> {

                controller.runFailed(
                        runNumber,
                        exception.getMessage());

            });
        }
    }
}
