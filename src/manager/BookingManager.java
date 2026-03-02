package manager;

import model.event.Event;
import model.user.User;
import model.user.Student;
import model.user.Staff;
import model.user.Guest;
import java.util.List;

/**
 * BookingManager handles the logic for reservations, waitlists, and user limits.
 * Integrates logic with Ivan's EventManager.
 */
public class BookingManager {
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

        // 1. Check User Booking Limits (Phase 1 Requirement)
        int activeBookings = getActiveBookingCount(userId);
        if (user instanceof Student && activeBookings >= 3) {
            return "Error: Students are limited to 3 active bookings.";
        } else if (user instanceof Staff && activeBookings >= 5) {
            return "Error: Staff are limited to 5 active bookings.";
        } else if (user instanceof Guest && activeBookings >= 1) {
            return "Error: Guests are limited to 1 active booking.";
        }

        // 2. Check Capacity and use Ivan's new list names
        if (event.getConfirmedUserIds().size() < event.getCapacity()) {
            if (!event.getConfirmedUserIds().contains(userId)) {
                event.getConfirmedUserIds().add(userId);
                return "SUCCESS: Booking Confirmed for " + user.getName();
            }
            return "Error: User already has a confirmed booking.";
        } else {
            // Add to Waitlist
            if (!event.getWaitlistUserIds().contains(userId)) {
                event.getWaitlistUserIds().add(userId);
                return "WAITLISTED: Event is full. You are on the waitlist.";
            }
            return "Error: User is already on the waitlist.";
        }
    }

    public String cancelBooking(String userId, String eventId) {
        Event event = eventManager.getEventById(eventId);
        if (event == null) return "Error: Event not found.";

        boolean removed = false;

        // Try to remove from Confirmed
        if (event.getConfirmedUserIds().remove(userId)) {
            removed = true;
            // Phase 1 Requirement: Automatic Promotion
            promoteFromWaitlist(event);
        } else {
            // Try to remove from Waitlist
            removed = event.getWaitlistUserIds().remove(userId);
        }

        return removed ? "Booking cancelled successfully." : "Error: No booking found for this user.";
    }

    private void promoteFromWaitlist(Event event) {
        // If there is space and people waiting...
        if (event.getConfirmedUserIds().size() < event.getCapacity() && !event.getWaitlistUserIds().isEmpty()) {
            // .poll() gets and removes the head of the Queue
            String nextUserId = ((java.util.Queue<String>) event.getWaitlistUserIds()).poll();
            if (nextUserId != null) {
                event.getConfirmedUserIds().add(nextUserId);
                System.out.println("Waitlist Promotion: " + nextUserId + " is now Confirmed.");
            }
        }
    }

    private int getActiveBookingCount(String userId) {
        int count = 0;
        for (Event e : eventManager.getAllEvents()) {
            if (e.getConfirmedUserIds().contains(userId) || e.getWaitlistUserIds().contains(userId)) {
                count++;
            }
        }
        return count;
    }
}