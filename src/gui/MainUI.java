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
import java.util.List;

/**
 * MainUI
 * This class handles the presentation and user interaction.
 * It coordinates with the 'Manager' classes to perform logic.
 */
public class MainUI extends Application {

    // Reference to Logic Managers
    private UserManager userManager = new UserManager();
    private EventManager eventManager = new EventManager();
    private BookingManager bookingManager = new BookingManager(userManager, eventManager);

    @Override
    public void start(Stage stage) {
        // --- UI LAYOUT SETUP ---
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        VBox content = new VBox(15);
        content.setPadding(new Insets(10));

        // ================= 1. USER MANAGEMENT SECTION =================
        // Input fields for creating new User objects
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

        Button addUserBtn = new Button("Add User");
        Button listUsersBtn = new Button("List All Users");

        userGrid.add(new Label("ID:"), 0, 0); userGrid.add(userIdField, 1, 0);
        userGrid.add(new Label("Name:"), 2, 0); userGrid.add(userNameField, 3, 0);
        userGrid.add(new Label("Type:"), 2, 1); userGrid.add(userTypeCombo, 3, 1);
        userGrid.add(addUserBtn, 4, 1); userGrid.add(listUsersBtn, 5, 1);
        userBox.getChildren().addAll(userLabel, userGrid);

        // ================= 2. EVENT MANAGEMENT SECTION =================
        // Input fields for creating specific Event subclasses (Workshop, Seminar, Concert)
        VBox eventBox = new VBox(8);
        eventBox.setStyle("-fx-border-color: #cccccc; -fx-padding: 10; -fx-border-radius: 5;");
        Label eventLabel = new Label("EVENT MANAGEMENT");
        eventLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");

        GridPane eventGrid = new GridPane();
        eventGrid.setHgap(10); eventGrid.setVgap(8);

        TextField eventIdField = new TextField();
        TextField eventTitleField = new TextField();
        TextField eventCapField = new TextField();
        ComboBox<String> eventTypeCombo = new ComboBox<>();
        eventTypeCombo.getItems().addAll("Workshop", "Seminar", "Concert");
        TextField extraInfoField = new TextField(); extraInfoField.setPromptText("Extra Info");

        Button addEventBtn = new Button("Add Event");
        Button listEventsBtn = new Button("List All Events");
        Button cancelEventBtn = new Button("Cancel Event (ID)");

        eventGrid.add(new Label("ID:"), 0, 0); eventGrid.add(eventIdField, 1, 0);
        eventGrid.add(new Label("Title:"), 2, 0); eventGrid.add(eventTitleField, 3, 0);
        eventGrid.add(new Label("Type:"), 2, 1); eventGrid.add(eventTypeCombo, 3, 1);
        eventGrid.add(new Label("Extra:"), 0, 2); eventGrid.add(extraInfoField, 1, 2, 3, 1);
        eventGrid.add(addEventBtn, 4, 2); eventGrid.add(listEventsBtn, 5, 2);
        eventGrid.add(cancelEventBtn, 6, 2);

        // Filter Logic: Demonstrates 'instanceof' to sort through list
        HBox filterBox = new HBox(10);
        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("Show All", "Workshop", "Seminar", "Concert");
        filterCombo.setValue("Show All");
        Button filterBtn = new Button("Apply Type Filter");
        filterBox.getChildren().addAll(new Label("Filter Display:"), filterCombo, filterBtn);
        eventBox.getChildren().addAll(eventLabel, eventGrid, new Separator(), filterBox);

        // ================= 3. BOOKING & REPORTS =================
        VBox bookingBox = new VBox(8);
        bookingBox.setStyle("-fx-border-color: #cccccc; -fx-padding: 10; -fx-border-radius: 5;");
        Label bookLabel = new Label("BOOKING & PARTIAL SEARCH REPORTS");

        HBox bookingInputs = new HBox(10);
        TextField bUser = new TextField(); bUser.setPromptText("User ID");
        TextField bEvent = new TextField(); bEvent.setPromptText("Event ID");
        Button bookBtn = new Button("Book Event");
        Button cancelBookingBtn = new Button("Cancel Booking");
        bookingInputs.getChildren().addAll(bUser, bEvent, bookBtn, cancelBookingBtn);

        HBox reportInputs = new HBox(10);
        TextField searchId = new TextField(); searchId.setPromptText("Enter ID/Name");
        Button userReportBtn = new Button("View User Bookings");
        Button eventRosterBtn = new Button("View Event Roster");
        reportInputs.getChildren().addAll(new Label("Search:"), searchId, userReportBtn, eventRosterBtn);
        bookingBox.getChildren().addAll(bookLabel, bookingInputs, new Separator(), reportInputs);

        // ================= 4. SYSTEM ACTIONS (FILE I/O) =================
        HBox systemActions = new HBox(15);
        Button saveBtn = new Button("Save to CSV");
        Button loadBtn = new Button("Load from CSV");
        Button clearBtn = new Button("Clear Session");
        systemActions.getChildren().addAll(saveBtn, loadBtn, clearBtn);

        TextArea logArea = new TextArea();
        logArea.setEditable(false);

        content.getChildren().addAll(userBox, eventBox, bookingBox, systemActions);
        scrollPane.setContent(content);
        root.getChildren().addAll(scrollPane, new Label("System Log:"), logArea);

        // ================= EVENT HANDLERS (LAMBDA EXPRESSIONS) =================

        addUserBtn.setOnAction(e -> {
            String id = userIdField.getText().trim();
            String name = userNameField.getText().trim();
            String email = userEmailField.getText().trim();
            String type = userTypeCombo.getValue();
            if(id.isEmpty() || type == null) { logArea.appendText("Error: Provide ID and Type.\n"); return; }

            // Instantiation
            User u = type.equals("Student") ? new Student(id, name, email) : type.equals("Staff") ? new Staff(id, name, email) : new Guest(id, name, email);
            if(userManager.addUser(u)) logArea.appendText("User Added: " + name + "\n");
            else logArea.appendText("Error: User ID already exists.\n");
        });

        addEventBtn.setOnAction(e -> {
            try {
                String id = eventIdField.getText().trim();
                String title = eventTitleField.getText().trim();
                int cap = Integer.parseInt(eventCapField.getText().trim());
                String type = eventTypeCombo.getValue();
                String extra = extraInfoField.getText().trim();

                // Polymorphism in action: 'ev' is an Event reference holding a specific Subclass
                Event ev = type.equals("Workshop") ? new Workshop(id, title, "TBD", "Campus", cap, extra) :
                        type.equals("Seminar") ? new Seminar(id, title, "TBD", "Campus", cap, extra) :
                                new Concert(id, title, "TBD", "Campus", cap, extra);

                if(eventManager.addEvent(ev)) logArea.appendText("Event Created: " + title + "\n");
            } catch (Exception ex) { logArea.appendText("Error: Check fields.\n"); }
        });

        // Search logic
        userReportBtn.setOnAction(e -> {
            String query = searchId.getText().trim().toLowerCase();
            logArea.appendText("\n--- Partial Match Results (Users) ---\n");
            List<User> matches = userManager.getAllUsers().stream()
                    .filter(u -> u.getUserId().toLowerCase().contains(query) || u.getName().toLowerCase().contains(query))
                    .toList();
            matches.forEach(u -> logArea.appendText(bookingManager.getUserBookingReport(u.getUserId()) + "\n"));
        });

        // Persistence Handlers
        saveBtn.setOnAction(e -> {
            FileManager.saveUsers(userManager.getAllUsers(), "users.csv");
            FileManager.saveEvents(eventManager.getAllEvents(), "events.csv");
            FileManager.saveBookings(bookingManager.getBookings(), "bookings.csv");
            logArea.appendText("System status saved.\n");
        });

        loadBtn.setOnAction(e -> {
            FileManager.loadUsers("users.csv", userManager);
            FileManager.loadEvents("events.csv", eventManager);
            FileManager.loadBookings("bookings.csv", bookingManager, eventManager);
            logArea.appendText("Data loaded from CSV.\n");
        });

        bookBtn.setOnAction(e -> logArea.appendText(bookingManager.createBooking(bUser.getText().trim(), bEvent.getText().trim()) + "\n"));
        cancelBookingBtn.setOnAction(e -> logArea.appendText(bookingManager.cancelBooking(bUser.getText().trim(), bEvent.getText().trim()) + "\n"));

        Scene scene = new Scene(root, 1000, 800);
        stage.setTitle("Campus Event Booking System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}