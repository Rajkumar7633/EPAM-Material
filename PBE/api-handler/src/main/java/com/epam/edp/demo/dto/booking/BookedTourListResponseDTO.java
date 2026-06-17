package com.epam.edp.demo.dto.booking;

import java.util.ArrayList;
import java.util.List;

public class BookedTourListResponseDTO {
    private List<BookedTourDTO> bookings;

    public BookedTourListResponseDTO(List<BookedTourDTO> bookings) { this.bookings = bookings == null ? null : new ArrayList<>(bookings); }
    public List<BookedTourDTO> getBookings() { return bookings == null ? null : new ArrayList<>(bookings); }
    public void setBookings(List<BookedTourDTO> bookings) { this.bookings = bookings == null ? null : new ArrayList<>(bookings); }
}
