# UniSynC

A Java application for managing university clubs, members, venues, events and event budgets, with both a command-line interface and a Swing GUI.

CS213 Object-Oriented Programming · Dr Daniel Addo · Group 5 · Ashesi University

## The problem

Student clubs plan events with scattered spreadsheets and messages. Venues get double-booked, events go over budget, and nobody has an accurate list of who belongs to which club. UniSynC keeps all of this in one place and enforces the rules automatically.

## Features

- **Clubs and members:** create clubs and members, add and remove members, and see the clubs of each member.
- **Venues:** create venues, check availability by date, and cancel bookings. A venue can only be booked once per date.
- **Events:** three event types (Workshop, Fundraiser, Competition), each with its own cost formula. Members register up to the event's capacity.
- **Budgets:** each event has a budget. Record expenses and see the total spent, the remaining funds and whether the event is over budget.
- **Two interfaces:** a menu-driven CLI and a Swing GUI with a dashboard.
- **Demo journey:** a 7-step scripted walkthrough of the main features.

## Team

| Member | Responsibilities |
|---|---|
| Regis Alain Udahemuka | AppData, InputHelper, Main, Event fixes, EventMenu, SQLite database (Database, DataStore); GUI: DashboardPanel, EventPanel, MemberPanel, BudgetPanel |
| Kevin Nii Okpoti Charway | Venue, VenueBookingException, VenueMenu; GUI: Mainframe, ClubPanel, VenuePanel, navigation and integration |
| Kwamena Andoh Acquah | Club, Member, ClubMenu |
| Kwabena Sasu Boamah | Budget, BudgetMenu, DemoJourney |

Everyone took part in the design and implementation; the table shows who led each part.

## How to run

Requires Java 16 or later. The SQLite driver is included in `lib/`, so there is nothing to install.

Run from the project folder (on Mac or Linux, use `bin:lib/*` instead of `bin;lib/*`):

```bash
javac -cp "lib/*" -d bin src/unisync/*.java
java -cp "bin;lib/*" unisync.Main      # command-line version
java -cp "bin;lib/*" unisync.GuiMain   # GUI version
```

In VS Code, open `Main.java` or `GuiMain.java` and click **Run**. For a quick tour, choose **5. Run Demo Journey** from the main menu.

On Java 24 or later, a warning about a "restricted method" appears when the database starts. It is harmless; add `--enable-native-access=ALL-UNNAMED` after `java` to hide it.

Sample data to try the program, with the expected results: [docs/sample_data.md](docs/sample_data.md)

## Saving data

All data is saved in an SQLite database, `unisync.db`, created in the project folder. Both versions share the same file.

- **Loading:** everything is loaded when the program starts.
- **Saving:** everything is saved when you leave with **0. Exit** (command line), or with the **Exit** button or the window's close button (GUI). Closing the terminal without choosing 0 does not save.
- **Safe saves:** a save deletes the old rows and inserts the current data in one transaction. If anything fails, the transaction is rolled back and the previous data is kept.
- **Load errors:** if the file cannot be loaded, the program starts empty and does not save on exit, so the file is never overwritten.

`unisync.db` is not committed to Git, so each person has their own data.

## Project structure

```
src/unisync/
├── Models:     Club, Member, Event (abstract), Workshop, Fundraiser,
│               Competition, Venue, Budget, VenueBookingException
├── Shared:     AppData (holds all data), InputHelper (safe input)
├── Database:   Database (connection and tables), DataStore (save and load)
├── CLI:        Main, ClubMenu, VenueMenu, EventMenu, BudgetMenu, DemoJourney
└── GUI:        GuiMain, Mainframe, DashboardPanel, ClubPanel, MemberPanel,
                VenuePanel, EventPanel, BudgetPanel
```

## Object-oriented design

