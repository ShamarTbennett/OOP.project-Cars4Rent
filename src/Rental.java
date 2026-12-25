import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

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

                Rental vehicle = parseVehicleLine(line);
                if (vehicle != null && vehicle.rentalStatus.equalsIgnoreCase("Available")) {
                    vehicle.Display();
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("Vehicle.txt not found.");
        }
    }

    private Rental parseVehicleLine(String line) {
        String[] fields = line.trim().split("\\s+");
        try {
            if (fields.length < 14) {
                System.out.println("Skipping incomplete vehicle record: " + line);
                return null;
            }

            Rental vehicle = new Rental();
            vehicle.licenseNum = fields[0];
            vehicle.type = fields[1];
            vehicle.brand = fields[2];
            vehicle.model = fields[3];
            vehicle.year = Integer.parseInt(fields[4]);
            vehicle.color = fields[5];
            vehicle.engineSize = Double.parseDouble(fields[6]);
            vehicle.fueltype = fields[7];
            vehicle.transmissiontype = fields[8];
            vehicle.mileage = Integer.parseInt(fields[9]);
            vehicle.seatCapacity = Integer.parseInt(fields[10]);
            vehicle.ratesPerday = Integer.parseInt(fields[11]);
            if (!Double.isFinite(vehicle.engineSize) || vehicle.engineSize <= 0
                  || vehicle.year <= 0 || vehicle.mileage < 0
                  || vehicle.seatCapacity <= 0 || vehicle.ratesPerday <= 0) {
                System.out.println("Skipping vehicle record with invalid values: " + line);
                return null;
            }
            vehicle.numberOfHelmets = 0;
            vehicle.towingCapacity = 0;
            vehicle.interiortype = "None";

            if (vehicle.type.equalsIgnoreCase("Car")) {
                vehicle.interiortype = fields[12];
            } else if (vehicle.type.equalsIgnoreCase("Truck")) {
                if (fields.length < 15) {
                    System.out.println("Skipping incomplete truck record: " + line);
                    return null;
                }
                double towingCapacity = Double.parseDouble(fields[12]);
                if (!Double.isFinite(towingCapacity) || towingCapacity < 0
                      || towingCapacity > Integer.MAX_VALUE) {
                    System.out.println("Skipping truck record with invalid towing capacity: " + line);
                    return null;
                }
                vehicle.towingCapacity = (int) towingCapacity;
                vehicle.interiortype = fields[13];
            } else if (vehicle.type.equalsIgnoreCase("Bike")) {
                vehicle.numberOfHelmets = Integer.parseInt(fields[12]);
                if (vehicle.numberOfHelmets < 0) {
                    System.out.println("Skipping bike record with invalid helmet count: " + line);
                    return null;
                }
            } else {
                System.out.println("Skipping unknown vehicle type: " + line);
                return null;
            }

            vehicle.rentalStatus = fields[fields.length - 1];
            return vehicle;
        } catch (NumberFormatException e) {
            System.out.println("Skipping vehicle record with invalid number: " + line);
            return null;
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

        if (userInput == null) {
            System.out.println("Enter a search term.");
            return;
        }
        String search = userInput.trim().toLowerCase(Locale.ROOT);
        if (search.isEmpty()) {
            System.out.println("Enter a search term.");
            return;
        }
        boolean found = false;

        try (Scanner infileStream = new Scanner(new File("Vehicle.txt"))) {

            while (infileStream.hasNextLine()) {
                String line = infileStream.nextLine().trim();
                if (line.isEmpty()) continue;

                Rental v = parseVehicleLine(line);
                if (v == null) continue;

                if (!v.rentalStatus.equalsIgnoreCase("Available")) continue;

                boolean match =
                        v.licenseNum.toLowerCase(Locale.ROOT).contains(search) ||
                        v.brand.toLowerCase(Locale.ROOT).contains(search) ||
                        v.model.toLowerCase(Locale.ROOT).contains(search) ||
                        v.interiortype.toLowerCase(Locale.ROOT).contains(search) ||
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
                System.out.println("\n===== MENU =====");
                System.out.println("1. Rent a Vehicle");
                System.out.println("2. Return to Main Menu");
                System.out.print("Choose an option: ");

                String choiceInput = promptLine(scan, "");
                if (choiceInput == null) return;
                try {
                    int choice = Integer.parseInt(choiceInput);
                    switch (choice) {
                        case 1:
                            getRentalInformation(scan);
                            break;
                        case 2:
                            return;
                        default:
                            System.out.println("Invalid choice. Returning to main menu.");
                    }
                } catch (NumberFormatException e) {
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
    public boolean updateVehicleStatus(String licenseNumber, String newStatus) {
        File inputFile = new File("Vehicle.txt");
        File tempFile = new File("TempVehicle.txt");
        boolean updated = false;

        try (
            Scanner reader = new Scanner(inputFile);
            PrintWriter writer = new PrintWriter(tempFile)
        ) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\s+");

                // License number is first field
                if (p[0].equalsIgnoreCase(licenseNumber)) {

                    // Rental status is LAST field
                    p[p.length - 1] = newStatus;
                    updated = true;
                    System.out.println("Vehicle status updated successfully.");
                }

                // Rebuild the line
                String updatedLine = String.join(" ", p);
                writer.println(updatedLine);
            }
            writer.flush();
            if (writer.checkError()) {
                throw new IOException("Could not write vehicle status changes.");
            }

        } catch (IOException e) {
            System.out.println("Error updating vehicle status.");
            e.printStackTrace();
            tempFile.delete();
            return false;
        }

        if (updated) {
            try {
                Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                return true;
            } catch (IOException e) {
                System.out.println("Could not replace vehicle file.");
                e.printStackTrace();
                tempFile.delete();
                return false;
            }
        }
        tempFile.delete();
        System.out.println("Vehicle not found.");
        return false;
    } 
 
        
    public boolean saveRentalRecord(String licensePlate, String customerName,
                                String address, String phone,
                                String dateRented, String expectedReturn,
                                double depositPaid) {
        String rental = String.join("\t",
                cleanRecordField(licensePlate),
                cleanRecordField(customerName),
                cleanRecordField(address),
                cleanRecordField(phone),
                dateRented,
                expectedReturn,
                String.valueOf(depositPaid),
                "Active") + System.lineSeparator();

        try (FileWriter writer = new FileWriter("RentalRecords.txt", true)) {
            writer.write(rental);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save rental record: " + e.getMessage());
            return false;
        }
    }

    private String cleanRecordField(String value) {
        return value.trim().replaceAll("[\\t\\r\\n]+", " ");
    }

    private String promptLine(Scanner scan, String prompt) {
        System.out.print(prompt);
        try {
            return scan.nextLine().trim();
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    public void getRentalInformation(Scanner scan) {
        LocalDate dateRented = LocalDate.now();
        String plate = promptLine(scan, "\nEnter the plate number: ");
        if (plate == null) return;
        if (plate.isEmpty() || !validatePlateAvailable(plate)) {
            System.out.println("Please enter a valid and available plate number.");
            return;
        }

        String name;
        while (true) {
            name = promptLine(scan, "Enter your full name: ");
            if (name == null) return;
            if (name.matches("(?=.*[a-zA-Z])[a-zA-Z ]+")) break;
            System.out.println("Name must contain letters and spaces.");
        }
        if (!canRentMoreVehicles(name)) {
            System.out.println("Rental limit reached. Cannot proceed.");
            return;
        }

        String address;
        do {
            address = promptLine(scan, "Enter your address: ");
            if (address == null) return;
            if (address.isEmpty()) System.out.println("Address cannot be empty.");
        } while (address.isEmpty());

        String phoneNumber;
        do {
            phoneNumber = promptLine(scan, "Enter your phone number: ");
            if (phoneNumber == null) return;
            if (!phoneNumber.matches("\\d{7,12}")) {
                System.out.println("Phone number must contain 7–12 digits.");
            }
        } while (!phoneNumber.matches("\\d{7,12}"));

        LocalDate returnDate;
        while (true) {
            String dateInput = promptLine(scan, "Enter return date (YYYY-MM-DD): ");
            if (dateInput == null) return;
            try {
                returnDate = LocalDate.parse(dateInput);
                if (returnDate.isAfter(dateRented)) break;
                System.out.println("Return date must be after today.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }

        double depositPaid;
        while (true) {
            String depositInput = promptLine(scan, "Deposit amount: ");
            if (depositInput == null) return;
            try {
                depositPaid = Double.parseDouble(depositInput);
                if (Double.isFinite(depositPaid) && depositPaid > 0) break;
                System.out.println("Deposit must be a finite amount greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Deposit must be a number.");
            }
        }

        if (!updateVehicleStatus(plate, "Rented")) {
            System.out.println("Rental was not saved because the vehicle status could not be updated.");
            return;
        }
        if (!saveRentalRecord(plate, name, address, phoneNumber,
                dateRented.toString(), returnDate.toString(), depositPaid)) {
            updateVehicleStatus(plate, "Available");
            System.out.println("Rental was not completed.");
            return;
        }

        System.out.println("\nRental information captured successfully.");
        System.out.println("Vehicle successfully rented.");
    }

   private String[] parseRentalRecord(String line) {
      String[] fields = line.trim().split("\\t+");
      if (fields.length < 8) {
         System.out.println("Skipping incomplete rental record: " + line);
         return null;
      }

      int phoneIndex = fields.length - 5;
      if (phoneIndex < 3) {
         System.out.println("Skipping malformed rental record: " + line);
         return null;
      }

      String name = fields[1];
      String address = fields[2];
      if (phoneIndex > 3) {
         name += " " + fields[2];
         StringBuilder addressBuilder = new StringBuilder();
         for (int i = 3; i < phoneIndex; i++) {
            if (addressBuilder.length() > 0) {
               addressBuilder.append(' ');
            }
            addressBuilder.append(fields[i]);
         }
         address = addressBuilder.toString();
      }

      String[] record = new String[] {
         fields[0], name, address, fields[phoneIndex],
         fields[phoneIndex + 1], fields[phoneIndex + 2],
         fields[phoneIndex + 3], fields[phoneIndex + 4]
      };
      try {
         LocalDate.parse(record[4]);
         LocalDate.parse(record[5]);
         double deposit = Double.parseDouble(record[6]);
         if (record[0].isEmpty() || !record[3].matches("\\d{7,12}")
               || !Double.isFinite(deposit) || deposit < 0
               || !(record[7].equalsIgnoreCase("Active")
                     || record[7].equalsIgnoreCase("Returned"))) {
            System.out.println("Skipping malformed rental record: " + line);
            return null;
         }
      } catch (DateTimeParseException | NumberFormatException e) {
         System.out.println("Skipping malformed rental record: " + line);
         return null;
      }
      return record;
   }

    public boolean canRentMoreVehicles(String customerName) {
      int rentalCount = 0;
      String normalizedName = customerName.trim().replaceAll("\\s+", " ");

      try (Scanner reader = new Scanner(new File("RentalRecords.txt"))) {
         while (reader.hasNextLine()) {
            String[] record = parseRentalRecord(reader.nextLine());
            if (record != null
                  && record[1].trim().replaceAll("\\s+", " ").equalsIgnoreCase(normalizedName)
                  && record[7].equalsIgnoreCase("Active")) {
               rentalCount++;
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("RentalRecords.txt not found.");
      }

      if (rentalCount >= 3) {
         System.out.println();
         System.out.println("You already have " + rentalCount + " active rentals.");
         System.out.println("You cannot rent more than 3 vehicles at a time.");
         return false;
      } else {
         return true;
      }
   }

   public boolean validatePlateAvailable(String plateNumber) {
      if (plateNumber == null || plateNumber.trim().isEmpty()) {
         System.out.println("Plate number cannot be empty.");
         return false;
      }
      try (Scanner reader = new Scanner(new File("Vehicle.txt"))) {
         while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
               String[] parts = line.split("\\s+");
               if (parts.length > 1 && parts[0].equalsIgnoreCase(plateNumber)) {
                  String status = parts[parts.length - 1];
                  if (!status.equalsIgnoreCase("Available")) {
                     System.out.println("Vehicle is already rented.");
                     return false;
                  }
                  return true;
               }
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("Vehicle.txt not found.");
         return false;
      }

      System.out.println("Plate number does not exist.");
      return false;
   }

   public void viewMyRentals(String customerName, Scanner scan) {
      if (customerName == null || customerName.trim().isEmpty()) {
         System.out.println("Enter your name to view rentals.");
         return;
      }
      boolean found = false;
      int totalRentals = 0;
      int activeRentals = 0;
      int returnedRentals = 0;

      try (Scanner reader = new Scanner(new File("RentalRecords.txt"))) {
         System.out.println("Plate\tName\t\tAddress\t\tPhone\t\tDate Rented\tReturn Date\tDeposit\tStatus");
         System.out.println("------------------------------------------------------------------------------------------------");

         while (reader.hasNextLine()) {
            String[] record = parseRentalRecord(reader.nextLine());
            if (record != null && record[1].toLowerCase(Locale.ROOT)
                  .contains(customerName.trim().toLowerCase(Locale.ROOT))) {
               System.out.println(record[0] + "\t" + record[1] + "\t" + record[2] + "\t"
                     + record[3] + "\t" + record[4] + "\t" + record[5] + "\t"
                     + record[6] + "\t" + record[7]);
               totalRentals++;
               if (record[7].equalsIgnoreCase("Active")) {
                  activeRentals++;
               } else if (record[7].equalsIgnoreCase("Returned")) {
                  returnedRentals++;
               }
               found = true;
            }
         }

         if (!found) {
            System.out.println("No rentals found for: " + customerName);
         } else {
            System.out.println("\n------ Rental Summary ------");
            System.out.println("Total Rentals: " + totalRentals);
            System.out.println("Active Rentals: " + activeRentals);
            System.out.println("Returned Rentals: " + returnedRentals);
         }
      } catch (FileNotFoundException e) {
         System.out.println("RentalRecords.txt not found.");
      }

   }

   public void returnVehicle(Scanner input) {
      LocalDate returnedDate = LocalDate.now();

      while(true) {
         String license = promptLine(input, "Enter your license plate number (or type 'exit' to cancel): ");
         if (license == null) return;
         if (license.equalsIgnoreCase("exit")) {
            System.out.println("Return process cancelled.");
            return;
         }

         if (this.validatePlateInRentals(license)) {
            System.out.println("Actual Return Date: " + String.valueOf(returnedDate));
            int previousMileage = getVehicleMileage(license);
            if (previousMileage < 0) return;

            int currentMileage;
            while (true) {
               String mileageInput = promptLine(input, "Enter current mileage: ");
               if (mileageInput == null) return;
               try {
                  currentMileage = Integer.parseInt(mileageInput);
                  if (currentMileage >= previousMileage) break;
                  System.out.println("Current mileage cannot be less than the recorded mileage ("
                        + previousMileage + ").");
               } catch (NumberFormatException e) {
                  System.out.println("Mileage must be a non-negative whole number.");
               }
            }

            if (!generateReceipt(license, returnedDate)) {
               System.out.println("Vehicle return was not completed because a receipt could not be generated.");
               return;
            }
            if (!updateRentalRecord(license, "Returned")) {
               System.out.println("Vehicle return was not completed.");
               return;
            }
            if (!updateVehicleStatus2(license, "Available")
                  || !updateVehicleMileage(license, currentMileage)) {
               updateVehicleStatus2(license, "Rented");
               updateRentalRecordStatus(license, "Returned", "Active");
               System.out.println("Vehicle return was not completed; the rental remains active.");
               return;
            }
            System.out.println("Vehicle returned successfully!");
            return;
         }

         System.out.println("Invalid plate number. Please try again.");
      }
   }

   private int getVehicleMileage(String licenseNumber) {
      try (Scanner reader = new Scanner(new File("Vehicle.txt"))) {
         while (reader.hasNextLine()) {
            Rental vehicle = parseVehicleLine(reader.nextLine());
            if (vehicle != null && vehicle.licenseNum.equalsIgnoreCase(licenseNumber)) {
               return vehicle.mileage;
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("Vehicle.txt not found.");
         return -1;
      }

      System.out.println("Vehicle not found.");
      return -1;
   }

   public boolean validatePlateInRentals(String plateNumber) {
      if (plateNumber == null || plateNumber.trim().isEmpty()) {
         System.out.println("Plate number cannot be empty.");
         return false;
      }
      try (Scanner reader = new Scanner(new File("RentalRecords.txt"))) {
         while (reader.hasNextLine()) {
            String[] record = parseRentalRecord(reader.nextLine());
            if (record != null && record[0].equalsIgnoreCase(plateNumber)
                  && record[7].equalsIgnoreCase("Active")) {
               System.out.println("Active rental found for this vehicle.");
               return true;
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("RentalRecords.txt not found.");
         return false;
      }

      System.out.println("Active rental not found for this plate number.");
      return false;
   }

   public boolean updateRentalRecord(String licenseNumber, String newStatus) {
      return updateRentalRecordStatus(licenseNumber, "Active", newStatus);
   }

   private boolean updateRentalRecordStatus(String licenseNumber, String expectedStatus,
         String newStatus) {
      File inputFile = new File("RentalRecords.txt");
      File tempFile = new File("TempRentals.txt");
      boolean updated = false;

      try (Scanner reader = new Scanner(inputFile);
            PrintWriter writer = new PrintWriter(tempFile)) {
         while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
               String[] parts = line.split("\\t+");
               String[] record = parseRentalRecord(line);
               if (!updated && record != null
                     && record[0].equalsIgnoreCase(licenseNumber.trim())
                     && record[7].equalsIgnoreCase(expectedStatus)) {
                  parts[parts.length - 1] = newStatus;
                  updated = true;
               }
               writer.println(String.join("\t", parts));
            }
         }
         writer.flush();
         if (writer.checkError()) {
            throw new IOException("Could not write rental record changes.");
         }
      } catch (IOException e) {
         System.out.println("Error updating rental records.");
         e.printStackTrace();
         tempFile.delete();
         return false;
      }

      if (updated) {
         try {
            Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
         } catch (IOException e) {
            System.out.println("Could not replace rental records file.");
            e.printStackTrace();
            tempFile.delete();
            return false;
         }
      } else {
         tempFile.delete();
         System.out.println("Active rental not found for this license number.");
         return false;
      }
   }

   public boolean updateVehicleStatus2(String licenseNumber, String newStatus) {
      File inputFile = new File("Vehicle.txt");
      File tempFile = new File("TempVehicle.txt");
      boolean updated = false;

      try (Scanner reader = new Scanner(inputFile);
            PrintWriter writer = new PrintWriter(tempFile)) {
         while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
               String[] fields = line.split("\\s+");
               if (fields[0].equalsIgnoreCase(licenseNumber.trim())) {
                  fields[fields.length - 1] = newStatus;
                  updated = true;
               }
               writer.println(String.join("\t", fields));
            }
         }
         writer.flush();
         if (writer.checkError()) {
            throw new IOException("Could not write vehicle status changes.");
         }
      } catch (IOException e) {
         System.out.println("Error updating vehicle status.");
         e.printStackTrace();
         tempFile.delete();
         return false;
      }

      if (updated) {
         try {
            Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
         } catch (IOException e) {
            System.out.println("Could not replace vehicle file.");
            e.printStackTrace();
            tempFile.delete();
            return false;
         }
      } else {
         tempFile.delete();
         System.out.println("Vehicle not found.");
         return false;
      }
   }

   public boolean updateVehicleMileage(String licenseNumber, int newMileage) {
      if (newMileage < 0) {
         System.out.println("Mileage must be non-negative.");
         return false;
      }
      int previousMileage = getVehicleMileage(licenseNumber);
      if (previousMileage < 0) return false;
      if (newMileage < previousMileage) {
         System.out.println("Mileage cannot decrease.");
         return false;
      }

      File inputFile = new File("Vehicle.txt");
      File tempFile = new File("TempVehicle.txt");
      boolean updated = false;

      try (Scanner reader = new Scanner(inputFile);
            PrintWriter writer = new PrintWriter(tempFile)) {
         while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
               String[] fields = line.split("\\s+");
               if (fields[0].equalsIgnoreCase(licenseNumber.trim())) {
                  if (fields.length <= 9) {
                     throw new IOException("Vehicle record is missing its mileage field.");
                  }
                  fields[9] = String.valueOf(newMileage);
                  updated = true;
               }
               writer.println(String.join("\t", fields));
            }
         }
         writer.flush();
         if (writer.checkError()) {
            throw new IOException("Could not write vehicle mileage changes.");
         }
      } catch (IOException e) {
         System.out.println("Error updating vehicle mileage: " + e.getMessage());
         e.printStackTrace();
         tempFile.delete();
         return false;
      }

      if (updated) {
         try {
            Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
         } catch (IOException e) {
            System.out.println("Could not replace vehicle file.");
            e.printStackTrace();
            tempFile.delete();
            return false;
         }
      } else {
         tempFile.delete();
         System.out.println("Vehicle not found.");
         return false;
      }
   }

   public boolean generateReceipt(String license, LocalDate returnedDate) {
      try (Scanner reader = new Scanner(new File("RentalRecords.txt"))) {
         while (reader.hasNextLine()) {
            String[] record = parseRentalRecord(reader.nextLine());
            if (record != null && record[0].equalsIgnoreCase(license)
                  && record[7].equalsIgnoreCase("Active")) {
               LocalDate borrowedDate = LocalDate.parse(record[4]);
               LocalDate expectedReturn = LocalDate.parse(record[5]);
               LocalDate actualReturn = returnedDate == null ? LocalDate.now() : returnedDate;

               long rentalDays = Math.max(1L, ChronoUnit.DAYS.between(borrowedDate, expectedReturn));
               int ratePerDay = getRateFromVehicle(license);
               double depositPaid = Double.parseDouble(record[6]);
               if (ratePerDay <= 0 || !Double.isFinite(depositPaid) || depositPaid < 0) {
                  System.out.println("Rental or vehicle record contains an invalid amount.");
                  return false;
               }
               double rentalCost = rentalDays * ratePerDay;
               long daysLate = ChronoUnit.DAYS.between(expectedReturn, actualReturn);
               double lateFee = daysLate > 0 ? daysLate * 2500.0 : 0.0;
               printReceipt(license, borrowedDate, expectedReturn, actualReturn, rentalDays,
                     ratePerDay, depositPaid, daysLate, lateFee, rentalCost + lateFee);
               return true;
            }
         }
         System.out.println("Rental record not found for receipt.");
      } catch (FileNotFoundException e) {
         System.out.println("RentalRecords.txt not found.");
         return false;
      } catch (DateTimeParseException | NumberFormatException e) {
         System.out.println("Rental record contains an invalid date or deposit amount.");
         return false;
      }
      return false;
   }

   public void printReceipt(String license, LocalDate borrowedDate, LocalDate expectedReturn, LocalDate returnedDate, long rentalDays, int ratePerDay, double deposit, long daysLate, double lateFee, double finalCost) {
      System.out.println("\n=========== RECEIPT ===========");
      System.out.println("License Plate: " + license);
      System.out.println("Date Borrowed: " + borrowedDate);
      System.out.println("Expected Return: " + expectedReturn);
      System.out.println("Actual Return: " + returnedDate);
      System.out.println("--------------------------------");
      System.out.println("Rental Days: " + rentalDays);
      System.out.println("Rate per Day: $" + ratePerDay);
      System.out.println("Rental Cost: $" + rentalDays * ratePerDay);
      System.out.println("Deposit Paid: $" + deposit);
      System.out.println("Late Days: " + (daysLate > 0L ? daysLate : 0L));
      System.out.println("Late Fee: $" + lateFee);
      System.out.println("--------------------------------");
      System.out.println("Final Cost: $" + finalCost);
      System.out.println("================================\n");
   }

   public int getRateFromVehicle(String licenseNumber) {
      try (Scanner reader = new Scanner(new File("Vehicle.txt"))) {
         while (reader.hasNextLine()) {
            Rental vehicle = parseVehicleLine(reader.nextLine());
            if (vehicle != null && vehicle.licenseNum.equalsIgnoreCase(licenseNumber.trim())) {
               return vehicle.ratesPerday;
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("Vehicle.txt not found.");
      }

      System.out.println("Vehicle not found when fetching rate.");
      return 0;
   }
}