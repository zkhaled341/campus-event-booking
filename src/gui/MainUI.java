package gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import manager.*;
import model.user.*;
import model.event.*;

public class MainUI extends Application {

    private UserManager userManager = new UserManager();
    private EventManager eventManager = new EventManager();
    private BookingManager bookingManager = new BookingManager(userManager, eventManager);

    @Override
    public void start(Stage stage) {

        // 🔥 REQUIRED CONNECTION (DO NOT REMOVE)
        eventManager.setBookingManager(bookingManager);

        VBox root = new VBox(15);
        root.setPadding(new Insets(15));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        int row = 0;

        TextArea logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);

        bookingManager.setPromotionCallback(msg -> logArea.appendText(msg + "\n"));

        // ================= USER =================
        Label userHeader = new Label("=== ADD USER ===");

        TextField userId = new TextField(); userId.setPromptText("User ID");
        TextField userName = new TextField(); userName.setPromptText("Name");
        TextField userEmail = new TextField(); userEmail.setPromptText("Email");

        ComboBox<String> userType = new ComboBox<>();
        userType.getItems().addAll("Student", "Staff", "Guest");
        userType.setPromptText("User Type");

        Button addUser = new Button("Add User");

        addUser.setOnAction(e -> {
            if (userId.getText().isEmpty() || userName.getText().isEmpty()
                    || userEmail.getText().isEmpty() || userType.getValue() == null) {
                logArea.appendText("Fill all user fields.\n");
                return;
            }

            User u;
            switch (userType.getValue()) {
                case "Student" -> u = new Student(userId.getText(), userName.getText(), userEmail.getText());
                case "Staff" -> u = new Staff(userId.getText(), userName.getText(), userEmail.getText());
                default -> u = new Guest(userId.getText(), userName.getText(), userEmail.getText());
            }

            if (userManager.addUser(u)) logArea.appendText("User added.\n");
            else logArea.appendText("User ID exists.\n");
        });

        grid.add(userHeader, 0, row++);
        grid.add(userId, 0, row);
        grid.add(userName, 1, row);
        grid.add(userEmail, 2, row);
        grid.add(userType, 3, row);
        grid.add(addUser, 4, row++);

        // ================= EVENT =================
        Label eventHeader = new Label("=== ADD EVENT (Title must contain Workshop / Seminar / Concert) ===");

        TextField eId = new TextField(); eId.setPromptText("Event ID");
        TextField eTitle = new TextField(); eTitle.setPromptText("Title");
        TextField eDate = new TextField(); eDate.setPromptText("Date");
        TextField eLoc = new TextField(); eLoc.setPromptText("Location");
        TextField eCap = new TextField(); eCap.setPromptText("Capacity");
        TextField eExtra = new TextField(); eExtra.setPromptText("Topic / Speaker / Age");

        Button addEvent = new Button("Add Event");

        addEvent.setOnAction(e -> {
            try {
                int cap = Integer.parseInt(eCap.getText());

                Event ev;

                if (eTitle.getText().toLowerCase().contains("workshop"))
                    ev = new Workshop(eId.getText(), eTitle.getText(), eDate.getText(), eLoc.getText(), cap, eExtra.getText());
                else if (eTitle.getText().toLowerCase().contains("seminar"))
                    ev = new Seminar(eId.getText(), eTitle.getText(), eDate.getText(), eLoc.getText(), cap, eExtra.getText());
                else
                    ev = new Concert(eId.getText(), eTitle.getText(), eDate.getText(), eLoc.getText(), cap, eExtra.getText());

                if (eventManager.addEvent(ev)) logArea.appendText("Event added.\n");
                else logArea.appendText("Error adding event.\n");

            } catch (Exception ex) {
                logArea.appendText("Invalid capacity.\n");
            }
        });

        grid.add(eventHeader, 0, row++);
        grid.add(eId, 0, row);
        grid.add(eTitle, 1, row);
        grid.add(eDate, 2, row);
        grid.add(eLoc, 3, row);
        grid.add(eCap, 4, row);
        grid.add(eExtra, 5, row);
        grid.add(addEvent, 6, row++);

