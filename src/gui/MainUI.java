package gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// ⭐ ADDED IMPORTS
import javafx.scene.control.TextArea;
import javafx.scene.control.ListView;
import manager.BookingManager;
import model.event.Event;
import model.booking.Booking;

public class MainUI extends Application {

    // ⭐ ADDED FIELDS
    private TextArea logArea = new TextArea();
    private BookingManager bookingManager = new BookingManager();

    @Override
    public void start(Stage stage) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);

        int row = 0;

        Label userSectionLabel = new Label("Add User");

        TextField userIdField = new TextField();
        userIdField.setPromptText("User ID");

        TextField userNameField = new TextField();
        userNameField.setPromptText("Name");

        TextField userEmailField = new TextField();
        userEmailField.setPromptText("Email");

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

        Label eventSectionLabel = new Label("Add Event");

        TextField eventIdField = new TextField();
        eventIdField.setPromptText("Event ID");

        TextField eventTitleField = new TextField();
        eventTitleField.setPromptText("Title");

        TextField eventDateTimeField = new TextField();
        eventDateTimeField.setPromptText("Date / Time");

        TextField eventLocationField = new TextField();
        eventLocationField.setPromptText("Location");

        TextField eventCapacityField = new TextField();
        eventCapacityField.setPromptText("Capacity");

        Button addEventButton = new Button("Add Event");

        grid.add(eventSectionLabel, 0, row++);
        grid.add(eventIdField, 0, row);
        grid.add(eventTitleField, 1, row);
        grid.add(eventDateTimeField, 2, row);
        grid.add(eventLocationField, 3, row);
        grid.add(eventCapacityField, 4, row);
        grid.add(addEventButton, 5, row++);

        Label bookingSectionLabel = new Label("Book Event");

        TextField bookingUserIdField = new TextField();
        bookingUserIdField.setPromptText("User ID");

        TextField bookingEventIdField = new TextField();
        bookingEventIdField.setPromptText("Event ID");

        Button bookEventButton = new Button("Book Event");

        grid.add(bookingSectionLabel, 0, row++);
        grid.add(bookingUserIdField, 0, row);
        grid.add(bookingEventIdField, 1, row);
        grid.add(bookEventButton, 2, row++);

        Label cancelSectionLabel = new Label("Cancel Booking");

        TextField cancelBookingIdField = new TextField();
        cancelBookingIdField.setPromptText("Booking ID");

        Button cancelBookingButton = new Button("Cancel Booking");

        grid.add(cancelSectionLabel, 0, row++);
        grid.add(cancelBookingIdField, 0, row);
        grid.add(cancelBookingButton, 1, row++);

        Label rosterSectionLabel = new Label("View Roster");

        TextField rosterEventIdField = new TextField();
        rosterEventIdField.setPromptText("Event ID");

        Button viewRosterButton = new Button("View Roster");

        grid.add(rosterSectionLabel, 0, row++);
        grid.add(rosterEventIdField, 0, row);
        grid.add(viewRosterButton, 1, row++);

        addUserButton.setOnAction(e -> System.out.println("Add User clicked"));
        addEventButton.setOnAction(e -> System.out.println("Add Event clicked"));
        bookEventButton.setOnAction(e -> System.out.println("Book Event clicked"));
        cancelBookingButton.setOnAction(e -> System.out.println("Cancel Booking clicked"));

        // ⭐ ADDED: View roster logic
        viewRosterButton.setOnAction(e -> {
            String eventId = rosterEventIdField.getText().trim();
            Event event = bookingManager.getEvent(eventId);

            if (event == null) {
                logArea.appendText("ERROR: Event not found: " + eventId + "\n");
                return;
            }

            showEventRoster(event);
        });

        // ⭐ ADDED: Add log area to UI
        root.getChildren().addAll(grid, new Label("System Log:"), logArea);

        // ⭐ ADDED: Promotion callback
        bookingManager.setPromotionCallback(msg -> {
            logArea.appendText(msg + "\n");
        });

        Scene scene = new Scene(root, 1150, 450);
        stage.setTitle("Campus Event Booking System");
        stage.setScene(scene);
        stage.show();
    }

    // ⭐ ADDED: Roster window
    private void showEventRoster(Event event) {
        Stage stage = new Stage();
        VBox root = new VBox(10);

        Label confirmedLabel = new Label("Confirmed Users:");
        ListView<String> confirmedList = new ListView<>();
        for (Booking b : event.getConfirmedBookings()) {
            confirmedList.getItems().add(b.getUserId());
        }

        Label waitlistLabel = new Label("Waitlisted Users (FIFO):");
        ListView<String> waitlistList = new ListView<>();
        for (Booking b : event.getWaitlist()) {
            waitlistList.getItems().add(b.getUserId());
        }

        root.getChildren().addAll(
                confirmedLabel, confirmedList,
                waitlistLabel, waitlistList,
                new Label("System Log:"),
                logArea
        );

        stage.setScene(new Scene(root, 400, 500));
        stage.setTitle("Event Roster");
        stage.show();
    }
}
