package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Enrollment;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByCourseIdAndStudentId(long courseId, long studentId);

    List<Enrollment> findByCourseIdOrderById(long courseId);

    List<Enrollment> findByStudentIdOrderById(long studentId);

    boolean existsByCourseIdAndStudentId(long courseId, long studentId);
}
