package manager;

import model.user.User;
import model.event.Event;
import model.booking.Booking;
import model.booking.BookingStatus;
import java.util.*;

/**
 * BookingManager
 * This class implements the core rules of the system:
 * 1. Booking limits per user type.
 * 2. Capacity management.
 * 3. Automatic waitlist promotion.
 */
public class BookingManager {
    private UserManager userManager;
    private EventManager eventManager;
    private Map<String, Booking> bookings = new HashMap<>();

    public BookingManager(UserManager userManager, EventManager eventManager) {
        this.userManager = userManager;
        this.eventManager = eventManager;
    }

    /**
     * Creates a booking if all rules are met.
     */
    public String createBooking(String userId, String eventId) {
        User u = userManager.getUserById(userId);
        Event e = eventManager.getEventById(eventId);

        if (u == null || e == null) return "Error: Invalid IDs.";
        if (e.getStatus().equalsIgnoreCase("Cancelled")) return "Error: Event is cancelled.";

        // Prevent duplicate bookings for the same event
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId) && b.getStatus() != BookingStatus.CANCELLED) {
                return "Error: User already has an active booking.";
            }
        }

        // Enforce polymorphic user limits (Student=3, Staff=5, Guest=1)
        long activeCount = bookings.values().stream()
                .filter(b -> b.getUserId().equals(userId) && b.getStatus() == BookingStatus.CONFIRMED)
                .count();
        if (activeCount >= u.getMaxBookings()) {
            return "Error: " + u.getUserType() + " limit reached.";
        }

        String bookingId = "B-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        BookingStatus status;

        // Handle Capacity and Waitlisting
        if (e.getConfirmedUserIds().size() < e.getCapacity()) {
            status = BookingStatus.CONFIRMED;
            e.getConfirmedUserIds().add(userId);
        } else {
            status = BookingStatus.WAITLISTED;
            e.getWaitlistUserIds().add(userId);
        }

        bookings.put(bookingId, new Booking(bookingId, userId, eventId, status));
        return "Success: " + status + " for " + u.getName();
    }


     // Cancels a booking and triggers waitlist promotion if necessary
    public String cancelBooking(String userId, String eventId) {
        Booking bookingToCancel = null;
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId) && b.getStatus() != BookingStatus.CANCELLED) {
                bookingToCancel = b;
                break;
            }
        }

        if (bookingToCancel == null) return "Error: Booking not found.";

        Event e = eventManager.getEventById(eventId);
        bookingToCancel.setStatus(BookingStatus.CANCELLED);

        // Automatic Waitlist Promotion
        if (e.getConfirmedUserIds().contains(userId)) {
            e.getConfirmedUserIds().remove(userId);

            if (!e.getWaitlistUserIds().isEmpty()) {
                String promotedId = e.getWaitlistUserIds().poll(); // Get next in line
                e.getConfirmedUserIds().add(promotedId);

                // Update the promoted person's booking object
                for (Booking b : bookings.values()) {
                    if (b.getUserId().equals(promotedId) && b.getEventId().equals(eventId) && b.getStatus() == BookingStatus.WAITLISTED) {
                        b.setStatus(BookingStatus.CONFIRMED);
                        return "Success: Cancelled. " + promotedId + " promoted to CONFIRMED.";
                    }
                }
            }
        } else {
            e.getWaitlistUserIds().remove(userId);
        }
        return "Success: Cancelled for " + userId;
    }

    // Clear bookings when an event is cancelled
    public void cancelAllBookingsForEvent(String eventId) {
        bookings.values().stream()
                .filter(b -> b.getEventId().equals(eventId))
                .forEach(b -> b.setStatus(BookingStatus.CANCELLED));
    }

    public Map<String, Booking> getBookings() { return bookings; }

    public String getUserBookingReport(String userId) {
        User u = userManager.getUserById(userId);
        if (u == null) return "User Not Found";
        StringBuilder sb = new StringBuilder("Report for " + u.getName() + ":\n");
        bookings.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .forEach(b -> sb.append("- Event ID: ").append(b.getEventId()).append(" [").append(b.getStatus()).append("]\n"));
        return sb.toString();
    }
}