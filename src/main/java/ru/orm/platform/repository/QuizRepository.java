package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    boolean existsByModuleId(long moduleId);
}
