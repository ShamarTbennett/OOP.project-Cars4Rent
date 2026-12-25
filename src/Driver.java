import java.util.NoSuchElementException;
import java.util.Scanner;

public class Driver {

    public static void main(String[] args) {

        try {

            Scanner scanner = new Scanner(System.in);
            Rental r = new Rental();
            int choice = 0;

            do {
                System.out.println("\n=== MAIN MENU ===");
                System.out.println("1. View Vehicles");
                System.out.println("2. My Rentals ");
                System.out.println("3. Search for Vehicle: ");
                System.out.println("4. Return Vehicle");
                System.out.println("5. Exit");
                System.out.print("Select an option: ");
                String menuInput = readLine(scanner);
                if (menuInput == null)
                    break;
                try {
                    choice = Integer.parseInt(menuInput.trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid choice. Try again.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        showViewMenu(scanner);
                        break;
                    case 2:
                        System.out.println();
                        System.out.println("Enter your name: ");
                        String name = readLine(scanner);
                        if (name == null)
                            break;
                        r.viewMyRentals(name, scanner);
                        break;
                    case 3:
                        System.out.println();
                        System.out.println("Enter car detail: ");
                        String detail = readLine(scanner);
                        if (detail == null)
                            break;
                        r.searchAvailableVehicles(detail, scanner);
                        break;

                    case 4:
                        r.returnVehicle(scanner);
                        break;

                    case 5:
                        System.out.println("Exiting program...");
                        break;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } while (choice != 5);

            scanner.close();

        } catch (Exception e) {
            System.out.println("Error loading vehicle data: " + e.getMessage());
            return;
        }
    }

    private static String readLine(Scanner scanner) {
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    public static void showViewMenu(Scanner scanner) {
        Vehicle v = new Vehicle();
        int viewChoice;

        do {
            System.out.println("\n--- VIEW VEHICLES ---");
            System.out.println("1. Cars");
            System.out.println("2. Trucks");
            System.out.println("3. Bikes");
            System.out.println("4. All Vehicles");
            System.out.println("5. Rent a Vehicle");
            System.out.println("6. Return to Main Menu");
            System.out.print("Select an option: ");
            String menuInput = readLine(scanner);
            if (menuInput == null)
                return;
            try {
                viewChoice = Integer.parseInt(menuInput.trim());
            } catch (NumberFormatException e) {
                viewChoice = -1;
            }

            switch (viewChoice) {
                case 1:
                    System.out.println("\nDisplaying Cars...");
                    v = new Car();
                    v.DisplayAllAvailableCars();
                    break;
                case 2:
                    System.out.println("\nDisplaying Trucks...");
                    v = new Truck();
                    v.DisplayAllAvailableTrucks();
                    break;
                case 3:
                    System.out.println("\nDisplaying Bikes...");
                    v = new Bike();
                    v.DisplayAllAvailableBikes();
                    break;
                case 4:
                    System.out.println("\nDisplaying All Vehicles...");
                    v = new Rental();
                    v.viewvehicles();
                    break;
                case 5:
                    Rental r = new Rental();
                    r.getRentalInformation(scanner);
                    break;
                case 6:
                    System.out.println("\nReturning to Main Menu...");
                    break;
                default:
                    System.out.println("\nInvalid selection.");
            }

        } while (viewChoice != 6);
    }
}
