package ru.orm.platform.dto;

import jakarta.validation.constraints.*;
import ru.orm.platform.entity.Role;

import java.util.List;
import java.util.Set;

public final class CatalogData {
    private CatalogData() {}

    public record UserInput(@NotBlank @Size(max = 200) String name,
                            @NotBlank @Email @Size(max = 254) String email,
                            @NotNull Role role) {}

    public record UserView(long id, String name, String email, Role role) {}

    public record ProfileInput(@Size(max = 4000) String bio, @Size(max = 2048) String avatarUrl) {}

    public record NamedInput(@NotBlank @Size(max = 200) String name) {}

    public record NamedView(long id, String name) {}

    public record CourseInput(@NotBlank @Size(max = 200) String title,
                              @Size(max = 4000) String description,
                              @NotNull @Positive Long categoryId,
                              @NotNull @Positive Long teacherId,
                              Set<@NotNull @Positive Long> tagIds) {}

    public record CourseSummary(long id, String title, String description, NamedView category,
                                long teacherId, String teacherName, List<NamedView> tags) {}

    public record CourseView(CourseSummary course, List<ModuleView> modules) {}

    public record ModuleInput(@NotBlank @Size(max = 200) String title, @PositiveOrZero int position) {}

    public record ModuleView(long id, String title, int position, List<LessonView> lessons, Long quizId) {}

    public record LessonInput(@NotBlank @Size(max = 200) String title,
                              @PositiveOrZero int position,
                              @Size(max = 16000) String content) {}

    public record LessonView(long id, String title, int position, String content,
                             List<MaterialView> materials, List<Long> assignmentIds) {}

    public record MaterialInput(@NotBlank @Size(max = 200) String title,
                                @NotBlank @Size(max = 2048) String url) {}

    public record MaterialView(long id, String title, String url) {}
}
