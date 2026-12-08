package ie.dbs.golfgear.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminBootstrapConfig {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminBootstrapConfig.class);

    private final UserAccountRepository userAccountRepository;
    private final UserAccountService userAccountService;

    @Value("${app.bootstrap.admin-password:}")
    private String adminPassword;

    public AdminBootstrapConfig(
            UserAccountRepository userAccountRepository,
            UserAccountService userAccountService) {

        this.userAccountRepository = userAccountRepository;
        this.userAccountService = userAccountService;
    }

    @Bean
    public CommandLineRunner createInitialAdmin() {

        return args -> {

            boolean adminExists = userAccountRepository.findAll()
                    .stream()
                    .anyMatch(account ->
                            account.getRole() == UserRole.ADMIN
                    );

            if (adminExists) {
                logger.info("An administrator account already exists.");
                return;
            }

            if (adminPassword == null || adminPassword.isBlank()) {
                logger.warn(
                        "APP_BOOTSTRAP_ADMIN_PASSWORD is not configured. "
                                + "The initial administrator was not created."
                );
                return;
            }

            userAccountService.createAccount(
                    "admin",
                    adminPassword,
                    UserRole.ADMIN
            );

            logger.info("Initial administrator account created.");
        };
    }
}