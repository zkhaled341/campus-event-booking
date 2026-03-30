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

        grid.add(updateHeader, 0, row++);
        grid.add(uId, 0, row);
        grid.add(uTitle, 1, row);
        grid.add(uDate, 2, row);
        grid.add(uLoc, 3, row);
        grid.add(uCap, 4, row);
        grid.add(uExtra, 5, row);
        grid.add(updateBtn, 6, row++);

        // ================= BOOK =================
        Label bookHeader = new Label("=== BOOK EVENT ===");

        TextField bUser = new TextField(); bUser.setPromptText("User ID");
        TextField bEvent = new TextField(); bEvent.setPromptText("Event ID");

        Button bookBtn = new Button("Book");

        grid.add(bookHeader, 0, row++);
        grid.add(bUser, 0, row);
        grid.add(bEvent, 1, row);
        grid.add(bookBtn, 2, row++);

        // ================= CANCEL =================
        Label cancelHeader = new Label("=== CANCEL BOOKING ===");

        TextField cUser = new TextField(); cUser.setPromptText("User ID");
        TextField cEvent = new TextField(); cEvent.setPromptText("Event ID");

        Button cancelBtn = new Button("Cancel");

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

        // ================= SEARCH (MOVED DOWN) =================
        TextField searchField = new TextField();
        searchField.setPromptText("Enter User ID or Event ID");

        Button searchUserBtn = new Button("Search User");
        Button searchEventBtn = new Button("Search Event");

        searchUserBtn.setOnAction(e -> {
            User u = userManager.getUserById(searchField.getText());
            if (u != null) logArea.appendText(u + "\n" + bookingManager.getUserBookingReport(u.getUserId()));
            else logArea.appendText("User not found\n");
        });

        searchEventBtn.setOnAction(e -> {
            Event ev = eventManager.getEventById(searchField.getText());
            if (ev != null) logArea.appendText(eventManager.getEventRosterReport(ev.getEventId()));
            else logArea.appendText("Event not found\n");
        });

        // ================= SAVE / LOAD / CLEAR =================
        Button saveBtn = new Button("Save");
        Button loadBtn = new Button("Load");
        Button clearBtn = new Button("Clear Data");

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

            bookingManager.setPromotionCallback(msg -> logArea.appendText(msg + "\n"));

            logArea.clear();
            logArea.appendText("All data cleared.\n");
        });

        // ================= LOG AREA + SEARCH BELOW =================
        root.getChildren().addAll(
                grid,
                new HBox(10, listUsers, listEvents),
                new Label("Search"),
                new HBox(10, searchField, searchUserBtn, searchEventBtn),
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