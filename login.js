import { api } from './common.js';

const form = document.querySelector('#login-form');
const studentId = form.elements.studentId;
const password = form.elements.password;
const submit = document.querySelector('#login-button');
const error = document.querySelector('#login-error');
const sessionNote = document.querySelector('#session-note');

function clearProblem() {
  error.hidden = true;
  error.textContent = '';
  for (const input of [studentId, password]) {
    input.removeAttribute('aria-invalid');
    input.removeAttribute('aria-describedby');
  }
}

export function showLoginProblem(code) {
  clearProblem();
  sessionNote.hidden = true;
  const fields = [studentId, password];
  const blanks = fields.filter(input => !input.value.trim());
  if (code === 'INVALID_PARAMETER') {
    error.textContent = '学号和密码参数无效。请完整填写学号和密码。';
    for (const input of blanks) input.setAttribute('aria-invalid', 'true');
  } else if (code === 'INVALID_CREDENTIALS') {
    error.textContent = '学号或密码错误，请重新输入。';
    for (const input of fields) input.setAttribute('aria-invalid', 'true');
  } else if (code === 'INTERNAL_ERROR') {
    error.textContent = '服务器内部错误，请稍后重试。';
  } else {
    error.textContent = '暂时无法连接服务器，请稍后重试。';
  }
  for (const input of fields) input.setAttribute('aria-describedby', 'login-error');
  error.hidden = false;
  if (code === 'INVALID_PARAMETER' && blanks.length) blanks[0].focus();
  if (code === 'INVALID_CREDENTIALS') {
    password.value = '';
    password.focus();
  }
}

function setBusy(busy) {
  submit.disabled = busy;
  submit.textContent = busy ? '正在登录…' : '登录';
  form.setAttribute('aria-busy', String(busy));
}

function resetForm() {
  form.reset();
  clearProblem();
  setBusy(false);
  sessionNote.hidden = location.hash !== '#session';
}

resetForm();
window.addEventListener('pageshow', event => { if (event.persisted) resetForm(); });
form.addEventListener('input', clearProblem);
form.addEventListener('submit', async event => {
  event.preventDefault();
  if (submit.disabled) return;
  clearProblem();
  sessionNote.hidden = true;
  setBusy(true);
  try {
    const result = await api('./api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8' },
      body: new URLSearchParams({ studentId: studentId.value, password: password.value })
    });
    if (result.status === 200 && result.code === 'SUCCESS' && typeof result.data?.studentId === 'string' && typeof result.data?.studentName === 'string') {
      password.value = '';
      location.assign('./courses.html');
      return;
    }
    if (result.status === 400 && result.code === 'INVALID_PARAMETER') showLoginProblem(result.code);
    else if (result.status === 401 && result.code === 'INVALID_CREDENTIALS') showLoginProblem(result.code);
    else if (result.status === 500 && result.code === 'INTERNAL_ERROR') showLoginProblem(result.code);
    else showLoginProblem('UNAVAILABLE');
  } catch {
    showLoginProblem('UNAVAILABLE');
  } finally {
    setBusy(false);
  }
});
