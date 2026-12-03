package sn.isep.edu.EXAM_PRATIQUE_ISEP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Product;

/**
 * Repository JPA pour l'accès aux produits.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
