package com.ah.week14.servicebooking.service;

import com.ah.week14.servicebooking.dao.BookingDAO;
import com.ah.week14.servicebooking.model.ServiceBooking;

import java.sql.SQLException;
import java.util.List;

public class ServiceBookingService {

    private final BookingDAO bookingDAO;

    public ServiceBookingService() {
        bookingDAO = new BookingDAO();
    }

    public void bookService(ServiceBooking booking) throws SQLException {
        bookingDAO.insertBooking(booking);
    }

    public List<ServiceBooking> getAllBookings() throws SQLException {
        return bookingDAO.getAllBookings();
    }
}
