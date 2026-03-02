package manager;

import model.event.Event;
import model.user.User;
import model.user.Student;
import model.user.Staff;
import model.user.Guest;
import java.util.List;

/**
 * BookingManager
 * ---------------
 * Handles all booking-related logic:
 * - Creating bookings
 * - Cancelling bookings
 * - Enforcing user booking limits
 * - Managing waitlists
 * - Promoting users from waitlist when spots open
 *
 * This class connects UserManager and EventManager together.
 */
public class BookingManager {

    private UserManager userManager;
    private EventManager eventManager;

    /**
     * Constructor
     * Injects the required managers so BookingManager can access users and events.
     */
    public BookingManager(UserManager userManager, EventManager eventManager) {
        this.userManager = userManager;
        this.eventManager = eventManager;
    }

    /**
     * createBooking()
     * ----------------
     * Attempts to create a booking for a given user and event.
     * Returns a success or error message.
     */
    public String createBooking(String userId, String eventId) {

        //Retrieve user and event objects
        User user = userManager.getUserById(userId);
        Event event = eventManager.getEventById(eventId);

        if (user == null || event == null) {
            return "Error: User or Event not found.";
        }

        if (event.getStatus().equalsIgnoreCase("Cancelled")) {
            return "Error: Cannot book a cancelled event.";
        }


        // 1. USER BOOKING LIMIT CHECK

        //Count how many active bookings this user already has
        int activeBookings = getActiveBookingCount(userId);

        if (user instanceof Student && activeBookings >= 3) {
            return "Error: Students are limited to 3 active bookings.";
        } else if (user instanceof Staff && activeBookings >= 5) {
            return "Error: Staff are limited to 5 active bookings.";
        } else if (user instanceof Guest && activeBookings >= 1) {
            return "Error: Guests are limited to 1 active booking.";
        }


        // 2. CAPACITY CHECK

        //If there is still space in the event
        if (event.getConfirmedUserIds().size() < event.getCapacity()) {

            //Prevent duplicate confirmed booking
            if (!event.getConfirmedUserIds().contains(userId)) {

                //Add user to confirmed list
                event.getConfirmedUserIds().add(userId);

                return "SUCCESS: Booking Confirmed for " + user.getName();
            }

            return "Error: User already has a confirmed booking.";
        } else {


            //EVENT FULL → ADD TO WAITLIST

            //Prevent duplicate waitlist entry
            if (!event.getWaitlistUserIds().contains(userId)) {

                event.getWaitlistUserIds().add(userId);

                return "WAITLISTED: Event is full. You are on the waitlist.";
            }

            return "Error: User is already on the waitlist.";
        }
    }

    /**
     * cancelBooking()
     * ----------------
     * Cancels a booking for a user.
     * If removed from confirmed list,
     * automatically promotes someone from waitlist.
     */
    public String cancelBooking(String userId, String eventId) {

        Event event = eventManager.getEventById(eventId);

        if (event == null) return "Error: Event not found.";

        boolean removed = false;

        //Try removing from confirmed list first
        if (event.getConfirmedUserIds().remove(userId)) {

            removed = true;

            //If someone cancels, promote next person in waitlist
            promoteFromWaitlist(event);

        } else {

            //If not in confirmed list, try removing from waitlist
            removed = event.getWaitlistUserIds().remove(userId);
        }

        return removed
                ? "Booking cancelled successfully."
                : "Error: No booking found for this user.";
    }

    /**
     * promoteFromWaitlist()
     * ----------------------
     * If space becomes available,
     * automatically moves the first waitlisted user
     * into the confirmed list.
     */
    private void promoteFromWaitlist(Event event) {

        //Check if there is space AND someone waiting
        if (event.getConfirmedUserIds().size() < event.getCapacity()
                && !event.getWaitlistUserIds().isEmpty()) {

            //poll() removes and returns the first element
            String nextUserId =
                    ((java.util.Queue<String>) event.getWaitlistUserIds()).poll();

            if (nextUserId != null) {

                //Move user into confirmed list
                event.getConfirmedUserIds().add(nextUserId);

                System.out.println(
                        "Waitlist Promotion: " + nextUserId + " is now Confirmed."
                );
            }
        }
    }

    /**
     * getActiveBookingCount()
     * -------------------------
     * Counts how many events this user is either:
     * - Confirmed in
     * - On the waitlist for
     *
     * Used to enforce booking limits.
     */
    private int getActiveBookingCount(String userId) {

        int count = 0;

        //Loop through all events in the system
        for (Event e : eventManager.getAllEvents()) {

            //If user is either confirmed OR waitlisted → count it
            if (e.getConfirmedUserIds().contains(userId)
                    || e.getWaitlistUserIds().contains(userId)) {

                count++;
            }
        }

        return count;
    }
}