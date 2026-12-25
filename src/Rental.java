import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
public class Rental extends Vehicle {
    private String  interiortype;
    private int numberOfHelmets;
    private int towingCapacity;


    public Rental() {
        super();
        this.interiortype = "Standard";
        this.numberOfHelmets = 1;
        this.towingCapacity = 1000;
    }

    // Primary (Parameterized) Constructor
    public Rental(String licenseNum, String type, String brand, String model, int year,
                  String color, double engineSize, String fueltype,
                  String transmissiontype, int mileage, int seatCapacity,
                  int ratesPerday, String interiortype, int numberOfHelmets, int towingcapacity,
                  String rentalStatus) {
        super(licenseNum, type, brand, model, year, color, engineSize, fueltype,
              transmissiontype, mileage, seatCapacity, rentalStatus, ratesPerday);
        this.interiortype = interiortype;
        this.numberOfHelmets = numberOfHelmets;
        this.towingCapacity = towingcapacity;
    }

    
    @Override
    public void viewvehicles() {

        try (Scanner infileStream = new Scanner(new File("Vehicle.txt"))) {

            while (infileStream.hasNextLine()) {
                String line = infileStream.nextLine().trim();

                if (line.isEmpty()) continue;

                String[] p = line.split("\\s+");
                int i = 0;

                this.licenseNum = p[i++];
                this.type = p[i++];
                this.brand = p[i++];
                this.model = p[i++];

                this.year = Integer.parseInt(p[i++]);
                this.color = p[i++];
                this.engineSize = Double.parseDouble(p[i++]);

                this.fueltype = p[i++];
                this.transmissiontype = p[i++];

                this.mileage = Integer.parseInt(p[i++]);
                this.seatCapacity = Integer.parseInt(p[i++]);
                this.ratesPerday = Integer.parseInt(p[i++]);

                
                this.towingCapacity = 0;
                this.numberOfHelmets = 0;
                this.interiortype = "None";

                // VEHICLE-SPECIFIC FIELDS
                if (type.equalsIgnoreCase("Car")) {
                    this.interiortype = p[i++];
                }
                else if (type.equalsIgnoreCase("Truck")) {
                    this.towingCapacity = (int) Double.parseDouble(p[i++]);
                    this.interiortype = p[i++];
                }
                else if (type.equalsIgnoreCase("Bike")) {
                    this.numberOfHelmets = Integer.parseInt(p[i++]);
                }

                this.rentalStatus = p[i];
                if (!rentalStatus.equalsIgnoreCase("Available")) continue;  

                Display();
            }

        } catch (FileNotFoundException e) {
            System.out.println("Vehicle.txt not found.");
        }catch (NumberFormatException e) {
            System.out.println("Invalid number format in Vehicle.txt.");
            e.printStackTrace();
        }
    }

    @Override
    public String toString() {
        return "Rental{" +
                "interiortype='" + interiortype + '\'' +
                ", numberOfHelmets=" + numberOfHelmets +
                ", towingCapacity=" + towingCapacity +
                "} " + super.toString() + "\n\n";

    }


