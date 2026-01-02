<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">课程与班级管理</div>
        <div class="page-subtitle">维护课程基本信息及对应教学班级。</div>
      </div>
      <div class="toolbar">
        <button class="btn-primary btn-small btn" type="button">新增课程 / 班级</button>
      </div>
    </div>

    <div class="card">
      <div class="field">
        <label class="field-label">课程关键字</label>
        <input class="field-input" placeholder="例如：软件工程" />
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
          <tr v-for="course in courses" :key="course.code">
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
import { ref } from 'vue'
import { fetchAdminCourses } from '../../mock/api'

const courses = ref([])

const load = async () => {
  courses.value = await fetchAdminCourses()
}

load()
</script>
