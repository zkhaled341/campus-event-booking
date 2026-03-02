package model.booking;

/**
 * Booking
 * --------
 * Represents a reservation made by a user for a specific event.
 *
 * This class is a simple data model (POJO) that stores:
 * - bookingId (unique identifier)
 * - userId (who made the booking)
 * - eventId (which event was booked)
 * - status (CONFIRMED, WAITLISTED, CANCELLED)
 */
public class Booking {

    //Unique ID for this booking (ex: B1, B2, etc.)
    private String bookingId;

    //ID of the user who made the booking
    private String userId;

    //ID of the event being booked
    private String eventId;

    //Current booking status (enum type)
    private BookingStatus status;

    /**
     * Constructor
     * Creates a new Booking object with all required information.
     */
    public Booking(String bookingId, String userId, String eventId, BookingStatus status){
        this.bookingId = bookingId;
        this.userId = userId;
        this.eventId = eventId;
        this.status = status;
    }

    //Returns the unique booking ID.
    public String getBookingId(){
        return bookingId;
    }

    //Returns the ID of the user who made the booking.
    public String getUserId(){
        return userId;
    }

    //Returns the ID of the event associated with this booking.
     public String getEventId(){
        return eventId;
    }

    //Returns the current booking status.
    public BookingStatus getStatus(){
        return status;
    }

    /**
     * Updates the booking status.
     * Used when:
     * - Cancelling a booking
     * - Promoting from waitlist to confirmed
     */
    public void setStatus(BookingStatus status){
        this.status = status;
    }

    /**
     * toString()
     * ----------
     * Provides a readable representation of the booking.
     * Useful for debugging and console output.
     */
    @Override
    public String toString(){
        return bookingId + " | " + userId + " | " + eventId + " | " + status;
    }
}