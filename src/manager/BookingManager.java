package manager;

import model.user.User;
import model.event.Event;
import model.booking.Booking;
import model.booking.BookingStatus;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BookingManager {
    private UserManager userManager;
    private EventManager eventManager;
    private Map<String, Booking> bookings = new HashMap<>();

    public BookingManager(UserManager userManager, EventManager eventManager) {
        this.userManager = userManager;
        this.eventManager = eventManager;
    }

    public String createBooking(String userId, String eventId) {
        User u = userManager.getUserById(userId);
        Event e = eventManager.getEventById(eventId);

        if (u == null) return "Error: User ID '" + userId + "' not found.";
        if (e == null) return "Error: Event ID '" + eventId + "' not found.";
        if (e.getStatus().equalsIgnoreCase("Cancelled")) return "Error: Cannot book a Cancelled event.";

        // Rule: Prevent duplicate bookings
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId) && b.getStatus() != BookingStatus.CANCELLED) {
                return "Error: User already has an active or waitlisted booking for this event.";
            }
        }

        // Rule: Enforce user limits (Students: 3, Staff: 5, Guests: 1)
        int activeCount = 0;
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getStatus() == BookingStatus.CONFIRMED) {
                activeCount++;
            }
        }
        if (activeCount >= u.getMaxBookings()) {
            return "Error: " + u.getUserType() + " booking limit reached (" + u.getMaxBookings() + ").";
        }

        // Generate a unique ID for the booking
        String bookingId = "B-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        BookingStatus status;

        // Rule: Capacity check -> Confirmed vs Waitlisted
        if (e.getConfirmedUserIds().size() < e.getCapacity()) {
            status = BookingStatus.CONFIRMED;
            e.getConfirmedUserIds().add(userId);
        } else {
            status = BookingStatus.WAITLISTED;
            e.getWaitlistUserIds().add(userId);
        }

        Booking newBooking = new Booking(bookingId, userId, eventId, status);
        bookings.put(bookingId, newBooking);

        return "Success: Booking " + status + " for User " + u.getName() + " at Event '" + e.getTitle() + "'. (Booking ID: " + bookingId + ")";
    }

    public String cancelBooking(String userId, String eventId) {
        Booking bookingToCancel = null;
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId) && b.getEventId().equals(eventId) && b.getStatus() != BookingStatus.CANCELLED) {
                bookingToCancel = b;
                break;
            }
        }

        if (bookingToCancel == null) {
            return "Error: No active booking found for User " + userId + " at Event " + eventId;
        }

        Event e = eventManager.getEventById(eventId);
        bookingToCancel.setStatus(BookingStatus.CANCELLED);

        if (e.getConfirmedUserIds().contains(userId)) {
            e.getConfirmedUserIds().remove(userId);

            // Rule: Automatic Waitlist Promotion
            if (!e.getWaitlistUserIds().isEmpty()) {
                String promotedUserId = e.getWaitlistUserIds().poll(); // removes and returns first in queue
                e.getConfirmedUserIds().add(promotedUserId);

                // Find and update their booking status
                for (Booking b : bookings.values()) {
                    if (b.getUserId().equals(promotedUserId) && b.getEventId().equals(eventId) && b.getStatus() == BookingStatus.WAITLISTED) {
                        b.setStatus(BookingStatus.CONFIRMED);
                        return "Success: Booking cancelled. User " + promotedUserId + " was automatically promoted from the waitlist to CONFIRMED.";
                    }
                }
            }
        } else {
            e.getWaitlistUserIds().remove(userId);
        }

        return "Success: Booking cancelled for User " + userId;
    }

    public void cancelAllBookingsForEvent(String eventId) {
        Event e = eventManager.getEventById(eventId);
        if (e != null) {
            e.getConfirmedUserIds().clear();
            e.getWaitlistUserIds().clear();
        }

        for (Booking b : bookings.values()) {
            if (b.getEventId().equals(eventId) && b.getStatus() != BookingStatus.CANCELLED) {
                b.setStatus(BookingStatus.CANCELLED);
            }
        }
    }

    public String getUserBookingReport(String userId) {
        User u = userManager.getUserById(userId);
        if (u == null) return "Error: User not found.";

        StringBuilder sb = new StringBuilder("--- Bookings for " + u.getName() + " ---\n");
        boolean hasBookings = false;
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId)) {
                Event e = eventManager.getEventById(b.getEventId());
                String eventTitle = (e != null) ? e.getTitle() : "Unknown Event";
                sb.append("Event: ").append(eventTitle)
                        .append(" | Status: ").append(b.getStatus()).append("\n");
                hasBookings = true;
            }
        }
        if (!hasBookings) sb.append("No bookings found.");
        return sb.toString();
    }

    public Map<String, Booking> getBookings() {
        return bookings;
    }
}