- **Encapsulation:** all fields are private. Constructors and setters validate their input and throw `IllegalArgumentException` on invalid values, so an object can never be in an invalid state.
- **Inheritance:** `Event` is an abstract class extended by `Workshop`, `Fundraiser` and `Competition`. Common fields live in `Event`, and type-specific fields live in each subclass.
- **Polymorphism:** `calculateCost()` is declared abstract in `Event`, and each subclass has its own formula:
  - Workshop: facilitator fee + material cost per person × registered members
  - Fundraiser: setup cost + publicity cost
  - Competition: prize amount + number of judges × fee per judge
- **Abstraction:** there is no "plain" event, so `Event` cannot be instantiated.
- **Associations:** a club and its members reference each other. Each event references its organising club, venue and budget.
- **Exceptions:** a custom checked `VenueBookingException` for booking conflicts, and `IllegalArgumentException` for invalid input.
- **Collections:** `ArrayList` for clubs, members, events and registrations. `HashMap<LocalDate, Event>` for venue bookings and `HashMap<String, Double>` for budget expenses.

## Design decisions

- **Checked exception for booking conflicts:** a double booking is an expected situation that the caller must handle, so the compiler forces every booking to be wrapped in `try`/`catch`. Invalid input uses an unchecked exception, because it is a programming or input error rather than a normal outcome.
- **A full event returns `false`:** reaching capacity is a normal result, not an error, so `registerMember` reports it with a boolean instead of an exception.
- **Bookings as a map keyed by date:** checking availability is a single lookup, and the map itself guarantees one event per venue per date.
- **One method keeps memberships consistent:** `Club.addMember` and `Club.removeMember` update both the club and the member. `Member.joinClub` and `leaveClub` call them, so the two sides can never disagree.
- **Models validate, interfaces catch:** models throw and menus or panels display the error. The same models therefore serve both the CLI and the GUI without changes.
- **A failed action changes nothing:** an event is only added to the system after its venue booking succeeds.
- **One shared `AppData` and one `Scanner`:** created once in `Main` and passed to every menu, so all screens see the same data. All input goes through `InputHelper`, so invalid input never crashes the program.

## UML diagrams

The class diagram shows the model classes: their fields, methods, the `Event` inheritance hierarchy and `VenueBookingException`.

![UniSynC class diagram](docs/UniSynC_ClassDiagram.png)
*Figure 1: UniSynC class diagram*

The application structure diagram shows how the command-line interface and the Swing GUI use the shared classes: `AppData`, `InputHelper` and the domain model.

![UniSynC application structure](docs/UniSynC_Architecture.png)
*Figure 2: UniSynC application structure*

## Testing

| Test | Expected result | Result |
|---|---|---|
| Create clubs and members, add members to clubs | Memberships shown on both sides | Pass |
| Create one event of each type | Each type calculates its own cost | Pass |
| Book a venue that is already booked on that date | Booking refused, event not added | Pass |
| Register members beyond capacity | Registration refused when full | Pass |
| Record expenses beyond the allocation | Shown as over budget | Pass |
| Cancel a booking, then check availability | Venue available again | Pass |
| Enter text where a number is expected, or a bad date | Error message, program continues | Pass |
| Run the demo journey | All 7 steps complete | Pass |

## Limitations and future work

- Data is only saved on exit, so a crash or a closed terminal loses that session's changes.
- Clubs, members and venues cannot be removed.
- Events cannot be edited after creation.
- Possible extensions: user accounts and roles, event reminders, and reports per club.

## Acknowledgements

We thank Dr Daniel Addo for his guidance throughout CS213: Object-Oriented Programming.

In line with the Ashesi Honor Code, we disclose the AI tools used in this project. **Claude** was used as a tutor when building GUI with Swing and when adding the SQLite database: it gave step-by-step guidance for the Swing GUI panels and our Git workflow, pointed out bugs that we fixed ourselves, ran our test cases against the program, and generated the updated UML diagrams from our code. All submitted code was reviewed by the team.