    public void searchAvailableVehicles(String userInput, Scanner scan) {

        String search = userInput.trim().toLowerCase();
        boolean found = false;

        try (Scanner infileStream = new Scanner(new File("Vehicle.txt"))) {

            while (infileStream.hasNextLine()) {
                String line = infileStream.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\s+");
                int i = 0;

                //  Skip broken lines
                if (p.length < 13) continue;

                Rental v = new Rental();

                v.licenseNum = p[i++];
                v.type = p[i++];
                v.brand = p[i++];
                v.model = p[i++];
                v.year = Integer.parseInt(p[i++]);
                v.color = p[i++];
                v.engineSize = Double.parseDouble(p[i++]);
                v.fueltype = p[i++];
                v.transmissiontype = p[i++];
                v.mileage = Integer.parseInt(p[i++]);
                v.seatCapacity = Integer.parseInt(p[i++]);
                v.ratesPerday = Integer.parseInt(p[i++]);

                // reset optional fields
                v.towingCapacity = 0;
                v.numberOfHelmets = 0;
                v.interiortype = "None";

                // SAFE type-specific parsing
                if (v.type.equalsIgnoreCase("Car") && i < p.length) {
                    v.interiortype = p[i++];
                }
                else if (v.type.equalsIgnoreCase("Truck") && i + 1 < p.length) {
                    v.towingCapacity = Integer.parseInt(p[i++]);
                    v.interiortype = p[i++];
                }
                else if (v.type.equalsIgnoreCase("Bike") && i < p.length) {
                    v.numberOfHelmets = Integer.parseInt(p[i++]);
                }

                
                if (i >= p.length) continue;
                v.rentalStatus = p[i];

                if (!v.rentalStatus.equalsIgnoreCase("Available")) continue;

                boolean match =
                        v.licenseNum.toLowerCase().contains(search) ||
                        v.brand.toLowerCase().contains(search) ||
                        v.model.toLowerCase().contains(search) ||
                        v.interiortype.toLowerCase().contains(search) ||
                        String.valueOf(v.year).equals(search);

                if (match) {
                    v.Display();
                    System.out.println("--------------------------------------------------------------------------------------------------" +
                                    "---------------------------------------------------------------------------------------------");
                    found = true;
                }
            }

            // MENU
            if (found) {
                Scanner input = new Scanner(System.in);

                System.out.println("\n===== MENU =====");
                System.out.println("1. Rent a Vehicle");
                System.out.println("2. Return to Main Menu");
                System.out.print("Choose an option: ");

                if (input.hasNextInt()) {
                    int choice = input.nextInt();

                    switch (choice) {
                        case 1:
                           getRentalInformation( scan);
                            break;
                        case 2:
                            return;
                        default:
                            System.out.println("Invalid choice. Returning to main menu.");
                    }
                } else {
                    System.out.println("Invalid input. Returning to main menu.");
                }
            } else {
                System.out.println("No available vehicles match your search.");
            }

        } catch (FileNotFoundException e) {
            System.out.println("Vehicle.txt was not found.");
        }
    }
    
    @Override
    public void Display() {

        //System.out.println("License Plate \tType\t Brand\t Model\t\tYear\tColor\tEngineSize(L)\tFuelType\tTransmission\tMileage(km)\tSeats\tRatePerDay($)\tStatus\tInterior\tHelmets\tTowingCap");
        //System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

        System.out.println(
                licenseNum + "\t" +
                type + "\t" +
                brand + "\t" +
                model + "\t\t" +
                year + "\t" +
                color + "\t" +
                engineSize + "\t\t" +
                fueltype + "\t\t" +
                transmissiontype + "\t\t" +
                mileage + "\t\t" +
                seatCapacity + "\t" +
                ratesPerday + "\t\t" +
                rentalStatus + "\t" +
                interiortype + "\t" +
                numberOfHelmets + "\t" +
                towingCapacity
        );
    }

    // This method can be implemented to update the rental status of a vehicle
    // and update the rentalStatus field to "Rented" or "Available" as needed.
    public void updateVehicleStatus(String licenseNumber, String newStatus) {
        File inputFile = new File("Vehicle.txt");
        File tempFile = new File("TempVehicle.txt");

        try (
            Scanner reader = new Scanner(inputFile);
            PrintWriter writer = new PrintWriter(tempFile)
        ) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine();
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\s+");

                // License number is first field
                if (p[0].equalsIgnoreCase(licenseNumber)) {

                    // Rental status is LAST field
                    p[p.length - 1] = newStatus;

                    System.out.println("Vehicle status updated successfully.");
                }

                // Rebuild the line
                String updatedLine = String.join(" ", p);
                writer.println(updatedLine);
            }

        } catch (Exception e) {
            System.out.println("Error updating vehicle status.");
            e.printStackTrace();
            
            return;
        }

        // Replace old file with updated file
        if (inputFile.delete()) {
            tempFile.renameTo(inputFile);
        }
    } 
 
        
    @SuppressWarnings("ConvertToTryWithResources")
    public void saveRentalRecord(String licensePlate, String customerName,
                                String address, String phone,
                                String dateRented, String expectedReturn,
                                double depositPaid) {

        try {

            FileWriter instream = new FileWriter("RentalRecords.txt", true);

            String status = "Active"; 

            String rental = licensePlate + "\t" +
                            customerName + "\t\t" +
                            address + "\t\t" +
                            phone + "\t\t" +
                            dateRented + "\t\t" +
                            expectedReturn + "\t\t" +
                            depositPaid + "\t\t" +
                            status + "\n";

            instream.write(rental);
            instream.close();

            System.out.println("Rental record saved to file");

        } catch (IOException e) {
            System.out.println("Could not save rental record");
        }
    }



    
}