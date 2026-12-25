package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.CatalogData.CourseSummary;
import ru.orm.platform.dto.CatalogData.UserView;
import ru.orm.platform.dto.LearningData.EnrollmentView;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.EnrollmentRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final PeopleService people;
    private final CourseService courses;

    @Transactional
    public EnrollmentView enroll(long courseId, long studentId) {
        Course course = courses.course(courseId);
        User student = people.withRole(studentId, Role.STUDENT, "На курс может записаться только студент");
        if (enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw PlatformException.conflict("Студент уже записан на курс");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        enrollment.setEnrolledAt(Instant.now());
        enrollment = enrollments.save(enrollment);
        return new EnrollmentView(enrollment.getId(), courseId, studentId, enrollment.getEnrolledAt());
    }

    @Transactional
    public void withdraw(long courseId, long studentId) {
        Enrollment enrollment = enrollments.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> PlatformException.missing("Запись студента на курс не найдена"));
        enrollments.delete(enrollment);
    }

    public List<UserView> students(long courseId) {
        courses.course(courseId);
        return enrollments.findByCourseIdOrderById(courseId).stream()
                .map(Enrollment::getStudent).map(PeopleService::view).toList();
    }

    public List<CourseSummary> courses(long studentId) {
        people.user(studentId);
        return enrollments.findByStudentIdOrderById(studentId).stream()
                .map(Enrollment::getCourse).map(CourseService::summary).toList();
    }

    User enrolledStudent(long courseId, long studentId) {
        User student = people.withRole(studentId, Role.STUDENT, "Операция доступна только студенту");
        if (!enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw PlatformException.conflict("Сначала запишитесь на курс");
        }
        return student;
    }
}
