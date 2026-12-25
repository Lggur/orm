package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
}
