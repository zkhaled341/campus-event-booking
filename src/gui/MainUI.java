package gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import manager.BookingManager;
import manager.EventManager;
import manager.UserManager;
import manager.FileManager;

import model.user.*;
import model.event.*;

import java.util.List;
import java.util.stream.Collectors;

public class MainUI extends Application {

    private UserManager userManager = new UserManager();
    private EventManager eventManager = new EventManager();
    private BookingManager bookingManager = new BookingManager(userManager, eventManager);

    @Override
    public void start(Stage stage) {

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        VBox content = new VBox(15);
        content.setPadding(new Insets(10));

        // ================= 1. USER MANAGEMENT =================
        VBox userBox = new VBox(8);
        userBox.setStyle("-fx-border-color: #cccccc; -fx-padding: 10; -fx-border-radius: 5;");
        Label userLabel = new Label("USER MANAGEMENT");
        userLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9;");

        GridPane userGrid = new GridPane();
        userGrid.setHgap(10); userGrid.setVgap(8);

        TextField userIdField = new TextField(); userIdField.setPromptText("User ID");
        TextField userNameField = new TextField(); userNameField.setPromptText("Name");
        TextField userEmailField = new TextField(); userEmailField.setPromptText("Email");
        ComboBox<String> userTypeCombo = new ComboBox<>();
        userTypeCombo.getItems().addAll("Student", "Staff", "Guest");
        userTypeCombo.setPromptText("Type");

        Button addUserBtn = new Button("Add User");
        Button listUsersBtn = new Button("List All Users");

        userGrid.add(new Label("ID:"), 0, 0); userGrid.add(userIdField, 1, 0);
        userGrid.add(new Label("Name:"), 2, 0); userGrid.add(userNameField, 3, 0);
        userGrid.add(new Label("Email:"), 0, 1); userGrid.add(userEmailField, 1, 1);
        userGrid.add(new Label("Type:"), 2, 1); userGrid.add(userTypeCombo, 3, 1);
        userGrid.add(addUserBtn, 4, 1); userGrid.add(listUsersBtn, 5, 1);

        userBox.getChildren().addAll(userLabel, userGrid);

        // ================= 2. EVENT MANAGEMENT =================
        VBox eventBox = new VBox(8);
        eventBox.setStyle("-fx-border-color: #cccccc; -fx-padding: 10; -fx-border-radius: 5;");
        Label eventLabel = new Label("EVENT MANAGEMENT");
        eventLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");

        GridPane eventGrid = new GridPane();
        eventGrid.setHgap(10); eventGrid.setVgap(8);

        TextField eventIdField = new TextField(); eventIdField.setPromptText("Event ID");
        TextField eventTitleField = new TextField(); eventTitleField.setPromptText("Title");
        TextField eventCapField = new TextField(); eventCapField.setPromptText("Capacity");
        ComboBox<String> eventTypeCombo = new ComboBox<>();
        eventTypeCombo.getItems().addAll("Workshop", "Seminar", "Concert");
        eventTypeCombo.setPromptText("Event Type");

        TextField extraInfoField = new TextField();
        extraInfoField.setPromptText("Extra Info (Topic/Speaker/Age)");

        Button addEventBtn = new Button("Add Event");
        Button listEventsBtn = new Button("List All Events");
        Button cancelEventBtn = new Button("Cancel Event (ID)");

        eventGrid.add(new Label("ID:"), 0, 0); eventGrid.add(eventIdField, 1, 0);
        eventGrid.add(new Label("Title:"), 2, 0); eventGrid.add(eventTitleField, 3, 0);
        eventGrid.add(new Label("Cap:"), 0, 1); eventGrid.add(eventCapField, 1, 1);
        eventGrid.add(new Label("Type:"), 2, 1); eventGrid.add(eventTypeCombo, 3, 1);
        eventGrid.add(new Label("Extra:"), 0, 2); eventGrid.add(extraInfoField, 1, 2, 3, 1);
        eventGrid.add(addEventBtn, 4, 2); eventGrid.add(listEventsBtn, 5, 2);
        eventGrid.add(cancelEventBtn, 6, 2);

        HBox filterBox = new HBox(10);
        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("Show All", "Workshop", "Seminar", "Concert");
        filterCombo.setValue("Show All");
        Button filterBtn = new Button("Apply Type Filter");
        filterBox.getChildren().addAll(new Label("Filter Display:"), filterCombo, filterBtn);

        eventBox.getChildren().addAll(eventLabel, eventGrid, new Separator(), filterBox);

        // ================= 3. BOOKING & PARTIAL SEARCH REPORTS =================
        VBox bookingBox = new VBox(8);
        bookingBox.setStyle("-fx-border-color: #cccccc; -fx-padding: 10; -fx-border-radius: 5;");
        Label bookLabel = new Label("BOOKING & PARTIAL SEARCH REPORTS");
        bookLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #8e44ad;");

        HBox bookingInputs = new HBox(10);
        TextField bUser = new TextField(); bUser.setPromptText("User ID");
        TextField bEvent = new TextField(); bEvent.setPromptText("Event ID");
        Button bookBtn = new Button("Book Event");
        Button cancelBookingBtn = new Button("Cancel Booking");
        bookingInputs.getChildren().addAll(bUser, bEvent, bookBtn, cancelBookingBtn);

        HBox reportInputs = new HBox(10);
        TextField searchId = new TextField(); searchId.setPromptText("Enter ID"); // UPDATED TEXT
        Button userReportBtn = new Button("View User Bookings");
        Button eventRosterBtn = new Button("View Event Roster");
        reportInputs.getChildren().addAll(new Label("Partial Search:"), searchId, userReportBtn, eventRosterBtn);

        bookingBox.getChildren().addAll(bookLabel, bookingInputs, new Separator(), reportInputs);

        // ================= 4. SYSTEM ACTIONS =================
        HBox systemActions = new HBox(15);
        Button saveBtn = new Button("Save to CSV");
        Button loadBtn = new Button("Load from CSV");
        Button clearBtn = new Button("Clear Session Data");
        clearBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        systemActions.getChildren().addAll(saveBtn, loadBtn, clearBtn);

        TextArea logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);
        logArea.setStyle("-fx-font-family: 'Consolas';");

