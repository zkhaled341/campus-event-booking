package model.event;

public class Concert extends Event {
    private String ageRestriction;

    public Concert(String eventId, String title, String dateTime, String location, int capacity, String ageRestriction) {
        super(eventId, title, dateTime, location, capacity);
        this.ageRestriction = ageRestriction;
    }

    public String getAgeRestriction() { return ageRestriction; }
    public void setAgeRestriction(String ageRestriction) { this.ageRestriction = ageRestriction; }

    @Override
    public String toString() {
        return String.format("Concert | ID: %s | Title: %s | Capacity: %d | Status: %s | Age: %s",
                eventId, title, capacity, status, ageRestriction);
    }
}