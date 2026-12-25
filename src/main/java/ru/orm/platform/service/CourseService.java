package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.CourseRepository;

import java.util.Comparator;
import java.util.List;

import static ru.orm.platform.service.Entities.require;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {
    private final CourseRepository courses;
    private final DictionaryService dictionaries;
    private final PeopleService people;

    public List<CourseSummary> list() {
        return courses.findAll(Sort.by("id")).stream().map(CourseService::summary).toList();
    }

    public CourseView get(long id) {
        Course course = course(id);
        return new CourseView(summary(course), course.getModules().stream().map(ContentService::view).toList());
    }

    @Transactional
    public CourseSummary create(CourseInput input) {
        Course course = new Course();
        apply(course, input);
        return summary(courses.save(course));
    }

    @Transactional
    public CourseSummary update(long id, CourseInput input) {
        Course course = course(id);
        apply(course, input);
        return summary(course);
    }

    @Transactional
    public void delete(long id) {
        courses.delete(course(id));
    }

    Course course(long id) {
        return require(courses, id, "курс");
    }

    static CourseSummary summary(Course course) {
        return new CourseSummary(course.getId(), course.getTitle(), course.getDescription(),
                DictionaryService.view(course.getCategory()), course.getTeacher().getId(),
                course.getTeacher().getName(), course.getTags().stream()
                        .map(DictionaryService::view).sorted(Comparator.comparingLong(NamedView::id)).toList());
    }

    private void apply(Course course, CourseInput input) {
        course.setTitle(input.title().strip());
        course.setDescription(input.description());
        course.setCategory(dictionaries.category(input.categoryId()));
        course.setTeacher(people.withRole(input.teacherId(), Role.TEACHER, "Курс должен вести преподаватель"));
        course.getTags().clear();
        if (input.tagIds() != null) {
            input.tagIds().stream().map(dictionaries::tag).forEach(course.getTags()::add);
        }
    }
}
