<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">
          学生仪表盘
          <span class="badge-soft">快速总览 · Student Home</span>
        </div>
        <div class="page-subtitle">
          展示当前学期作业任务、提交进度、近期评语和系统通知。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button" @click="reload">
          刷新数据
        </button>
        <button class="btn-primary btn-small btn" type="button">
          新收到的作业通知
        </button>
      </div>
    </div>

    <div class="layout-3col">
      <div v-for="metric in dashboard.metrics" :key="metric.label" class="card">
        <div class="card-header">
          <div class="card-title">{{ metric.label }}</div>
        </div>
        <div class="metric">
          <div class="metric-value">{{ metric.value }}</div>
          <div class="metric-trend">{{ metric.trend }}</div>
        </div>
      </div>
    </div>

    <div class="layout-2col" style="margin-top: 14px">
      <div class="card">
        <div class="card-header">
          <div class="card-title">近期提醒</div>
          <div class="card-subtitle">重要节点与提醒事项</div>
        </div>
        <ul class="timeline">
          <li v-for="item in dashboard.timeline" :key="item.title" class="timeline-item">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">{{ item.title }}</div>
              <div class="timeline-meta">{{ item.meta }}</div>
            </div>
          </li>
        </ul>
      </div>

      <div class="card">
        <div class="card-header">
          <div class="card-title">课程进度</div>
          <div class="card-subtitle">本学期重点课程跟踪</div>
        </div>
        <table class="table">
          <thead>
            <tr>
              <th>课程</th>
              <th>已完成/总任务</th>
              <th>完成度</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="course in dashboard.courses" :key="course.name">
              <td>{{ course.name }}</td>
              <td>{{ course.tasks }}</td>
              <td>{{ course.progress }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchStudentDashboard } from '../../mock/api'

const dashboard = ref({
  metrics: [],
  timeline: [],
  courses: []
})

const load = async () => {
  dashboard.value = await fetchStudentDashboard()
}

const reload = () => {
  load()
}

load()
</script>
