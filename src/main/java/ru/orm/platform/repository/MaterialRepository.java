package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {
}
