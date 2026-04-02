package model.event;
import java.util.*;

/**
 * Event (Abstract Parent Class)
 * Demonstrates:
 * 1. Abstraction: Cannot instantiate a generic 'Event', must be a specific type.
 * 2. Encapsulation: Protected fields allow subclasses to access data.
 * 3. Data Structures: Uses ArrayList for confirmed users and a Queue for the Waitlist.
 */
public abstract class Event {
    protected String eventId;
    protected String title;
    protected String dateTime;
    protected String location;
    protected int capacity;
    protected String status; // "Active" or "Cancelled"

    // Collections to manage attendees
    protected List<String> confirmedUserIds = new ArrayList<>();
    protected Queue<String> waitlistUserIds = new LinkedList<>();

    public Event(String eventId, String title, String dateTime, String location, int capacity) {
        this.eventId = eventId;
        this.title = title;
        this.dateTime = dateTime;
        this.location = location;
        this.capacity = capacity;
        this.status = "Active"; // Default status
    }

    // --- ENCAPSULATION: Getters and Setters ---
    public String getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public int getCapacity() { return capacity; }
    public List<String> getConfirmedUserIds() { return confirmedUserIds; }
    public Queue<String> getWaitlistUserIds() { return waitlistUserIds; }
    public String getDateTime() { return dateTime; }
    public String getLocation() { return location; }

    public void setStatus(String status) { this.status = status; }
    public void setTitle(String title) { this.title = title; }
    public void setDateTime(String dt) { this.dateTime = dt; }
    public void setLocation(String loc) { this.location = loc; }
    public void setCapacity(int cap) { this.capacity = cap; }


    //Polymorphism: Forces every subclass to define how it displays itself.

    @Override
    public abstract String toString();
}