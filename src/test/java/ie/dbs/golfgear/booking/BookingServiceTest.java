
package ie.dbs.golfgear.booking;

import ie.dbs.golfgear.equipment.Equipment;
import ie.dbs.golfgear.equipment.EquipmentRepository;
import ie.dbs.golfgear.user.UserAccount;
import ie.dbs.golfgear.user.UserAccountRepository;
import ie.dbs.golfgear.user.UserRole;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private BookingService bookingService;

    @BeforeEach
    void setUpSecurityContext() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "testuser",
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private BookingForm validForm() {

        BookingForm form = new BookingForm();

        form.setCustomerName("Test Customer");
        form.setCustomerEmail("test@golfgear.ie");
        form.setStartDate(LocalDate.now().plusDays(1));
        form.setEndDate(LocalDate.now().plusDays(2));
        form.setQuantity(1);
        form.setEquipmentId(4L);

        return form;
    }

    private Equipment createEquipment(int stock) {

        Equipment equipment = new Equipment(
                "Golf Practice Net",
                "GolfGear",
                "Test Model",
                "Testing equipment",
                new BigDecimal("25.00"),
                stock,
                null
        );

        equipment.setId(4L);

        return equipment;
    }

    @Test
    void shouldCreateBookingWhenStockIsAvailable() {

        BookingForm form = validForm();
        Equipment equipment = createEquipment(4);

        UserAccount testUser = new UserAccount(
                "testuser",
                "encodedPassword",
                UserRole.USER,
                true
        );
        testUser.setId(10L);

        when(userAccountRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(testUser));

        when(equipmentRepository.findById(4L))
                .thenReturn(Optional.of(equipment));

        when(bookingRepository
                .findByEquipment_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusIn(
                        eq(4L),
                        eq(form.getEndDate()),
                        eq(form.getStartDate()),
                        anyList()
                )).thenReturn(List.of());

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.createBooking(form);

        assertNotNull(result);
        assertEquals("Test Customer", result.getCustomerName());
        assertEquals("PENDING", result.getStatus());
        assertEquals(1, result.getQuantity());

        assertNotNull(result.getUserAccount());
        assertEquals(10L, result.getUserAccount().getId());

        verify(bookingRepository).save(any(Booking.class));
        verify(userAccountRepository).findByUsername("testuser");
    }

    @Test
    void shouldRejectBookingWhenEquipmentDoesNotExist() {

        BookingForm form = validForm();

        when(equipmentRepository.findById(4L))
                .thenReturn(Optional.empty());

        Booking result = bookingService.createBooking(form);

        assertNull(result);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenEquipmentIsInactive() {

        BookingForm form = validForm();
        Equipment equipment = createEquipment(4);

        equipment.setActive(false);

        when(equipmentRepository.findById(4L))
                .thenReturn(Optional.of(equipment));

        Booking result = bookingService.createBooking(form);

        assertNull(result);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenStockIsInsufficient() {

        BookingForm form = validForm();
        Equipment equipment = createEquipment(2);

        when(equipmentRepository.findById(4L))
                .thenReturn(Optional.of(equipment));

        Booking existingBooking = new Booking(
                "Existing Customer",
                "existing@golfgear.ie",
                form.getStartDate(),
                form.getEndDate(),
                2,
                equipment
        );

        when(bookingRepository
                .findByEquipment_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusIn(
                        eq(4L),
                        eq(form.getEndDate()),
                        eq(form.getStartDate()),
                        anyList()
                )).thenReturn(List.of(existingBooking));

        Booking result = bookingService.createBooking(form);

        assertNull(result);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }
}
