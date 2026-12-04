package unisync;

import java.util.Scanner;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class VenueMenu {
    public static void run(Scanner scanner, AppData data) {

        int choice;
        do {
            System.out.println();
            System.out.println("Venue Management Menu:");
            System.out.println("1. Create venue");
            System.out.println("2. List venues");
            System.out.println("3. Check availability");
            System.out.println("4. Cancel a booking");
            System.out.println("5. View a venue's bookings");
            System.out.println("0. Back");

            choice = InputHelper.readChoice(scanner, "Choose an option: ", 0, 5);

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
                            System.out.println("The venue with this ID already exist!");
                        } else {
                            data.getVenues().add(venue);
                            System.out.println("Venue created successfully.");
                        }

                    } catch (IllegalArgumentException e) {
                                System.out.println("Error: " + e.getMessage());
                    }

                    break;
                case 2:
                    if(data.getVenues().isEmpty()){
                            System.out.println("Nothing to show yet.");
                    } else {
                        System.out.println("\nList of Venues:");
                        for ( Venue v : data.getVenues()) {
                            System.out.println("Venue ID " + v.getVenueId());
                            System.out.println("Venue Name: " + v.getName());
                            System.out.println("Capacity: " + v.getCapacity());
                            System.out.println("--------------------");
                        }
                    }
                    break;


                case 3:
                    Venue selectedVenue = pickVenue(scanner, data);

                    if (selectedVenue == null) {
                        break;

                    }

                    LocalDate checkDate = InputHelper.readDate(scanner, "Enter the date to check (YYYY-MM-DD): ");
                    if (selectedVenue.isAvailable(checkDate)) {
                        System.out.println("Available");
                    } else {
                        System.out.println("Already booked");
                    }
                    break;

                case 4:
                    Venue venueToCancel = pickVenue(scanner, data);

                    if (venueToCancel == null) {
                        break;
                    }

                    LocalDate cancelDate = InputHelper.readDate(scanner, "Enter the booking date (YYYY-MM-DD): ");

                    try {
                        venueToCancel.cancelBooking(cancelDate);
                        System.out.println("Booking cancelled successfully.");
                    } catch (VenueBookingException e) {
                        System.out.println("Error: " + e.getMessage());
                    }

                    break;

                case 5:
                    Venue venueToView = pickVenue(scanner, data);

                    if (venueToView == null) {
                        break;
                    }

                    if (venueToView.getBookings().isEmpty()) {
                        System.out.println("No bookings yet.");
                    } else {
                        System.out.println("\nVenue Bookings:");

                        for (Map.Entry<LocalDate, Event>  booking : venueToView.getBookings().entrySet()) {
                            System.out.println("Date: " + booking.getKey());
                            System.out.println("Event: " + booking.getValue().getName());
                            System.out.println("---------------------");
                        }

                    }
                    break;


                case 0:
                    System.out.println("Returning to the main menu.");
                    break;

                default:
                    System.out.println("Invalid option, try again.");
            }

        } while (choice != 0);
    }

    private static Venue pickVenue(Scanner scanner, AppData data) {
        List<Venue> venues = data.getVenues();
        if (venues.isEmpty()) {
            System.out.println("Nothing to show yet.");
            return null;
        }

        System.out.println("Choose a venue:");
        for (int i = 0; i < venues.size(); i++) {
            Venue v = venues.get(i);
            System.out.println((i + 1) + ". " + v.getVenueId() + " | " + v.getName());
        }
        int choice = InputHelper.readChoice(scanner, "Venue number: ", 1, venues.size());
        return venues.get(choice - 1);
    }

}
