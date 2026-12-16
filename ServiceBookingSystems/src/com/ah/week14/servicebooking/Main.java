package com.ah.week14.servicebooking;

import com.ah.week14.servicebooking.model.ServiceBooking;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class Main extends Application {

    private int nextBookingId = 1;

    @Override
    public void start(Stage stage) {

        // Main layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Header
        Label title = new Label("Service Booking System");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Label subtitle = new Label(
                "Vehicle Maintenance and Appointment Management"
        );

        VBox header = new VBox(8, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(15));

        // Booking form
        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setHgap(15);
        form.setVgap(15);

        // Customer and vehicle fields
        TextField customerIdField = new TextField();
        TextField customerNameField = new TextField();
        TextField phoneField = new TextField();
        TextField registrationField = new TextField();
        TextField vehicleModelField = new TextField();

        customerIdField.setPromptText("Enter customer ID");
        customerNameField.setPromptText("Enter customer name");
        phoneField.setPromptText("Enter phone number");
        registrationField.setPromptText("Enter vehicle registration");
        vehicleModelField.setPromptText("Enter vehicle model");

        // Service selection
        ComboBox<String> serviceTypeBox = new ComboBox<>();

        serviceTypeBox.getItems().addAll(
                "Oil Change",
                "Tire Replacement",
                "Brake Inspection",
                "Engine Repair",
                "General Maintenance"
        );

        serviceTypeBox.setPromptText("Select service");

        // Appointment date
        DatePicker appointmentDatePicker = new DatePicker();
        appointmentDatePicker.setPromptText("Select date");

        // Appointment time
        ComboBox<String> appointmentTimeBox = new ComboBox<>();

        appointmentTimeBox.getItems().addAll(
                "09:00 AM", "10:00 AM", "11:00 AM",
                "12:00 PM", "01:00 PM", "02:00 PM",
                "03:00 PM", "04:00 PM"
        );

        appointmentTimeBox.setPromptText("Select time");

        // Add fields to form
        form.add(new Label("Customer ID:"), 0, 0);
        form.add(customerIdField, 1, 0);

        form.add(new Label("Customer Name:"), 0, 1);
        form.add(customerNameField, 1, 1);

        form.add(new Label("Phone Number:"), 0, 2);
        form.add(phoneField, 1, 2);

        form.add(new Label("Vehicle Registration:"), 0, 3);
        form.add(registrationField, 1, 3);

        form.add(new Label("Vehicle Model:"), 0, 4);
        form.add(vehicleModelField, 1, 4);

        form.add(new Label("Service Type:"), 0, 5);
        form.add(serviceTypeBox, 1, 5);

        form.add(new Label("Appointment Date:"), 0, 6);
        form.add(appointmentDatePicker, 1, 6);

        form.add(new Label("Appointment Time:"), 0, 7);
        form.add(appointmentTimeBox, 1, 7);

        // Buttons
        Button bookButton = new Button("Book Service");
        Button viewButton = new Button("View Bookings");
        Button detailsButton = new Button("View Details");
        Button deleteButton = new Button("Delete Booking");
        Button clearButton = new Button("Clear Form");

        HBox buttons = new HBox(
                10,
                bookButton,
                viewButton,
                detailsButton,
                deleteButton,
                clearButton
        );

        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(15));

        // Bookings table
        TableView<ServiceBooking> bookingTable = new TableView<>();

        TableColumn<ServiceBooking, Integer> idColumn =
                new TableColumn<>("Booking ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("bookingId")
        );

        TableColumn<ServiceBooking, String> customerColumn =
                new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerName")
        );

        TableColumn<ServiceBooking, String> vehicleColumn =
                new TableColumn<>("Vehicle");
        vehicleColumn.setCellValueFactory(
                new PropertyValueFactory<>("vehicleModel")
        );

        TableColumn<ServiceBooking, String> serviceColumn =
                new TableColumn<>("Service");
        serviceColumn.setCellValueFactory(
                new PropertyValueFactory<>("serviceType")
        );

        TableColumn<ServiceBooking, LocalDate> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("appointmentDate")
        );

        TableColumn<ServiceBooking, String> timeColumn =
                new TableColumn<>("Time");
        timeColumn.setCellValueFactory(
                new PropertyValueFactory<>("appointmentTime")
        );

        bookingTable.getColumns().addAll(
                idColumn,
                customerColumn,
                vehicleColumn,
                serviceColumn,
                dateColumn,
                timeColumn
        );

        bookingTable.setPlaceholder(
                new Label("No bookings available.")
        );

        bookingTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // Table section
        Label tableTitle = new Label("Existing Bookings");
        tableTitle.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        VBox tableSection = new VBox(
                10,
                tableTitle,
                bookingTable
        );

        tableSection.setPadding(new Insets(10));

        VBox centerContent = new VBox(
                10,
                form,
                buttons,
                tableSection
        );

        centerContent.setAlignment(Pos.CENTER);

        root.setTop(header);
        root.setCenter(centerContent);

        // BOOK SERVICE BUTTON
        bookButton.setOnAction(event -> {

            // Required field validation
            if (customerIdField.getText().isBlank()
                    || customerNameField.getText().isBlank()
                    || phoneField.getText().isBlank()
                    || registrationField.getText().isBlank()
                    || vehicleModelField.getText().isBlank()
                    || serviceTypeBox.getValue() == null
                    || appointmentDatePicker.getValue() == null
                    || appointmentTimeBox.getValue() == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Missing Information",
                        "Please complete all booking fields."
                );

                return;
            }

            // Phone validation
            String phone = phoneField.getText().trim();

            if (!phone.matches("[+0-9() -]{7,20}")
                    || !phone.matches(".*[0-9].*")) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Phone Number",
                        "Please enter a valid phone number."
                );

                return;
            }

            // Registration validation
            String registration =
                    registrationField.getText().trim();

            if (!registration.matches("[A-Za-z0-9 -]{2,20}")) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Registration",
                        "Please enter a valid vehicle registration."
                );

                return;
            }

            // Appointment date validation
            LocalDate appointmentDate =
                    appointmentDatePicker.getValue();

            if (appointmentDate.isBefore(LocalDate.now())) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Date",
                        "You cannot book an appointment in the past."
                );

                return;
            }

            // Create booking
            ServiceBooking booking = new ServiceBooking(
                    nextBookingId,
                    customerIdField.getText().trim(),
                    customerNameField.getText().trim(),
                    phone,
                    registration,
                    vehicleModelField.getText().trim(),
                    serviceTypeBox.getValue(),
                    appointmentDate,
                    appointmentTimeBox.getValue()
            );

            // Add booking to table
            bookingTable.getItems().add(booking);

            nextBookingId++;

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Booking Successful",
                    "Your service appointment has been created!"
            );

            clearForm(
                    customerIdField,
                    customerNameField,
                    phoneField,
                    registrationField,
                    vehicleModelField,
                    serviceTypeBox,
                    appointmentDatePicker,
                    appointmentTimeBox
            );
        });

        // VIEW BOOKINGS BUTTON
        viewButton.setOnAction(event -> {

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Bookings",
                    "Total bookings: "
                            + bookingTable.getItems().size()
            );
        });

        // VIEW DETAILS BUTTON
        detailsButton.setOnAction(event -> {

            ServiceBooking selectedBooking =
                    bookingTable.getSelectionModel().getSelectedItem();

            if (selectedBooking == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "No Booking Selected",
                        "Please select a booking from the table first."
                );

                return;
            }

            String details =
                    "Booking ID: " + selectedBooking.getBookingId() + "\n" +
                            "Customer ID: " + selectedBooking.getCustomerId() + "\n" +
                            "Customer Name: " + selectedBooking.getCustomerName() + "\n" +
                            "Phone Number: " + selectedBooking.getPhoneNumber() + "\n" +
                            "Vehicle Registration: " + selectedBooking.getVehicleRegistration() + "\n" +
                            "Vehicle Model: " + selectedBooking.getVehicleModel() + "\n" +
                            "Service Type: " + selectedBooking.getServiceType() + "\n" +
                            "Appointment Date: " + selectedBooking.getAppointmentDate() + "\n" +
                            "Appointment Time: " + selectedBooking.getAppointmentTime();

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Booking Details",
                    details
            );
        });

        // DELETE BOOKING BUTTON
        deleteButton.setOnAction(event -> {

            ServiceBooking selectedBooking =
                    bookingTable.getSelectionModel().getSelectedItem();

            if (selectedBooking == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "No Booking Selected",
                        "Please select a booking to delete."
                );

                return;
            }

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Delete Booking");
            confirmation.setHeaderText("Delete selected booking?");
            confirmation.setContentText(
                    "Booking ID: " + selectedBooking.getBookingId()
            );

            confirmation.showAndWait().ifPresent(response -> {

                if (response == ButtonType.OK) {

                    bookingTable.getItems().remove(selectedBooking);

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Booking Deleted",
                            "The booking has been deleted."
                    );
                }
            });
        });

        // CLEAR FORM BUTTON
        clearButton.setOnAction(event -> {

            clearForm(
                    customerIdField,
                    customerNameField,
                    phoneField,
                    registrationField,
                    vehicleModelField,
                    serviceTypeBox,
                    appointmentDatePicker,
                    appointmentTimeBox
            );
        });

        // Window
        Scene scene = new Scene(root, 1100, 900);

        stage.setTitle("Service Booking System");
        stage.setScene(scene);
        stage.show();
    }

    // Clear form helper method
    private void clearForm(
            TextField customerId,
            TextField customerName,
            TextField phone,
            TextField registration,
            TextField vehicleModel,
            ComboBox<String> serviceType,
            DatePicker appointmentDate,
            ComboBox<String> appointmentTime) {

        customerId.clear();
        customerName.clear();
        phone.clear();
        registration.clear();
        vehicleModel.clear();

        serviceType.getSelectionModel().clearSelection();
        appointmentDate.setValue(null);
        appointmentTime.getSelectionModel().clearSelection();
    }

    // Alert helper method
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
