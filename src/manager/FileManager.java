package manager;

import model.user.*;
import model.booking.*;
import model.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * FileManager
 * Responsible for saving and loading the system state to/from CSV files.
 * Demonstrates: File I/O, Parsing, and Object Reconstruction.
 */
public class FileManager {

    // ================= USERS PERSISTENCE =================
    public static void saveUsers(Collection<User> users, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("userId,name,email,userType");
            for (User u : users) {
                pw.println(u.getUserId() + "," + u.getName() + "," + u.getEmail() + "," + u.getUserType());
            }
        } catch (IOException e) { System.err.println("Save Error: " + e.getMessage()); }
    }

    public static void loadUsers(String path, UserManager userManager) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine(); // Skip CSV Header
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",", -1);
                // Polymorphic loading based on userType column
                User u = switch (d[3].trim()) {
                    case "Student" -> new Student(d[0], d[1], d[2]);
                    case "Staff" -> new Staff(d[0], d[1], d[2]);
                    default -> new Guest(d[0], d[1], d[2]);
                };
                userManager.addUser(u);
            }
        } catch (Exception e) { System.err.println("Load Error: " + e.getMessage()); }
    }

    // ================= EVENTS PERSISTENCE =================
    public static void saveEvents(Collection<Event> events, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("eventId,title,dateTime,location,capacity,status,eventType,topic,speakerName,ageRestriction");
            for (Event e : events) {
                // Check subclass type to extract specific data (topic, speaker, or age)
                String type = "", extra = "";
                if (e instanceof Workshop w) { type = "Workshop"; extra = w.getTopic() + ",,"; }
                else if (e instanceof Seminar s) { type = "Seminar"; extra = "," + s.getSpeakerName() + ","; }
                else if (e instanceof Concert c) { type = "Concert"; extra = ",," + c.getAgeRestriction(); }

                pw.println(e.getEventId() + "," + e.getTitle() + "," + e.getDateTime() + "," +
                        e.getLocation() + "," + e.getCapacity() + "," + e.getStatus() + "," + type + "," + extra);
            }
        } catch (IOException e) { System.err.println("Save Error: " + e.getMessage()); }
    }

    public static void loadEvents(String path, EventManager eventManager) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",", -1);
                Event ev = switch (d[6].trim()) {
                    case "Workshop" -> new Workshop(d[0], d[1], d[2], d[3], Integer.parseInt(d[4]), d[7]);
                    case "Seminar" -> new Seminar(d[0], d[1], d[2], d[3], Integer.parseInt(d[4]), d[8]);
                    case "Concert" -> new Concert(d[0], d[1], d[2], d[3], Integer.parseInt(d[4]), d[9]);
                    default -> null;
                };
                if (ev != null) { ev.setStatus(d[5]); eventManager.addEvent(ev); }
            }
        } catch (Exception e) { System.err.println("Load Error: " + e.getMessage()); }
    }

    // ================= BOOKINGS PERSISTENCE =================
    public static void saveBookings(Map<String, Booking> bookings, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("bookingId,userId,eventId,createdAt,bookingStatus");
            for (Booking b : bookings.values()) {
                pw.println(b.getBookingId() + "," + b.getUserId() + "," + b.getEventId() + "," + b.getCreatedAt() + "," + b.getStatus());
            }
        } catch (IOException e) { System.err.println("Save Error: " + e.getMessage()); }
    }

    public static void loadBookings(String path, BookingManager bookingManager, EventManager eventManager) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",", -1);
                BookingStatus status = BookingStatus.valueOf(d[4].trim().toUpperCase());
                Booking b = new Booking(d[0], d[1], d[2], status, LocalDateTime.parse(d[3]));

                // Restore the booking into the central map
                bookingManager.getBookings().put(b.getBookingId(), b);

                // Sync the booking back into the Event's internal lists
                Event e = eventManager.getEventById(d[2]);
                if (e != null) {
                    if (status == BookingStatus.CONFIRMED) e.getConfirmedUserIds().add(d[1]);
                    else if (status == BookingStatus.WAITLISTED) e.getWaitlistUserIds().add(d[1]);
                }
            }
        } catch (Exception e) { System.err.println("Load Error: " + e.getMessage()); }
    }
}