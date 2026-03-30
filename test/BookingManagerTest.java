package test;

// Phase 2 Final Submission - Testing Suite by Ivan

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import manager.*;
import model.user.*;
import model.event.*;
import model.booking.*;

/**
 * Phase 2 JUnit Test Suite
 * Assigned to: Ivan (Quality Lead)
 * Tests Core Logic: Capacity, Waitlists, Promotion, and Limits.
 */
public class BookingManagerTest {
    private BookingManager bookingManager;
    private UserManager userManager;
    private EventManager eventManager;

    @BeforeEach
    void setUp() {
        // Initialize managers
        userManager = new UserManager();
        eventManager = new EventManager();
        bookingManager = new BookingManager(userManager, eventManager);

        // Setup mock data
        userManager.addUser(new Student("S1", "Ivan", "ivan@uoguelph.ca"));
        userManager.addUser(new Student("S2", "Zain", "zain@uoguelph.ca"));
        userManager.addUser(new Guest("G1", "Guest User", "guest@test.com"));
        
        eventManager.addEvent(new Workshop("E1", "Java Workshop", "2026-04-01", "Lab 1", 1, "Coding"));
    }

    @Test
    void testBookingUnderCapacityConfirmed() {
        // Test 1: Booking when capacity is available should be CONFIRMED
        String result = bookingManager.createBooking("S1", "E1");
        assertTrue(result.contains("CONFIRMED"), "First booking should be confirmed");
    }

    @Test
    void testBookingWhenFullWaitlisted() {
        // Test 2: Booking when capacity is 1 and already taken should be WAITLISTED
        bookingManager.createBooking("S1", "E1"); // Fills capacity
        String result = bookingManager.createBooking("S2", "E1"); // Should waitlist
        assertTrue(result.contains("WAITLISTED"), "Second booking should be waitlisted");
    }

    @Test
    void testAutomaticWaitlistPromotion() {
        // Test 3: High Marks Section - Promotion logic
        bookingManager.createBooking("S1", "E1"); // User S1 Confirmed
        bookingManager.createBooking("S2", "E1"); // User S2 Waitlisted
        
        // Cancel S1
        bookingManager.cancelBooking("S1", "E1");
        
        // Check if S2 was promoted
        String report = bookingManager.getUserBookingReport("S2");
        assertTrue(report.contains("CONFIRMED"), "User S2 should have been promoted to CONFIRMED");
    }

    @Test
    void testDuplicateBookingPrevention() {
        // Test 4: Prevent same user booking same event twice
        bookingManager.createBooking("S1", "E1");
        String result = bookingManager.createBooking("S1", "E1");
        assertTrue(result.contains("Error: Duplicate booking"), "Should prevent duplicates");
    }

    @Test
    void testStudentBookingLimit() {
        // Test 5: Students limited to 3 bookings
        eventManager.addEvent(new Workshop("E2", "Test 2", "Date", "Loc", 10, "T"));
        eventManager.addEvent(new Workshop("E3", "Test 3", "Date", "Loc", 10, "T"));
        eventManager.addEvent(new Workshop("E4", "Test 4", "Date", "Loc", 10, "T"));

        bookingManager.createBooking("S1", "E1");
        bookingManager.createBooking("S1", "E2");
        bookingManager.createBooking("S1", "E3");
        
        String result = bookingManager.createBooking("S1", "E4");
        assertTrue(result.contains("Error: Student limit reached"), "Student should not exceed 3 bookings");
    }

    @Test
    void testGuestBookingLimit() {
        // Test 6: Guests limited to 1 booking
        eventManager.addEvent(new Workshop("E2", "Test 2", "Date", "Loc", 10, "T"));
        
        bookingManager.createBooking("G1", "E1");
        String result = bookingManager.createBooking("G1", "E2");
        assertTrue(result.contains("Error: Guest limit reached"), "Guest should not exceed 1 booking");
    }
}