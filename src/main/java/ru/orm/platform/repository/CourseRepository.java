package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
