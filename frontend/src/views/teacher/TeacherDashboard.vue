<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">教师仪表盘</div>
        <div class="page-subtitle">查看近期作业批改进度与教学数据概览。</div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">导出数据</button>
      </div>
    </div>

    <div class="layout-3col">
      <div v-for="metric in dashboard.metrics" :key="metric.label" class="card">
        <div class="card-header">
          <div class="card-title">{{ metric.label }}</div>
        </div>
        <div class="metric">
          <div class="metric-value">{{ metric.value }}</div>
          <div class="metric-trend" :class="{ down: metric.trend.includes('-') }">
            {{ metric.trend }}
          </div>
        </div>
      </div>
    </div>

    <div class="layout-2col" style="margin-top: 14px">
      <div class="card">
        <div class="card-header">
          <div class="card-title">最新提交动态</div>
          <div class="card-subtitle">最近提交的作业记录</div>
        </div>
        <ul class="timeline">
          <li v-for="item in dashboard.recentSubmissions" :key="item.student + item.title" class="timeline-item">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-title">{{ item.student }} · {{ item.title }}</div>
              <div class="timeline-meta">{{ item.time }}</div>
            </div>
          </li>
        </ul>
      </div>

      <div class="card">
        <div class="card-header">
          <div class="card-title">待办提醒</div>
          <div class="card-subtitle">本周重点任务</div>
        </div>
        <div class="pill-list">
          <span class="tag status-open">批改作业 18 份</span>
          <span class="tag status-graded">发布新作业 2 门</span>
          <span class="tag status-late">申诉待处理 3 条</span>
        </div>
        <div class="placeholder-chart" style="margin-top: 12px">教学负载趋势图占位</div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchTeacherDashboard } from '../../mock/api'

const dashboard = ref({
  metrics: [],
  recentSubmissions: []
})

const load = async () => {
  dashboard.value = await fetchTeacherDashboard()
}

load()
</script>
