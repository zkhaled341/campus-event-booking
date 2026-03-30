# OOP-Winter-2026-Final-Project
OOP Winter 2026 Final Project - Campus Event Booking System Made in Java for managing campus events with
user/event management, booking system, waitlist handling, and CSV persistence. 

Features: role-based users, capacity enforcement, and automatic waitlist promotions.

 Campus Event Booking System – Phase 1

👥 Team Members
	•	Zain
	•	Daniyal
	•	Ivan
	•	Joel
	•	Khubaib
	•	Ky

⸻

Project Overview

The Campus Event Booking System is a Java-based application designed to manage university events and user bookings.

The system allows:
	•	Creating different types of users (Student, Staff, Guest)
	•	Creating different types of events (Workshop, Seminar, Concert)
	•	Booking events
	•	Automatic waitlisting when events are full
	•	Automatic promotion from waitlist when a booking is cancelled
	•	Searching events by title
	•	Loading starter events from a CSV file

This project demonstrates:
	•	Object-Oriented Programming principles
	•	Inheritance and Polymorphism
	•	Encapsulation
	•	Collections (HashMap, List, Queue)
	•	Basic JavaFX GUI
	•	File I/O using CSV

⸻

System Architecture

The project follows a layered structure:

Model Layer (model)

Contains core business objects:
	•	User (Parent class)
	•	Student
	•	Staff
	•	Guest
	•	Event (Parent class)
	•	Workshop
	•	Seminar
	•	Concert
	•	Booking
	•	BookingStatus

Manager Layer (manager)

Handles system logic:
	•	UserManager
	•	EventManager
	•	BookingManager

GUI Layer (gui)
	•	MainUI.java (JavaFX interface)

⸻

Requirements
	•	Java 17+ (or version required by your course)
	•	IntelliJ IDEA (recommended)
	•	JavaFX SDK properly configured in IntelliJ


Step 1: Clone the Repository
Step 2: Open Project in IntelliJ
Step 3: Build the Project
Step 4: Run the Program


## Phase 2: Testing Suite
The system includes a comprehensive JUnit 5 test suite to verify core business logic.

### How to Run Tests
1. Ensure **JUnit 5** is added to your project's build path.
2. Navigate to the `test/` directory.
3. Right-click `BookingManagerTest.java`.
4. Select **Run 'BookingManagerTest'**.
5. All 6 test cases (Capacity, Waitlists, Promotion, and Limits) should pass.