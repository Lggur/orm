package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
