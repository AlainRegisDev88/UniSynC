package unisync;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Event {
    private String eventId;
    private String name;
    private LocalDate date;
    private int capacity;
    private Club organizingClub;
    private Venue venue;
    private Budget budget;
    private List<Member> registeredMembers;


    public Event(String eventId, String name, LocalDate date, int capacity, Club organizingClub, Venue venue, Budget budget) {
        this.eventId = validateEventId(eventId);
        this.name = validateName(name);
        this.date = validateDate(date);
        this.capacity = validateCapacity(capacity);
        this.organizingClub = validateOrganizingClub(organizingClub);
        this.venue = validateVenue(venue);
        this.budget = validateBudget(budget);
        this.registeredMembers = new ArrayList<>();
    }

    // validators: each one throws if the value is invalid, otherwise returns it

    private static String validateEventId(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Event ID cannot be blank.");
        }
        return eventId;
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name cannot be blank.");
        }
        return name;
    }

    private static LocalDate validateDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Event date cannot be null.");
        }
        return date;
    }

    private static int validateCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Event capacity must be greater than 0.");
        }
        return capacity;
    }

    private static Club validateOrganizingClub(Club organizingClub) {
        if (organizingClub == null) {
            throw new IllegalArgumentException("Organizing club cannot be null.");
        }
        return organizingClub;
    }

    private static Venue validateVenue(Venue venue) {
        if (venue == null) {
            throw new IllegalArgumentException("Venue cannot be null.");
        }
        return venue;
    }

    private static Budget validateBudget(Budget budget) {
        if (budget == null) {
            throw new IllegalArgumentException("Budget cannot be null.");
        }
        return budget;
    }


      // getters and setters
    public String getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getCapacity() {
        return capacity;
    }

    public Club getOrganizingClub() {
        return organizingClub;
    }

    public Venue getVenue() {
        return venue;
    }

    public Budget getBudget() {
        return budget;
    }

    public List<Member> getRegisteredMembers() {
        return registeredMembers;
    }

    public void setEventId(String eventId) {
        this.eventId = validateEventId(eventId);
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public void setDate(LocalDate date) {
        this.date = validateDate(date);
    }

    public void setCapacity(int capacity) {
        this.capacity = validateCapacity(capacity);
    }

    public void setOrganizingClub(Club organizingClub) {
        this.organizingClub = validateOrganizingClub(organizingClub);
    }

    public void setVenue(Venue venue) {
        this.venue = validateVenue(venue);
    }

    public void setBudget(Budget budget) {
        this.budget = validateBudget(budget);
    }

    public void setRegisteredMembers(List<Member> registeredMembers) {
        this.registeredMembers = registeredMembers;
    }

  
    // methods

    public boolean registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }

        if (isFull() || registeredMembers.contains(member)) {
        return false; // Normal failure, returns false cleanly
    }
        registeredMembers.add(member);
        return true;
    }

    public boolean isFull() {
        return registeredMembers.size() >= capacity;
    }

    public int getRegisteredCount() {
        return registeredMembers.size();
    }


    // abstract method
    public abstract double calculateCost();
}
