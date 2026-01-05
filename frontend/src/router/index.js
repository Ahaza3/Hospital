import { createRouter, createWebHistory } from 'vue-router'
import { getRoleFromAuth, isAuthed } from '../mock/auth'
import AppLayout from '../layouts/AppLayout.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import StudentDashboard from '../views/student/StudentDashboard.vue'
import StudentAssignList from '../views/student/StudentAssignList.vue'
import StudentSubmit from '../views/student/StudentSubmit.vue'
import StudentGradeList from '../views/student/StudentGradeList.vue'
import StudentAppeal from '../views/student/StudentAppeal.vue'
import StudentNotification from '../views/student/StudentNotification.vue'
import StudentJoinCourse from '../views/student/StudentJoinCourse.vue'
import TeacherDashboard from '../views/teacher/TeacherDashboard.vue'
import TeacherAssignList from '../views/teacher/TeacherAssignList.vue'
import TeacherAssignCreate from '../views/teacher/TeacherAssignCreate.vue'
import TeacherSubmissionStatus from '../views/teacher/TeacherSubmissionStatus.vue'
import TeacherGradeOnline from '../views/teacher/TeacherGradeOnline.vue'
import TeacherAppeal from '../views/teacher/TeacherAppeal.vue'
import AdminDashboard from '../views/admin/AdminDashboard.vue'
import AdminUserRole from '../views/admin/AdminUserRole.vue'
import AdminCourseClass from '../views/admin/AdminCourseClass.vue'
import AdminTermInit from '../views/admin/AdminTermInit.vue'
import AdminConfig from '../views/admin/AdminConfig.vue'
import AdminBackup from '../views/admin/AdminBackup.vue'
import AdminLog from '../views/admin/AdminLog.vue'

const routes = [
  {
    path: '/',
    component: AppLayout,
    children: [
      { path: '', redirect: '/login' },
      { path: 'login', component: LoginView, meta: { role: 'student' } },
      { path: 'register', component: RegisterView, meta: { role: 'student' } },
      { path: 'student/join', component: StudentJoinCourse, meta: { role: 'student' } },
      { path: 'student/dashboard', component: StudentDashboard, meta: { role: 'student' } },
      { path: 'student/assignments', component: StudentAssignList, meta: { role: 'student' } },
      { path: 'student/submit', component: StudentSubmit, meta: { role: 'student' } },
      { path: 'student/grades', component: StudentGradeList, meta: { role: 'student' } },
      { path: 'student/appeal', component: StudentAppeal, meta: { role: 'student' } },
      { path: 'student/notifications', component: StudentNotification, meta: { role: 'student' } },
      { path: 'teacher/dashboard', component: TeacherDashboard, meta: { role: 'teacher' } },
      { path: 'teacher/assignments', component: TeacherAssignList, meta: { role: 'teacher' } },
      { path: 'teacher/create', component: TeacherAssignCreate, meta: { role: 'teacher' } },
      { path: 'teacher/submissions', component: TeacherSubmissionStatus, meta: { role: 'teacher' } },
      { path: 'teacher/grade', component: TeacherGradeOnline, meta: { role: 'teacher' } },
      { path: 'teacher/appeals', component: TeacherAppeal, meta: { role: 'teacher' } },
      { path: 'admin/dashboard', component: AdminDashboard, meta: { role: 'admin' } },
      { path: 'admin/users', component: AdminUserRole, meta: { role: 'admin' } },
      { path: 'admin/courses', component: AdminCourseClass, meta: { role: 'admin' } },
      { path: 'admin/term', component: AdminTermInit, meta: { role: 'admin' } },
      { path: 'admin/config', component: AdminConfig, meta: { role: 'admin' } },
      { path: 'admin/backup', component: AdminBackup, meta: { role: 'admin' } },
      { path: 'admin/logs', component: AdminLog, meta: { role: 'admin' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.path === '/login' || to.path === '/register') {
    return true
  }
  if (!isAuthed()) {
    return '/login'
  }
  const role = getRoleFromAuth()
  if (to.path === '/') {
    return `/${role}/dashboard`
  }
  return true
})
export default router