        content.getChildren().addAll(userBox, eventBox, bookingBox, systemActions);
        scrollPane.setContent(content);
        root.getChildren().addAll(scrollPane, new Label("System Log:"), logArea);

        // ================= LOGIC HANDLERS =================

        addUserBtn.setOnAction(e -> {
            String id = userIdField.getText().trim();
            String name = userNameField.getText().trim();
            String email = userEmailField.getText().trim();
            String type = userTypeCombo.getValue();
            if(id.isEmpty() || type == null) { logArea.appendText("Error: Provide ID and Type.\n"); return; }
            User u = type.equals("Student") ? new Student(id, name, email) : type.equals("Staff") ? new Staff(id, name, email) : new Guest(id, name, email);
            if(userManager.addUser(u)) logArea.appendText("User Added: " + name + "\n");
            else logArea.appendText("Error: User ID already exists.\n");
        });

        listUsersBtn.setOnAction(e -> {
            logArea.appendText("\n--- CURRENT USERS ---\n");
            userManager.getAllUsers().forEach(u -> logArea.appendText(u.toString() + "\n"));
        });

        addEventBtn.setOnAction(e -> {
            try {
                String id = eventIdField.getText().trim();
                String title = eventTitleField.getText().trim();
                int cap = Integer.parseInt(eventCapField.getText().trim());
                String type = eventTypeCombo.getValue();
                String extra = extraInfoField.getText().trim();
                if(type == null) return;
                Event ev = type.equals("Workshop") ? new Workshop(id, title, "TBD", "Campus", cap, extra) :
                        type.equals("Seminar") ? new Seminar(id, title, "TBD", "Campus", cap, extra) :
                                new Concert(id, title, "TBD", "Campus", cap, extra);
                if(eventManager.addEvent(ev)) logArea.appendText("Event Created: " + title + "\n");
            } catch (Exception ex) { logArea.appendText("Error: Check event capacity and fields.\n"); }
        });

