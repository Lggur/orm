const catalog = document.querySelector('#catalog');
const coursePanel = document.querySelector('#course');
const student = document.querySelector('#student');
const status = document.querySelector('#status');
let activeCourse;
let revision = 0;

function element(tag, text) {
    const node = document.createElement(tag);
    if (text !== undefined) node.textContent = text;
    return node;
}

async function request(path, method = 'GET', body) {
    const options = { method };
    if (body !== undefined) {
        options.headers = { 'Content-Type': 'application/json' };
        options.body = JSON.stringify(body);
    }
    const response = await fetch('/api' + path, options);
    if (!response.ok) {
        const problem = await response.json().catch(() => ({}));
        throw new Error(problem.errors?.map(error => error.message).join('. ')
            || problem.detail || 'Не удалось выполнить запрос');
    }
    return response.status === 204 ? undefined : response.json();
}

async function run(action) {
    status.textContent = '';
    try {
        await action();
    } catch (error) {
        status.textContent = error instanceof TypeError ? 'Не удалось связаться с платформой.' : error.message;
    }
}

function button(text, action) {
    const control = element('button', text);
    control.type = 'button';
    control.addEventListener('click', () => run(async () => {
        control.disabled = true;
        try {
            await action();
        } finally {
            control.disabled = false;
        }
    }));
    return control;
}

function lazyDetails(title, load) {
    const details = element('details');
    details.append(element('summary', title));
    details.addEventListener('toggle', () => {
        if (!details.open || details.dataset.loaded) return;
        details.dataset.loaded = 'true';
        run(async () => {
            try {
                await load(details);
            } catch (error) {
                delete details.dataset.loaded;
                throw error;
            }
        });
    });
    return details;
}

function form(text, action) {
    const panel = element('form');
    const submit = element('button', text);
    panel.append(submit);
    panel.addEventListener('submit', event => {
        event.preventDefault();
        run(async () => {
            submit.disabled = true;
            try {
                await action(panel);
            } finally {
                submit.disabled = false;
            }
        });
    });
    return panel;
}

function assignmentDetails(id, studentId, submissions) {
    return lazyDetails('Задание', async details => {
        const assignment = await request('/assignments/' + id);
        details.querySelector('summary').textContent = assignment.title;
        details.append(element('p', assignment.description), element('p', 'Максимальный балл — ' + assignment.maxScore));
        if (assignment.dueAt) {
            details.append(element('p', 'Срок сдачи — ' + new Date(assignment.dueAt).toLocaleString('ru')));
        }
        const submission = submissions.find(item => item.assignmentId === id);
        if (submission) {
            details.append(element('p', submission.score === null ? 'Решение на проверке' : 'Оценка — ' + submission.score));
            if (submission.feedback) details.append(element('p', submission.feedback));
        } else if (studentId) {
            const input = element('textarea');
            input.required = true;
            input.maxLength = 16000;
            const label = element('label', 'Решение');
            label.append(input);
            const panel = form('Отправить решение', async () => {
                await request('/assignments/' + id + '/submit', 'POST', { studentId, content: input.value });
                panel.replaceWith(element('p', 'Решение отправлено на проверку.'));
            });
            panel.prepend(label);
            details.append(panel);
        }
    });
}

function quizDetails(id, studentId) {
    return lazyDetails('Тест модуля', async details => {
        const quiz = await request('/quizzes/' + id);
        details.querySelector('summary').textContent = quiz.title;
        const panel = form('Завершить тест', async current => {
            const data = new FormData(current);
            const answers = Object.fromEntries(quiz.questions.map(question =>
                [question.id, data.getAll(String(question.id)).map(Number)]));
            const result = await request('/quizzes/' + id + '/attempts', 'POST', { studentId, answers });
            status.textContent = 'Результат теста — ' + result.score + ' из ' + result.maxScore;
        });
        for (const question of quiz.questions) {
            const field = element('fieldset');
            field.disabled = !studentId;
            field.append(element('legend', question.text));
            for (const option of question.options) {
                const label = element('label', option.text);
                const input = element('input');
                input.name = question.id;
                input.value = option.id;
                input.type = question.type === 'SINGLE_CHOICE' ? 'radio' : 'checkbox';
                label.prepend(input);
                field.append(label, element('br'));
            }
            panel.insertBefore(field, panel.lastChild);
        }
        panel.lastChild.disabled = !studentId;
        details.append(panel);
    });
}

function moduleSection(module, studentId, submissions) {
    const section = element('section');
    section.append(element('h3', module.title));
    for (const lesson of module.lessons) {
        section.append(element('h4', lesson.title));
        if (lesson.content) section.append(element('p', lesson.content));
        for (const material of lesson.materials) {
            const url = new URL(material.url, location.origin);
            if (!url || !['http:', 'https:'].includes(url.protocol)) continue;
            const link = element('a', material.title);
            link.href = url.href;
            const paragraph = element('p');
            paragraph.append(link);
            section.append(paragraph);
        }
        for (const id of lesson.assignmentIds) section.append(assignmentDetails(id, studentId, submissions));
    }
    if (module.quizId) section.append(quizDetails(module.quizId, studentId));
    return section;
}

async function showCourse(id) {
    activeCourse = id;
    const current = ++revision;
    const studentId = Number(student.value);
    const [data, enrollments, submissions] = await Promise.all([
        request('/courses/' + id),
        studentId ? request('/users/' + studentId + '/courses') : [],
        studentId ? request('/users/' + studentId + '/submissions') : []
    ]);
    if (current !== revision) return;
    const enrolled = enrollments.some(item => item.id === id);
    const { course, modules } = data;
    coursePanel.replaceChildren(element('h2', course.title), element('p', course.description || ''),
        element('p', course.category.name + ' · ' + course.teacherName));
    if (studentId) {
        const enroll = button(enrolled ? 'Отписаться' : 'Записаться', async () => {
            await request('/courses/' + id + '/enroll?user=' + studentId, enrolled ? 'DELETE' : 'POST');
            if (current === revision) await showCourse(id);
            status.textContent = enrolled ? 'Запись отменена.' : 'Вы записаны на курс.';
        });
        enroll.className = 'enroll';
        coursePanel.append(enroll);
    }
    for (const module of modules) coursePanel.append(moduleSection(module, enrolled ? studentId : 0, submissions));
    for (const control of catalog.children) control.setAttribute('aria-current', String(Number(control.value) === id));
}

student.addEventListener('change', () => run(() => activeCourse ? showCourse(activeCourse) : Promise.resolve()));

run(async () => {
    const [courses, users] = await Promise.all([request('/courses'), request('/users')]);
    for (const user of users.filter(item => item.role === 'STUDENT')) {
        student.add(new Option(user.name, user.id));
    }
    for (const course of courses) {
        const control = button(course.title, () => showCourse(course.id));
        control.value = course.id;
        catalog.append(control);
    }
    if (courses.length) await showCourse(courses[0].id);
    else coursePanel.replaceChildren(element('p', 'В каталоге пока нет курсов.'));
});
