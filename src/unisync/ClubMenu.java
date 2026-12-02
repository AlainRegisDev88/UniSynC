package unisync;

import java.util.Scanner;

public class ClubMenu {
    public static void run(Scanner scanner, AppData data) {
        int choice;
        do {
            System.out.println("\nCLUB AND MEMBER MENU");
            System.out.println("1. Create club");
            System.out.println("2. List clubs");
            System.out.println("3. Create member");
            System.out.println("4. List members");
            System.out.println("5. Add a member to a club");
            System.out.println("6. Remove a member from a club");
            System.out.println("7. View a club (members and events)");
            System.out.println("0. Back");

            choice = InputHelper.readChoice(scanner, "Choose an option: ", 0, 7);
            switch (choice) {
                case 1:
                    createClub(scanner, data);
                    break;
                case 2:
                    listClubs(data);
                    break;
                case 3:
                    createMember(scanner, data);
                    break;
                case 4:
                    listMembers(data);
                    break;
                case 5:
                    addMemberToClub(scanner, data);
                    break;
                case 6:
                    removeMemberFromClub(scanner, data);
                    break;
                case 7:
                    viewClub(scanner, data);
                    break;
                case 0:
                    System.out.println("Returning to the main menu.");
                    break;
                default:
                    // InputHelper.readChoice keeps the choice within 0–7.
                    break;
            }
        } while (choice != 0);
    }

    private static void createClub(Scanner scanner, AppData data) {
        String id = InputHelper.readString(scanner, "Enter club ID: ");
        if (data.getClubs().stream().anyMatch(club -> club.getClubId().equals(id))) {
            System.out.println("A club with that ID already exists.");
            return;
        }

        String name = InputHelper.readString(scanner, "Enter club name: ");
        String description = InputHelper.readString(scanner, "Enter club description: ");
        try {
            data.getClubs().add(new Club(id, name, description));
            System.out.println("Club created successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void listClubs(AppData data) {
        if (data.getClubs().isEmpty()) {
            System.out.println("There are no clubs yet.");
            return;
        }
        for (Club club : data.getClubs()) {
            System.out.printf("%s | %s | %s%n", club.getClubId(), club.getName(), club.getDescription());
        }
    }

    private static void createMember(Scanner scanner, AppData data) {
        String id = InputHelper.readString(scanner, "Enter member ID: ");
        if (data.getMembers().stream().anyMatch(member -> member.getMemberId().equals(id))) {
            System.out.println("A member with that ID already exists.");
            return;
        }

        String name = InputHelper.readString(scanner, "Enter member name: ");
        String email = InputHelper.readString(scanner, "Enter member email: ");
        String role = InputHelper.readString(scanner, "Enter member role: ");
        try {
            data.getMembers().add(new Member(id, name, email, role));
            System.out.println("Member created successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void listMembers(AppData data) {
        if (data.getMembers().isEmpty()) {
            System.out.println("There are no members yet.");
            return;
        }
        for (Member member : data.getMembers()) {
            System.out.printf("%s | %s | %s | %s%n", member.getMemberId(), member.getName(),
                    member.getEmail(), member.getMemberRole());
        }
    }

    private static void addMemberToClub(Scanner scanner, AppData data) {
        if (data.getClubs().isEmpty() || data.getMembers().isEmpty()) {
            System.out.println("Create at least one club and one member first.");
            return;
        }
        listClubs(data);
        String clubId = InputHelper.readString(scanner, "Enter the club ID: ");
        Club club = data.getClubs().stream()
                .filter(item -> item.getClubId().equals(clubId))
                .findFirst().orElse(null);
        if (club == null) {
            System.out.println("Club not found.");
            return;
        }

        listMembers(data);
        String memberId = InputHelper.readString(scanner, "Enter the member ID: ");
        Member member = data.getMembers().stream()
                .filter(item -> item.getMemberId().equals(memberId))
                .findFirst().orElse(null);
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        if (club.getMembers().contains(member)) {
            System.out.println("Already a member.");
            return;
        }

        club.addMember(member);
        System.out.println("Member added to the club.");
    }

    private static void removeMemberFromClub(Scanner scanner, AppData data) {
        if (data.getClubs().isEmpty() || data.getMembers().isEmpty()) {
            System.out.println("There are no clubs or members to choose from.");
            return;
        }
        listClubs(data);
        String clubId = InputHelper.readString(scanner, "Enter the club ID: ");
        Club club = data.getClubs().stream()
                .filter(item -> item.getClubId().equals(clubId))
                .findFirst().orElse(null);
        if (club == null) {
            System.out.println("Club not found.");
            return;
        }

        if (club.getMembers().isEmpty()) {
            System.out.println("This club has no members.");
            return;
        }
        for (Member m : club.getMembers()) {
            System.out.println(m.getMemberId() + " | " + m.getName());
        }
        String memberId = InputHelper.readString(scanner, "Enter the member ID: ");
        Member member = club.getMembers().stream()
                .filter(item -> item.getMemberId().equals(memberId))
                .findFirst().orElse(null);
        if (member == null) {
            System.out.println("That member is not in this club.");
            return;
        }

        if (club.removeMember(member)) {
            System.out.println("Member removed from the club.");
        } else {
            System.out.println("That member was not in the club.");
        }
    }

    private static void viewClub(Scanner scanner, AppData data) {
        if (data.getClubs().isEmpty()) {
            System.out.println("There are no clubs to view.");
            return;
        }
        listClubs(data);
        String clubId = InputHelper.readString(scanner, "Enter the club ID: ");
        Club club = data.getClubs().stream()
                .filter(item -> item.getClubId().equals(clubId))
                .findFirst().orElse(null);
        if (club == null) {
            System.out.println("Club not found.");
            return;
        }

        System.out.printf("%s — %s%n", club.getName(), club.getDescription());
        System.out.println("Members:");
        if (club.getMembers().isEmpty()) {
            System.out.println("  No members yet.");
        } else {
            for (Member member : club.getMembers()) {
                System.out.printf("  %s | %s | %s%n", member.getMemberId(), member.getName(), member.getEmail());
            }
        }

        System.out.println("Events:");
        if (club.getEvents().isEmpty()) {
            System.out.println("  No events yet.");
        } else {
            for (Event event : club.getEvents()) {
                System.out.printf("  %s | %s | %s%n", event.getEventId(), event.getName(), event.getDate());
            }
        }
    }
}
