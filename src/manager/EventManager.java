package manager;

import model.event.*;
import java.io.*;
import java.util.*;

/**
 * EventManager handles the lifecycle of campus events.
 * It manages storage, search, CSV persistence, and status updates.
 * Assigned to: Ivan
 */
public class EventManager {
    // Map used for O(1) lookup by eventId (Requirement from Zain's doc)
    private Map<String, Event> events = new HashMap<>();

    /**
     * Adds a new event to the system.
     * Validates that capacity is positive and ID is unique.
     */
    public boolean addEvent(Event event) {
        if (event == null) return false;

        // Rubric Requirement: capacity must be > 0
        if (event.getCapacity() <= 0) {
            System.out.println("Validation Error: Capacity must be positive.");
            return false;
        }

        // Rubric Requirement: prevent duplicate eventIds
        if (events.containsKey(event.getEventId())) {
            System.out.println("Validation Error: Event ID " + event.getEventId() + " already exists.");
            return false;
        }

        events.put(event.getEventId(), event);
        return true;
    }

    /**
     * Loads events from a CSV file and instantiates the correct subclass.
     * Requirement: Phase 1 Page 6 (Initial Input Files)
     */
    public void loadEventsFromCSV(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            br.readLine(); // Skip CSV Header row

            while ((line = br.readLine()) != null) {
                // Split by comma, but handle potential empty trailing fields
                String[] data = line.split(",", -1);

                // Indexing based on PDF Page 6 Header:
                // 0:eventId, 1:title, 2:dateTime, 3:location, 4:capacity, 5:status, 6:eventType
                String id = data[0];
                String title = data[1];
                String dateTime = data[2];
                String location = data[3];
                int capacity = Integer.parseInt(data[4]);
                String status = data[5];
                String type = data[6];

                Event event = null;

                // Polymorphism: Instantiate correct subclass based on CSV eventType
                switch (type) {
                    case "Workshop":
                        event = new Workshop(id, title, dateTime, location, capacity, data[7]); // data[7] is topic
                        break;
                    case "Seminar":
                        event = new Seminar(id, title, dateTime, location, capacity, data[8]); // data[8] is speaker
                        break;
                    case "Concert":
                        event = new Concert(id, title, dateTime, location, capacity, data[9]); // data[9] is ageLimit
                        break;
                }

                if (event != null) {
                    event.setStatus(status);
                    addEvent(event);
                }
            }
            System.out.println("Successfully loaded " + events.size() + " events from CSV.");
        } catch (IOException | ArrayIndexOutOfBoundsException | NumberFormatException e) {
            System.out.println("Error reading events.csv: " + e.getMessage());
        }
    }

    /**
     * Search events by title (case-insensitive, partial match).
     * Requirement: Phase 1 Page 2 (Features)
     */
    public List<Event> searchByTitle(String query) {
        List<Event> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (Event e : events.values()) {
            if (e.getTitle().toLowerCase().contains(lowerQuery)) {
                results.add(e);
            }
        }
        return results;
    }

    /**
     * Cancels an event and empties its waitlist.
     * Requirement: Phase 1 Page 2 (Specific status logic)
     */
    public void cancelEvent(String eventId) {
        Event e = events.get(eventId);
        if (e != null) {
            e.setStatus("Cancelled");
            // Rubric Requirement: The waitlist becomes empty upon cancellation
            e.getWaitlistUserIds().clear();
            System.out.println("Event " + eventId + " has been cancelled. Waitlist cleared.");
        }
    }

    /**
     * Updates information for an existing event.
     * Requirement: Phase 1 Page 2 (Features)
     */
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

    /**
     * Helper to display the roster for console testing.
     * Requirement: Phase 1 Page 3
     */
    public void displayEventRoster(String eventId) {
        Event e = events.get(eventId);
        if (e == null) {
            System.out.println("Event not found.");
            return;
        }
        System.out.println("\n--- Event Roster: " + e.getTitle() + " (" + e.getStatus() + ") ---");
        System.out.println("Confirmed Users: " + e.getConfirmedUserIds());
        System.out.println("Waitlisted Users: " + e.getWaitlistUserIds());
    }

    // Accessors
    public Event getEventById(String eventId) {
        return events.get(eventId);
    }

    public Collection<Event> getAllEvents() {
        return events.values();
    }

    public Event getEvent(String eventId) {
        return getEventById(eventId);
    }

    /**
     * Generates a full roster for a specific event ID using User IDs.
     */
    public String getEventRosterReport(String eventId) {
        Event e = events.get(eventId);
        if (e == null) return "Error: Event " + eventId + " not found.\n";

        StringBuilder sb = new StringBuilder("=== Roster: " + e.getTitle() + " ===\n");
        sb.append("Confirmed (").append(e.getConfirmedUserIds().size()).append("):\n");

        // Iterating through the List<String> of User IDs
        for (String uId : e.getConfirmedUserIds()) {
            sb.append("  - ").append(uId).append("\n");
        }

        sb.append("\nWaitlist (").append(e.getWaitlistUserIds().size()).append("):\n");
        // Iterating through the Queue<String> of User IDs
        for (String uId : e.getWaitlistUserIds()) {
            sb.append("  - ").append(uId).append("\n");
        }

        return sb.toString() + "\n";
    }
}