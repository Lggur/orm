package ru.orm.platform.dto;

import jakarta.validation.constraints.*;

import java.time.Instant;

public final class LearningData {
    private LearningData() {}

    public record EnrollmentView(long id, long courseId, long studentId, Instant enrolledAt) {}

    public record AssignmentInput(@NotNull @Positive Long teacherId,
                                  @NotBlank @Size(max = 200) String title,
                                  @NotBlank @Size(max = 4000) String description,
                                  Instant dueAt,
                                  @NotNull @Positive Integer maxScore) {}

    public record AssignmentView(long id, long lessonId, String title, String description,
                                 Instant dueAt, int maxScore) {}

    public record SubmissionInput(@NotNull @Positive Long studentId,
                                  @NotBlank @Size(max = 16000) String content) {}

    public record GradeInput(@NotNull @Positive Long teacherId,
                             @NotNull @PositiveOrZero Integer score,
                             @Size(max = 4000) String feedback) {}

    public record SubmissionView(long id, long assignmentId, long studentId, String content,
                                 Instant submittedAt, Integer score, String feedback) {}

    public record ReviewInput(@NotNull @Min(1) @Max(5) Integer rating, @Size(max = 4000) String comment) {}

    public record ReviewView(long id, long courseId, long studentId, int rating, String comment, Instant createdAt) {}
}
