package soa.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Category;

public interface CategoryRepo extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    boolean existsByName(String name);
}