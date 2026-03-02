package model.event;

import model.booking.EventStatus;
import java.util.*;

public abstract class Event {
    private String eventId;
    private String title;
    private String dateTime;
    private String location;
    private int capacity;
    private EventStatus status;

    private List<String> confirmedUsers = new ArrayList<>();
    private Queue<String> waitlist = new LinkedList<>();

    public Event(String eventId, String title, String dateTime, String location, int capacity) {
        this.eventId = eventId;
        this.title = title;
        this.dateTime = dateTime;
        this.location = location;
        this.capacity = capacity;
        this.status = EventStatus.ACTIVE;
    }

    // Getters
    public String getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDateTime() { return dateTime; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }
    public EventStatus getStatus() { return status; }
    public List<String> getConfirmedUsers() { return confirmedUsers; }
    public Queue<String> getWaitlist() { return waitlist; }

    public void setStatus(EventStatus status) { this.status = status; }
}