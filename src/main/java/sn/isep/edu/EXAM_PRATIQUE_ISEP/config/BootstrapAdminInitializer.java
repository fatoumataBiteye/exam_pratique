package sn.isep.edu.EXAM_PRATIQUE_ISEP.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Role;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.repository.UserRepository;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.service.UserService;

/**
 * Initialise le premier compte ADMIN au démarrage uniquement lorsque le profil bootstrap est activé.
 */
@Slf4j
@Component
@Profile("bootstrap")
public class BootstrapAdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final Environment environment;

    public BootstrapAdminInitializer(
            UserRepository userRepository,
            UserService userService,
            Environment environment) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            log.info("Un compte ADMIN existe déjà : initialisation bootstrap ignorée sans modification.");
            return;
        }

        String name = environment.getProperty("BOOTSTRAP_ADMIN_NAME");
        String email = environment.getProperty("BOOTSTRAP_ADMIN_EMAIL");
        String password = environment.getProperty("BOOTSTRAP_ADMIN_PASSWORD");

        if (name == null || email == null || password == null) {
            throw new IllegalStateException(
                    "Initialisation bootstrap impossible : définissez BOOTSTRAP_ADMIN_NAME, "
                            + "BOOTSTRAP_ADMIN_EMAIL et BOOTSTRAP_ADMIN_PASSWORD.");
        }

        userService.createBootstrapAdmin(name, email, password);
        log.info("Premier compte ADMIN créé avec succès via le profil bootstrap.");
    }
}
