package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.*;

import java.net.URI;

import static ru.orm.platform.service.Entities.require;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentService {
    private final CourseService courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final MaterialRepository materials;

    public ModuleView getModule(long id) {
        return view(module(id));
    }

    @Transactional
    public ModuleView createModule(long courseId, ModuleInput input) {
        CourseModule module = new CourseModule();
        module.setCourse(courses.course(courseId));
        apply(module, input);
        return view(modules.save(module));
    }

    @Transactional
    public ModuleView updateModule(long id, ModuleInput input) {
        CourseModule module = module(id);
        apply(module, input);
        return view(module);
    }

    @Transactional
    public void deleteModule(long id) {
        modules.delete(module(id));
    }

    public LessonView getLesson(long id) {
        return view(lesson(id));
    }

    @Transactional
    public LessonView createLesson(long moduleId, LessonInput input) {
        Lesson lesson = new Lesson();
        lesson.setModule(module(moduleId));
        apply(lesson, input);
        return view(lessons.save(lesson));
    }

    @Transactional
    public LessonView updateLesson(long id, LessonInput input) {
        Lesson lesson = lesson(id);
        apply(lesson, input);
        return view(lesson);
    }

    @Transactional
    public void deleteLesson(long id) {
        lessons.delete(lesson(id));
    }

    public MaterialView getMaterial(long id) {
        return view(material(id));
    }

    @Transactional
    public MaterialView createMaterial(long lessonId, MaterialInput input) {
        Material material = new Material();
        material.setLesson(lesson(lessonId));
        apply(material, input);
        return view(materials.save(material));
    }

    @Transactional
    public MaterialView updateMaterial(long id, MaterialInput input) {
        Material material = material(id);
        apply(material, input);
        return view(material);
    }

    @Transactional
    public void deleteMaterial(long id) {
        materials.delete(material(id));
    }

    CourseModule module(long id) {
        return require(modules, id, "модуль");
    }

    Lesson lesson(long id) {
        return require(lessons, id, "урок");
    }

    private Material material(long id) {
        return require(materials, id, "материал");
    }

    static ModuleView view(CourseModule module) {
        Quiz quiz = module.getQuiz();
        return new ModuleView(module.getId(), module.getTitle(), module.getPosition(),
                module.getLessons().stream().map(ContentService::view).toList(), quiz == null ? null : quiz.getId());
    }

    private static LessonView view(Lesson lesson) {
        return new LessonView(lesson.getId(), lesson.getTitle(), lesson.getPosition(), lesson.getContent(),
                lesson.getMaterials().stream().map(ContentService::view).toList(),
                lesson.getAssignments().stream().map(Assignment::getId).toList());
    }

    private static MaterialView view(Material material) {
        return new MaterialView(material.getId(), material.getTitle(), material.getUrl());
    }

    private static void apply(CourseModule module, ModuleInput input) {
        module.setTitle(input.title().strip());
        module.setPosition(input.position());
    }

    private static void apply(Lesson lesson, LessonInput input) {
        lesson.setTitle(input.title().strip());
        lesson.setPosition(input.position());
        lesson.setContent(input.content());
    }

    private static void apply(Material material, MaterialInput input) {
        material.setTitle(input.title().strip());
        String url = input.url().strip();
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException exception) {
            throw PlatformException.invalid("Укажите корректную ссылку на материал");
        }
        if (uri.getHost() == null || !("https".equalsIgnoreCase(uri.getScheme())
                || "http".equalsIgnoreCase(uri.getScheme()))) {
            throw PlatformException.invalid("Ссылка на материал должна использовать HTTP или HTTPS");
        }
        material.setUrl(url);
    }
}
