import { getAuth } from './auth'

const BASE_URL = 'http://localhost:8080'
export const API_BASE_URL = BASE_URL

const buildHeaders = () => {
  const auth = getAuth()
  const headers = {}
  if (auth?.id) headers['X-User-Id'] = String(auth.id)
  if (auth?.username) headers['X-Username'] = auth.username
  return headers
}

const ensureOk = async (response) => {
  if (!response.ok) {
    const payload = await response.json().catch(() => null)
    throw new Error(payload?.message || '请求失败')
  }
  return response.json()
}

export async function fetchUser(role) {
  const auth = getAuth()
  if (auth) {
    return {
      name: auth.displayName || auth.username,
      roleLabel: auth.role === 'teacher' ? '教师' : auth.role === 'admin' ? '管理员' : '学生',
      avatar: auth.displayName ? auth.displayName.slice(0, 1) : '用',
      term: '2025-学年秋季学期'
    }
  }
  return { roleLabel: role === 'teacher' ? '教师' : role === 'admin' ? '管理员' : '学生' }
}

export async function fetchStudentDashboard() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/dashboard`, { headers: buildHeaders() })
  )
}

export async function fetchStudentAssignments() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/assignments`, { headers: buildHeaders() })
  )
}

export async function fetchStudentCourses() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/courses`, { headers: buildHeaders() })
  )
}

export async function createStudentSubmission(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/submissions`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function uploadStudentAttachment(file) {
  const form = new FormData()
  form.append('file', file)
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/upload`, {
      method: 'POST',
      headers: {
        ...buildHeaders()
      },
      body: form
    })
  )
}

export async function uploadTeacherAttachment(file) {
  const form = new FormData()
  form.append('file', file)
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/upload`, {
      method: 'POST',
      headers: {
        ...buildHeaders()
      },
      body: form
    })
  )
}

export async function joinStudentCourse(courseCode) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/join`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify({ courseCode })
    })
  )
}

export async function fetchStudentGrades() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/grades`, { headers: buildHeaders() })
  )
}

export async function fetchStudentAppealOptions() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/appeal-options`, { headers: buildHeaders() })
  )
}

export async function createStudentAppeal(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/appeals`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function uploadStudentAppealAttachment(file) {
  const form = new FormData()
  form.append('file', file)
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/upload`, {
      method: 'POST',
      headers: {
        ...buildHeaders()
      },
      body: form
    })
  )
}

export async function fetchStudentNotifications() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/student/notifications`, { headers: buildHeaders() })
  )
}

export async function fetchTeacherDashboard() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/dashboard`, { headers: buildHeaders() })
  )
}

export async function fetchTeacherAssignments() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/assignments`, { headers: buildHeaders() })
  )
}

export async function fetchTeacherAssignmentStats(assignmentId) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/assignment-stats?assignmentId=${assignmentId}`, {
      headers: buildHeaders()
    })
  )
}

export async function fetchTeacherAssignmentOptions() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/assignment-options`, { headers: buildHeaders() })
  )
}

export async function fetchTeacherSubmissionStatus(assignmentId) {
  return ensureOk(
    await fetch(
      `${BASE_URL}/api/teacher/submission-status?assignmentId=${assignmentId}`,
      { headers: buildHeaders() }
    )
  )
}

export async function fetchTeacherSubmissionDetail({ submissionId, assignmentId, studentId }) {
  const params = new URLSearchParams()
  if (submissionId) params.set('submissionId', submissionId)
  if (assignmentId) params.set('assignmentId', assignmentId)
  if (studentId) params.set('studentId', studentId)
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/submission-detail?${params.toString()}`, {
      headers: buildHeaders()
    })
  )
}

export async function saveTeacherGrade(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/grade`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function fetchTeacherRubric(assignmentId) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/rubric?assignmentId=${assignmentId}`, {
      headers: buildHeaders()
    })
  )
}

export async function saveTeacherRubric(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/rubric`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function fetchTeacherCourses() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/courses`, { headers: buildHeaders() })
  )
}

export async function fetchTeacherAppeals() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/appeals`, { headers: buildHeaders() })
  )
}

export async function resolveTeacherAppeal(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/appeals/resolve`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function createTeacherAssignment(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/teacher/assignments`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function fetchAdminDashboard() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/dashboard`, { headers: buildHeaders() })
  )
}

export async function fetchAdminUsers() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/users`, { headers: buildHeaders() })
  )
}

export async function createAdminUser(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/users`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function deleteAdminUser(username) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/users/${encodeURIComponent(username)}`, {
      method: 'DELETE',
      headers: buildHeaders()
    })
  )
}

export async function fetchAdminCourses() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/courses`, { headers: buildHeaders() })
  )
}

export async function fetchAdminTeachers() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/teachers`, { headers: buildHeaders() })
  )
}

export async function createAdminCourse(payload) {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/courses`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...buildHeaders()
      },
      body: JSON.stringify(payload)
    })
  )
}

export async function fetchAdminLogs() {
  return ensureOk(
    await fetch(`${BASE_URL}/api/admin/logs`, { headers: buildHeaders() })
  )
}
