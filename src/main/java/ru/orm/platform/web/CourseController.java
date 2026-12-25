package ru.orm.platform.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.service.CourseService;
import ru.orm.platform.service.ContentService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService course;
    private final ContentService content;

    @GetMapping("/courses")
    public List<CourseSummary> list() {
        return course.list();
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseSummary create(@Valid @RequestBody CourseInput input) {
        return course.create(input);
    }

    @GetMapping("/courses/{id}")
    public CourseView get(@PathVariable long id) {
        return course.get(id);
    }

    @PutMapping("/courses/{id}")
    public CourseSummary update(@PathVariable long id, @Valid @RequestBody CourseInput input) {
        return course.update(id, input);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        course.delete(id);
    }

    @PostMapping("/courses/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleView createModule(@PathVariable long id, @Valid @RequestBody ModuleInput input) {
        return content.createModule(id, input);
    }

    @GetMapping("/modules/{id}")
    public ModuleView getModule(@PathVariable long id) {
        return content.getModule(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleView updateModule(@PathVariable long id, @Valid @RequestBody ModuleInput input) {
        return content.updateModule(id, input);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable long id) {
        content.deleteModule(id);
    }

    @PostMapping("/modules/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonView createLesson(@PathVariable long id, @Valid @RequestBody LessonInput input) {
        return content.createLesson(id, input);
    }

    @GetMapping("/lessons/{id}")
    public LessonView getLesson(@PathVariable long id) {
        return content.getLesson(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonView updateLesson(@PathVariable long id, @Valid @RequestBody LessonInput input) {
        return content.updateLesson(id, input);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable long id) {
        content.deleteLesson(id);
    }

    @PostMapping("/lessons/{id}/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialView createMaterial(@PathVariable long id, @Valid @RequestBody MaterialInput input) {
        return content.createMaterial(id, input);
    }

    @GetMapping("/materials/{id}")
    public MaterialView getMaterial(@PathVariable long id) {
        return content.getMaterial(id);
    }

    @PutMapping("/materials/{id}")
    public MaterialView updateMaterial(@PathVariable long id, @Valid @RequestBody MaterialInput input) {
        return content.updateMaterial(id, input);
    }

    @DeleteMapping("/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaterial(@PathVariable long id) {
        content.deleteMaterial(id);
    }
}