        listEventsBtn.setOnAction(e -> {
            logArea.appendText("\n--- CURRENT EVENTS ---\n");
            eventManager.getAllEvents().forEach(ev -> logArea.appendText(ev.toString() + "\n"));
        });

        filterBtn.setOnAction(e -> {
            String filter = filterCombo.getValue();
            logArea.appendText("\n--- FILTERED LIST: " + filter + " ---\n");
            for(Event ev : eventManager.getAllEvents()) {
                if(filter.equals("Show All") ||
                        (filter.equals("Workshop") && ev instanceof Workshop) ||
                        (filter.equals("Seminar") && ev instanceof Seminar) ||
                        (filter.equals("Concert") && ev instanceof Concert)) {
                    logArea.appendText(ev.toString() + "\n");
                }
            }
        });

        // --- NEW PARTIAL SEARCH LOGIC FOR REPORTS ---

        userReportBtn.setOnAction(e -> {
            String query = searchId.getText().trim().toLowerCase();
            if(query.isEmpty()) { logArea.appendText("Error: Enter a search term.\n"); return; }

            logArea.appendText("\n--- Partial Match Results (Users) ---\n");
            List<User> matches = userManager.getAllUsers().stream()
                    .filter(u -> u.getUserId().toLowerCase().contains(query) || u.getName().toLowerCase().contains(query))
                    .toList();

            if(matches.isEmpty()) logArea.appendText("No users match '" + query + "'\n");
            else matches.forEach(u -> logArea.appendText(bookingManager.getUserBookingReport(u.getUserId()) + "\n"));
        });

        eventRosterBtn.setOnAction(e -> {
            String query = searchId.getText().trim().toLowerCase();
            if(query.isEmpty()) { logArea.appendText("Error: Enter a search term.\n"); return; }

            logArea.appendText("\n--- Partial Match Results (Events) ---\n");
            List<Event> matches = eventManager.getAllEvents().stream()
                    .filter(ev -> ev.getEventId().toLowerCase().contains(query) || ev.getTitle().toLowerCase().contains(query))
                    .toList();

            if(matches.isEmpty()) logArea.appendText("No events match '" + query + "'\n");
            else matches.forEach(ev -> logArea.appendText(eventManager.getEventRosterReport(ev.getEventId()) + "\n"));
        });

        // --- END PARTIAL SEARCH ---

        cancelEventBtn.setOnAction(e -> {
            if(eventManager.cancelEvent(eventIdField.getText().trim(), bookingManager))
                logArea.appendText("Event Cancelled and bookings cleared.\n");
            else logArea.appendText("Error: Event not found.\n");
        });

        bookBtn.setOnAction(e -> logArea.appendText(bookingManager.createBooking(bUser.getText().trim(), bEvent.getText().trim()) + "\n"));
        cancelBookingBtn.setOnAction(e -> logArea.appendText(bookingManager.cancelBooking(bUser.getText().trim(), bEvent.getText().trim()) + "\n"));

        saveBtn.setOnAction(e -> {
            FileManager.saveUsers(userManager.getAllUsers(), "users.csv");
            FileManager.saveEvents(eventManager.getAllEvents(), "events.csv");
            FileManager.saveBookings(bookingManager.getBookings(), "bookings.csv");
            logArea.appendText("System status saved to CSV files.\n");
        });

        loadBtn.setOnAction(e -> {
            FileManager.loadUsers("users.csv", userManager);
            FileManager.loadEvents("events.csv", eventManager);
            FileManager.loadBookings("bookings.csv", bookingManager, eventManager);
            logArea.appendText("System status restored from CSV files.\n");
        });

        clearBtn.setOnAction(e -> {
            userManager.clearUsers();
            eventManager.getAllEvents().clear();
            bookingManager.getBookings().clear();
            logArea.setText("All session data cleared.\n");
        });

        Scene scene = new Scene(root, 1000, 800);
        stage.setTitle("Campus Event Booking System - Presentation Build");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}