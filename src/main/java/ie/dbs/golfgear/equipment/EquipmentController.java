package ie.dbs.golfgear.equipment;

import ie.dbs.golfgear.category.CategoryService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final CategoryService categoryService;

    public EquipmentController(
            EquipmentService equipmentService,
            CategoryService categoryService) {

        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listEquipment(Model model) {

        model.addAttribute("equipment",
                equipmentService.getEquipments());

        return "equipment/list";
    }

    @GetMapping("/{id}")
    public String showEquipmentDetails(
            @PathVariable Long id,
            Model model) {

        Equipment equipment = equipmentService.getEquipmentById(id);

        if (equipment == null) {
            return "redirect:/equipment";
        }

        model.addAttribute("item", equipment);

        return "equipment/details";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("equipmentForm", new EquipmentForm());

        model.addAttribute("categories",
                categoryService.getCategories());

        return "equipment/form";
    }

    @PostMapping
    public String createEquipment(
            @Valid @ModelAttribute("equipmentForm") EquipmentForm equipmentForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories",
                    categoryService.getCategories());

            return "equipment/form";
        }

        Equipment savedEquipment =
                equipmentService.createEquipment(equipmentForm);

        if (savedEquipment == null) {
            bindingResult.rejectValue(
                    "categoryId",
                    "category.invalid",
                    "The selected category does not exist"
            );

            model.addAttribute("categories",
                    categoryService.getCategories());

            return "equipment/form";
        }

        return "redirect:/equipment";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Equipment equipment = equipmentService.getEquipmentById(id);

        if (equipment == null) {
            return "redirect:/equipment";
        }

        EquipmentForm equipmentForm = new EquipmentForm();

        equipmentForm.setName(equipment.getName());
        equipmentForm.setBrand(equipment.getBrand());
        equipmentForm.setModel(equipment.getModel());
        equipmentForm.setDescription(equipment.getDescription());
        equipmentForm.setDailyRate(equipment.getDailyRate());
        equipmentForm.setStockQuantity(equipment.getStockQuantity());
        equipmentForm.setCategoryId(equipment.getCategory().getId());
        equipmentForm.setImagePath(equipment.getImagePath());

        model.addAttribute("equipmentForm", equipmentForm);
        model.addAttribute("equipmentId", id);
        model.addAttribute("categories",
                categoryService.getCategories());

        return "equipment/edit";



    }

    @PostMapping("/{id}")
    public String updateEquipment(
            @PathVariable Long id,
            @Valid @ModelAttribute("equipmentForm") EquipmentForm equipmentForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("equipmentId", id);
            model.addAttribute("categories",
                    categoryService.getCategories());

            return "equipment/edit";
        }

        Equipment updatedEquipment =
                equipmentService.updateEquipment(id, equipmentForm);

        if (updatedEquipment == null) {

            if (equipmentService.getEquipmentById(id) == null) {
                return "redirect:/equipment";
            }

            bindingResult.rejectValue(
                    "categoryId",
                    "category.invalid",
                    "The selected category does not exist"
            );

            model.addAttribute("equipmentId", id);
            model.addAttribute("categories",
                    categoryService.getCategories());

            return "equipment/edit";
        }

        return "redirect:/equipment";
    }

    @PostMapping("/{id}/delete")
    public String deleteEquipment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        boolean deleted = equipmentService.deleteEquipment(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Equipment deleted successfully."
            );
        } else if (equipmentService.getEquipmentById(id) == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "The selected equipment could not be found."
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This equipment cannot be deleted because it is associated with existing bookings."
            );
        }

        return "redirect:/equipment";
    }
}