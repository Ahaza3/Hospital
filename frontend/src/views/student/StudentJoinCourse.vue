<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">加入课堂</div>
        <div class="page-subtitle">
          输入课程码即可加入课程，获取对应作业与通知。
        </div>
      </div>
    </div>

    <div class="card">
      <div class="field">
        <label class="field-label">课程码</label>
        <input
          v-model="code"
          class="field-input"
          placeholder="如：CS3001"
        />
        <div class="field-helper">课程码由任课教师提供。</div>
      </div>
      <div style="height: 10px"></div>
      <button class="btn-primary btn" type="button" @click="joinCourse">
        加入课程
      </button>
      <div v-if="message" class="field-helper" style="margin-top: 8px">
        {{ message }}
      </div>
    </div>

    <div class="card" style="margin-top: 12px">
      <div class="card-header">
        <div>
          <div class="card-title">已加入课程</div>
          <div class="card-subtitle">当前账号已加入的课程列表</div>
        </div>
      </div>
      <table class="table">
        <thead>
          <tr>
            <th>课程码</th>
            <th>课程名称</th>
            <th>学期</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="course in courses" :key="course.id">
            <td>{{ course.code }}</td>
            <td>{{ course.name }}</td>
            <td>{{ course.term }}</td>
          </tr>
          <tr v-if="!courses.length">
            <td colspan="3" style="text-align: center; color: var(--text-muted)">
              暂无已加入课程
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { fetchStudentCourses, joinStudentCourse } from '../../mock/api'

const code = ref('')
const message = ref('')
const courses = ref([])

const loadCourses = async () => {
  courses.value = await fetchStudentCourses()
}

const joinCourse = async () => {
  message.value = ''
  if (!code.value.trim()) {
    message.value = '请输入课程码'
    return
  }
  const result = await joinStudentCourse(code.value.trim())
  message.value = result.message || '加入成功'
  await loadCourses()
}

onMounted(loadCourses)
</script>
