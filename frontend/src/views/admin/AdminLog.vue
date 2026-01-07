<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">日志审计与问题追踪</div>
        <div class="page-subtitle">
          记录关键操作与异常情况，支持按条件检索和导出。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button" @click="load">导出日志</button>
      </div>
    </div>

    <div class="card">
      <div class="filter-row">
        <div class="field">
          <label class="field-label">操作类型</label>
          <select class="field-select" v-model="typeFilter">
            <option value="">全部</option>
            <option value="submission">作业提交</option>
            <option value="grading">批改与评分</option>
          </select>
        </div>
        <div class="field">
          <label class="field-label">日期范围</label>
          <input class="field-input" v-model="dateRange" placeholder="例如：2025-12-01 ~ 2025-12-06" />
        </div>
      </div>

      <div style="height: 6px"></div>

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
          <tr v-for="item in filteredLogs" :key="item.time + item.user + item.action">
            <td>{{ item.time }}</td>
            <td>{{ item.user }}</td>
            <td>{{ item.role }}</td>
            <td>{{ item.action }}</td>
            <td>{{ item.ip }}</td>
          </tr>
          <tr v-if="!filteredLogs.length">
            <td colspan="5" style="text-align: center; color: var(--text-muted)">暂无日志</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue'
import { fetchAdminLogs } from '../../mock/api'

const logs = ref([])
const typeFilter = ref('')
const dateRange = ref('')

const parseRange = (value) => {
  if (!value) return null
  const parts = value.split('~').map((item) => item.trim())
  if (parts.length !== 2) return null
  const start = new Date(`${parts[0]} 00:00:00`)
  const end = new Date(`${parts[1]} 23:59:59`)
  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) return null
  return { start, end }
}

const filteredLogs = computed(() => {
  let list = logs.value
  if (typeFilter.value) {
    list = list.filter((item) => item.type === typeFilter.value)
  }
  const range = parseRange(dateRange.value)
  if (range) {
    list = list.filter((item) => {
      const time = new Date(item.time)
      return time >= range.start && time <= range.end
    })
  }
  return list
})

const load = async () => {
  logs.value = await fetchAdminLogs()
}

load()
</script>
