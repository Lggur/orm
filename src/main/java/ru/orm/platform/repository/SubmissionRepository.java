package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Submission;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentIdAndStudentId(long assignmentId, long studentId);

    List<Submission> findByAssignmentIdOrderById(long assignmentId);

    List<Submission> findByStudentIdOrderById(long studentId);
}