        // ================= UPDATE EVENT =================
        Label updateHeader = new Label("=== UPDATE EVENT ===");

        TextField uId = new TextField(); uId.setPromptText("Event ID");
        TextField uTitle = new TextField(); uTitle.setPromptText("New Title");
        TextField uDate = new TextField(); uDate.setPromptText("New Date");
        TextField uLoc = new TextField(); uLoc.setPromptText("New Location");
        TextField uCap = new TextField(); uCap.setPromptText("New Capacity");
        TextField uExtra = new TextField(); uExtra.setPromptText("New Topic / Speaker / Age");

        Button updateBtn = new Button("Update Event");

        updateBtn.setOnAction(e -> {
            try {
                int cap = Integer.parseInt(uCap.getText());

                if (eventManager.updateEvent(uId.getText(), uTitle.getText(), uDate.getText(), uLoc.getText(), cap)) {
                    Event ev = eventManager.getEventById(uId.getText());

                    if (ev instanceof Workshop w) w.setTopic(uExtra.getText());
                    if (ev instanceof Seminar s) s.setSpeakerName(uExtra.getText());
                    if (ev instanceof Concert c) c.setAgeRestriction(uExtra.getText());

                    logArea.appendText("Event updated.\n");
                } else logArea.appendText("Update failed.\n");

            } catch (Exception ex) {
                logArea.appendText("Invalid input.\n");
            }
        });

        grid.add(updateHeader, 0, row++);
        grid.add(uId, 0, row);
        grid.add(uTitle, 1, row);
        grid.add(uDate, 2, row);
        grid.add(uLoc, 3, row);
        grid.add(uCap, 4, row);
        grid.add(uExtra, 5, row);
        grid.add(updateBtn, 6, row++);

        // ================= CANCEL EVENT =================
        Label cancelEventHeader = new Label("=== CANCEL EVENT ===");

        TextField cancelEventId = new TextField();
        cancelEventId.setPromptText("Event ID");

        Button cancelEventBtn = new Button("Cancel Event");

        cancelEventBtn.setOnAction(e -> {
            if (eventManager.cancelEvent(cancelEventId.getText()))
                logArea.appendText("Event cancelled.\n");
            else
                logArea.appendText("Event not found.\n");
        });

        grid.add(cancelEventHeader, 0, row++);
        grid.add(cancelEventId, 0, row);
        grid.add(cancelEventBtn, 1, row++);

        // ================= BOOK =================
        Label bookHeader = new Label("=== BOOK EVENT ===");

        TextField bUser = new TextField(); bUser.setPromptText("User ID");
        TextField bEvent = new TextField(); bEvent.setPromptText("Event ID");

        Button bookBtn = new Button("Book");

        bookBtn.setOnAction(e ->
                logArea.appendText(bookingManager.createBooking(bUser.getText(), bEvent.getText()) + "\n")
        );

        grid.add(bookHeader, 0, row++);
        grid.add(bUser, 0, row);
        grid.add(bEvent, 1, row);
        grid.add(bookBtn, 2, row++);

        // ================= CANCEL BOOKING =================
        Label cancelHeader = new Label("=== CANCEL BOOKING ===");

        TextField cUser = new TextField(); cUser.setPromptText("User ID");
        TextField cEvent = new TextField(); cEvent.setPromptText("Event ID");

        Button cancelBtn = new Button("Cancel");

        cancelBtn.setOnAction(e ->
                logArea.appendText(bookingManager.cancelBooking(cUser.getText(), cEvent.getText()) + "\n")
        );

        grid.add(cancelHeader, 0, row++);
        grid.add(cUser, 0, row);
        grid.add(cEvent, 1, row);
        grid.add(cancelBtn, 2, row++);

        // ================= LIST =================
        Button listUsers = new Button("List Users");
        Button listEvents = new Button("List Events");

