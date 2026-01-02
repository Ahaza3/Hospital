<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">提交作业</div>
        <div class="page-subtitle">
          支持附件上传与说明文字，异常中断时保留草稿。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button" @click="goBack">
          返回作业详情
        </button>
      </div>
    </div>

    <div class="card">
      <div class="form-grid-2">
        <div class="field">
          <label class="field-label">选择课程</label>
          <select class="field-select" v-model="form.courseId">
            <option value="">请选择课程</option>
            <option v-for="course in courses" :key="course.id" :value="course.id">
              {{ course.name }}（{{ course.term }}）
            </option>
          </select>
        </div>
        <div class="field">
          <label class="field-label">选择作业</label>
          <select class="field-select" v-model="form.assignmentId">
            <option value="">请选择作业</option>
            <option v-for="item in filteredAssignments" :key="item.id" :value="item.id">
              {{ item.title }}
            </option>
          </select>
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">作业说明（选填）</label>
        <textarea
          class="field-textarea"
          placeholder="可简要说明本次作业的实现思路、遇到的困难等…"
          v-model="form.content"
        ></textarea>
        <div class="field-helper">
          支持 Markdown 基本格式，字数建议控制在 300 字内。
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">上传作业附件</label>
        <div
          style="
            border-radius: var(--radius-md);
            border: 1px dashed var(--border);
            padding: 16px;
            font-size: 13px;
            text-align: center;
            background: #f9fafb;
          "
        >
          将文件拖拽到此处，或
          <button class="btn-small btn-primary btn" type="button" @click="triggerFile">
            点击选择文件
          </button>
          <input ref="fileInput" type="file" style="display: none" @change="onFileChange" />
          <div
            style="
              font-size: 11px;
              color: var(--text-muted);
              margin-top: 4px;
            "
          >
            支持格式：PDF / DOCX / ZIP，最大 50 MB。
          </div>
          <div v-if="fileName" style="margin-top: 6px; font-size: 12px">
            已选择：{{ fileName }}
          </div>
        </div>
      </div>

      <div style="height: 10px"></div>

      <div
        style="
          display: flex;
          justify-content: space-between;
          align-items: center;
          gap: 12px;
        "
      >
        <div style="font-size: 11px; color: var(--text-muted)">
          系统会自动保存草稿，浏览器异常关闭后可继续提交。
        </div>
        <div style="display: flex; gap: 8px">
          <button class="btn-ghost btn-small btn" type="button" @click="saveDraft">保存草稿</button>
          <button class="btn-primary btn-small btn" type="button" @click="submit">
            确认提交作业
          </button>
        </div>
      </div>
      <div v-if="message" class="field-helper" style="margin-top: 8px">
        {{ message }}
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createStudentSubmission, fetchStudentAssignments, fetchStudentCourses, uploadStudentAttachment } from '../../mock/api'

const router = useRouter()
const route = useRoute()
const courses = ref([])
const assignments = ref([])
const message = ref('')
const fileInput = ref(null)
const selectedFile = ref(null)
const fileName = ref('')
const attachmentUrl = ref('')
const form = ref({
  courseId: '',
  assignmentId: '',
  content: ''
})

const filteredAssignments = computed(() => {
  if (!form.value.courseId) return assignments.value
  return assignments.value.filter(
    (item) => String(item.courseId) === String(form.value.courseId)
  )
})

const load = async () => {
  courses.value = await fetchStudentCourses()
  assignments.value = await fetchStudentAssignments()
  const queryCourseId = route.query.courseId
  const queryAssignmentId = route.query.assignmentId
  if (queryCourseId) {
    form.value.courseId = Number(queryCourseId)
  }
  if (queryAssignmentId) {
    form.value.assignmentId = Number(queryAssignmentId)
  }
  if (!form.value.courseId && courses.value.length) {
    form.value.courseId = courses.value[0].id
  }
}

const submit = async () => {
  message.value = ''
  if (!form.value.assignmentId) {
    message.value = '请选择作业'
    return
  }
  if (selectedFile.value && !attachmentUrl.value) {
    const upload = await uploadStudentAttachment(selectedFile.value)
    attachmentUrl.value = upload.url
  }
  const result = await createStudentSubmission({
    assignmentId: Number(form.value.assignmentId),
    content: form.value.content,
    attachmentUrl: attachmentUrl.value
  })
  message.value = result.message || '提交完成'
}

const saveDraft = () => {
  message.value = '已保存草稿（示例）'
}

const goBack = () => {
  router.push('/student/assignments')
}

const triggerFile = () => {
  fileInput.value?.click()
}

const onFileChange = (event) => {
  const file = event.target.files?.[0]
  selectedFile.value = file || null
  fileName.value = file ? file.name : ''
  attachmentUrl.value = ''
}

onMounted(load)
</script>
