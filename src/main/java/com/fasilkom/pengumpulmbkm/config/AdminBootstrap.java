package com.fasilkom.pengumpulmbkm.config;

import com.fasilkom.pengumpulmbkm.model.enumeration.EProdi;
import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.roles.Roles;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.ProdiRepository;
import com.fasilkom.pengumpulmbkm.repository.RoleRepository;
import com.fasilkom.pengumpulmbkm.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Ensures the system has an administrator. Self-registration only creates students, so the
 * first admin comes from configuration (ADMIN_EMAIL / ADMIN_PASSWORD). Runs on every start
 * and does nothing once any admin exists or when no credentials are configured.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final UsersRepository usersRepository;
    private final RoleRepository roleRepository;
    private final ProdiRepository prodiRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Value("${app.admin.username:administrator}")
    private String username;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usersRepository.existsByRoles_Name(ERole.ADMIN)) {
            return;
        }
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
            log.warn("No admin account exists. Set ADMIN_EMAIL and ADMIN_PASSWORD to create one on startup.");
            return;
        }

        Roles adminRole = roleRepository.findByName(ERole.ADMIN)
                .orElseThrow(() -> new IllegalStateException("Role ADMIN is not seeded"));

        Users existing = usersRepository.findByEmail(email);
        if (existing != null) {
            existing.getRoles().add(adminRole);
            usersRepository.save(existing);
            log.info("Granted ADMIN role to existing account {}", email);
            return;
        }

        Users admin = new Users(username, email, passwordEncoder.encode(password));
        admin.setNamaLengkap("Administrator");
        admin.getRoles().add(adminRole);
        prodiRepository.findByName(EProdi.TI).ifPresent(prodi -> admin.getProgramStudi().add(prodi));
        usersRepository.save(admin);
        log.info("Created admin account {}", email);
    }
}
