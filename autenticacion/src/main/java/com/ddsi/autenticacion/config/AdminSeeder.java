package com.ddsi.autenticacion.config;

import com.ddsi.autenticacion.domain.Role;
import com.ddsi.autenticacion.domain.UserAccount;
import com.ddsi.autenticacion.domain.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Crea el primer administrador desde variables de entorno, si todavía no existe. */
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminSeeder(UserAccountRepository users, PasswordEncoder encoder,
                       @Value("${app.admin.email:}") String email,
                       @Value("${app.admin.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank() || users.existsByEmailIgnoreCase(email)) {
            return;
        }
        users.save(new UserAccount(email, encoder.encode(password), Set.of(Role.ADMIN)));
        log.info("Administrador inicial creado: {}", email);
    }
}
