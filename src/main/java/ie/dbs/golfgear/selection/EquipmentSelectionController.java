
package ie.dbs.golfgear.selection;

import ie.dbs.golfgear.equipment.Equipment;
import ie.dbs.golfgear.equipment.EquipmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/equipment-selection")
public class EquipmentSelectionController {

    private final EquipmentService equipmentService;

    public EquipmentSelectionController(
            EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @PostMapping("/select/{equipmentId}")
    public String selectEquipment(
            @PathVariable Long equipmentId,
            HttpSession session) {

        Equipment equipment =
                equipmentService.getEquipmentById(equipmentId);

        if (equipment == null || !equipment.isActive()) {
            return "redirect:/equipment";
        }

        session.setAttribute("selectedEquipmentId", equipmentId);

        return "redirect:/equipment-selection/confirm";
    }

    @GetMapping("/confirm")
    public String confirmSelection(
            HttpSession session,
            Model model) {

        Long equipmentId =
                (Long) session.getAttribute("selectedEquipmentId");

        if (equipmentId == null) {
            return "redirect:/equipment";
        }

        Equipment equipment =
                equipmentService.getEquipmentById(equipmentId);

        if (equipment == null || !equipment.isActive()) {
            session.removeAttribute("selectedEquipmentId");
            return "redirect:/equipment";
        }

        model.addAttribute("equipment", equipment);

        return "equipment-selection/confirm";
    }
}
