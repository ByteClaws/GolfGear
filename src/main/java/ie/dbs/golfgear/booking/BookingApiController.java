package ie.dbs.golfgear.booking;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/bookings")
public class BookingApiController {

    private final BookingService bookingService;

    public BookingApiController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<List<BookingApiResponse>> getBookings() {

        List<BookingApiResponse> bookings =
                bookingService.getBookingApiList();

        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingApiResponse> getBookingById(
            @PathVariable Long id) {

        BookingApiResponse booking =
                bookingService.getBookingApiByIdOrThrow(id);

        return ResponseEntity.ok(booking);
    }


    @PostMapping
    public ResponseEntity<BookingApiResponse> createBooking(
            @Valid @RequestBody BookingApiRequest request) {

        BookingApiResponse createdBooking =
                bookingService.createBookingApi(request);

        if (createdBooking == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdBooking);
    }



    @PutMapping("/{id}")
    public ResponseEntity<BookingApiResponse> updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody BookingApiRequest request) {

        // First check whether the booking exists
        Booking existingBooking = bookingService.getBookingById(id);

        if (existingBooking == null) {
            return ResponseEntity.notFound().build();
        }

        // Update the existing booking
        BookingApiResponse updatedBooking =
                bookingService.updateBookingApi(id, request);

        if (updatedBooking == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(updatedBooking);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {

        boolean deleted = bookingService.deleteBookingApi(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }


}
