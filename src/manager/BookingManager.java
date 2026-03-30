package manager;

import model.event.Event;
import model.user.*;
import model.booking.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class BookingManager {

    private Map<String, Booking> bookings = new HashMap<>();
    private int bookingCounter = 1;

    private UserManager userManager;
    private EventManager eventManager;

    // 🔥 Callback for UI log (VERY IMPORTANT)
    private Consumer<String> promotionCallback;

    public BookingManager(UserManager userManager, EventManager eventManager) {
        this.userManager = userManager;
        this.eventManager = eventManager;
    }

    // 🔥 SET CALLBACK FROM UI
    public void setPromotionCallback(Consumer<String> callback) {
        this.promotionCallback = callback;
    }

    // ================= CREATE BOOKING =================
    public String createBooking(String userId, String eventId) {

        User user = userManager.getUserById(userId);
        Event event = eventManager.getEventById(eventId);

        if (user == null || event == null) {
            return "Error: User or Event not found.";
        }

        if (event.getStatus().equalsIgnoreCase("Cancelled")) {
            return "Error: Cannot book cancelled event.";
        }

        // Prevent duplicate booking
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId)
                    && b.getEventId().equals(eventId)
                    && b.getStatus() != BookingStatus.CANCELLED) {
                return "Error: Duplicate booking.";
            }
        }

        int activeBookings = getActiveBookingCount(userId);

        // Limits
        if (user instanceof Student && activeBookings >= 3) return "Error: Student limit reached.";
        if (user instanceof Staff && activeBookings >= 5) return "Error: Staff limit reached.";
        if (user instanceof Guest && activeBookings >= 1) return "Error: Guest limit reached.";

        String bookingId = "B" + bookingCounter++;

        // CONFIRMED
        if (event.getConfirmedUserIds().size() < event.getCapacity()) {

            Booking booking = new Booking(bookingId, userId, eventId, BookingStatus.CONFIRMED);
            bookings.put(bookingId, booking);

            event.getConfirmedUserIds().add(userId);

            return "CONFIRMED (" + bookingId + ")";
        }

        // WAITLISTED
        Booking booking = new Booking(bookingId, userId, eventId, BookingStatus.WAITLISTED);
        bookings.put(bookingId, booking);

        event.getWaitlistUserIds().add(userId);

        return "WAITLISTED (" + bookingId + ")";
    }

    // ================= CANCEL BOOKING =================
    public String cancelBooking(String userId, String eventId) {

        Event event = eventManager.getEventById(eventId);
        if (event == null) return "Error: Event not found.";

        boolean removed = false;

        // Remove from confirmed
        if (event.getConfirmedUserIds().remove(userId)) {
            removed = true;
            promoteFromWaitlist(event);
        }
        // Remove from waitlist
        else {
            removed = event.getWaitlistUserIds().remove(userId);
        }

        // Update booking status
        if (removed) {
            for (Booking b : bookings.values()) {
                if (b.getUserId().equals(userId)
                        && b.getEventId().equals(eventId)
                        && b.getStatus() != BookingStatus.CANCELLED) {

                    b.setStatus(BookingStatus.CANCELLED);
                    break;
                }
            }
            return "Cancelled.";
        }

        return "Error: No booking found.";
    }

    // ================= WAITLIST PROMOTION =================
    private void promoteFromWaitlist(Event event) {

        if (event.getConfirmedUserIds().size() < event.getCapacity()
                && !event.getWaitlistUserIds().isEmpty()) {

            String nextUserId = event.getWaitlistUserIds().poll();
            event.getConfirmedUserIds().add(nextUserId);

            // Update booking object
            for (Booking b : bookings.values()) {
                if (b.getUserId().equals(nextUserId)
                        && b.getEventId().equals(event.getEventId())
                        && b.getStatus() == BookingStatus.WAITLISTED) {

                    b.setStatus(BookingStatus.CONFIRMED);
                    break;
                }
            }

            // 🔥 SEND MESSAGE TO UI
            if (promotionCallback != null) {
                promotionCallback.accept("PROMOTED: User " + nextUserId +
                        " moved from waitlist → confirmed for event " + event.getEventId());
            }
        }
    }

    // ================= COUNT BOOKINGS =================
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

    // ================= USER REPORT =================
    public String getUserBookingReport(String userId) {

        StringBuilder sb = new StringBuilder("=== Bookings for User: " + userId + " ===\n");

        boolean found = false;

        for (Booking b : bookings.values()) {
            if (b.getUserId().equalsIgnoreCase(userId)) {
                sb.append("Event: ")
                        .append(b.getEventId())
                        .append(" | Status: ")
                        .append(b.getStatus())
                        .append("\n");
                found = true;
            }
        }

        return found ? sb.toString()
                : "No bookings found for User ID: " + userId + "\n";
    }

    // ================= GET BOOKINGS =================
    public Map<String, Booking> getBookings() {
        return bookings;
    }
}