package gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;

import manager.BookingManager;
import manager.EventManager;
import manager.UserManager;
//import manager.FileManager;

import model.user.*;
import model.event.*;

import java.util.List;

public class MainUI extends Application {

    private UserManager userManager = new UserManager();
    private EventManager eventManager = new EventManager();
    private BookingManager bookingManager = new BookingManager(userManager, eventManager);

    @Override
    public void start(Stage stage) {

        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);

        int row = 0;

        // ---------- USER SECTION ----------

        Label userSectionLabel = new Label("Add User");

        TextField userIdField = new TextField(); userIdField.setPromptText("User ID");
        TextField userNameField = new TextField(); userNameField.setPromptText("Name");
        TextField userEmailField = new TextField(); userEmailField.setPromptText("Email");

        ComboBox<String> userTypeCombo = new ComboBox<>();
        userTypeCombo.getItems().addAll("Student", "Staff", "Guest");
        userTypeCombo.setPromptText("User Type");

        Button addUserButton = new Button("Add User");

        grid.add(userSectionLabel, 0, row++);
        grid.add(userIdField, 0, row);
        grid.add(userNameField, 1, row);
        grid.add(userEmailField, 2, row);
        grid.add(userTypeCombo, 3, row);
        grid.add(addUserButton, 4, row++);

        // ---------- EVENT SECTION ----------

        Label eventSectionLabel = new Label("Add Event (Type 'Workshop', 'Seminar' or 'Concert' in title)");

        TextField eventIdField = new TextField(); eventIdField.setPromptText("Event ID");
        TextField eventTitleField = new TextField(); eventTitleField.setPromptText("Title");
        TextField eventDateTimeField = new TextField(); eventDateTimeField.setPromptText("Date / Time");
        TextField eventLocationField = new TextField(); eventLocationField.setPromptText("Location");
        TextField eventCapacityField = new TextField(); eventCapacityField.setPromptText("Capacity");

        Button addEventButton = new Button("Add Event");

        grid.add(eventSectionLabel, 0, row++);
        grid.add(eventIdField, 0, row);
        grid.add(eventTitleField, 1, row);
        grid.add(eventDateTimeField, 2, row);
        grid.add(eventLocationField, 3, row);
        grid.add(eventCapacityField, 4, row);
        grid.add(addEventButton, 5, row++);

        // ---------- BOOK EVENT SECTION ----------

        Label bookingSectionLabel = new Label("Book Event");

        TextField bookingUserIdField = new TextField(); bookingUserIdField.setPromptText("User ID");
        TextField bookingEventIdField = new TextField(); bookingEventIdField.setPromptText("Event ID");

        Button bookEventButton = new Button("Book Event");

        grid.add(bookingSectionLabel, 0, row++);
        grid.add(bookingUserIdField, 0, row);
        grid.add(bookingEventIdField, 1, row);
        grid.add(bookEventButton, 2, row++);

        // ---------- CANCEL BOOKING SECTION (NEW FEATURE) ----------

        Label cancelSectionLabel = new Label("Cancel Booking");

        TextField cancelUserIdField = new TextField(); cancelUserIdField.setPromptText("User ID");
        TextField cancelEventIdField = new TextField(); cancelEventIdField.setPromptText("Event ID");

        Button cancelBookingButton = new Button("Cancel Booking");

        grid.add(cancelSectionLabel, 0, row++);
        grid.add(cancelUserIdField, 0, row);
        grid.add(cancelEventIdField, 1, row);
        grid.add(cancelBookingButton, 2, row++);

        // ---------- SYSTEM LOG ----------

