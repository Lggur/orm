package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
}
