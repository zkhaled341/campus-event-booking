package model.booking;

import java.time.LocalDateTime;

public class Booking {

    private String bookingId;
    private String userId;
    private String eventId;
    private BookingStatus status;
    private LocalDateTime createdAt;

    public Booking(String bookingId, String userId, String eventId, BookingStatus status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.eventId = eventId;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    // Full constructor for loading from CSV
    public Booking(String bookingId, String userId, String eventId,
                   BookingStatus status, LocalDateTime createdAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.eventId = eventId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getBookingId() { return bookingId; }
    public String getUserId() { return userId; }
    public String getEventId() { return eventId; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return bookingId + " | " + userId + " | " + eventId + " | " + status;
    }
}