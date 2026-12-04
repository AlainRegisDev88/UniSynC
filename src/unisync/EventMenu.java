package unisync;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class EventMenu {

    public static void run(Scanner scanner, AppData data) {
        int choice;
        do {
            System.out.println("\nEVENT MENU");
            System.out.println("1. Create event");
            System.out.println("2. List events");
            System.out.println("3. Register a member");
            System.out.println("4. Show event cost");
            System.out.println("0. Back");

            choice = InputHelper.readChoice(scanner, "Choose an option: ", 0, 4);
            switch (choice) {
                case 1:
                    createEvent(scanner, data);
                    break;
                case 2:
                    listEvents(data);
                    break;
                case 3:
                    registerMember(scanner, data);
                    break;
                case 4:
                    showEventCost(scanner, data);
                    break;
                case 0:
                    System.out.println("Returning to the main menu.");
                    break;
                default:
                    System.out.println("Invalid option, try again.");
                    break;
            }
        } while (choice != 0);
    }

    private static void createEvent(Scanner scanner, AppData data) {
        if (data.getClubs().isEmpty() || data.getVenues().isEmpty()) {
            System.out.println("You need at least one club and one venue before creating an event.");
            return;
        }

        System.out.println("Event type: 1. Workshop  2. Fundraiser  3. Competition");
        int type = InputHelper.readChoice(scanner, "Choose a type: ", 1, 3);

        String id = InputHelper.readString(scanner, "Enter event ID: ");
        for (Event e : data.getEvents()) {
            if (e.getEventId().equals(id)) {
                System.out.println("An event with that ID already exists.");
                return;
            }
        }
        String name = InputHelper.readString(scanner, "Enter event name: ");
        LocalDate date = InputHelper.readDate(scanner, "Enter date (YYYY-MM-DD): ");
        int capacity = InputHelper.readInt(scanner, "Enter capacity: ");

        Club club = chooseClub(scanner, data);
        Venue venue = chooseVenue(scanner, data);

        double amount = InputHelper.readDouble(scanner, "Enter budget amount (GHS): ");
        Budget budget;
        try {
            budget = new Budget(amount);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        Event event;
        try {
            if (type == 1) {
                String facilitator = InputHelper.readString(scanner, "Facilitator name: ");
                double fee = InputHelper.readDouble(scanner, "Facilitator fee (GHS): ");
                double materials = InputHelper.readDouble(scanner, "Material cost per person (GHS): ");
                event = new Workshop(id, name, date, capacity, club, venue, budget,
                        facilitator, fee, materials);
            } else if (type == 2) {
                double target = InputHelper.readDouble(scanner, "Target amount (GHS): ");
                double raised = InputHelper.readDouble(scanner, "Amount raised so far (GHS): ");
                double setup = InputHelper.readDouble(scanner, "Setup cost (GHS): ");
                double publicity = InputHelper.readDouble(scanner, "Publicity cost (GHS): ");
                event = new Fundraiser(id, name, date, capacity, club, venue, budget,
                        target, raised, setup, publicity);
            } else {
                double prize = InputHelper.readDouble(scanner, "Prize amount (GHS): ");
                int judges = InputHelper.readInt(scanner, "Number of judges: ");
                double feePerJudge = InputHelper.readDouble(scanner, "Fee per judge (GHS): ");
                event = new Competition(id, name, date, capacity, club, venue, budget,
                        prize, judges, feePerJudge);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        try {
            venue.bookVenue(date, event);
            data.getEvents().add(event);
            club.addEvent(event);
            System.out.println("Event created and " + venue.getName() + " booked for " + date + ".");
        } catch (VenueBookingException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    private static void listEvents(AppData data) {
        List<Event> events = data.getEvents();
        if (events.isEmpty()) {
            System.out.println("Nothing to show yet.");
            return;
        }
        System.out.println();
        for (Event e : events) {
            System.out.println(e.getEventId() + " | " + e.getName()
                    + " | " + e.getClass().getSimpleName()
                    + " | " + e.getDate()
                    + " | " + e.getVenue().getName()
                    + " | " + e.getRegisteredCount() + " of " + e.getCapacity() + " registered");
        }
    }

    private static void registerMember(Scanner scanner, AppData data) {
        Event event = chooseEvent(scanner, data);
        if (event == null) {
            return;
        }

        List<Member> members = event.getOrganizingClub().getMembers();
        if (members.isEmpty()) {
            System.out.println("Nothing to show yet.");
            return;
        }
        System.out.println("Choose a member from " + event.getOrganizingClub().getName() + ":");
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            System.out.println((i + 1) + ". " + m.getMemberId() + " | " + m.getName());
        }
        int choice = InputHelper.readChoice(scanner, "Member number: ", 1, members.size());
        Member member = members.get(choice - 1);

        if (member.registerForEvent(event)) {
            System.out.println(member.getName() + " registered. "
                    + event.getRegisteredCount() + " of " + event.getCapacity() + " places taken.");
        } else {
            System.out.println("Refused: the event is full or the member is already registered.");
        }
    }

    private static void showEventCost(Scanner scanner, AppData data) {
        // Declared as Event, so the subclass's calculateCost() is chosen at runtime (polymorphism).
        Event event = chooseEvent(scanner, data);
        if (event == null) {
            return;
        }
        double cost = event.calculateCost();
        System.out.println(event.getName() + " (" + event.getClass().getSimpleName() + ") costs GHS "
                + String.format("%.2f", cost));
    }

    private static Event chooseEvent(Scanner scanner, AppData data) {
        List<Event> events = data.getEvents();
        if (events.isEmpty()) {
            System.out.println("Nothing to show yet.");
            return null;
        }
        System.out.println("Choose an event:");
        for (int i = 0; i < events.size(); i++) {
            Event e = events.get(i);
            System.out.println((i + 1) + ". " + e.getEventId() + " | " + e.getName() + " | " + e.getDate());
        }
        int choice = InputHelper.readChoice(scanner, "Event number: ", 1, events.size());
        return events.get(choice - 1);
    }

    private static Club chooseClub(Scanner scanner, AppData data) {
        List<Club> clubs = data.getClubs();
        System.out.println("Choose the organizing club:");
        for (int i = 0; i < clubs.size(); i++) {
            System.out.println((i + 1) + ". " + clubs.get(i).getClubId() + " | " + clubs.get(i).getName());
        }
        int choice = InputHelper.readChoice(scanner, "Club number: ", 1, clubs.size());
        return clubs.get(choice - 1);
    }

    private static Venue chooseVenue(Scanner scanner, AppData data) {
        List<Venue> venues = data.getVenues();
        System.out.println("Choose a venue:");
        for (int i = 0; i < venues.size(); i++) {
            Venue v = venues.get(i);
            System.out.println((i + 1) + ". " + v.getVenueId() + " | " + v.getName()
                    + " (capacity " + v.getCapacity() + ")");
        }
        int choice = InputHelper.readChoice(scanner, "Venue number: ", 1, venues.size());
        return venues.get(choice - 1);
    }
}
