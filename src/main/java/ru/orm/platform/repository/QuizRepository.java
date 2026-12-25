package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import ru.orm.platform.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    boolean existsByModuleId(long moduleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Quiz q where q.id = :id")
    Optional<Quiz> lockById(@Param("id") long id);
}
