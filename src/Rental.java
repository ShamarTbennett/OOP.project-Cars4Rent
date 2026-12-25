import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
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
                System.out.println("\n===== MENU =====");
                System.out.println("1. Rent a Vehicle");
                System.out.println("2. Return to Main Menu");
                System.out.print("Choose an option: ");

                try {
                    int choice = Integer.parseInt(scan.nextLine().trim());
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
    public void updateVehicleStatus(String licenseNumber, String newStatus) {
        File inputFile = new File("Vehicle.txt");
        File tempFile = new File("TempVehicle.txt");
        boolean updated = false;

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
                    updated = true;
                    System.out.println("Vehicle status updated successfully.");
                }

                // Rebuild the line
                String updatedLine = String.join(" ", p);
                writer.println(updatedLine);
            }

        } catch (FileNotFoundException e) {
            System.out.println("Error updating vehicle status.");
            e.printStackTrace();
            return;
        }

        if (updated) {
            try {
                Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.out.println("Could not replace vehicle file.");
                e.printStackTrace();
            }
        } else {
            tempFile.delete();
            System.out.println("Vehicle not found.");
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

 public void getRentalInformation(Scanner scan) {
      LocalDate dateRented = LocalDate.now();
      LocalDate returnDate = null;
      double depositPaid = (double)0.0F;

      while(true) {
         System.out.println();
         System.out.println("Enter the plate number: ");
         String plate = scan.nextLine().trim();
         if (plate.isEmpty()) {
            System.out.println("Plate number cannot be empty.");
         } else {
            if (this.validatePlateAvailable(plate)) {
               while(true) {
                  System.out.print("Enter your full name: ");
                  String name = scan.nextLine().trim();
                  if (name.matches("[a-zA-Z ]+")) {
                     if (!this.canRentMoreVehicles(name)) {
                        System.out.println("Rental limit reached. Cannot proceed.");
                        return;
                     }

                     while(true) {
                        System.out.print("Enter your address: ");
                        String address = scan.nextLine().trim();
                        if (!address.isEmpty()) {
                           while(true) {
                              System.out.print("Enter your phone number: ");
                              String phoneNumber = scan.nextLine().trim();
                              if (phoneNumber.matches("\\d{7,12}")) {
                                 System.out.println("Date Rented: " + String.valueOf(dateRented));

                                 while(true) {
                                    try {
                                       System.out.print("Enter return date (YYYY-MM-DD): ");
                                       returnDate = LocalDate.parse(scan.nextLine());
                                       if (returnDate.isAfter(dateRented)) {
                                          break;
                                       }

                                       System.out.println("Return date must be after today.");
                                    } catch (DateTimeParseException var12) {
                                       System.out.println("Invalid date format. Use YYYY-MM-DD.");
                                    }
                                 }

                                 while(true) {
                                    try {
                                       System.out.print("Deposit amount: ");
                                       depositPaid = scan.nextDouble();
                                       if (!(depositPaid <= (double)0.0F)) {
                                          scan.nextLine();
                                          break;
                                       }

                                       System.out.println("Deposit must be greater than 0.");
                                    } catch (Exception var11) {
                                       System.out.println("Deposit must be a number.");
                                       scan.next();
                                    }
                                 }

                                 System.out.println("\nRental Information Captured Successfully.");
                                 this.saveRentalRecord(plate, name, address, phoneNumber, dateRented.toString(), returnDate.toString(), depositPaid);
                                 this.updateVehicleStatus(plate, "Rented");
                                 System.out.println("\nVehicle successfully rented.");
                                 return;
                              }

                              System.out.println("Phone number must contain 7–12 digits.");
                           }
                        }

                        System.out.println("Address cannot be empty.");
                     }
                  }

                  System.out.println("Name must contain only letters.");
               }
            }

            System.out.println("Please enter a valid and available plate number.\n");
         }
      }
   }

   private String[] parseRentalRecord(String line) {
      String[] fields = line.trim().split("\\t+");
      if (fields.length < 8) {
         return null;
      }

      int phoneIndex = fields.length - 5;
      if (phoneIndex < 3) {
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

      return new String[] {
         fields[0], name, address, fields[phoneIndex],
         fields[phoneIndex + 1], fields[phoneIndex + 2],
         fields[phoneIndex + 3], fields[phoneIndex + 4]
      };
   }

    public boolean canRentMoreVehicles(String customerName) {
      int rentalCount = 0;

      try {
         Scanner reader = new Scanner(new File("RentalRecords.txt"));
         try {
            while (reader.hasNextLine()) {
               String[] record = parseRentalRecord(reader.nextLine());
               if (record != null
                     && record[1].equalsIgnoreCase(customerName.trim())
                     && record[7].equalsIgnoreCase("Active")) {
                  rentalCount++;
               }
            }
         } finally {
            reader.close();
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
      boolean found = false;
      int totalRentals = 0;
      int activeRentals = 0;
      int returnedRentals = 0;

      try (Scanner reader = new Scanner(new File("RentalRecords.txt"))) {
         System.out.println("Plate\tName\t\tAddress\t\tPhone\t\tDate Rented\tReturn Date\tDeposit\tStatus");
         System.out.println("------------------------------------------------------------------------------------------------");

         while (reader.hasNextLine()) {
            String[] record = parseRentalRecord(reader.nextLine());
            if (record != null && record[1].toLowerCase().contains(customerName.trim().toLowerCase())) {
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
         System.out.print("Enter your license plate number (or type 'exit' to cancel): ");
         String license = input.nextLine().trim();
         if (license.equalsIgnoreCase("exit")) {
            System.out.println("Return process cancelled.");
            return;
         }

         if (this.validatePlateInRentals(license)) {
            System.out.println("Actual Return Date: " + String.valueOf(returnedDate));
            System.out.print("Enter current mileage: ");
            int currentMileage = input.nextInt();
            input.nextLine();
            this.generateReceipt(license, LocalDate.now());
            this.updateRentalRecord(license, "Returned");
            this.updateVehicleStatus2(license, "Available");
            this.updateVehicleMileage(license, currentMileage);
            System.out.println("Vehicle returned successfully!");
            return;
         }

         System.out.println("Invalid plate number. Please try again.");
      }
   }

   public boolean validatePlateInRentals(String plateNumber) {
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

   public void updateRentalRecord(String licenseNumber, String newStatus) {
      File inputFile = new File("RentalRecords.txt");
      File tempFile = new File("TempRentals.txt");
      boolean updated = false;

      try (Scanner reader = new Scanner(inputFile);
            PrintWriter writer = new PrintWriter(tempFile)) {
         while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
               String[] parts = line.split("\\t+");
               if (parts[0].equalsIgnoreCase(licenseNumber.trim())) {
                  parts[parts.length - 1] = newStatus;
                  updated = true;
               }
               writer.println(String.join("\t", parts));
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("Error updating rental records.");
         e.printStackTrace();
         return;
      }

      if (updated) {
         try {
            Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException e) {
            System.out.println("Could not replace rental records file.");
            e.printStackTrace();
         }
      } else {
         tempFile.delete();
         System.out.println("License number not found in rental records.");
      }
   }

   public void updateVehicleStatus2(String licenseNumber, String newStatus) {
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
      } catch (FileNotFoundException e) {
         System.out.println("Error updating vehicle status.");
         e.printStackTrace();
         return;
      }

      if (updated) {
         try {
            Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException e) {
            System.out.println("Could not replace vehicle file.");
            e.printStackTrace();
         }
      } else {
         tempFile.delete();
         System.out.println("Vehicle not found.");
      }
   }

   public void updateVehicleMileage(String licenseNumber, int newMileage) {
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
                     System.out.println("Vehicle record is missing its mileage field.");
                     return;
                  }
                  fields[9] = String.valueOf(newMileage);
                  updated = true;
               }
               writer.println(String.join("\t", fields));
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("Error updating vehicle mileage.");
         e.printStackTrace();
         return;
      }

      if (updated) {
         try {
            Files.move(tempFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException e) {
            System.out.println("Could not replace vehicle file.");
            e.printStackTrace();
         }
      } else {
         tempFile.delete();
         System.out.println("Vehicle not found.");
      }
   }

   public void generateReceipt(String license, LocalDate returnedDate) {
      try (Scanner reader = new Scanner(new File("RentalRecords.txt"))) {
         while (reader.hasNextLine()) {
            String[] record = parseRentalRecord(reader.nextLine());
            if (record != null && record[0].equalsIgnoreCase(license)) {
               LocalDate borrowedDate = LocalDate.parse(record[4]);
               LocalDate expectedReturn = LocalDate.parse(record[5]);
               LocalDate actualReturn = returnedDate == null ? LocalDate.now() : returnedDate;

               long rentalDays = Math.max(1L, ChronoUnit.DAYS.between(borrowedDate, expectedReturn));
               int ratePerDay = getRateFromVehicle(license);
               double rentalCost = rentalDays * ratePerDay;
               long daysLate = ChronoUnit.DAYS.between(expectedReturn, actualReturn);
               double lateFee = daysLate > 0 ? daysLate * 2500.0 : 0.0;
               printReceipt(license, borrowedDate, expectedReturn, actualReturn, rentalDays,
                     ratePerDay, rentalCost, daysLate, lateFee, rentalCost + lateFee);
               return;
            }
         }
         System.out.println("Rental record not found for receipt.");
      } catch (FileNotFoundException e) {
         System.out.println("RentalRecords.txt not found.");
      } catch (DateTimeParseException e) {
         System.out.println("Rental record contains an invalid date.");
      }
   }

   public void printReceipt(String license, LocalDate borrowedDate, LocalDate expectedReturn, LocalDate returnedDate, long rentalDays, int ratePerDay, double deposit, long daysLate, double lateFee, double finalCost) {
      System.out.println("\n=========== RECEIPT ===========");
      System.out.println("License Plate: " + license);
      PrintStream var10000 = System.out;
      String var10001 = String.valueOf(borrowedDate);
      var10000.println("Date Borrowed: " + var10001);
      var10000 = System.out;
      var10001 = String.valueOf(expectedReturn);
      var10000.println("Expected Return: " + var10001);
      var10000 = System.out;
      var10001 = String.valueOf(returnedDate);
      var10000.println("Actual Return: " + var10001);
      System.out.println("--------------------------------");
      System.out.println("Rental Days: " + rentalDays);
      System.out.println("Rate per Day: $" + ratePerDay);
      System.out.println("Deposit: $" + deposit);
      System.out.println("Late Days: " + (daysLate > 0L ? daysLate : 0L));
      System.out.println("Late Fee: $" + lateFee);
      System.out.println("--------------------------------");
      System.out.println("Final Cost: $" + finalCost);
      System.out.println("================================\n");
   }

   public int getRateFromVehicle(String licenseNumber) {
      try (Scanner reader = new Scanner(new File("Vehicle.txt"))) {
         while (reader.hasNextLine()) {
            String line = reader.nextLine().trim();
            if (!line.isEmpty()) {
               String[] fields = line.split("\\s+");
               if (fields.length > 11 && fields[0].equalsIgnoreCase(licenseNumber.trim())) {
                  return Integer.parseInt(fields[11]);
               }
            }
         }
      } catch (FileNotFoundException e) {
         System.out.println("Vehicle.txt not found.");
      } catch (NumberFormatException e) {
         System.out.println("Error reading vehicle file for rate.");
         e.printStackTrace();
      }

      System.out.println("Vehicle not found when fetching rate.");
      return 0;
   }
}