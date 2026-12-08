
package ie.dbs.golfgear.controller;

import ie.dbs.golfgear.user.UserAccountForm;
import ie.dbs.golfgear.user.UserAccountService;
import ie.dbs.golfgear.user.UserRole;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminUserController {

    private final UserAccountService userAccountService;

    public AdminUserController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/admin/users")
    public String listUsers(Model model) {

        model.addAttribute(
                "users",
                userAccountService.getAllAccounts()
        );

        return "admin/users";
    }

    @GetMapping("/admin/users/new")
    public String showCreateUserForm(Model model) {

        model.addAttribute(
                "userAccountForm",
                new UserAccountForm()
        );

        return "admin/user-form";
    }

    @PostMapping("/admin/users")
    public String createUser(
            @Valid @ModelAttribute("userAccountForm")
            UserAccountForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "admin/user-form";
        }

        try {

            userAccountService.createAccount(
                    form.getUsername(),
                    form.getPassword(),
                    UserRole.USER
            );

        } catch (IllegalArgumentException exception) {

            bindingResult.rejectValue(
                    "username",
                    "username.exists",
                    exception.getMessage()
            );

            return "admin/user-form";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User account created successfully."
        );

        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/status")
    public String updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            RedirectAttributes redirectAttributes) {

        try {

            userAccountService.updateAccountStatus(id, enabled);

            String message = enabled
                    ? "User account enabled successfully."
                    : "User account disabled successfully.";

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    message
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/users";
    }

}
