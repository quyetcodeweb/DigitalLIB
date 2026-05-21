package app.com.thuvienso.config;

import app.com.thuvienso.entity.Role;
import app.com.thuvienso.entity.User;
import app.com.thuvienso.repository.RoleRepository;
import app.com.thuvienso.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private static final String DEFAULT_PASSWORD = "123456";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_USER")));

        upsertSampleUser("admin", "admin@thuvienso.com", "Quan tri vien", adminRole);
        upsertSampleUser("user", "user@thuvienso.com", "Nguoi dung", userRole);
    }

    private void upsertSampleUser(String username, String email, String fullName, Role role) {
        User user = userRepository.findByUsername(username).orElseGet(User::new);
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setEnabled(true);
        user.setRoles(new HashSet<>());
        user.getRoles().add(role);

        if (user.getPassword() == null || !passwordEncoder.matches(DEFAULT_PASSWORD, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        }

        userRepository.save(user);
    }
}
