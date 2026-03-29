package manager;

import model.event.Event;
import model.user.*;
import model.booking.*;
import java.util.HashMap;
import java.util.Map;

import java.util.Map;
import java.util.HashMap;
import java.util.function.Consumer;

import model.booking.Booking;
import model.booking.BookingStatus;
import model.event.Event;

public class BookingManager {

    private Map<String, Booking> bookings = new HashMap<>();
    private int bookingCounter = 1;
    private UserManager userManager;
    private EventManager eventManager;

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

        // Check limits based on User Type
        if (user instanceof Student && activeBookings >= 3) return "Error: Student limit reached.";
        if (user instanceof Staff && activeBookings >= 5) return "Error: Staff limit reached.";
        if (user instanceof Guest && activeBookings >= 1) return "Error: Guest limit reached.";

        String bookingId = "B" + bookingCounter++;

        if (event.getConfirmedUserIds().size() < event.getCapacity()) {
            Booking booking = new Booking(bookingId, userId, eventId, BookingStatus.CONFIRMED);
            bookings.put(bookingId, booking);
            event.getConfirmedUserIds().add(userId);
            return "CONFIRMED (" + bookingId + ")";
        } else {
            Booking booking = new Booking(bookingId, userId, eventId, BookingStatus.WAITLISTED);
            bookings.put(bookingId, booking);
            event.getWaitlistUserIds().add(userId);
            return "WAITLISTED (" + bookingId + ")";
        }
    }

    private Consumer<String> promotionCallback;

    // Store events here
    private Map<String, Event> eventMap = new HashMap<>();

    public void setPromotionCallback(Consumer<String> callback) {
        this.promotionCallback = callback;
    }

    public Event getEvent(String eventId) {
        return eventMap.get(eventId);
    }

    // THIS IS THE ONLY VERSION OF CANCELBOOKING YOU NEED
    public String cancelBooking(String userId, String eventId) {
        Event event = eventManager.getEventById(eventId);
        if (event == null) return "Error: Event not found.";

        boolean removed = false;

        // Try to remove from confirmed first
        if (event.getConfirmedUserIds().remove(userId)) {
            removed = true;
            promoteFromWaitlist(event);
        } else {
            // Otherwise try to remove from waitlist
            removed = event.getWaitlistUserIds().remove(userId);
        }

        if (removed) {
            for (Booking b : bookings.values()) {
                if (b.getUserId().equals(userId) && b.getEventId().equals(eventId)
                        && b.getStatus() != BookingStatus.CANCELLED) {
                    b.setStatus(BookingStatus.CANCELLED);
                    break;
                }
            }
            return "Cancelled.";
        }
        return "Error: No booking found.";
    }

    private void promoteFromWaitlist(Event event) {
        if (event.getConfirmedUserIds().size() < event.getCapacity()
                && !event.getWaitlistUserIds().isEmpty()) {

            String nextUserId = event.getWaitlistUserIds().poll();
            event.getConfirmedUserIds().add(nextUserId);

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
            if (b.getUserId().equals(userId) && b.getStatus() != BookingStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    public String getUserBookingReport(String userId) {
        StringBuilder sb = new StringBuilder("=== Bookings for User: " + userId + " ===\n");
        boolean found = false;
        for (Booking b : bookings.values()) {
            if (b.getUserId().equalsIgnoreCase(userId)) {
                sb.append("Event: ").append(b.getEventId())
                        .append(" | Status: ").append(b.getStatus()).append("\n");
                found = true;
            }
        }
        return found ? sb.toString() : "No bookings found for User ID: " + userId + "\n";
    }

    public Map<String, Booking> getBookings() {
        return bookings;
    }
}