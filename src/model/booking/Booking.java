package model.booking;

public class Booking {

    private String bookingId;
    private String userId;
    private String eventId;
    private String createdAt;
    private BookingStatus status;

    public Booking(String bookingId, String userId, String eventId, String createdAt, BookingStatus status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.eventId = eventId;
        this.createdAt = createdAt;
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public String getEventId() {
        return eventId;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
