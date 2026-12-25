package ru.orm.platform.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.orm.platform.dto.QuizData.*;
import ru.orm.platform.service.QuizService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quiz;

    @PostMapping("/modules/{id}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizView create(@PathVariable long id, @Valid @RequestBody QuizInput input) {
        return quiz.create(id, input);
    }

    @GetMapping("/quizzes/{id}")
    public QuizView get(@PathVariable long id) {
        return quiz.get(id);
    }

    @PutMapping("/quizzes/{id}")
    public QuizView update(@PathVariable long id, @Valid @RequestBody QuizInput input) {
        return quiz.update(id, input);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        quiz.delete(id);
    }

    @PostMapping("/quizzes/{id}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public ResultView take(@PathVariable long id, @Valid @RequestBody AttemptInput input) {
        return quiz.take(id, input);
    }

    @GetMapping("/quizzes/{id}/attempts")
    public List<ResultView> results(@PathVariable long id) {
        return quiz.quizResults(id);
    }

    @GetMapping("/users/{id}/quiz-results")
    public List<ResultView> studentResults(@PathVariable long id) {
        return quiz.studentResults(id);
    }
}
