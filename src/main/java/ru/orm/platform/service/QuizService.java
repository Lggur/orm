package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.QuizData.*;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.QuizRepository;
import ru.orm.platform.repository.QuizSubmissionRepository;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static ru.orm.platform.service.Entities.require;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository results;
    private final ContentService content;
    private final EnrollmentService enrollments;
    private final PeopleService people;

    public QuizView get(long id) {
        return view(quiz(id));
    }

    @Transactional
    public QuizView create(long moduleId, QuizInput input) {
        CourseModule module = content.module(moduleId);
        if (quizzes.existsByModuleId(moduleId)) {
            throw PlatformException.conflict("В модуле уже есть тест");
        }
        Quiz quiz = new Quiz();
        quiz.setModule(module);
        apply(quiz, input);
        return view(quizzes.save(quiz));
    }

    @Transactional
    public QuizView update(long id, QuizInput input) {
        Quiz quiz = lockedQuiz(id);
        if (!quiz.getResults().isEmpty()) {
            throw PlatformException.conflict("Тест с сохранёнными результатами нельзя изменить");
        }
        apply(quiz, input);
        quizzes.flush();
        return view(quiz);
    }

    @Transactional
    public void delete(long id) {
        quizzes.delete(lockedQuiz(id));
    }

    @Transactional
    public ResultView take(long id, AttemptInput input) {
        Quiz quiz = lockedQuiz(id);
        User student = enrollments.enrolledStudent(quiz.getModule().getCourse().getId(), input.studentId());
        Set<Long> questionIds = quiz.getQuestions().stream().map(Question::getId).collect(Collectors.toSet());
        if (!questionIds.containsAll(input.answers().keySet())) {
            throw PlatformException.invalid("Ответ содержит вопрос из другого теста");
        }
        int score = quiz.getQuestions().stream()
                .mapToInt(question -> score(question, input.answers().getOrDefault(question.getId(), Set.of())))
                .sum();
        QuizSubmission result = new QuizSubmission();
        result.setQuiz(quiz);
        result.setStudent(student);
        result.setScore(score);
        result.setMaxScore(questionIds.size());
        result.setTakenAt(Instant.now());
        return view(results.save(result));
    }

    public List<ResultView> quizResults(long id) {
        quiz(id);
        return results.findByQuizIdOrderById(id).stream().map(QuizService::view).toList();
    }

    public List<ResultView> studentResults(long studentId) {
        people.user(studentId);
        return results.findByStudentIdOrderById(studentId).stream().map(QuizService::view).toList();
    }

    private Quiz quiz(long id) {
        return require(quizzes, id, "тест");
    }

    private Quiz lockedQuiz(long id) {
        return quizzes.lockById(id).orElseThrow(() -> PlatformException.missing("Тест с ID " + id + " не найден"));
    }

    private static int score(Question question, Set<Long> selected) {
        Set<Long> known = question.getOptions().stream().map(AnswerOption::getId).collect(Collectors.toSet());
        Set<Long> correct = question.getOptions().stream().filter(AnswerOption::isCorrect)
                .map(AnswerOption::getId).collect(Collectors.toSet());
        return QuizScoring.score(question.getType(), known, correct, selected);
    }

    private static void apply(Quiz quiz, QuizInput input) {
        quiz.setTitle(input.title().strip());
        quiz.getQuestions().clear();
        for (QuestionInput source : input.questions()) {
            QuizScoring.validateKey(source.type(), source.options().stream().filter(OptionInput::correct).count());
            Question question = new Question();
            question.setQuiz(quiz);
            question.setText(source.text());
            question.setType(source.type());
            for (OptionInput optionInput : source.options()) {
                AnswerOption option = new AnswerOption();
                option.setQuestion(question);
                option.setText(optionInput.text());
                option.setCorrect(optionInput.correct());
                question.getOptions().add(option);
            }
            quiz.getQuestions().add(question);
        }
    }

    private static QuizView view(Quiz quiz) {
        return new QuizView(quiz.getId(), quiz.getModule().getId(), quiz.getTitle(), quiz.getQuestions().stream()
                .map(question -> new QuestionView(question.getId(), question.getText(), question.getType(),
                        question.getOptions().stream().map(option -> new OptionView(option.getId(), option.getText()))
                                .toList()))
                .toList());
    }

    private static ResultView view(QuizSubmission result) {
        return new ResultView(result.getId(), result.getQuiz().getId(), result.getStudent().getId(),
                result.getScore(), result.getMaxScore(), result.getTakenAt());
    }
}
