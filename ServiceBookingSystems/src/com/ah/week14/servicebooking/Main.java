package com.ah.week14.servicebooking;

import com.ah.week14.servicebooking.model.ServiceBooking;
import com.ah.week14.servicebooking.service.ServiceBookingService;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main extends Application {

    private final ServiceBookingService bookingService =
            new ServiceBookingService();

    private final ObservableList<ServiceBooking> bookingList =
            FXCollections.observableArrayList();

    private TableView<ServiceBooking> bookingTable;

    private TextField customerIdField;
    private TextField customerNameField;
    private TextField phoneField;
    private TextField registrationField;
    private TextField vehicleModelField;

    private ComboBox<String> serviceTypeBox;
    private ComboBox<String> appointmentTimeBox;

    private DatePicker appointmentDatePicker;

    @Override
    public void start(Stage stage) {

        Label title = new Label("Service Booking System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Form fields
        customerIdField = new TextField();
        customerNameField = new TextField();
        phoneField = new TextField();
        registrationField = new TextField();
        vehicleModelField = new TextField();

        serviceTypeBox = new ComboBox<>();

        serviceTypeBox.getItems().addAll(
                "Oil Change",
                "Tire Replacement",
                "Brake Inspection",
                "Engine Repair",
                "General Maintenance"
        );

        serviceTypeBox.setPromptText("Select Service");
        serviceTypeBox.setMaxWidth(Double.MAX_VALUE);

        // Appointment date
        appointmentDatePicker = new DatePicker();
        appointmentDatePicker.setValue(LocalDate.now());
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Appointment time dropdown
        appointmentTimeBox = new ComboBox<>();

        appointmentTimeBox.getItems().addAll(
                "08:00 AM",
                "08:30 AM",
                "09:00 AM",
                "09:30 AM",
                "10:00 AM",
                "10:30 AM",
                "11:00 AM",
                "11:30 AM",
                "12:00 PM",
                "12:30 PM",
                "01:00 PM",
                "01:30 PM",
                "02:00 PM",
                "02:30 PM",
                "03:00 PM",
                "03:30 PM",
                "04:00 PM",
                "04:30 PM",
                "05:00 PM"
        );

        appointmentTimeBox.setPromptText("Select Appointment Time");
        appointmentTimeBox.setMaxWidth(Double.MAX_VALUE);

        // Form layout
        GridPane form = new GridPane();

        form.setPadding(new Insets(15));
        form.setHgap(12);
        form.setVgap(12);

        form.addRow(0, new Label("Customer ID:"), customerIdField);
        form.addRow(1, new Label("Customer Name:"), customerNameField);
        form.addRow(2, new Label("Phone Number:"), phoneField);
        form.addRow(3, new Label("Vehicle Registration:"), registrationField);
        form.addRow(4, new Label("Vehicle Model:"), vehicleModelField);
        form.addRow(5, new Label("Service Type:"), serviceTypeBox);
        form.addRow(6, new Label("Appointment Date:"), appointmentDatePicker);
        form.addRow(7, new Label("Appointment Time:"), appointmentTimeBox);

        // Table
        bookingTable = new TableView<>();
        bookingTable.setItems(bookingList);

        TableColumn<ServiceBooking, Integer> idColumn =
                new TableColumn<>("Booking ID");

        idColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("bookingId")
        );

        TableColumn<ServiceBooking, String> nameColumn =
                new TableColumn<>("Customer");

        nameColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("customerName")
        );

        TableColumn<ServiceBooking, String> vehicleColumn =
                new TableColumn<>("Vehicle");

        vehicleColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("vehicleModel")
        );

        TableColumn<ServiceBooking, String> serviceColumn =
                new TableColumn<>("Service");

        serviceColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("serviceType")
        );

        TableColumn<ServiceBooking, LocalDate> dateColumn =
                new TableColumn<>("Appointment Date");

        dateColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("appointmentDate")
        );

        TableColumn<ServiceBooking, String> timeColumn =
                new TableColumn<>("Appointment Time");

        timeColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("appointmentTime")
        );

        bookingTable.getColumns().addAll(
                idColumn,
                nameColumn,
                vehicleColumn,
                serviceColumn,
                dateColumn,
                timeColumn
        );

        bookingTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // Buttons
        Button bookButton = new Button("Book Service");
        Button viewButton = new Button("View Bookings");
        Button detailsButton = new Button("View Details");
        Button deleteButton = new Button("Delete Booking");
        Button clearButton = new Button("Clear Form");

        bookButton.setOnAction(event -> bookService());

        // Show total only when manually requested
        viewButton.setOnAction(event -> loadBookings(true));

        detailsButton.setOnAction(event -> viewDetails());

        deleteButton.setOnAction(event ->
                showMessage(
                        "Delete Booking",
                        "Database deletion has not been connected yet."
                )
        );

        clearButton.setOnAction(event -> clearForm());

        HBox buttons = new HBox(
                10,
                bookButton,
                viewButton,
                detailsButton,
                deleteButton,
                clearButton
        );

        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));

        // Main layout
        VBox root = new VBox(
                15,
                title,
                form,
                buttons,
                new Label("Booking Records"),
                bookingTable
        );

        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 1000, 750);

        stage.setTitle("Service Booking System");
        stage.setScene(scene);
        stage.show();

        // Load records silently when application starts
        loadBookings(false);
    }

    // Save booking to MySQL
    private void bookService() {

        if (customerIdField.getText().isBlank()
                || customerNameField.getText().isBlank()
                || phoneField.getText().isBlank()
                || registrationField.getText().isBlank()
                || vehicleModelField.getText().isBlank()
                || serviceTypeBox.getValue() == null
                || appointmentDatePicker.getValue() == null
                || appointmentTimeBox.getValue() == null) {

            showMessage(
                    "Validation Error",
                    "Please complete all fields."
            );

            return;
        }

        if (!phoneField.getText().matches("[0-9+()\\- ]{7,20}")) {

            showMessage(
                    "Validation Error",
                    "Please enter a valid phone number."
            );

            return;
        }

        if (appointmentDatePicker.getValue().isBefore(LocalDate.now())) {

            showMessage(
                    "Validation Error",
                    "Appointment date cannot be in the past."
            );

            return;
        }

        ServiceBooking booking = new ServiceBooking(
                0,
                customerIdField.getText().trim(),
                customerNameField.getText().trim(),
                phoneField.getText().trim(),
                registrationField.getText().trim(),
                vehicleModelField.getText().trim(),
                serviceTypeBox.getValue(),
                appointmentDatePicker.getValue(),
                appointmentTimeBox.getValue()
        );

        Thread databaseThread = new Thread(() -> {

            try {

                // Insert booking into MySQL
                bookingService.bookService(booking);

                // Retrieve updated booking records
                List<ServiceBooking> bookings =
                        bookingService.getAllBookings();

                Platform.runLater(() -> {

                    bookingList.setAll(bookings);

                    clearForm();

                    showMessage(
                            "Booking Successful",
                            "The service booking was saved successfully."
                    );
                });

            } catch (Exception e) {

                e.printStackTrace();

                Platform.runLater(() ->
                        showMessage(
                                "Database Error",
                                e.getMessage()
                        )
                );
            }
        });

        databaseThread.setDaemon(true);
        databaseThread.start();
    }

    // Load bookings from MySQL
    private void loadBookings() {
        loadBookings(false);
    }

    private void loadBookings(boolean showPopup) {

        Thread databaseThread = new Thread(() -> {

            try {

                List<ServiceBooking> bookings =
                        bookingService.getAllBookings();

                Platform.runLater(() -> {

                    bookingList.setAll(bookings);

                    if (showPopup) {

                        showMessage(
                                "Bookings Loaded",
                                "Total bookings: " + bookings.size()
                        );
                    }
                });

            } catch (SQLException e) {

                e.printStackTrace();

                Platform.runLater(() ->
                        showMessage(
                                "Database Error",
                                e.getMessage()
                        )
                );
            }
        });

        databaseThread.setDaemon(true);
        databaseThread.start();
    }

    // Display selected booking details
    private void viewDetails() {

        ServiceBooking selected =
                bookingTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            showMessage(
                    "No Selection",
                    "Please select a booking from the table."
            );

            return;
        }

        String details =
                "Booking ID: " + selected.getBookingId() +
                        "\nCustomer ID: " + selected.getCustomerId() +
                        "\nCustomer Name: " + selected.getCustomerName() +
                        "\nPhone: " + selected.getPhoneNumber() +
                        "\nRegistration: " + selected.getVehicleRegistration() +
                        "\nVehicle: " + selected.getVehicleModel() +
                        "\nService: " + selected.getServiceType() +
                        "\nDate: " + selected.getAppointmentDate() +
                        "\nTime: " + selected.getAppointmentTime();

        showMessage("Booking Details", details);
    }

    // Clear form
    private void clearForm() {

        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        vehicleModelField.clear();

        serviceTypeBox.setValue(null);

        appointmentDatePicker.setValue(LocalDate.now());

        appointmentTimeBox.setValue(null);
    }

    // Display alerts
    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
