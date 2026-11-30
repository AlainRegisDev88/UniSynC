package unisync;

import java.util.Scanner;

public class VenueMenu {
    public static void run(Scanner scanner, AppData data) throws VenueBookingException{
        do {
            System.out.println();
            System.out.println("Venue Management Menu:");
            System.out.println("1. Create Venue");
            System.out.println("2. List Venues");
            System.out.println("3. Register a member");
            System.out.println("4. Show event budget");
            System.out.println("5. Back to Main Menu");

            int choice = InputHelper.readChoice(scanner, "Choose an option: ", 1, 5);

            switch (choice) {
                case 1:
                    String venueName = InputHelper.readString(scanner, "Enter the Venue name: ");
                    String venueId = InputHelper.readString(scanner, "Enter the venue ID: ");
                    int venueCapacity = InputHelper.readInt(scanner, "Enter the venue capacity: ");

                    try {
                        Venue venue = new Venue(venueId, venueName, venueCapacity);

                        // look if the id exist in the list

                        Venue venueInTheList = data.getVenues().stream()
                                .filter(c -> c.getVenueId().equals(venue.getVenueId()))
                                .findFirst()
                                .orElse(null);

                        if (venueInTheList != null) {
                            throw new VenueBookingException("The venue with this ID already exist!");
                        } else {
                            data.getVenues().add(venue);
                            System.out.println("Venue created successfully.");
                        }

                    } catch (VenueBookingException e) {
                        System.out.println(e); // fix this narrow it down
                    }

                    break;
                case 2:
                    // list venues
                    break;
                case 3:
                    return; // Exit the venue menu
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (true);
    }

}
