package ru.orm.platform.service;

import org.junit.jupiter.api.Test;
import ru.orm.platform.entity.QuestionType;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuizScoringTest {
    private static final Set<Long> OPTIONS = Set.of(1L, 2L, 3L);

    @Test
    void singleChoiceExactMatch() {
        assertThat(QuizScoring.score(QuestionType.SINGLE_CHOICE, OPTIONS, Set.of(1L), Set.of(1L))).isOne();
    }

    @Test
    void wrongOptionScoresZero() {
        assertThat(QuizScoring.score(QuestionType.SINGLE_CHOICE, OPTIONS, Set.of(1L), Set.of(2L))).isZero();
    }

    @Test
    void unansweredQuestionScoresZero() {
        assertThat(QuizScoring.score(QuestionType.SINGLE_CHOICE, OPTIONS, Set.of(1L), Set.of())).isZero();
    }

    @Test
    void multipleChoiceExactMatch() {
        assertThat(QuizScoring.score(QuestionType.MULTIPLE_CHOICE, OPTIONS, Set.of(1L, 2L), Set.of(2L, 1L))).isOne();
    }

    @Test
    void incompleteMultipleChoiceScoresZero() {
        assertThat(QuizScoring.score(QuestionType.MULTIPLE_CHOICE, OPTIONS, Set.of(1L, 2L), Set.of(1L))).isZero();
    }

    @Test
    void foreignOptionRejected() {
        assertThatThrownBy(() -> QuizScoring.score(QuestionType.MULTIPLE_CHOICE, OPTIONS, Set.of(1L), Set.of(99L)))
                .isInstanceOf(PlatformException.class);
    }

    @Test
    void multipleAnswersForSingleChoiceRejected() {
        assertThatThrownBy(() -> QuizScoring.score(QuestionType.SINGLE_CHOICE, OPTIONS, Set.of(1L), Set.of(1L, 2L)))
                .isInstanceOf(PlatformException.class);
    }

    @Test
    void questionRequiresCorrectOption() {
        assertThatThrownBy(() -> QuizScoring.validateKey(QuestionType.MULTIPLE_CHOICE, 0))
                .isInstanceOf(PlatformException.class);
    }
}
