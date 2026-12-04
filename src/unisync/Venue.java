package unisync;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Venue {
    private String venueId;
    private String name;
    private int capacity;
    private Map<LocalDate, Event> bookings = new HashMap<>();

    // constructors
    public Venue(String venueId, String name, int capacity) {
        if (venueId == null || venueId.isBlank()) {
            throw new IllegalArgumentException("Venue ID cannot be blank");

        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Venue name cannot be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Venue capacity must be greater than zero.");
        }

        this.venueId = venueId;
        this.name = name;
        this.capacity = capacity;
        this.bookings = new HashMap<>();

    }

    // getters and setters
    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        if (venueId == null || venueId.isBlank()) {
            throw new IllegalArgumentException("Venue ID cannot be blank");
        }

        this.venueId = venueId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Venue name cannot be blank");

        }
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Venue capacity must be greater than zero");

        }
        this.capacity = capacity;
    }

    public Map<LocalDate, Event> getBookings() {
        return bookings;
    }

    public void setBookings(Map<LocalDate, Event> bookings) {
        if (bookings == null) {
            throw new IllegalArgumentException("Bookings cannot be null.");

        }
        this.bookings = bookings;
    }

    // check availability
    public boolean isAvailable(LocalDate date) {
        return !bookings.containsKey(date);
    }

    // Book venue
    public void bookVenue(LocalDate date, Event e) throws VenueBookingException {

        if (date == null) {
            throw new IllegalArgumentException("Booking date cannot be null");
        }

        if (e == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        if (!isAvailable(date)) {
            throw new VenueBookingException(name + " is already booked on " + date + ".");

        }

        bookings.put(date, e);

    }

    // cancel booking
    public void cancelBooking(LocalDate date) throws VenueBookingException, IllegalArgumentException {
        if (date == null) {
            throw new IllegalArgumentException("Booking date cannot be null.");
        }
        if (!bookings.containsKey(date)) {
            throw new VenueBookingException("No booking exists for " + name + " on " + date + ".");
        }
        bookings.remove(date);
    }

}
