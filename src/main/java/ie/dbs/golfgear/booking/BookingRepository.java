
package ie.dbs.golfgear.booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByEquipment_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusIn(
            Long equipmentId,
            LocalDate requestedEndDate,
            LocalDate requestedStartDate,
            List<String> statuses
    );

    List<Booking> findByEquipment_IdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusIn(
            Long equipmentId,
            Long bookingId,
            LocalDate requestedEndDate,
            LocalDate requestedStartDate,
            List<String> statuses
    );

    List<Booking> findByUserAccount_Id(Long userAccountId);

    Optional<Booking> findByIdAndUserAccount_Id(
            Long bookingId,
            Long userAccountId
    );

    // Check whether an equipment item has any associated bookings.
    boolean existsByEquipment_Id(Long equipmentId);
}
