package unisync;

import java.util.Scanner;

public class ClubMenu {
    public static void run(Scanner scanner, AppData data) {
        
        int choice;
        do {
            
            System.out.println("MANAGE CLUB");
            System.out.println("-----------------");
            System.out.println();
            System.out.println("1. Create a club.");
            System.out.println("2. List all clubs.");
            System.out.println("3. Remove a club.");
            System.err.println("4. Add a member to a club.");
            System.out.println("5. Remove a member from a club.");
            System.out.println("6. List members of the club.");
            System.out.println("7. List clubs of a mamber");
            System.out.println("0. Back to main menu.");
            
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

                case 5: // remove a member from a club
                    String clubIdToRemoveFrom = InputHelper.readString(scanner, "Enter club ID: ");
                    Club clubToRemoveFrom = data.getClubs().stream()
                            .filter(c -> c.getClubId().equals(clubIdToRemoveFrom))
                            .findFirst()
                            .orElse(null);
                    if (clubToRemoveFrom == null) {
                        System.out.println("Error: Club ID not found.");
                        break;
                    }
                    String memberIdToRemove = InputHelper.readString(scanner, "Enter member ID: ");
                    Member memberToRemove = data.getMembers().stream()
                            .filter(m -> m.getMemberId().equals(memberIdToRemove))
                            .findFirst()
                            .orElse(null);
                    if (memberToRemove == null) {
                        System.out.println("Error: Member ID not found.");
                        break;
                    }
                    memberToRemove.leaveClub(clubToRemoveFrom);
                    System.out.println("Member removed from club successfully.");
                    break;

                case 6: // list members of a club
                    String clubIdToList = InputHelper.readString(scanner, "Enter club ID: ");

                    Club  clubToList = data.getClubs().stream()
                            .filter(c -> c.getClubId().equals(clubIdToList))
                            .findFirst()
                            .orElse(null);

                    if (clubToList == null) {
                        System.out.println("Error: Club ID not found.");
                    }else{
                        if (clubToList.getMembers().isEmpty()) {
                            System.out.println("This club doesn't have any members.");
                        } else {
                            for (Member m : clubToList.getMembers()) {
                                System.out.printf("%s   |  %s   |   %s%n", m.getMemberId(), m.getName(), m.getEmail());  
                            }
                        }
                    }   

                    break;
                case 7: // list clubs of a member
                    String memberIdToList = InputHelper.readString(scanner, "Enter member ID: ");
                    Member memberToList = data.getMembers().stream()
                            .filter(m -> m.getMemberId().equals(memberIdToList))
                            .findFirst()
                            .orElse(null);
                    if (memberToList == null) {
                        System.out.println("Error: Member ID not found.");
                        break;
                    }
                    if (memberToList.getClubs().isEmpty()) {
                        System.out.println("This member doesn't belong to any clubs.");
                    } else {
                        for (Club c : memberToList.getClubs()) {
                            System.out.printf("%s's clubs.%n", memberToList.getName());
                            System.out.printf("%s   |  %s   |   %s%n", c.getClubId(), c.getName(), c.getDescription());  
                        }
                    }
                    break;

                case 0: // exit
                    System.out.println("Exiting Club Menu.");
                    break;
            
                default:
                    System.out.println("Invalid option, try again.");
            }
        } while (choice != 0);
    }

}
