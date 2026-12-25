package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.LearningData.ReviewInput;
import ru.orm.platform.dto.LearningData.ReviewView;
import ru.orm.platform.entity.CourseReview;
import ru.orm.platform.repository.CourseReviewRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {
    private final CourseReviewRepository reviews;
    private final CourseService courses;
    private final EnrollmentService enrollments;

    public List<ReviewView> list(long courseId) {
        courses.course(courseId);
        return reviews.findByCourseIdOrderById(courseId).stream().map(ReviewService::view).toList();
    }

    @Transactional
    public ReviewView put(long courseId, long studentId, ReviewInput input) {
        CourseReview review = reviews.findByCourseIdAndStudentId(courseId, studentId).orElseGet(CourseReview::new);
        if (review.getId() == null) {
            review.setCourse(courses.course(courseId));
            review.setStudent(enrollments.enrolledStudent(courseId, studentId));
            review.setCreatedAt(Instant.now());
        }
        review.setRating(input.rating());
        review.setComment(input.comment());
        return view(reviews.save(review));
    }

    @Transactional
    public void delete(long courseId, long studentId) {
        reviews.delete(reviews.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> PlatformException.missing("Отзыв студента не найден")));
    }

    private static ReviewView view(CourseReview review) {
        return new ReviewView(review.getId(), review.getCourse().getId(), review.getStudent().getId(),
                review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
