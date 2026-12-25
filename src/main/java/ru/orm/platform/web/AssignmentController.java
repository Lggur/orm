package ru.orm.platform.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.orm.platform.dto.LearningData.*;
import ru.orm.platform.service.AssignmentService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentService assignment;

    @PostMapping("/lessons/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentView create(@PathVariable long id, @Valid @RequestBody AssignmentInput input) {
        return assignment.create(id, input);
    }

    @GetMapping("/assignments/{id}")
    public AssignmentView get(@PathVariable long id) {
        return assignment.get(id);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentView update(@PathVariable long id, @Valid @RequestBody AssignmentInput input) {
        return assignment.update(id, input);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id, @RequestParam long teacherId) {
        assignment.delete(id, teacherId);
    }

    @PostMapping("/assignments/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionView submit(@PathVariable long id, @Valid @RequestBody SubmissionInput input) {
        return assignment.submit(id, input);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionView> submissions(@PathVariable long id) {
        return assignment.assignmentSubmissions(id);
    }

    @PutMapping("/submissions/{id}/grade")
    public SubmissionView grade(@PathVariable long id, @Valid @RequestBody GradeInput input) {
        return assignment.grade(id, input);
    }

    @GetMapping("/users/{id}/submissions")
    public List<SubmissionView> studentSubmissions(@PathVariable long id) {
        return assignment.studentSubmissions(id);
    }

    @GetMapping("/users/{id}/assignments")
    public List<AssignmentView> studentAssignments(@PathVariable long id) {
        return assignment.studentAssignments(id);
    }
}
