package model.event;

import java.util.List;
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;

import model.booking.Booking;

public class Event {

    private List<Booking> confirmedBookings = new ArrayList<>();
    private Queue<Booking> waitlist = new LinkedList<>();

    public List<Booking> getConfirmedBookings() {
        return confirmedBookings;
    }

    public Queue<Booking> getWaitlist() {
        return waitlist;
    }

    public void addToWaitlist(Booking b) {
        // Prevent duplicates
        for (Booking w : waitlist) {
            if (w.getUserId().equals(b.getUserId())) {
                return; // already in waitlist
            }
        }
        waitlist.add(b);
    }

    public void removeFromWaitlist(Booking b) {
        waitlist.remove(b);
    }

    public Booking promoteNextWaitlisted() {
        return waitlist.poll(); // FIFO
    }
}
