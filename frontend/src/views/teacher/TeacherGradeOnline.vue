<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">在线批改作业并给分</div>
        <div class="page-subtitle">
          在线查看学生提交内容，输入分数与评语并保存。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button" @click="goBack">返回列表</button>
        <button class="btn-primary btn-small btn" type="button" @click="saveGrade">
          保存当前批改
        </button>
      </div>
    </div>

    <div class="layout-2col">
      <div class="card">
        <div class="card-header">
          <div>
            <div class="card-title">
              学号：{{ detail.studentNo || '-' }} · {{ detail.studentName || '-' }}
            </div>
            <div class="card-subtitle">
              {{ detail.course || '-' }} · {{ detail.title || '作业' }}
            </div>
          </div>
          <span class="tag" :class="detail.tag || 'status-open'">{{ detail.status || '待批改' }}</span>
        </div>
        <div class="placeholder-chart">
          {{ detail.content || '暂无提交内容' }}
        </div>
        <div v-if="detail.attachmentUrl" class="field" style="margin-top: 12px">
          <div class="field-label">附件</div>
          <a class="btn-ghost btn-small btn" :href="detail.attachmentUrl.startsWith('http') ? detail.attachmentUrl : `${API_BASE_URL}${detail.attachmentUrl}`" target="_blank" rel="noopener">
            查看/下载附件
          </a>
        </div>
      </div>

      <div class="card">
        <div v-if="rubric.items.length" class="card" style="box-shadow: none; background: #f8fafc">
          <div class="card-header">
            <div>
              <div class="card-title">评分维度</div>
              <div class="card-subtitle">{{ rubric.title }}</div>
            </div>
            <span class="badge-soft">总分：{{ rubricTotal }}</span>
          </div>
          <div v-for="item in rubric.items" :key="item.id" style="margin-bottom: 8px">
            <div class="field-label">{{ item.title }}（满分 {{ item.maxScore }}）</div>
            <input
              class="field-input"
              type="number"
              min="0"
              :max="item.maxScore"
              v-model.number="item.score"
              placeholder="输入分数"
            />
            <div class="field-helper" v-if="item.description">{{ item.description }}</div>
          </div>
        </div>

        <div class="field" style="margin-top: 10px">
          <label class="field-label">得分</label>
          <input
            class="field-input"
            placeholder="如：92"
            v-model="form.score"
            :disabled="isRubricEnabled"
          />
          <div v-if="isRubricEnabled" class="field-helper">
            已启用评分维度，总分按维度自动汇总。
          </div>
        </div>
        <div style="height: 8px"></div>
        <div class="field">
          <label class="field-label">教师评语</label>
          <textarea
            class="field-textarea"
            placeholder="请给出学生本次作业的优点、不足和改进建议…"
            v-model="form.comment"
          ></textarea>
        </div>
        <div style="height: 8px"></div>
        <div class="field">
          <label class="field-label">是否允许学生查看详细批注</label>
          <select class="field-select">
            <option>是</option>
            <option>否（只显示分数与总评）</option>
          </select>
        </div>
        <div style="height: 10px"></div>
        <div
          style="
            display: flex;
            justify-content: flex-end;
            gap: 8px;
            align-items: center;
          "
        >
          <button class="btn-primary btn-small btn" type="button" @click="saveGrade">
            保存当前批改
          </button>
        </div>
        <div v-if="message" class="field-helper" style="margin-top: 8px">
          {{ message }}
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { API_BASE_URL, fetchTeacherRubric, fetchTeacherSubmissionDetail, saveTeacherGrade } from '../../mock/api'

const route = useRoute()
const router = useRouter()
const detail = ref({})
const message = ref('')
const form = ref({
  score: '',
  comment: ''
})
const rubric = ref({
  title: '评分标准',
  items: []
})
const isRubricEnabled = computed(() => rubric.value.items.length > 0)

const rubricTotal = computed(() => {
  return rubric.value.items.reduce((sum, item) => sum + (Number(item.score) || 0), 0)
})

const loadRubric = async () => {
  const assignmentId = route.query.assignmentId
  if (!assignmentId) return
  const data = await fetchTeacherRubric(assignmentId)
  rubric.value = {
    title: data.title || '评分标准',
    items: (data.items || []).map((item) => ({
      ...item,
      score: Number(item.score || 0)
    }))
  }
}

const load = async () => {
  const submissionId = route.query.submissionId
  const assignmentId = route.query.assignmentId
  const studentId = route.query.studentId
  if (!submissionId && (!assignmentId || !studentId)) {
    message.value = '请选择作业提交记录'
    return
  }
  detail.value = await fetchTeacherSubmissionDetail({ submissionId, assignmentId, studentId })
  form.value.score = detail.value.score || ''
  form.value.comment = detail.value.comment || ''
  await loadRubric()
}

const saveGrade = async () => {
  message.value = ''
  if (!detail.value.submissionId) {
    message.value = '暂无可评分的提交记录'
    return
  }
  const scoreValue = rubric.value.items.length ? rubricTotal.value : form.value.score
  if (!scoreValue) {
    message.value = '请输入分数'
    return
  }
  const result = await saveTeacherGrade({
    submissionId: detail.value.submissionId,
    score: Number(scoreValue),
    comment: form.value.comment,
    rubricScores: rubric.value.items.map((item) => ({
      itemId: item.id,
      score: Number(item.score) || 0
    }))
  })
  message.value = result.message || '保存成功'
  await load()
}

const goBack = () => {
  router.push('/teacher/submissions')
}

watch(
  () => route.query.submissionId,
  () => {
    load()
  }
)

watch(
  () => rubricTotal.value,
  (value) => {
    if (isRubricEnabled.value) {
      form.value.score = value
    }
  }
)

onMounted(load)
</script>


