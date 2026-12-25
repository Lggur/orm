package ru.orm.platform.service;

import ru.orm.platform.entity.QuestionType;

import java.util.Set;

final class QuizScoring {
    private QuizScoring() {}

    static void validateKey(QuestionType type, long correctCount) {
        if (correctCount == 0 || type == QuestionType.SINGLE_CHOICE && correctCount != 1) {
            throw PlatformException.invalid("Укажите допустимое число правильных вариантов");
        }
    }

    static int score(QuestionType type, Set<Long> known, Set<Long> correct, Set<Long> selected) {
        if (!known.containsAll(selected)) {
            throw PlatformException.invalid("Выбранный вариант не принадлежит вопросу");
        }
        if (type == QuestionType.SINGLE_CHOICE && selected.size() > 1) {
            throw PlatformException.invalid("Для этого вопроса можно выбрать один вариант");
        }
        return correct.equals(selected) ? 1 : 0;
    }
}
