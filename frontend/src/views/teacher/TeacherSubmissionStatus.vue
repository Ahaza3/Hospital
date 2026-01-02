<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">查看作业提交情况</div>
        <div class="page-subtitle">
          按学生维度查看提交、批改与申诉状态。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">导出名单</button>
        <button class="btn-primary btn-small btn" type="button">
          进入批量批改
        </button>
      </div>
    </div>

    <div class="card">
      <div class="field">
        <label class="field-label">选择作业</label>
        <select class="field-select" v-model="assignmentId">
          <option value="">请选择作业</option>
          <option v-for="item in options" :key="item.id" :value="item.id">
            {{ item.label }}
          </option>
        </select>
      </div>

      <div style="height: 8px"></div>

      <table class="table">
        <thead>
          <tr>
            <th>学号</th>
            <th>姓名</th>
            <th>提交时间</th>
            <th>状态</th>
            <th>得分</th>
            <th>申诉</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in submissions" :key="item.studentNo">
            <td>{{ item.studentNo }}</td>
            <td>{{ item.name }}</td>
            <td>{{ item.submittedAt }}</td>
            <td><span class="tag" :class="item.tag">{{ item.status }}</span></td>
            <td>{{ item.score }}</td>
            <td>
              <span v-if="item.appeal !== '—'" class="tag-chip">{{ item.appeal }}</span>
              <span v-else>{{ item.appeal }}</span>
            </td>
            <td>
              <button
                class="btn-small btn-ghost btn"
                type="button"
                :disabled="!item.submissionId"
                @click="openGrade(item)"
              >
                查看作业
              </button>
            </td>
          </tr>
          <tr v-if="!submissions.length">
            <td colspan="7" style="text-align: center; color: var(--text-muted)">
              {{ emptyText }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { fetchTeacherAssignmentOptions, fetchTeacherSubmissionStatus } from '../../mock/api'

const router = useRouter()
const options = ref([])
const submissions = ref([])
const assignmentId = ref('')

const emptyText = computed(() => {
  if (!assignmentId.value) return '请先选择作业'
  return '暂无提交记录'
})

const loadOptions = async () => {
  options.value = await fetchTeacherAssignmentOptions()
  if (!assignmentId.value && options.value.length) {
    assignmentId.value = options.value[0].id
  }
}

const loadStatus = async () => {
  if (!assignmentId.value) {
    submissions.value = []
    return
  }
  submissions.value = await fetchTeacherSubmissionStatus(assignmentId.value)
}

const openGrade = (item) => {
  if (!item.submissionId) return
  router.push({
    path: '/teacher/grade',
    query: {
      assignmentId: assignmentId.value,
      studentId: item.studentId,
      submissionId: item.submissionId
    }
  })
}

watch(assignmentId, () => {
  loadStatus()
})

onMounted(async () => {
  await loadOptions()
  await loadStatus()
})
</script>
