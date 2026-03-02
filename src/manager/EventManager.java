package manager;

import model.event.Event;
import java.util.HashMap;
import java.util.Map;

public class EventManager {

    private Map<String, Event> events = new HashMap<>();

    public void addEvent(Event event){
        events.put(event.getEventId(), event);
    }

    public Event getEvent(String eventId){
        return events.get(eventId);
    }
}