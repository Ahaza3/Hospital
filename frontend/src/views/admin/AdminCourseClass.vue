<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">课程与班级管理</div>
        <div class="page-subtitle">维护课程基本信息及对应教学班级。</div>
      </div>
      <div class="toolbar">
        <button class="btn-primary btn-small btn" type="button" @click="openForm">
          新增课程 / 班级
        </button>
      </div>
    </div>

    <div class="card">
      <div v-if="showForm" class="form-card">
        <div class="filter-row">
          <div class="field">
            <label class="field-label">课程代码</label>
            <input v-model="form.code" class="field-input" placeholder="例如：CS3002" />
          </div>
          <div class="field">
            <label class="field-label">课程名称</label>
            <input v-model="form.name" class="field-input" placeholder="例如：数据结构" />
          </div>
          <div class="field">
            <label class="field-label">学年学期</label>
            <input v-model="form.term" class="field-input" placeholder="例如：2025-2026-1" />
          </div>
          <div class="field">
            <label class="field-label">教学班级</label>
            <input v-model="form.className" class="field-input" placeholder="例如：01 班" />
          </div>
          <div class="field">
            <label class="field-label">任课教师</label>
            <select v-model="form.teacherUsername" class="field-select">
              <option value="">请选择教师</option>
              <option v-for="teacher in teachers" :key="teacher.username" :value="teacher.username">
                {{ teacher.name }}（{{ teacher.username }}）
              </option>
            </select>
          </div>
        </div>
        <div class="toolbar">
          <button class="btn-primary btn-small btn" type="button" @click="submitCourse">
            保存课程
          </button>
          <button class="btn-ghost btn-small btn" type="button" @click="cancelForm">
            取消
          </button>
        </div>
      </div>

      <div class="field">
        <label class="field-label">课程关键字</label>
        <input v-model="keyword" class="field-input" placeholder="例如：软件工程" />
      </div>
      <div style="height: 6px"></div>
      <table class="table">
        <thead>
          <tr>
            <th>课程代码</th>
            <th>课程名称</th>
            <th>教学班级</th>
            <th>任课教师</th>
            <th>学年学期</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="course in filteredCourses" :key="course.code">
            <td>{{ course.code }}</td>
            <td>{{ course.name }}</td>
            <td>{{ course.classes }}</td>
            <td>{{ course.teacher }}</td>
            <td>{{ course.term }}</td>
            <td>
              <button class="btn-small btn-ghost btn" type="button">编辑</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue'
import { createAdminCourse, fetchAdminCourses, fetchAdminTeachers } from '../../mock/api'

const courses = ref([])
const teachers = ref([])
const keyword = ref('')
const showForm = ref(false)
const form = ref({
  code: '',
  name: '',
  term: '',
  className: '',
  teacherUsername: ''
})

const load = async () => {
  courses.value = await fetchAdminCourses()
  teachers.value = await fetchAdminTeachers()
}

const filteredCourses = computed(() => {
  const value = keyword.value.trim().toLowerCase()
  if (!value) return courses.value
  return courses.value.filter((course) => {
    const code = (course.code || '').toLowerCase()
    const name = (course.name || '').toLowerCase()
    return code.includes(value) || name.includes(value)
  })
})

const openForm = () => {
  showForm.value = true
}

const resetForm = () => {
  form.value = {
    code: '',
    name: '',
    term: '',
    className: '',
    teacherUsername: ''
  }
}

const cancelForm = () => {
  showForm.value = false
  resetForm()
}

const submitCourse = async () => {
  if (!form.value.code || !form.value.name) {
    window.alert('请填写课程代码与课程名称')
    return
  }
  if (!form.value.teacherUsername) {
    window.alert('请选择任课教师')
    return
  }
  if (!form.value.className) {
    window.alert('请填写教学班级')
    return
  }
  try {
    const result = await createAdminCourse({
      code: form.value.code,
      name: form.value.name,
      term: form.value.term,
      className: form.value.className,
      teacherUsername: form.value.teacherUsername
    })
    if (result?.success === false) {
      window.alert(result?.message || '创建失败')
      return
    }
    await load()
    cancelForm()
  } catch (error) {
    window.alert(error?.message || '创建失败')
  }
}

load()
</script>
