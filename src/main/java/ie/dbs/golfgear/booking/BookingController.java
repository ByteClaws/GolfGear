
package ie.dbs.golfgear.booking;

import ie.dbs.golfgear.equipment.EquipmentService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.Authentication;
import java.time.LocalDate;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final EquipmentService equipmentService;

    public BookingController(
            BookingService bookingService,
            EquipmentService equipmentService) {

        this.bookingService = bookingService;
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public String listBookings(Model model, Authentication authentication) {

        model.addAttribute("bookings", bookingService.getBookings());

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));

        model.addAttribute("isAdmin", isAdmin);

        return "bookings/list";
    }

    @GetMapping("/new")
    public String showBookingForm(Model model) {

        model.addAttribute("bookingForm", new BookingForm());

        model.addAttribute("equipments", equipmentService.getEquipments());

        return "bookings/form";
    }


    @PostMapping
    public String createBooking(
            @Valid @ModelAttribute("bookingForm") BookingForm bookingForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("equipments",
                    equipmentService.getEquipments());

            return "bookings/form";
        }

        Booking savedBooking =
                bookingService.createBooking(bookingForm);

        if (savedBooking == null) {

            bindingResult.reject(
                    "booking.unavailable",
                    "The booking could not be completed. Check the dates, equipment and available stock."
            );

            model.addAttribute("equipments",
                    equipmentService.getEquipments());

            return "bookings/form";
        }

        return "redirect:/bookings";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id) {

        bookingService.cancelBooking(id);

        return "redirect:/bookings";
    }

    @GetMapping("/{id}/edit")
    public String showEditBookingForm(
            @PathVariable Long id,
            Model model) {

        Booking booking = bookingService.getBookingById(id);

        if (booking == null ||
                "CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            return "redirect:/bookings";
        }

        BookingForm bookingForm = new BookingForm();

        bookingForm.setCustomerName(booking.getCustomerName());
        bookingForm.setCustomerEmail(booking.getCustomerEmail());
        bookingForm.setStartDate(booking.getStartDate());
        bookingForm.setEndDate(booking.getEndDate());
        bookingForm.setQuantity(booking.getQuantity());
        bookingForm.setEquipmentId(booking.getEquipment().getId());

        model.addAttribute("bookingForm", bookingForm);
        model.addAttribute("bookingId", id);
        model.addAttribute("equipments", equipmentService.getEquipments());

        return "bookings/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateBooking(
            @PathVariable Long id,
            @Valid @ModelAttribute("bookingForm") BookingForm bookingForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("bookingId", id);
            model.addAttribute("equipments", equipmentService.getEquipments());

            return "bookings/edit";
        }

        Booking updatedBooking = bookingService.updateBooking(id, bookingForm);

        if (updatedBooking == null) {

            bindingResult.reject(
                    "booking.unavailable",
                    "The booking could not be updated. Check the dates, equipment and available stock."
            );

            model.addAttribute("bookingId", id);
            model.addAttribute("equipments", equipmentService.getEquipments());

            return "bookings/edit";
        }

        return "redirect:/bookings";
    }

    @ModelAttribute("minDate")
    public String addMinDate() {
        return LocalDate.now().toString();
    }

    @PostMapping("/{id}/confirm")
    public String confirmBooking(@PathVariable Long id) {

        bookingService.confirmBooking(id);

        return "redirect:/bookings";
    }

}
