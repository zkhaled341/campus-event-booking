package model.event;

public class Seminar extends Event {
    private String speakerName;

    public Seminar(String eventId, String title, String dateTime, String location, int capacity, String speakerName) {
        super(eventId, title, dateTime, location, capacity);
        this.speakerName = speakerName;
    }

    public String getSpeakerName() { return speakerName; }
    public void setSpeakerName(String speakerName) { this.speakerName = speakerName; }

    @Override
    public String toString() {
        return String.format("Seminar | ID: %s | Title: %s | Capacity: %d | Status: %s | Speaker: %s",
                eventId, title, capacity, status, speakerName);
    }
}