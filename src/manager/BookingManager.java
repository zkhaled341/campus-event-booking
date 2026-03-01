package manager;

import model.user.User;
import model.event.Event;
import model.booking.Booking;
import model.booking.BookingStatus;

import java.util.*;

public class BookingManager {
    private Map<String, Booking> bookings = new HashMap<>();
    private UserManager usermanager;
    private EventManager eventmanager;

    private int booingCounter = 1;


public BookingManager(UserManager userManager, EventManager eventManager){
    this.userManager = userManager;
    this.eventManager = eventManager;
}

public String createBooking(String userId, String eventId) {
    User user = userManager.getUser(userId);
    Event event = eventManager.getEvent(eventId);

    if (user == null) return "User not found.";
    if (event == null) return "Event not found.";

    if (event.getStatus().name().equals("CANCELLED")) return "Event is cancelled.";
    if (hasDuplicateBooking(userId, eventId)) return "User already booked this event.";
    if (getActiveBookingCount(userId) >= user.getMaxBookings()) return "User exceeded booking limit.";

    String bookingId = "B" + bookingCounter++;
    Booking booking;

    if (event.getConfirmedUsers().size() < event.getCapacity()) {
        event.getConfirmedUsers().add(userId);
        booking = new Booking(bookingId, userId, eventId, BookingStatus.CONFIRMED);
    }else{
        event.getWaitlist().add(userId);
        booking = new Booking(bookingId, userId, eventId, BookingStatus.WAITLISTED);
    }

    bookings.put(bookingId, booking);
    return "Booking successful: " + booking.getStatus();
}
public String cancelBooking(String bookingId){
    Booking booking = new bookings.get(bookingId);

    if (booking == null) return "Booking not found.";
    if (booking.getStatus() == BookingStatus.CANCELLED)
        return "Booking already cancelled.";

        Event event = eventManager.getEvent(booking.getEventId());
    String userId = booking.getUserId();

    if (booking.getStatus() == BookingStatus.CONFIRMED) {
        event.getConfirmedUsers().remove(userId);
        booking.setStatus(BookingStatus.CANCELLED);
        promoteWaitlistedUser(event);
        return "Confirmed booking cancelled. Promotion checked.";
    }
    if (booking.getStatus() == BookingStatus.WAITLISTED) {

        // Remove user from waitlist queue
        event.getWaitlist().remove(userId);

        booking.setStatus(BookingStatus.CANCELLED);

        return "Waitlisted booking cancelled.";
    }

    return "Cancellation complete.";
}

    private void promoteWaitlistedUser(Event event) {

        // If waitlist not empty
        if (!event.getWaitlist().isEmpty()) {

            // Remove first person from waitlist
            String promotedUserId = event.getWaitlist().poll();

            // Add them to confirmed list
            event.getConfirmedUsers().add(promotedUserId);

            // Find their booking and update status
            for (Booking b : bookings.values()) {
                if (b.getUserId().equals(promotedUserId)
                        && b.getEventId().equals(event.getEventId())
                        && b.getStatus() == BookingStatus.WAITLISTED) {

                    b.setStatus(BookingStatus.CONFIRMED);
                    break;
                }
            }

            System.out.println("User " + promotedUserId + " promoted to confirmed.");
        }
    }

    // ======================================================
    // HELPER METHODS
    // ======================================================

    /*
     * Checks if user already has an active booking
     * (not cancelled) for the same event.
     */
    private boolean hasDuplicateBooking(String userId, String eventId) {

        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId)
                    && b.getEventId().equals(eventId)
                    && b.getStatus() != BookingStatus.CANCELLED) {
                return true;
            }
        }
        return false;
    }

    /*
     * Counts how many CONFIRMED bookings
     * the user currently has.
     */
    private int getActiveBookingCount(String userId) {

        int count = 0;

        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId)
                    && b.getStatus() == BookingStatus.CONFIRMED) {
                count++;
            }
        }

        return count;
    }

    /*
     * Returns all bookings (useful for debugging or viewing).
     */
    public Collection<Booking> getAllBookings() {
        return bookings.values();
    }

}