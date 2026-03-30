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
            System.out.println("Error saving users");
        }
    }

    public static void loadUsers(String path, UserManager userManager) {

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {

            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {

                String[] d = line.split(",");

                User u;

                switch (d[3]) {
                    case "Student" -> u = new Student(d[0], d[1], d[2]);
                    case "Staff" -> u = new Staff(d[0], d[1], d[2]);
                    default -> u = new Guest(d[0], d[1], d[2]);
                }

                userManager.addUser(u);
            }

        } catch (IOException e) {
            System.out.println("Error loading users");
        }
    }

    // ================= EVENTS =================

    public static void saveEvents(Collection<Event> events, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {

            pw.println("eventId,title,dateTime,location,capacity,status,type,extra");

            for (Event e : events) {

                String type = "";
                String extra = "";

                if (e instanceof Workshop w) {
                    type = "Workshop";
                    extra = w.getTopic();
                } else if (e instanceof Seminar s) {
                    type = "Seminar";
                    extra = s.getSpeakerName();
                } else if (e instanceof Concert c) {
                    type = "Concert";
                    extra = c.getAgeRestriction();
                }

                pw.println(
                        e.getEventId() + "," +
                                e.getTitle() + "," +
                                e.getDateTime() + "," +
                                e.getLocation() + "," +
                                e.getCapacity() + "," +
                                e.getStatus() + "," +
                                type + "," +
                                extra
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving events");
        }
    }

    public static void loadEvents(String path, EventManager eventManager) {

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {

            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {

                String[] d = line.split(",", -1);

                String id = d[0];
                String title = d[1];
                String dateTime = d[2];
                String location = d[3];
                int capacity = Integer.parseInt(d[4]);
                String status = d[5];
                String type = d[6];
                String extra = d.length > 7 ? d[7] : "";

                Event event = null;

                switch (type) {
                    case "Workshop" -> event = new Workshop(id, title, dateTime, location, capacity, extra);
                    case "Seminar" -> event = new Seminar(id, title, dateTime, location, capacity, extra);
                    case "Concert" -> event = new Concert(id, title, dateTime, location, capacity, extra);
                }

                if (event != null) {
                    event.setStatus(status);
                    eventManager.addEvent(event);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading events");
        }
    }

    // ================= BOOKINGS =================

    public static void saveBookings(Map<String, Booking> bookings, String path) {

        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {

            pw.println("bookingId,userId,eventId,createdAt,bookingStatus");

            for (Booking b : bookings.values()) {

                pw.println(
                        b.getBookingId() + "," +
                                b.getUserId() + "," +
                                b.getEventId() + "," +
                                b.getCreatedAt() + "," +
                                b.getStatus()
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving bookings");
        }
    }

    public static void loadBookings(String path,
                                    BookingManager bookingManager,
                                    EventManager eventManager) {

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {

            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {

                String[] d = line.split(",");

                String bookingId = d[0];
                String userId = d[1];
                String eventId = d[2];
                LocalDateTime time = LocalDateTime.parse(d[3]);
                BookingStatus status = BookingStatus.valueOf(d[4]);

                Booking b = new Booking(bookingId, userId, eventId, status, time);

                bookingManager.getBookings().put(bookingId, b);

                Event event = eventManager.getEventById(eventId);
                if (event == null) continue;

                if (status == BookingStatus.CONFIRMED) {
                    event.getConfirmedUserIds().add(userId);
                } else if (status == BookingStatus.WAITLISTED) {
                    event.getWaitlistUserIds().add(userId);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading bookings");
        }
    }
}