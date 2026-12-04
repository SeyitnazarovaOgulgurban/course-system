import { api } from './common.js';

const rows = document.querySelector('#course-rows');
const table = document.querySelector('#table-wrap');
const count = document.querySelector('#course-count');
const status = document.querySelector('#list-state');
const title = document.querySelector('#state-title');
const detail = document.querySelector('#state-detail');
const live = document.querySelector('#list-live');
const refresh = document.querySelector('#refresh');
const retry = document.querySelector('#retry');
const back = document.querySelector('#back-login');
const directory = document.querySelector('#directory');
const states = {
  loading: ['正在加载课程…', '正在读取课程与剩余名额。'],
  empty: ['暂无可选课程', '目前没有剩余名额，可稍后刷新列表。'],
  expired: ['请先登录', '需要重新登录，即将返回登录页。'],
  error: ['课程加载失败', '服务器内部错误，请稍后重试。'],
  network: ['暂时无法获取课程', '请检查网络连接后重新加载。']
};

let requestGeneration = 0;
let redirectTimer;

function setState(kind) {
  const [heading, description] = states[kind];
  rows.replaceChildren();
  table.hidden = true;
  count.hidden = kind !== 'empty';
  if (kind === 'empty') count.textContent = '0 门';
  title.textContent = heading;
  detail.textContent = description;
  live.textContent = heading + ' ' + description;
  status.dataset.kind = kind;
  status.hidden = false;
  retry.hidden = kind !== 'network' && kind !== 'error';
  back.hidden = kind !== 'expired';
}

function cell(label, value, className = '') {
  const td = document.createElement('td');
  td.dataset.label = label;
  td.className = className;
  const span = document.createElement('span');
  span.textContent = String(value);
  td.append(span);
  return td;
}

function validCourse(course) {
  return course && ['courseId', 'courseName', 'teacherName'].every(k => typeof course[k] === 'string')
    && ['credits', 'capacity', 'remaining'].every(k => Number.isInteger(course[k]))
    && course.capacity >= 0 && course.remaining >= 0 && course.remaining <= course.capacity;
}

function renderCourses(courses) {
  if (!Array.isArray(courses) || !courses.every(validCourse)) throw new Error('Invalid course list');
  if (!courses.length) { setState('empty'); return; }
  const fragment = document.createDocumentFragment();
  for (const course of courses) {
    const tr = document.createElement('tr');
    const spare = cell('剩余名额', course.remaining, 'seats-cell');
    const meter = document.createElement('span');
    meter.className = 'seat-meter';
    meter.setAttribute('aria-hidden', 'true');
    const fill = document.createElement('i');
    fill.style.inlineSize = (course.capacity > 0 ? course.remaining / course.capacity * 100 : 0) + '%';
    meter.append(fill);
    spare.append(meter);
    tr.append(cell('课程编号', course.courseId, 'code-cell'), cell('课程名称', course.courseName, 'name-cell'),
      cell('教师姓名', course.teacherName), cell('学分', course.credits, 'number-cell'),
      cell('课程容量', course.capacity, 'number-cell'), spare);
    fragment.append(tr);
  }
  rows.replaceChildren(fragment);
  count.textContent = courses.length + ' 门';
  count.hidden = false;
  status.hidden = true;
  table.hidden = false;
  live.textContent = '已加载 ' + courses.length + ' 门可选课程。';
}

async function loadCourses() {
  const request = ++requestGeneration;
  clearTimeout(redirectTimer);
  setState('loading');
  directory.setAttribute('aria-busy', 'true');
  refresh.disabled = true;
  try {
    const result = await api('./api/courses');
    if (request !== requestGeneration) return;
    if (result.status === 200 && result.code === 'SUCCESS') renderCourses(result.data);
    else if (result.status === 401 && result.code === 'UNAUTHORIZED') {
      setState('expired');
      redirectTimer = setTimeout(() => location.replace('./index.html#session'), 1100);
    } else if (result.status === 500 && result.code === 'INTERNAL_ERROR') setState('error');
    else setState('network');
  } catch {
    if (request === requestGeneration) setState('network');
  } finally {
    if (request === requestGeneration) {
      directory.setAttribute('aria-busy', 'false');
      refresh.disabled = !back.hidden;
    }
  }
}

refresh.addEventListener('click', loadCourses);
retry.addEventListener('click', loadCourses);
window.addEventListener('pagehide', () => {
  requestGeneration++;
  clearTimeout(redirectTimer);
  setState('loading');
});
window.addEventListener('pageshow', event => { if (event.persisted) loadCourses(); });
loadCourses();
