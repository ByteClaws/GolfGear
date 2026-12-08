package ie.dbs.golfgear.booking;

import ie.dbs.golfgear.equipment.Equipment;
import ie.dbs.golfgear.equipment.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BookingService {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EquipmentRepository equipmentRepository) {

        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookings() {
        return bookingRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Booking getBookingOrThrow(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }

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

        int availableStock = equipment.getStockQuantity() - alreadyReserved;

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

        Booking savedBooking = bookingRepository.save(booking);

        logger.info(
                "Booking created: id={}, equipmentId={}, quantity={}",
                savedBooking.getId(),
                equipment.getId(),
                savedBooking.getQuantity()
        );

        return savedBooking;
    }
    @Transactional
    public boolean cancelBooking(Long id) {

        Booking booking = bookingRepository.findById(id).orElse(null);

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


    @Transactional
    public Booking updateBooking(Long id, BookingForm form) {

        Booking booking = bookingRepository.findById(id).orElse(null);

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

        int availableStock = equipment.getStockQuantity() - alreadyReserved;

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

    @Transactional
    public boolean confirmBooking(Long id) {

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




    @Transactional(readOnly = true)
    public List<BookingApiResponse> getBookingApiList() {

        return bookingRepository.findAll()
                .stream()
                .map(this::toApiResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingApiResponse getBookingApiById(Long id) {

        return bookingRepository.findById(id)
                .map(this::toApiResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public BookingApiResponse getBookingApiByIdOrThrow(Long id) {

        Booking booking = getBookingOrThrow(id);

        return toApiResponse(booking);
    }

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

    @Transactional
    public boolean deleteBookingApi(Long id) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return false;
        }

        bookingRepository.delete(booking);

        return true;
    }

}
