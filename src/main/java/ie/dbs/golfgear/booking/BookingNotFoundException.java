package ie.dbs.golfgear.booking;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(Long bookingId) {
        super("Booking with ID " + bookingId + " was not found.");
    }
}