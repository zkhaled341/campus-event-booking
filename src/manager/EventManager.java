package manager;

import model.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EventManager
 * Handles the storage and lifecycle of Events.
 */
public class EventManager {
    private List<Event> events = new ArrayList<>();

    public boolean addEvent(Event event) {
        if (event.getCapacity() <= 0) return false;
        // Check for duplicate ID
        if (getEventById(event.getEventId()) != null) return false;
        events.add(event);
        return true;
    }

    public Event getEventById(String eventId) {
        return events.stream()
                .filter(e -> e.getEventId().equals(eventId))
                .findFirst().orElse(null);
    }

    /**
     * Cancellation Logic
     * Marks event as cancelled and informs BookingManager to cancel all tickets.
     */
    public boolean cancelEvent(String eventId, BookingManager bookingManager) {
        Event e = getEventById(eventId);
        if (e == null || e.getStatus().equals("Cancelled")) return false;

        e.setStatus("Cancelled");
        bookingManager.cancelAllBookingsForEvent(eventId);
        return true;
    }


    // Generates a text-based Roster showing Confirmed and Waitlisted users
    public String getEventRosterReport(String eventId) {
        Event e = getEventById(eventId);
        if (e == null) return "Error: Event not found.";

        StringBuilder sb = new StringBuilder("--- Roster for: " + e.getTitle() + " ---\n");
        sb.append("[CONFIRMED]: ").append(e.getConfirmedUserIds()).append("\n");
        sb.append("[WAITLIST]: ").append(e.getWaitlistUserIds()).append("\n");
        return sb.toString();
    }

    public List<Event> getAllEvents() { return events; }
}