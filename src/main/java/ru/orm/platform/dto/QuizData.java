package ru.orm.platform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ru.orm.platform.entity.QuestionType;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuizData {
    private QuizData() {}

    public record OptionInput(@NotBlank @Size(max = 4000) String text, boolean correct) {}

    public record QuestionInput(@NotBlank @Size(max = 4000) String text, @NotNull QuestionType type,
                                @NotNull @Size(min = 2, max = 20) List<@NotNull @Valid OptionInput> options) {}

    public record QuizInput(@NotBlank @Size(max = 200) String title,
                            @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid QuestionInput> questions) {}

    public record OptionView(long id, String text) {}

    public record QuestionView(long id, String text, QuestionType type, List<OptionView> options) {}

    public record QuizView(long id, long moduleId, String title, List<QuestionView> questions) {}

    public record AttemptInput(@NotNull @Positive Long studentId,
                               @NotNull @Size(max = 100)
                               Map<@Positive Long, @NotNull @Size(max = 20) Set<@NotNull @Positive Long>> answers) {}

    public record ResultView(long id, long quizId, long studentId, int score, int maxScore, Instant takenAt) {}
}
