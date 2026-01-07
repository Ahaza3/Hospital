<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">处理作业申诉</div>
        <div class="page-subtitle">
          查看学生申诉内容并给出处理结果。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button" @click="load">
          刷新列表
        </button>
      </div>
    </div>

    <div class="card">
      <div class="filter-row">
        <div class="field">
          <label class="field-label">状态</label>
          <select class="field-select" v-model="statusFilter">
            <option value="">全部</option>
            <option value="PENDING">待处理</option>
            <option value="APPROVED">已通过</option>
            <option value="REJECTED">已驳回</option>
          </select>
        </div>
      </div>

      <table class="table">
        <thead>
          <tr>
            <th>学生</th>
            <th>作业</th>
            <th>成绩</th>
            <th>申诉内容</th>
            <th>附件</th>
            <th>状态</th>
            <th>时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <template v-for="item in filteredAppeals" :key="item.appealId">
            <tr>
              <td>{{ item.studentNo }} · {{ item.studentName }}</td>
              <td>{{ item.course }} · {{ item.title }}</td>
              <td>{{ item.score || '-' }}</td>
              <td>{{ item.reason }}</td>
              <td>
                <a
                  v-if="item.attachmentUrl"
                  class="btn-ghost btn-small btn"
                  :href="resolveFileUrl(item.attachmentUrl)"
                  target="_blank"
                  rel="noopener"
                >
                  查看
                </a>
                <span v-else>—</span>
              </td>
              <td>
                <span class="tag" :class="statusTag(item.status)">
                  {{ statusLabel(item.status) }}
                </span>
              </td>
              <td>{{ item.createdAt }}</td>
              <td>
                <button class="btn-small btn-primary btn" type="button" @click="openHandle(item)">
                  处理
                </button>
              </td>
            </tr>
            <tr v-if="activeId === item.appealId">
              <td colspan="8">
                <div class="card" style="box-shadow: none; background: #f8fafc">
                  <div class="form-grid-2">
                    <div class="field">
                      <label class="field-label">处理结果</label>
                      <select class="field-select" v-model="form.status">
                        <option value="APPROVED">通过</option>
                        <option value="REJECTED">驳回</option>
                      </select>
                    </div>
                    <div class="field" v-if="form.status === 'APPROVED'">
                      <label class="field-label">新评分</label>
                      <input class="field-input" type="number" min="0" v-model.number="form.score" />
                    </div>
                    <div class="field">
                      <label class="field-label">处理说明（可选）</label>
                      <input class="field-input" v-model="form.response" placeholder="补充说明处理结果" />
                    </div>
                  </div>
                  <div style="display: flex; justify-content: flex-end; gap: 8px; margin-top: 8px">
                    <button class="btn-ghost btn-small btn" type="button" @click="closeHandle">
                      取消
                    </button>
                    <button class="btn-primary btn-small btn" type="button" @click="submitHandle">
                      提交处理
                    </button>
                  </div>
                  <div v-if="message" class="field-helper" style="margin-top: 8px">
                    {{ message }}
                  </div>
                </div>
              </td>
            </tr>
          </template>
          <tr v-if="!filteredAppeals.length">
            <td colspan="8" style="text-align: center; color: var(--text-muted)">
              暂无申诉记录
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue'
import { API_BASE_URL, fetchTeacherAppeals, resolveTeacherAppeal } from '../../mock/api'

const appeals = ref([])
const statusFilter = ref('')
const activeId = ref(null)
const form = ref({ status: 'APPROVED', response: '', score: null })
const message = ref('')

const filteredAppeals = computed(() => {
  if (!statusFilter.value) return appeals.value
  return appeals.value.filter((item) => item.status === statusFilter.value)
})

const statusLabel = (status) => {
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已驳回'
  return '待处理'
}

const statusTag = (status) => {
  if (status === 'APPROVED') return 'status-graded'
  if (status === 'REJECTED') return 'status-late'
  return 'status-open'
}

const resolveFileUrl = (url) => {
  if (!url) return ''
  return url.startsWith('http') ? url : `${API_BASE_URL}${url}`
}

const load = async () => {
  appeals.value = await fetchTeacherAppeals()
}

const openHandle = (item) => {
  activeId.value = item.appealId
  form.value = {
    status: item.status === 'REJECTED' ? 'REJECTED' : 'APPROVED',
    response: item.response || '',
    score: item.score || null
  }
  message.value = ''
}

const closeHandle = () => {
  activeId.value = null
  message.value = ''
}

const submitHandle = async () => {
  if (!activeId.value) return
  if (form.value.status === 'APPROVED' && !form.value.score) {
    message.value = '通过申诉需要填写新分数'
    return
  }
  const result = await resolveTeacherAppeal({
    appealId: Number(activeId.value),
    status: form.value.status,
    response: form.value.response,
    score: form.value.status === 'APPROVED' ? Number(form.value.score) : null
  })
  message.value = result.message || '处理完成'
  await load()
  activeId.value = null
}

load()
</script>
