package manager;

import model.event.*;
import java.util.ArrayList;
import java.util.List;

public class EventManager {
    private List<Event> events = new ArrayList<>();

    public boolean addEvent(Event event) {
        if (event.getCapacity() <= 0) return false; // Rule: Capacity must be > 0

        for (Event e : events) {
            if (e.getEventId().equals(event.getEventId())) {
                return false;
            }
        }
        events.add(event);
        return true;
    }

    public Event getEventById(String eventId) {
        for (Event e : events) {
            if (e.getEventId().equals(eventId)) {
                return e;
            }
        }
        return null;
    }

    public List<Event> searchByTitle(String title) {
        List<Event> results = new ArrayList<>();
        for (Event e : events) {
            if (e.getTitle().toLowerCase().contains(title.toLowerCase())) {
                results.add(e);
            }
        }
        return results;
    }

    // Rule: Update existing event
    public boolean updateEvent(String eventId, String title, String dateTime, String location, int capacity) {
        Event e = getEventById(eventId);
        if (e == null || e.getStatus().equals("Cancelled")) return false;

        e.setTitle(title);
        e.setDateTime(dateTime);
        e.setLocation(location);
        if (capacity >= e.getConfirmedUserIds().size()) {
            e.setCapacity(capacity); // Only update if it doesn't break existing confirmed bookings
        }
        return true;
    }

    // Rule: Cancel Event Logic
    public boolean cancelEvent(String eventId, BookingManager bookingManager) {
        Event e = getEventById(eventId);
        if (e == null || e.getStatus().equals("Cancelled")) return false;

        e.setStatus("Cancelled");
        bookingManager.cancelAllBookingsForEvent(eventId); // Cascades to waitlist and bookings
        return true;
    }

    public void loadEventsFromCSV(String filename) {
        FileManager.loadEvents(filename, this);
    }

    public String getEventRosterReport(String eventId) {
        Event e = getEventById(eventId);
        if (e == null) return "Error: Event not found.";

        StringBuilder sb = new StringBuilder("--- Roster for: " + e.getTitle() + " ---\n");
        sb.append("Status: ").append(e.getStatus()).append(" | Capacity: ").append(e.getCapacity()).append("\n\n");

        sb.append("[CONFIRMED]\n");
        if (e.getConfirmedUserIds().isEmpty()) sb.append("Empty\n");
        else {
            for (String uid : e.getConfirmedUserIds()) sb.append("- User ID: ").append(uid).append("\n");
        }

        sb.append("\n[WAITLIST]\n");
        if (e.getWaitlistUserIds().isEmpty()) sb.append("Empty\n");
        else {
            int pos = 1;
            for (String uid : e.getWaitlistUserIds()) {
                sb.append(pos++).append(". User ID: ").append(uid).append("\n");
            }
        }
        return sb.toString();
    }

    public List<Event> getAllEvents() {
        return events;
    }
}