        TextArea logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);

        root.getChildren().addAll(grid, new Label("System Log:"), logArea);

        // ---------- ADD USER LOGIC ----------

        addUserButton.setOnAction(e -> {

            String id = userIdField.getText();
            String name = userNameField.getText();
            String email = userEmailField.getText();
            String type = userTypeCombo.getValue();

            if(id.isEmpty() || name.isEmpty() || email.isEmpty() || type == null){
                logArea.appendText("Error: Please fill all user fields.\n");
                return;
            }

            User newUser = switch (type) {
                case "Student" -> new Student(id, name, email);
                case "Staff" -> new Staff(id, name, email);
                default -> new Guest(id, name, email);
            };

            boolean added = userManager.addUser(newUser);

            if(added){
                logArea.appendText("User Added: " + name + " (" + type + ")\n");
            } else {
                logArea.appendText("Error: User ID already exists.\n");
            }
        });

        // ---------- ADD EVENT LOGIC ----------

        addEventButton.setOnAction(e -> {

            try{

                String id = eventIdField.getText();
                String title = eventTitleField.getText();
                String dt = eventDateTimeField.getText();
                String loc = eventLocationField.getText();
                int cap = Integer.parseInt(eventCapacityField.getText());

                if(id.isEmpty() || title.isEmpty() || dt.isEmpty() || loc.isEmpty()){
                    logArea.appendText("Error: Please fill all event fields.\n");
                    return;
                }

                Event newEvent;

                if(title.toLowerCase().contains("workshop")){
                    newEvent = new Workshop(id, title, dt, loc, cap, "General Topic");
                }
                else if(title.toLowerCase().contains("seminar")){
                    newEvent = new Seminar(id, title, dt, loc, cap, "Guest Speaker");
                }
                else{
                    newEvent = new Concert(id, title, dt, loc, cap, "All Ages");
                }

                boolean added = eventManager.addEvent(newEvent);

                if(added){
                    logArea.appendText("Event Created: " + title + "\n");
                } else {
                    logArea.appendText("Error: Event ID already exists.\n");
                }

            }catch(NumberFormatException ex){
                logArea.appendText("Error: Capacity must be a number.\n");
            }

        });

        // ---------- BOOK EVENT ----------

        bookEventButton.setOnAction(e -> {

            String result = bookingManager.createBooking(
                    bookingUserIdField.getText(),
                    bookingEventIdField.getText()
            );

            logArea.appendText(result + "\n");

        });

        // ---------- CANCEL BOOKING ----------

        cancelBookingButton.setOnAction(e -> {

            String result = bookingManager.cancelBooking(
                    cancelUserIdField.getText(),
                    cancelEventIdField.getText()
            );

            logArea.appendText(result + "\n");

        });

        // ---------- SEARCH + CSV ----------

        TextField searchField = new TextField();
        searchField.setPromptText("Search Events by Title...");

        Button searchButton = new Button("Search");

        searchButton.setOnAction(e -> {

            List<Event> results = eventManager.searchByTitle(searchField.getText());

            logArea.appendText("--- Search Results ---\n");

            for(Event ev : results){
                logArea.appendText(ev.toString() + "\n");
            }

        });

        Button loadDataButton = new Button("Load Starter CSV");

        loadDataButton.setOnAction(e -> {
            eventManager.loadEventsFromCSV("events.csv");
            logArea.appendText("Starter data loaded from CSV.\n");
        });

        root.getChildren().add(1, new HBox(10, searchField, searchButton, loadDataButton));

        // ---------- WINDOW ----------

        Button saveButton = new Button("Save Data");
        Button loadButton = new Button("Load Data");

        saveButton.setOnAction(e -> {
            //FileManager.saveUsers(userManager.getAllUsers(), "users.csv");
            //FileManager.saveBookings(bookingManager.getBookings(), "bookings.csv");
            logArea.appendText("Saved.\n");
        });

        loadButton.setOnAction(e -> {
            //FileManager.loadUsers("users.csv", userManager);
            //FileManager.loadBookings("bookings.csv", bookingManager, eventManager);
            logArea.appendText("Loaded.\n");
        });

        // ---------- REPORT SECTION ----------

        Label reportSectionLabel = new Label("System Reports");
        TextField reportIdField = new TextField();
        reportIdField.setPromptText("Enter User or Event ID");

        Button btnUserBookings = new Button("View My Bookings");
        Button btnEventRoster = new Button("View Event Roster");

// Action for User Bookings
        btnUserBookings.setOnAction(e -> {
            String id = reportIdField.getText().trim();
            if (id.isEmpty()) {
                logArea.appendText("Error: Please enter a User ID.\n");
            } else {
                logArea.setText(bookingManager.getUserBookingReport(id));
            }
        });

// Action for Event Roster
        btnEventRoster.setOnAction(e -> {
            String id = reportIdField.getText().trim();
            if (id.isEmpty()) {
                logArea.appendText("Error: Please enter an Event ID.\n");
            } else {
                logArea.setText(eventManager.getEventRosterReport(id));
            }
        });

        HBox reportRow = new HBox(10, reportIdField, btnUserBookings, btnEventRoster);
        root.getChildren().addAll(reportSectionLabel, reportRow);

        root.getChildren().add(new HBox(10, saveButton, loadButton));

        Scene scene = new Scene(root, 1000, 600);
        stage.setTitle("Campus Event Booking System - Phase 1");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}