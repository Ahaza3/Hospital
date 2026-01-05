<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">发起作业申诉</div>
        <div class="page-subtitle">
          针对成绩或评语存在疑问时，在线提交申诉说明。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">
          查看历史申诉记录
        </button>
      </div>
    </div>

    <div class="card">
      <div class="form-grid-2">
        <div class="field">
          <label class="field-label">选择课程</label>
          <select class="field-select" v-model="courseId">
            <option value="">请选择课程</option>
            <option v-for="course in courses" :key="course.id" :value="course.id">
              {{ course.name }}
            </option>
          </select>
        </div>
        <div class="field">
          <label class="field-label">选择作业</label>
          <select class="field-select" v-model="submissionId">
            <option value="">请选择作业</option>
            <option v-for="item in filteredAssignments" :key="item.submissionId" :value="item.submissionId">
              {{ item.assignmentTitle }}
            </option>
          </select>
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">当前成绩与教师评语</label>
        <div
          style="
            border-radius: var(--radius-md);
            border: 1px solid var(--border);
            background: #f9fafb;
            padding: 8px 10px;
            font-size: 13px;
            line-height: 1.5;
          "
        >
          <strong>得分：</strong>
          {{ currentOption?.score != null ? `${currentOption.score}` : '-' }}
          <br />
          <strong>评语：</strong>
          {{ currentOption?.comment || '暂无评语' }}
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">申诉原因说明</label>
        <textarea
          class="field-textarea"
          placeholder="请具体说明你认为成绩有误的原因，可附上对比截图或说明你对题目的理解…"
          v-model="reason"
        ></textarea>
        <div class="field-helper">
          申诉提交后，教师将在系统中处理，并将结果反馈到“申诉记录”中。
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">补充附件（选填）</label>
        <div
          style="
            border-radius: var(--radius-md);
            border: 1px dashed var(--border);
            padding: 12px;
            font-size: 12px;
            text-align: center;
            background: #f9fafb;
          "
          @dragover.prevent
          @drop.prevent="onFileDrop"
        >
          将文件拖拽到此处，或
          <button class="btn-small btn-primary btn" type="button" @click="triggerFile">
            点击上传
          </button>
          <input ref="fileInput" type="file" style="display: none" @change="onFileChange" />
          <div style="font-size: 11px; color: var(--text-muted); margin-top: 4px">
            支持格式：DOCX / PDF / ZIP / PNG / JPG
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
          justify-content: flex-end;
          gap: 8px;
          align-items: center;
        "
      >
        <button class="btn-ghost btn-small btn" type="button">
          暂存申诉草稿
        </button>
        <button class="btn-primary btn-small btn" type="button" @click="submitAppeal">
          提交申诉
        </button>
      </div>
      <div v-if="message" class="field-helper" style="margin-top: 8px">
        {{ message }}
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { createStudentAppeal, fetchStudentAppealOptions, uploadStudentAppealAttachment } from '../../mock/api'

const options = ref([])
const courseId = ref('')
const submissionId = ref('')
const reason = ref('')
const message = ref('')
const fileInput = ref(null)
const selectedFile = ref(null)
const fileName = ref('')
const attachmentUrl = ref('')

const courses = computed(() => {
  const seen = new Map()
  options.value.forEach((item) => {
    if (!seen.has(item.courseId)) {
      seen.set(item.courseId, { id: item.courseId, name: item.courseName })
    }
  })
  return Array.from(seen.values())
})

const filteredAssignments = computed(() => {
  if (!courseId.value) return []
  return options.value.filter((item) => String(item.courseId) === String(courseId.value))
})

const currentOption = computed(() => {
  if (!submissionId.value) return null
  return options.value.find((item) => String(item.submissionId) === String(submissionId.value)) || null
})

const load = async () => {
  options.value = await fetchStudentAppealOptions()
  if (!courseId.value && courses.value.length) {
    courseId.value = courses.value[0].id
  }
}

const submitAppeal = async () => {
  message.value = ''
  if (!submissionId.value) {
    message.value = '请选择需要申诉的作业'
    return
  }
  if (!reason.value.trim()) {
    message.value = '请填写申诉原因'
    return
  }
  if (currentOption.value?.appealId) {
    message.value = '该作业已提交过申诉'
    return
  }
  if (selectedFile.value && !attachmentUrl.value) {
    const upload = await uploadStudentAppealAttachment(selectedFile.value)
    if (upload?.success === false) {
      message.value = upload.message || '附件上传失败'
      return
    }
    attachmentUrl.value = upload.url || ''
  }
  const result = await createStudentAppeal({
    submissionId: Number(submissionId.value),
    reason: reason.value,
    attachmentUrl: attachmentUrl.value
  })
  message.value = result.message || '申诉已提交'
  await load()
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

const onFileDrop = (event) => {
  const file = event.dataTransfer?.files?.[0]
  selectedFile.value = file || null
  fileName.value = file ? file.name : ''
  attachmentUrl.value = ''
}

watch(courseId, () => {
  if (!filteredAssignments.value.length) {
    submissionId.value = ''
    return
  }
  submissionId.value = filteredAssignments.value[0].submissionId
})

onMounted(load)
</script>
