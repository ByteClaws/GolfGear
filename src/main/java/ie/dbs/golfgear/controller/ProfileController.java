
package ie.dbs.golfgear.controller;

import ie.dbs.golfgear.user.UserAccount;
import ie.dbs.golfgear.user.UserAccountService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final UserAccountService userAccountService;

    public ProfileController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/profile")
    public String showProfile(
            Authentication authentication,
            Model model) {

        UserAccount account =
                userAccountService.getAccountByUsername(
                        authentication.getName()
                );

        model.addAttribute("account", account);

        return "profile";
    }
}
