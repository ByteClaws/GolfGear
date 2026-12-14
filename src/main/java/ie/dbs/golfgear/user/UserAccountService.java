
package ie.dbs.golfgear.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserAccount createAccount(
            String username,
            String rawPassword,
            UserRole role) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username is required");
        }

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required");
        }

        if (role == null) {
            throw new IllegalArgumentException(
                    "User role is required");
        }

        String cleanUsername = username.trim();

        if (userAccountRepository
                .findByUsername(cleanUsername).isPresent()) {

            throw new IllegalArgumentException(
                    "Username already exists");
        }

        String passwordHash =
                passwordEncoder.encode(rawPassword);

        UserAccount account = new UserAccount(
                cleanUsername,
                passwordHash,
                role,
                true
        );

        return userAccountRepository.save(account);
    }

    public List<UserAccount> getAllAccounts() {
        return userAccountRepository.findAll();
    }

    public UserAccount getAccountByUsername(String username) {

        return userAccountRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found."
                        )
                );
    }

    public void updateAccountStatus(Long accountId, boolean enabled) {

        UserAccount account = userAccountRepository.findById(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found.")
                );

        if (account.getRole() == UserRole.ADMIN && !enabled) {
            throw new IllegalArgumentException(
                    "Administrator accounts cannot be disabled."
            );
        }

        account.setEnabled(enabled);

        userAccountRepository.save(account);
    }
}
