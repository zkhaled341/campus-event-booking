package manager;

<<<<<<< Updated upstream
public class EventManager {
}
=======
import model.event.*;
import java.io.*;
import java.util.*;

public class EventManager {

    private Map<String, Event> events = new HashMap<>();

    // 🔥 ADD THIS
    private BookingManager bookingManager;

    // 🔥 ADD THIS
    public void setBookingManager(BookingManager bookingManager) {
        this.bookingManager = bookingManager;
    }

    public boolean addEvent(Event event) {
        if (event == null) return false;

        if (event.getCapacity() <= 0) return false;

        if (events.containsKey(event.getEventId())) return false;

        events.put(event.getEventId(), event);
        return true;
    }

    public boolean cancelEvent(String eventId) {

        Event e = events.get(eventId);
        if (e == null) return false;

        e.setStatus("Cancelled");

        e.getWaitlistUserIds().clear();
        e.getConfirmedUserIds().clear();

        // 🔥🔥🔥 THIS FIXES YOUR ISSUE
        if (bookingManager != null) {
            bookingManager.cancelAllBookingsForEvent(eventId);
        }

        return true;
    }

    public boolean updateEvent(String eventId, String title, String dateTime, String location, int capacity) {
        Event e = events.get(eventId);
        if (e != null && capacity > 0) {
            e.setTitle(title);
            e.setDateTime(dateTime);
            e.setLocation(location);
            e.setCapacity(capacity);
            return true;
        }
        return false;
    }

    public Event getEventById(String eventId) {
        return events.get(eventId);
    }

    public Collection<Event> getAllEvents() {
        return events.values();
    }

    public List<Event> searchEventsPartial(String query) {
        List<Event> results = new ArrayList<>();
        String q = query.toLowerCase();

        for (Event e : events.values()) {
            if (e.getEventId().toLowerCase().contains(q)
                    || e.getTitle().toLowerCase().contains(q)) {
                results.add(e);
            }
        }
        return results;
    }

    public List<Event> filterEventsByType(String type) {
        List<Event> results = new ArrayList<>();

        for (Event e : events.values()) {
            if (type.equals("Workshop") && e instanceof Workshop) results.add(e);
            if (type.equals("Seminar") && e instanceof Seminar) results.add(e);
            if (type.equals("Concert") && e instanceof Concert) results.add(e);
        }

        return results;
    }

    public String getEventRosterReport(String eventId) {

        Event e = events.get(eventId);
        if (e == null) return "Event not found.\n";

        StringBuilder sb = new StringBuilder("=== Roster: " + e.getTitle() + " ===\n");

        sb.append("Confirmed:\n");
        for (String u : e.getConfirmedUserIds()) sb.append(u).append("\n");

        sb.append("\nWaitlist:\n");
        for (String u : e.getWaitlistUserIds()) sb.append(u).append("\n");

        return sb.toString();
    }
}
>>>>>>> Stashed changes
