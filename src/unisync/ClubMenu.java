package unisync;

import java.util.Scanner;

public class ClubMenu {
    public static void run(Scanner scanner, AppData data) {
        int choice;
        do {
            // print the numbered options here
            choice = InputHelper.readChoice(scanner, "Choose: ", 0, 7);
            switch (choice) {
                case 1: // add club
                    String id = InputHelper.readString(scanner, "Enter club ID: ");
                    String name = InputHelper.readString(scanner, "Enter club name: ");
                    String description = InputHelper.readString(scanner, "Enter club description: ");
                    try {
                        Club newClub = new Club(id, name, description);
                        if (data.getClubs().stream().anyMatch(c -> c.getClubId().equals(id))) {
                            System.out.println("Error: Club ID already exists.");
                            break;
                        }
                        data.getClubs().add(newClub);
                        System.out.println("Club added successfully.");

                    } catch (IllegalArgumentException e) {
                        System.out.println("Error adding club: " + e.getMessage());
                    }

                    break;
                case 2:
                    // list clubs
                    if (data.getClubs().isEmpty()) {
                        System.out.println("Nothing to show yet.");
                    } else {
                        System.out.println("List of Clubs:");
                        for (Club club : data.getClubs()) {
                            System.out.println(club);
                        }
                    }
                    break;

                case 3:
                    // remove club
                    String removeId = InputHelper.readString(scanner, "Enter club ID to remove: ");
                    Club clubToRemove = data.getClubs().stream()
                            .filter(c -> c.getClubId().equals(removeId))
                            .findFirst()
                            .orElse(null);
                    if (clubToRemove != null) {
                        data.getClubs().remove(clubToRemove);
                        System.out.println("Club removed successfully.");
                    } else {
                        System.out.println("Error: Club ID not found.");
                    }

                    break;
                case 4: // add a member to a club
                    String clubId = InputHelper.readString(scanner, "Enter club ID: ");
                    Club club = data.getClubs().stream()
                            .filter(c -> c.getClubId().equals(clubId))
                            .findFirst()
                            .orElse(null);
                    if (club == null) {
                        System.out.println("Error: Club ID not found.");
                        break;
                    }
                    String memberId = InputHelper.readString(scanner, "Enter member ID: ");
                    Member member = data.getMembers().stream()
                            .filter(m -> m.getMemberId().equals(memberId))
                            .findFirst()
                            .orElse(null);
                    if (member == null) {
                        System.out.println("Error: Member ID not found.");
                        break;
                    }
                    member.joinClub(club);
                    System.out.println("Member added to club successfully.");
                    break;
                // one case per option
                case 0:
                    break;
                default:
                    System.out.println("Invalid option, try again.");
            }
        } while (choice != 0);
    }

}
