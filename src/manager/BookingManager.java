package manager;

import model.event.Event;
import model.user.*;
import model.booking.*;

import java.time.LocalDateTime;
import java.util.*;

public class BookingManager {

    private UserManager userManager;
    private EventManager eventManager;

    private Map<String, Booking> bookings = new HashMap<>();
    private int bookingCounter = 1;

    public BookingManager(UserManager userManager, EventManager eventManager) {
        this.userManager = userManager;
        this.eventManager = eventManager;
    }

    public String createBooking(String userId, String eventId) {

        User user = userManager.getUserById(userId);
        Event event = eventManager.getEventById(eventId);

        if (user == null || event == null) {
            return "Error: User or Event not found.";
        }

        if (event.getStatus().equalsIgnoreCase("Cancelled")) {
            return "Error: Cannot book a cancelled event.";
        }

        // Prevent duplicate booking
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId)
                    && b.getStatus() != BookingStatus.CANCELLED) {
                return "Error: Duplicate booking.";
            }
        }

        int activeBookings = getActiveBookingCount(userId);

        if (user instanceof Student && activeBookings >= 3)
            return "Error: Student limit reached.";
        if (user instanceof Staff && activeBookings >= 5)
            return "Error: Staff limit reached.";
        if (user instanceof Guest && activeBookings >= 1)
            return "Error: Guest limit reached.";

        String bookingId = "B" + bookingCounter++;

        if (event.getConfirmedUserIds().size() < event.getCapacity()) {

            Booking booking = new Booking(
                    bookingId, userId, eventId, BookingStatus.CONFIRMED
            );

            bookings.put(bookingId, booking);
            event.getConfirmedUserIds().add(userId);

            return "CONFIRMED (" + bookingId + ")";
        }

        else {

            Booking booking = new Booking(
                    bookingId, userId, eventId, BookingStatus.WAITLISTED
            );

            bookings.put(bookingId, booking);
            event.getWaitlistUserIds().add(userId);

            return "WAITLISTED (" + bookingId + ")";
        }
    }

    public String cancelBooking(String userId, String eventId) {

        Event event = eventManager.getEventById(eventId);
        if (event == null) return "Error: Event not found.";

        boolean removed = false;

        if (event.getConfirmedUserIds().remove(userId)) {
            removed = true;
            promoteFromWaitlist(event);
        } else {
            removed = event.getWaitlistUserIds().remove(userId);
        }

        // Update booking status
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId)) {
                b.setStatus(BookingStatus.CANCELLED);
            }
        }

        return removed ? "Cancelled." : "Error: No booking found.";
    }

    private void promoteFromWaitlist(Event event) {

        if (event.getConfirmedUserIds().size() < event.getCapacity()
                && !event.getWaitlistUserIds().isEmpty()) {

            String nextUserId = event.getWaitlistUserIds().poll();

            event.getConfirmedUserIds().add(nextUserId);

            // Update booking status
            for (Booking b : bookings.values()) {
                if (b.getUserId().equals(nextUserId)
                        && b.getEventId().equals(event.getEventId())
                        && b.getStatus() == BookingStatus.WAITLISTED) {

                    b.setStatus(BookingStatus.CONFIRMED);
                    break;
                }
            }
        }
    }

    private int getActiveBookingCount(String userId) {

        int count = 0;

        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId)
                    && b.getStatus() != BookingStatus.CANCELLED) {
                count++;
            }
        }

        return count;
    }

    public Map<String, Booking> getBookings() {
        return bookings;
    }

    /**
     * Searches the central bookings map to find every event a specific user has joined.
     * This matches your BookingManager's use of Map<String, Booking>.
     */
    public String getUserBookingReport(String userId) {
        StringBuilder sb = new StringBuilder("=== Bookings for User: " + userId + " ===\n");
        boolean found = false;

        for (model.booking.Booking b : bookings.values()) {
            if (b.getUserId().equalsIgnoreCase(userId)) {
                sb.append("Event: ").append(b.getEventId())
                        .append(" | Status: ").append(b.getStatus())
                        .append("\n");
                found = true;
            }
        }

        if (!found) return "No bookings found for User ID: " + userId + "\n";
        return sb.toString();
    }
}