package com.ah.week14.servicebooking.dao;

import com.ah.week14.servicebooking.database.DatabaseConnection;
import com.ah.week14.servicebooking.model.ServiceBooking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public void insertBooking(ServiceBooking booking) throws SQLException {

        String sql = """
                INSERT INTO service_bookings
                (customer_id, customer_name, phone_number,
                 vehicle_registration, vehicle_model,
                 service_type, appointment_date, appointment_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, booking.getCustomerId());
            statement.setString(2, booking.getCustomerName());
            statement.setString(3, booking.getPhoneNumber());
            statement.setString(4, booking.getVehicleRegistration());
            statement.setString(5, booking.getVehicleModel());
            statement.setString(6, booking.getServiceType());
            statement.setDate(7, Date.valueOf(booking.getAppointmentDate()));
            statement.setString(8, booking.getAppointmentTime());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted == 0) {
                throw new SQLException("No booking was inserted.");
            }

            System.out.println("Booking inserted successfully!");
            System.out.println("Rows inserted: " + rowsInserted);
        }
    }

    public List<ServiceBooking> getAllBookings() throws SQLException {

        List<ServiceBooking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM service_bookings ORDER BY booking_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                ServiceBooking booking = new ServiceBooking(
                        resultSet.getInt("booking_id"),
                        resultSet.getString("customer_id"),
                        resultSet.getString("customer_name"),
                        resultSet.getString("phone_number"),
                        resultSet.getString("vehicle_registration"),
                        resultSet.getString("vehicle_model"),
                        resultSet.getString("service_type"),
                        resultSet.getDate("appointment_date").toLocalDate(),
                        resultSet.getString("appointment_time")
                );

                bookings.add(booking);
            }
        }

        return bookings;
    }
}
