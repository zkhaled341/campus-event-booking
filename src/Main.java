import java.util.Scanner;

//This class was originally used for testing logic before GUI implementation

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.println("Welcome to the Campus Event Booking System!");
            System.out.println("1. Add user");
            System.out.println("2. Add event");
            System.out.println("3. Book event");
            System.out.println("4. Cancel booking");
            System.out.println("5. View event roster");
            System.out.println("6. Exit");
            System.out.print("Enter your selection eg. 1, 2: ");

            int option = scanner.nextInt();

            switch (option) {
                case 1 -> System.out.println("This is where users can be edited/added");
                case 2 -> System.out.println("This is where events can be edited/added");
                case 3 -> System.out.println("This is where events can be booked");
                case 4 -> System.out.println("This is where bookings can be cancelled");
                case 5 -> System.out.println("This is where the event roster can be viewed");
                case 6 -> {
                    System.out.println("Exiting...");
                    running = false;
                }
                default -> System.out.println("Error: " + option + " is an invalid selection. Please choose options 1-5");
            }
        }
    }
}