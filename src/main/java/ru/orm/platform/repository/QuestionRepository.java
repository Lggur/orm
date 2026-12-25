package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
}
