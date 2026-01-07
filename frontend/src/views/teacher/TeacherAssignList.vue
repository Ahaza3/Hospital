<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">作业管理 / 历史作业</div>
        <div class="page-subtitle">查看每门课程作业提交与批改进度。</div>
      </div>
      <div class="toolbar">
        <button class="btn-primary btn-small btn" type="button">发布新作业</button>
      </div>
    </div>

    <div class="card">
      <table class="table">
        <thead>
          <tr>
            <th>作业标题</th>
            <th>课程</th>
            <th>提交进度</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="item in assignments"
            :key="item.title"
            class="row-click"
            @click="selectAssignment(item)"
          >
            <td>{{ item.title }}</td>
            <td>{{ item.course }}</td>
            <td>{{ item.submissions }}</td>
            <td>{{ item.status }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="selectedAssignment" class="card stats-card">
      <div class="stats-header">
        <div>
          <div class="stats-title">成绩统计分析</div>
          <div class="stats-subtitle">
            {{ selectedAssignment.course }} · {{ selectedAssignment.title }}
          </div>
        </div>
        <button class="btn-ghost btn-small btn" type="button" @click="clearSelection">
          收起
        </button>
      </div>

      <div v-if="statsLoading" class="stats-loading">正在加载统计数据...</div>
      <div v-else-if="statsError" class="stats-error">{{ statsError }}</div>
      <div v-else class="stats-grid">
        <div class="stat-box">
          <div class="stat-label">班级平均分</div>
          <div class="stat-value">{{ stats.avg }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">最高分</div>
          <div class="stat-value">{{ stats.max }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">最低分</div>
          <div class="stat-value">{{ stats.min }}</div>
        </div>
      </div>

      <div v-if="!statsLoading && !statsError" class="chart-area">
        <div class="chart-title">成绩分布（分数段占比）</div>
        <div class="chart-bars">
          <div v-for="item in stats.distribution" :key="item.label" class="chart-row">
            <div class="chart-label">{{ item.label }}</div>
            <div class="chart-bar">
              <div class="chart-fill" :style="{ width: item.percent + '%' }"></div>
            </div>
            <div class="chart-value">{{ item.percent }}%</div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchTeacherAssignments, fetchTeacherAssignmentStats } from '../../mock/api'

const assignments = ref([])
const selectedAssignment = ref(null)
const stats = ref({ avg: 0, min: 0, max: 0, distribution: [] })
const statsLoading = ref(false)
const statsError = ref('')

const load = async () => {
  assignments.value = await fetchTeacherAssignments()
}

const selectAssignment = async (item) => {
  selectedAssignment.value = item
  statsLoading.value = true
  statsError.value = ''
  try {
    const data = await fetchTeacherAssignmentStats(item.assignmentId)
    if (data?.success === false) {
      statsError.value = data?.message || '加载失败'
      stats.value = { avg: 0, min: 0, max: 0, distribution: [] }
    } else {
      stats.value = {
        avg: data.avg ?? 0,
        min: data.min ?? 0,
        max: data.max ?? 0,
        distribution: data.distribution || []
      }
    }
  } catch (error) {
    statsError.value = error?.message || '加载失败'
    stats.value = { avg: 0, min: 0, max: 0, distribution: [] }
  } finally {
    statsLoading.value = false
  }
}

const clearSelection = () => {
  selectedAssignment.value = null
}

load()
</script>

<style scoped>
.row-click {
  cursor: pointer;
}

.stats-card {
  margin-top: 16px;
}

.stats-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.stats-title {
  font-size: 18px;
  font-weight: 600;
}

.stats-subtitle {
  color: #6b7280;
  margin-top: 2px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
}

.stat-box {
  padding: 12px 16px;
  border-radius: 12px;
  background: #f8fbfd;
}

.stat-label {
  color: #6b7280;
  font-size: 13px;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  margin-top: 6px;
}

.chart-area {
  margin-top: 18px;
}

.chart-title {
  font-weight: 600;
  margin-bottom: 10px;
}

.chart-bars {
  display: grid;
  gap: 10px;
}

.chart-row {
  display: grid;
  grid-template-columns: 80px 1fr 64px;
  align-items: center;
  gap: 12px;
}

.chart-label {
  color: #374151;
  font-size: 13px;
}

.chart-bar {
  height: 10px;
  background: #e5eef6;
  border-radius: 999px;
  overflow: hidden;
}

.chart-fill {
  height: 100%;
  background: #31a6b6;
  border-radius: 999px;
}

.chart-value {
  font-size: 12px;
  color: #6b7280;
  text-align: right;
}

.stats-loading,
.stats-error {
  padding: 12px 0;
  color: #6b7280;
}
</style>
