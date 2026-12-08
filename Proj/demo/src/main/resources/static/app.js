const API = '/api';

const message = document.getElementById('message');
const tree = document.getElementById('tree');
const courseSelect = document.querySelector('#chapterForm select');
const chapterSelect = document.querySelector('#topicForm select');

// Small helper that creates an element with text and optional class
function el(tag, text, className) {
    const node = document.createElement(tag);
    if (text !== undefined && text !== null) node.textContent = text;
    if (className) node.className = className;
    return node;
}

function showMessage(text, isError = false) {
    message.textContent = text;
    message.style.color = isError ? '#b00020' : '#1b7a2f';
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: { 'Content-Type': 'application/json' },
        ...options
    });
    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.message || error.error || response.statusText);
    }
    return response.json();
}

// ---------- VIEW ----------
async function loadTree() {
    const courses = await request(`${API}/courses`);
    tree.replaceChildren();
    courseSelect.replaceChildren();
    chapterSelect.replaceChildren();

    if (courses.length === 0) {
        tree.append(el('p', 'No courses yet. Add one using the form.'));
    }

    for (const course of courses) {
        courseSelect.append(new Option(course.name, course.id));
        tree.append(renderCourse(course));
        for (const chapter of course.chapters) {
            chapterSelect.append(new Option(`${course.name} / ${chapter.title}`, chapter.id));
        }
    }
}

function renderCourse(course) {
    const card = el('div', null, 'card course');

    const header = el('div', null, 'course-header');
    header.append(el('h3', course.name));
    const summaryButton = el('button', 'Summary', 'secondary');
    header.append(summaryButton);
    card.append(header);

    if (course.description) card.append(el('p', course.description));

    const chapters = el('ul');
    for (const chapter of course.chapters) {
        const chapterItem = el('li');
        chapterItem.append(el('strong', chapter.title));

        const topics = el('ul');
        for (const topic of chapter.topics) {
            const topicItem = el('li');
            topicItem.append(el('span', topic.name));
            topicItem.append(el('span',
                ` — difficulty ${topic.difficulty}/5, ${topic.studyMinutes} min`, 'topic-meta'));
            if (topic.link) {
                const link = el('a', ' [link]');
                link.href = topic.link;
                link.target = '_blank';
                topicItem.append(link);
            }
            if (topic.note) topicItem.append(el('div', topic.note, 'topic-note'));
            topics.append(topicItem);
        }
        chapterItem.append(topics);
        chapters.append(chapterItem);
    }
    card.append(chapters);

    const summaryBox = el('div', null, 'summary');
    card.append(summaryBox);
    summaryButton.addEventListener('click', () => toggleSummary(course.id, summaryBox));

    return card;
}

// ---------- SUMMARY ----------
async function toggleSummary(courseId, box) {
    if (box.childElementCount > 0) {
        box.replaceChildren();
        return;
    }
    const s = await request(`${API}/courses/${courseId}/summary`);

    const hours = (s.totalStudyMinutes / 60).toFixed(1);
    box.append(el('p',
        `${s.chapterCount} chapters, ${s.topicCount} topics, ` +
        `${s.totalStudyMinutes} min (${hours} h) of study, ` +
        `average difficulty ${s.averageDifficulty}` +
        (s.hardestTopic ? `, hardest topic: ${s.hardestTopic}` : '')));

    const table = el('table');
    const head = el('tr');
    ['Chapter', 'Topics', 'Minutes', 'Avg. difficulty'].forEach(h => head.append(el('th', h)));
    table.append(head);
    for (const c of s.chapters) {
        const row = el('tr');
        [c.title, c.topicCount, c.totalStudyMinutes, c.averageDifficulty]
            .forEach(v => row.append(el('td', v)));
        table.append(row);
    }
    box.append(table);
}

// ---------- ADD ----------
function formData(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function onSubmit(formId, buildRequest) {
    const form = document.getElementById(formId);
    form.addEventListener('submit', async event => {
        event.preventDefault();
        try {
            const { url, body } = buildRequest(formData(form));
            await request(url, { method: 'POST', body: JSON.stringify(body) });
            form.reset();
            showMessage('Saved!');
            await loadTree();
        } catch (e) {
            showMessage(e.message, true);
        }
    });
}

onSubmit('courseForm', d => ({
    url: `${API}/courses`,
    body: { name: d.name, description: d.description }
}));

onSubmit('chapterForm', d => ({
    url: `${API}/courses/${d.courseId}/chapters`,
    body: { title: d.title }
}));

onSubmit('topicForm', d => ({
    url: `${API}/chapters/${d.chapterId}/topics`,
    body: {
        name: d.name,
        note: d.note,
        link: d.link,
        difficulty: Number(d.difficulty),
        studyMinutes: Number(d.studyMinutes)
    }
}));

loadTree().catch(e => showMessage(e.message, true));
