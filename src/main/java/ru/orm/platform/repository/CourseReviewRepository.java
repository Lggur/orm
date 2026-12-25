package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.CourseReview;
import java.util.List;
import java.util.Optional;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    List<CourseReview> findByCourseIdOrderById(long courseId);
    Optional<CourseReview> findByCourseIdAndStudentId(long courseId, long studentId);
}
