package manager;

import java.util.Map;
import java.util.HashMap;
import java.util.function.Consumer;

import model.booking.Booking;
import model.booking.BookingStatus;
import model.event.Event;

public class BookingManager {

    private Consumer<String> promotionCallback;

    // Store events here
    private Map<String, Event> eventMap = new HashMap<>();

    public void setPromotionCallback(Consumer<String> callback) {
        this.promotionCallback = callback;
    }

    public Event getEvent(String eventId) {
        return eventMap.get(eventId);
    }

    public void cancelBooking(Booking booking) {
        Event event = eventMap.get(booking.getEventId());
        if (event == null) return;

        booking.setStatus(BookingStatus.CANCELLED);
        event.getConfirmedBookings().remove(booking);

        // Promote next waitlisted user
        Booking promoted = event.promoteNextWaitlisted();
        if (promoted != null) {
            promoted.setStatus(BookingStatus.CONFIRMED);
            event.getConfirmedBookings().add(promoted);

            if (promotionCallback != null) {
                promotionCallback.accept(
                        "PROMOTED: User " + promoted.getUserId() + " moved to confirmed"
                );
            }
        }
    }
}