        listUsers.setOnAction(e -> {
            logArea.appendText("=== USERS ===\n");
            for (User u : userManager.getAllUsers()) logArea.appendText(u + "\n");
        });

        listEvents.setOnAction(e -> {
            logArea.appendText("=== EVENTS ===\n");
            for (Event ev : eventManager.getAllEvents()) logArea.appendText(ev + "\n");
        });

        // ================= SEARCH =================
        TextField searchField = new TextField();
        searchField.setPromptText("Enter User ID or Event");

        Button searchUserBtn = new Button("Search User");
        Button searchEventBtn = new Button("Search Event");

        searchUserBtn.setOnAction(e -> {
            String q = searchField.getText().toLowerCase();
            boolean found = false;

            for (User u : userManager.getAllUsers()) {
                if (u.getUserId().toLowerCase().contains(q)
                        || u.getName().toLowerCase().contains(q)) {

                    logArea.appendText(u + "\n\n");
                    logArea.appendText(bookingManager.getUserBookingReport(u.getUserId()));
                    logArea.appendText("\n\n");

                    found = true;
                }
            }

            if (!found) logArea.appendText("No users found.\n\n");
        });

        searchEventBtn.setOnAction(e -> {
            var results = eventManager.searchEventsPartial(searchField.getText());

            if (results.isEmpty()) {
                logArea.appendText("No events found.\n\n");
                return;
            }

            for (Event ev : results) {
                logArea.appendText(eventManager.getEventRosterReport(ev.getEventId()));
                logArea.appendText("\n\n");
            }
        });

        // ================= FILTER =================
        ComboBox<String> filterType = new ComboBox<>();
        filterType.getItems().addAll("Workshop", "Seminar", "Concert");

        Button filterBtn = new Button("Filter");

        filterBtn.setOnAction(e -> {
            for (Event ev : eventManager.filterEventsByType(filterType.getValue()))
                logArea.appendText(ev + "\n");
        });

        // ================= SAVE LOAD CLEAR =================
        Button saveBtn = new Button("Save");
        Button loadBtn = new Button("Load");
        Button clearBtn = new Button("Clear");

        saveBtn.setOnAction(e -> {
            FileManager.saveUsers(userManager.getAllUsers(), "users.csv");
            FileManager.saveEvents(eventManager.getAllEvents(), "events.csv");
            FileManager.saveBookings(bookingManager.getBookings(), "bookings.csv");
            logArea.appendText("Saved.\n");
        });

        loadBtn.setOnAction(e -> {
            userManager = new UserManager();
            eventManager = new EventManager();
            bookingManager = new BookingManager(userManager, eventManager);

            // 🔥 REQUIRED AGAIN AFTER RELOAD
            eventManager.setBookingManager(bookingManager);

            FileManager.loadUsers("users.csv", userManager);
            FileManager.loadEvents("events.csv", eventManager);
            FileManager.loadBookings("bookings.csv", bookingManager, eventManager);

            bookingManager.setPromotionCallback(msg -> logArea.appendText(msg + "\n"));

            logArea.appendText("Loaded.\n");
        });

        clearBtn.setOnAction(e -> {
            userManager = new UserManager();
            eventManager = new EventManager();
            bookingManager = new BookingManager(userManager, eventManager);

            // 🔥 REQUIRED AGAIN AFTER CLEAR
            eventManager.setBookingManager(bookingManager);

            bookingManager.setPromotionCallback(msg -> logArea.appendText(msg + "\n"));

            logArea.clear();
        });

        // ================= ROOT =================
        root.getChildren().addAll(
                grid,
                new HBox(10, listUsers, listEvents),
                new Label("Search"),
                new HBox(10, searchField, searchUserBtn, searchEventBtn),
                new Label("Filter"),
                new HBox(10, filterType, filterBtn),
                new Label("System Log"),
                logArea,
                new HBox(10, saveBtn, loadBtn, clearBtn)
        );

        stage.setScene(new Scene(root, 1100, 650));
        stage.setTitle("Event System");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}