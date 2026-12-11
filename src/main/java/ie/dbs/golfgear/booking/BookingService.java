
package ie.dbs.golfgear.booking;

import ie.dbs.golfgear.equipment.Equipment;
import ie.dbs.golfgear.equipment.EquipmentRepository;
import ie.dbs.golfgear.user.UserAccount;
import ie.dbs.golfgear.user.UserAccountRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserAccountRepository userAccountRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EquipmentRepository equipmentRepository,
            UserAccountRepository userAccountRepository) {

        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
        this.userAccountRepository = userAccountRepository;
    }

    // Identify the authenticated user

    private UserAccount getAuthenticatedUserAccount() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new IllegalStateException(
                    "No authenticated user was found."
            );
        }

        return userAccountRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Authenticated account was not found."
                        )
                );
    }

    // Check whether the current user is an administrator

    private boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null &&
                authentication.isAuthenticated() &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                "ROLE_ADMIN".equals(authority.getAuthority())
                        );
    }

    // Retrieve a booking only if the current user owns it.
    // Administrators can retrieve any booking.

    private Booking findBookingForCurrentUser(Long id) {

        if (isAdmin()) {
            return bookingRepository.findById(id).orElse(null);
        }

        UserAccount currentUser = getAuthenticatedUserAccount();

        return bookingRepository.findByIdAndUserAccount_Id(
                id,
                currentUser.getId()
        ).orElse(null);
    }

    // Get bookings according to the current user's role

    @Transactional(readOnly = true)
    public List<Booking> getBookings() {

        if (isAdmin()) {
            return bookingRepository.findAll();
        }

        UserAccount currentUser = getAuthenticatedUserAccount();

        return bookingRepository.findByUserAccount_Id(
                currentUser.getId()
        );
    }

    @Transactional(readOnly = true)
    public Booking getBookingById(Long id) {

        return findBookingForCurrentUser(id);
    }

    @Transactional(readOnly = true)
    public Booking getBookingOrThrow(Long id) {

        Booking booking = findBookingForCurrentUser(id);

        if (booking == null) {
            throw new BookingNotFoundException(id);
        }

        return booking;
    }

    // Create a new booking and associate it with the authenticated account

    @Transactional
    public Booking createBooking(BookingForm form) {

        if (form.getStartDate() == null ||
                form.getEndDate() == null ||
                form.getEndDate().isBefore(form.getStartDate())) {

            return null;
        }

        if (form.getQuantity() == null || form.getQuantity() < 1) {
            return null;
        }

        Equipment equipment = equipmentRepository
                .findById(form.getEquipmentId())
                .orElse(null);

        if (equipment == null || !equipment.isActive()) {
            return null;
        }

        List<String> activeStatuses = List.of("PENDING", "CONFIRMED");

        List<Booking> overlappingBookings = bookingRepository
                .findByEquipment_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusIn(
                        equipment.getId(),
                        form.getEndDate(),
                        form.getStartDate(),
                        activeStatuses
                );

        int alreadyReserved = overlappingBookings.stream()
                .mapToInt(Booking::getQuantity)
                .sum();

        int availableStock =
                equipment.getStockQuantity() - alreadyReserved;

        if (form.getQuantity() > availableStock) {
            return null;
        }

        Booking booking = new Booking(
                form.getCustomerName(),
                form.getCustomerEmail(),
                form.getStartDate(),
                form.getEndDate(),
                form.getQuantity(),
                equipment
        );

        UserAccount currentUser = getAuthenticatedUserAccount();

        booking.setUserAccount(currentUser);

        Booking savedBooking = bookingRepository.save(booking);

        logger.info(
                "Booking created: id={}, equipmentId={}, userId={}, quantity={}",
                savedBooking.getId(),
                equipment.getId(),
                currentUser.getId(),
                savedBooking.getQuantity()
        );

        return savedBooking;
    }

    // Cancel a booking belonging to the current user.
    // Administrators can cancel any booking.

    @Transactional
    public boolean cancelBooking(Long id) {

        Booking booking = findBookingForCurrentUser(id);

        if (booking == null) {
            return false;
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            return false;
        }

        booking.setStatus("CANCELLED");

        bookingRepository.save(booking);

        logger.info(
                "Booking cancelled: id={}",
                booking.getId()
        );

        return true;
    }

    // Update a booking belonging to the current user.
    // Administrators can update any booking.

    @Transactional
    public Booking updateBooking(Long id, BookingForm form) {

        Booking booking = findBookingForCurrentUser(id);

        if (booking == null ||
                "CANCELLED".equalsIgnoreCase(booking.getStatus())) {

            return null;
        }

        if (form.getStartDate() == null ||
                form.getEndDate() == null ||
                form.getEndDate().isBefore(form.getStartDate())) {

            return null;
        }

        if (form.getQuantity() == null || form.getQuantity() < 1) {
            return null;
        }

        Equipment equipment = equipmentRepository
                .findById(form.getEquipmentId())
                .orElse(null);

        if (equipment == null || !equipment.isActive()) {
            return null;
        }

        List<String> activeStatuses = List.of("PENDING", "CONFIRMED");

        List<Booking> overlappingBookings =
                bookingRepository
                        .findByEquipment_IdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusIn(
                                equipment.getId(),
                                id,
                                form.getEndDate(),
                                form.getStartDate(),
                                activeStatuses
                        );

        int alreadyReserved = overlappingBookings.stream()
                .mapToInt(Booking::getQuantity)
                .sum();

        int availableStock =
                equipment.getStockQuantity() - alreadyReserved;

        if (form.getQuantity() > availableStock) {
            return null;
        }

        booking.setCustomerName(form.getCustomerName());
        booking.setCustomerEmail(form.getCustomerEmail());
        booking.setStartDate(form.getStartDate());
        booking.setEndDate(form.getEndDate());
        booking.setQuantity(form.getQuantity());
        booking.setEquipment(equipment);

        Booking updatedBooking = bookingRepository.save(booking);

        logger.info(
                "Booking updated: id={}, equipmentId={}, quantity={}",
                updatedBooking.getId(),
                equipment.getId(),
                updatedBooking.getQuantity()
        );

        return updatedBooking;
    }

    // Only administrators can confirm bookings

    @Transactional
    public boolean confirmBooking(Long id) {

        if (!isAdmin()) {
            return false;
        }

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return false;
        }

        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            return false;
        }

        booking.setStatus("CONFIRMED");

        bookingRepository.save(booking);

        return true;
    }

    // REST API: create booking

    @Transactional
    public BookingApiResponse createBookingApi(BookingApiRequest request) {

        BookingForm form = new BookingForm();

        form.setCustomerName(request.getCustomerName());
        form.setCustomerEmail(request.getCustomerEmail());
        form.setStartDate(request.getStartDate());
        form.setEndDate(request.getEndDate());
        form.setQuantity(request.getQuantity());
        form.setEquipmentId(request.getEquipmentId());

        Booking booking = createBooking(form);

        if (booking == null) {
            return null;
        }

        return toApiResponse(booking);
    }

    // REST API: update booking

    @Transactional
    public BookingApiResponse updateBookingApi(
            Long id,
            BookingApiRequest request) {

        BookingForm form = new BookingForm();

        form.setCustomerName(request.getCustomerName());
        form.setCustomerEmail(request.getCustomerEmail());
        form.setStartDate(request.getStartDate());
        form.setEndDate(request.getEndDate());
        form.setQuantity(request.getQuantity());
        form.setEquipmentId(request.getEquipmentId());

        Booking booking = updateBooking(id, form);

        if (booking == null) {
            return null;
        }

        return toApiResponse(booking);
    }

    // REST API: retrieve all bookings according to the current user's role

    @Transactional(readOnly = true)
    public List<BookingApiResponse> getBookingApiList() {

        return getBookings()
                .stream()
                .map(this::toApiResponse)
                .toList();
    }

    // REST API: retrieve one booking

    @Transactional(readOnly = true)
    public BookingApiResponse getBookingApiById(Long id) {

        Booking booking = getBookingById(id);

        if (booking == null) {
            return null;
        }

        return toApiResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingApiResponse getBookingApiByIdOrThrow(Long id) {

        Booking booking = getBookingOrThrow(id);

        return toApiResponse(booking);
    }

    // Convert entity to API response DTO

    private BookingApiResponse toApiResponse(Booking booking) {

        return new BookingApiResponse(
                booking.getId(),
                booking.getCustomerName(),
                booking.getCustomerEmail(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getQuantity(),
                booking.getStatus(),
                booking.getEquipment().getId(),
                booking.getEquipment().getName()
        );
    }

    // REST API: permanently delete a booking (administrator only)

    @Transactional
    public boolean deleteBookingApi(Long id) {

        if (!isAdmin()) {
            return false;
        }

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return false;
        }

        bookingRepository.delete(booking);

        return true;
    }
}
