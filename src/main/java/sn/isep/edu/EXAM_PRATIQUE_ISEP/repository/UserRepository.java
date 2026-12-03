package sn.isep.edu.EXAM_PRATIQUE_ISEP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Role;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.User;

import java.util.Optional;

/**
 * Repository JPA pour l'accès aux comptes utilisateurs.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByRole(Role role);
}
