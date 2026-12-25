package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.LearningData.*;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.AssignmentRepository;
import ru.orm.platform.repository.SubmissionRepository;

import java.time.Instant;
import java.util.List;

import static ru.orm.platform.service.Entities.require;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final ContentService content;
    private final PeopleService people;
    private final EnrollmentService enrollments;

    public AssignmentView get(long id) {
        return view(assignment(id));
    }

    public List<AssignmentView> studentAssignments(long studentId) {
        people.user(studentId);
        return assignments.findDistinctByLessonModuleCourseEnrollmentsStudentIdOrderById(studentId)
                .stream().map(AssignmentService::view).toList();
    }

    @Transactional
    public AssignmentView create(long lessonId, AssignmentInput input) {
        Lesson lesson = content.lesson(lessonId);
        requireTeacher(lesson, input.teacherId());
        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setMaxScore(input.maxScore());
        apply(assignment, input);
        return view(assignments.save(assignment));
    }

    @Transactional
    public AssignmentView update(long id, AssignmentInput input) {
        Assignment assignment = assignment(id);
        requireTeacher(assignment.getLesson(), input.teacherId());
        if (input.maxScore() != assignment.getMaxScore()) {
            throw PlatformException.conflict("Максимальный балл задаётся при создании задания");
        }
        apply(assignment, input);
        return view(assignment);
    }

    @Transactional
    public void delete(long id, long teacherId) {
        Assignment assignment = assignment(id);
        requireTeacher(assignment.getLesson(), teacherId);
        assignments.delete(assignment);
    }

    @Transactional
    public SubmissionView submit(long id, SubmissionInput input) {
        Assignment assignment = assignment(id);
        Course course = assignment.getLesson().getModule().getCourse();
        User student = enrollments.enrolledStudent(course.getId(), input.studentId());
        Instant now = Instant.now();
        if (assignment.getDueAt() != null && now.isAfter(assignment.getDueAt())) {
            throw PlatformException.conflict("Срок сдачи задания истёк");
        }
        if (submissions.existsByAssignmentIdAndStudentId(id, input.studentId())) {
            throw PlatformException.conflict("Решение этого задания уже отправлено");
        }
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmittedAt(now);
        submission.setContent(input.content());
        return view(submissions.save(submission));
    }

    @Transactional
    public SubmissionView grade(long id, GradeInput input) {
        Submission submission = require(submissions, id, "решение");
        Assignment assignment = submission.getAssignment();
        requireTeacher(assignment.getLesson(), input.teacherId());
        if (input.score() < 0 || input.score() > assignment.getMaxScore()) {
            throw PlatformException.invalid("Оценка должна быть от 0 до " + assignment.getMaxScore());
        }
        submission.setScore(input.score());
        submission.setFeedback(input.feedback());
        return view(submission);
    }

    public List<SubmissionView> assignmentSubmissions(long assignmentId) {
        assignment(assignmentId);
        return submissions.findByAssignmentIdOrderById(assignmentId).stream().map(AssignmentService::view).toList();
    }

    public List<SubmissionView> studentSubmissions(long studentId) {
        people.user(studentId);
        return submissions.findByStudentIdOrderById(studentId).stream().map(AssignmentService::view).toList();
    }

    private Assignment assignment(long id) {
        return require(assignments, id, "задание");
    }

    private static void requireTeacher(Lesson lesson, long teacherId) {
        if (lesson.getModule().getCourse().getTeacher().getId() != teacherId) {
            throw PlatformException.invalid("Операция доступна преподавателю курса");
        }
    }

    private static void apply(Assignment assignment, AssignmentInput input) {
        assignment.setTitle(input.title().strip());
        assignment.setDescription(input.description());
        assignment.setDueAt(input.dueAt());
    }

    private static AssignmentView view(Assignment assignment) {
        return new AssignmentView(assignment.getId(), assignment.getLesson().getId(), assignment.getTitle(),
                assignment.getDescription(), assignment.getDueAt(), assignment.getMaxScore());
    }

    private static SubmissionView view(Submission submission) {
        return new SubmissionView(submission.getId(), submission.getAssignment().getId(),
                submission.getStudent().getId(), submission.getContent(), submission.getSubmittedAt(),
                submission.getScore(), submission.getFeedback());
    }
}
