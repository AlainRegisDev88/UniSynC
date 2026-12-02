package unisync;

import java.util.ArrayList;
import java.util.List;

public class AppData {

    private List<Club> clubs;
    private List<Venue> venues;
    private List<Member> members;
    private List<Event> events;

    public AppData() {
        clubs = new ArrayList<>();
        venues = new ArrayList<>();
        members = new ArrayList<>();
        events = new ArrayList<>();
    }

    public List<Club> getClubs() {
        return clubs;
    }

    public List<Venue> getVenues() {
        return venues;
    }

    public List<Member> getMembers() {
        return members;
    }

    public List<Event> getEvents() {
        return events;
    }
}