package ie.dbs.golfgear.equipment;

import ie.dbs.golfgear.booking.BookingRepository;
import ie.dbs.golfgear.category.Category;
import ie.dbs.golfgear.category.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final CategoryRepository categoryRepository;
    private final BookingRepository bookingRepository;

    public EquipmentService(
            EquipmentRepository equipmentRepository,
            CategoryRepository categoryRepository,
            BookingRepository bookingRepository) {

        this.equipmentRepository = equipmentRepository;
        this.categoryRepository = categoryRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<Equipment> getEquipments() {
        return equipmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id).orElse(null);
    }

    @Transactional
    public Equipment createEquipment(EquipmentForm form) {

        Category category = categoryRepository
                .findById(form.getCategoryId())
                .orElse(null);

        if (category == null) {
            return null;
        }

        Equipment equipment = new Equipment(
                form.getName(),
                form.getBrand(),
                form.getModel(),
                form.getDescription(),
                form.getDailyRate(),
                form.getStockQuantity(),
                category
        );

        equipment.setImagePath(form.getImagePath());

        return equipmentRepository.save(equipment);
    }

    @Transactional
    public Equipment updateEquipment(Long id, EquipmentForm form) {

        Equipment equipment = equipmentRepository
                .findById(id)
                .orElse(null);

        if (equipment == null) {
            return null;
        }

        Category category = categoryRepository
                .findById(form.getCategoryId())
                .orElse(null);

        if (category == null) {
            return null;
        }

        equipment.setName(form.getName());
        equipment.setBrand(form.getBrand());
        equipment.setModel(form.getModel());
        equipment.setDescription(form.getDescription());
        equipment.setImagePath(form.getImagePath());
        equipment.setDailyRate(form.getDailyRate());
        equipment.setStockQuantity(form.getStockQuantity());
        equipment.setCategory(category);

        return equipmentRepository.save(equipment);
    }

    @Transactional(readOnly = true)
    public boolean hasBookingsForEquipment(Long id) {
        return bookingRepository.existsByEquipment_Id(id);
    }

    @Transactional
    public boolean deleteEquipment(Long id) {

        if (!equipmentRepository.existsById(id)) {
            return false;
        }

        if (bookingRepository.existsByEquipment_Id(id)) {
            return false;
        }

        equipmentRepository.deleteById(id);

        return true;
    }
}