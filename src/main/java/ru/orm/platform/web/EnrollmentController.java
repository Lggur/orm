package ru.orm.platform.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.dto.LearningData.*;
import ru.orm.platform.service.EnrollmentService;
import ru.orm.platform.service.ReviewService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollment;
    private final ReviewService review;

    @PostMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentView enroll(@PathVariable long id, @RequestParam long user) {
        return enrollment.enroll(id, user);
    }

    @DeleteMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@PathVariable long id, @RequestParam long user) {
        enrollment.withdraw(id, user);
    }

    @GetMapping("/courses/{id}/students")
    public List<UserView> students(@PathVariable long id) {
        return enrollment.students(id);
    }

    @GetMapping("/users/{id}/courses")
    public List<CourseSummary> courses(@PathVariable long id) {
        return enrollment.courses(id);
    }

    @GetMapping("/courses/{id}/reviews")
    public List<ReviewView> reviews(@PathVariable long id) {
        return review.list(id);
    }

    @PutMapping("/courses/{id}/reviews/{studentId}")
    public ReviewView putReview(@PathVariable long id, @PathVariable long studentId, @Valid @RequestBody ReviewInput input) {
        return review.put(id, studentId, input);
    }

    @DeleteMapping("/courses/{id}/reviews/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable long id, @PathVariable long studentId) {
        review.delete(id, studentId);
    }
}
