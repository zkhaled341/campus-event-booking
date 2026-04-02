package manager;

import model.user.*;
import model.booking.*;
import model.event.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class FileManager {

    // ================= USERS =================

    public static void saveUsers(Collection<User> users, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("userId,name,email,userType");

            for (User u : users) {
                pw.println(u.getUserId() + "," +
                        u.getName() + "," +
                        u.getEmail() + "," +
                        u.getUserType());
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    public static void loadUsers(String path, UserManager userManager) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {
                if(line.trim().isEmpty()) continue;
                String[] d = line.split(",", -1);

                User u;
                switch (d[3].trim()) {
                    case "Student" -> u = new Student(d[0], d[1], d[2]);
                    case "Staff" -> u = new Staff(d[0], d[1], d[2]);
                    default -> u = new Guest(d[0], d[1], d[2]);
                }
                userManager.addUser(u);
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    // ================= EVENTS =================

    public static void saveEvents(Collection<Event> events, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            // NEW FORMAT: 10 Explicit Columns
            pw.println("eventId,title,dateTime,location,capacity,status,eventType,topic,speakerName,ageRestriction");

            for (Event e : events) {
                String eventType = "";
                String topic = "";
                String speakerName = "";
                String ageRestriction = "";

                if (e instanceof Workshop w) {
                    eventType = "Workshop";
                    topic = w.getTopic();
                } else if (e instanceof Seminar s) {
                    eventType = "Seminar";
                    speakerName = s.getSpeakerName();
                } else if (e instanceof Concert c) {
                    eventType = "Concert";
                    ageRestriction = c.getAgeRestriction();
                }

                pw.println(
                        e.getEventId() + "," +
                                e.getTitle() + "," +
                                e.getDateTime() + "," +
                                e.getLocation() + "," +
                                e.getCapacity() + "," +
                                e.getStatus() + "," +
                                eventType + "," +
                                topic + "," +
                                speakerName + "," +
                                ageRestriction
                );
            }
        } catch (IOException e) {
            System.out.println("Error saving events: " + e.getMessage());
        }
    }

    public static void loadEvents(String path, EventManager eventManager) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {
                if(line.trim().isEmpty()) continue;

                // Using limit -1 guarantees empty trailing columns aren't dropped
                String[] d = line.split(",", -1);

                String id = d[0];
                String title = d[1];
                String dateTime = d[2];
                String location = d[3];
                int capacity = Integer.parseInt(d[4]);
                String status = d[5];
                String eventType = d[6];

                // Map the specific column data
                String topic = d.length > 7 ? d[7] : "";
                String speakerName = d.length > 8 ? d[8] : "";
                String ageRestriction = d.length > 9 ? d[9] : "";

                Event event = null;

                switch (eventType.trim()) {
                    case "Workshop" -> event = new Workshop(id, title, dateTime, location, capacity, topic);
                    case "Seminar" -> event = new Seminar(id, title, dateTime, location, capacity, speakerName);
                    case "Concert" -> event = new Concert(id, title, dateTime, location, capacity, ageRestriction);
                }

                if (event != null) {
                    event.setStatus(status);
                    eventManager.addEvent(event);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading events: " + e.getMessage());
        }
    }

    // ================= BOOKINGS =================

    public static void saveBookings(Map<String, Booking> bookings, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("bookingId,userId,eventId,createdAt,bookingStatus");

            for (Booking b : bookings.values()) {
                // Capitalizes to match the teacher's format: "Confirmed", "Waitlisted"
                String formattedStatus = b.getStatus().name().substring(0, 1).toUpperCase() +
                        b.getStatus().name().substring(1).toLowerCase();

                pw.println(
                        b.getBookingId() + "," +
                                b.getUserId() + "," +
                                b.getEventId() + "," +
                                b.getCreatedAt() + "," +
                                formattedStatus
                );
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings: " + e.getMessage());
        }
    }

    public static void loadBookings(String path, BookingManager bookingManager, EventManager eventManager) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {
                if(line.trim().isEmpty()) continue;
                String[] d = line.split(",", -1);

                String bookingId = d[0];
                String userId = d[1];
                String eventId = d[2];
                LocalDateTime time = LocalDateTime.parse(d[3]);

                // Forces to UPPERCASE so 'Confirmed' safely maps to BookingStatus.CONFIRMED
                BookingStatus status = BookingStatus.valueOf(d[4].trim().toUpperCase());

                Booking b = new Booking(bookingId, userId, eventId, status, time);
                bookingManager.getBookings().put(bookingId, b);

                Event event = eventManager.getEventById(eventId);
                if (event == null) continue;

                // Sync the loaded booking up to the event lists
                if (status == BookingStatus.CONFIRMED) {
                    event.getConfirmedUserIds().add(userId);
                } else if (status == BookingStatus.WAITLISTED) {
                    event.getWaitlistUserIds().add(userId);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading bookings: " + e.getMessage());
        }
    }
}