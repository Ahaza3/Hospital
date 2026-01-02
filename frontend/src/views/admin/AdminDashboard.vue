<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">管理员仪表盘</div>
        <div class="page-subtitle">总览系统运行状态、用户数量及关键操作日志。</div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">刷新监控</button>
      </div>
    </div>

    <div class="layout-3col">
      <div v-for="metric in dashboard.metrics" :key="metric.label" class="card">
        <div class="card-header">
          <div class="card-title">{{ metric.label }}</div>
        </div>
        <div class="metric">
          <div class="metric-value">{{ metric.value }}</div>
          <div class="metric-label">系统指标概览</div>
        </div>
      </div>
    </div>

    <div class="card" style="margin-top: 14px">
      <div class="card-header">
        <div class="card-title">关键操作日志</div>
        <div class="card-subtitle">最近 24 小时内的重要事件</div>
      </div>
      <table class="table">
        <thead>
          <tr>
            <th>时间</th>
            <th>用户</th>
            <th>角色</th>
            <th>操作描述</th>
            <th>IP</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in dashboard.logs" :key="log.time + log.user">
            <td>{{ log.time }}</td>
            <td>{{ log.user }}</td>
            <td>{{ log.role }}</td>
            <td>{{ log.action }}</td>
            <td>{{ log.ip }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchAdminDashboard } from '../../mock/api'

const dashboard = ref({
  metrics: [],
  logs: []
})

const load = async () => {
  dashboard.value = await fetchAdminDashboard()
}

load()
</script>
