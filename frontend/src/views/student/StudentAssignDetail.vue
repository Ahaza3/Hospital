<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">作业详情</div>
        <div class="page-subtitle">查看作业要求、附件与提交状态。</div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button" @click="goBack">返回列表</button>
      </div>
    </div>

    <div class="card" v-if="detail">
      <div class="card-header">
        <div>
          <div class="card-title">{{ detail.title }}</div>
          <div class="card-subtitle">课程：{{ detail.course }}</div>
        </div>
        <span class="tag" :class="detail.tag">{{ detail.status }}</span>
      </div>
      <div class="field">
        <label class="field-label">截止时间</label>
        <div class="field-input" style="background: #f9fafb">{{ detail.deadline }}</div>
      </div>
      <div style="height: 8px"></div>
      <div class="field">
        <label class="field-label">作业说明</label>
        <div class="field-textarea" style="background: #f9fafb">
          {{ detail.description || '暂无说明' }}
        </div>
      </div>
      <div v-if="detail.templateUrl" class="field" style="margin-top: 10px">
        <label class="field-label">作业模板</label>
        <a
          class="btn-ghost btn-small btn"
          :href="resolveTemplateUrl(detail.templateUrl)"
          target="_blank"
          rel="noopener"
        >
          下载模板
        </a>
      </div>
    </div>

    <div class="card" v-else>
      <div class="card-title">未找到对应作业</div>
      <div class="card-subtitle">请返回列表重新选择。</div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { API_BASE_URL, fetchStudentAssignments } from '../../mock/api'

const route = useRoute()
const router = useRouter()
const detail = ref(null)

const load = async () => {
  const list = await fetchStudentAssignments()
  detail.value = list.find((item) => String(item.id) === String(route.params.id)) || null
}

const resolveTemplateUrl = (url) => {
  if (!url) return ''
  return url.startsWith('http') ? url : `${API_BASE_URL}${url}`
}

const goBack = () => {
  router.push('/student/assignments')
}

load()
</script>

