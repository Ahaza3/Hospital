<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">布置新作业</div>
        <div class="page-subtitle">
          设置作业基本信息、评分标准和附件，支持同步通知学生。
        </div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">
          从历史作业复制
        </button>
        <button class="btn-primary btn-small btn" type="button" @click="saveDraft">
          保存为草稿
        </button>
      </div>
    </div>

    <div class="card">
      <div class="form-grid-2">
        <div class="field">
          <label class="field-label">课程 / 教学班</label>
          <select class="field-select" v-model="form.courseId">
            <option value="">请选择课程</option>
            <option v-for="course in courses" :key="course.id" :value="course.id">
              {{ course.name }}（{{ course.term }}）
            </option>
          </select>
        </div>
        <div class="field">
          <label class="field-label">学年学期</label>
          <select class="field-select" disabled>
            <option>{{ selectedTerm }}</option>
          </select>
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">作业标题</label>
        <input
          class="field-input"
          placeholder="如：作业管理系统 · 界面原型设计"
          v-model="form.title"
        />
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">作业要求与说明</label>
        <textarea
          class="field-textarea"
          placeholder="请输入作业背景、具体要求、提交格式等，可支持简单富文本或 Markdown…"
          v-model="form.description"
        ></textarea>
      </div>

      <div style="height: 10px"></div>

      <div class="form-grid-2">
        <div class="field">
          <label class="field-label">发布时间</label>
          <input class="field-input" type="datetime-local" v-model="form.publishAt" />
        </div>
        <div class="field">
          <label class="field-label">截止时间</label>
          <input class="field-input" type="datetime-local" v-model="form.deadline" />
          <div class="field-helper">
            截止时间不得早于发布时间，系统自动校验。
          </div>
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">评分维度 / 标准（Rubric）</label>
        <div class="field-helper">
          为每个维度设置评分要点与满分，系统会按维度汇总总分（当前总分：{{ rubricMaxTotal }}）。
        </div>
        <div class="card" style="margin-top: 10px; box-shadow: none; background: #f8fafc">
          <div class="form-grid-2">
            <div class="field">
              <label class="field-label">标准名称</label>
              <input class="field-input" v-model="rubric.title" placeholder="如：作业评分标准" />
            </div>
            <div class="field">
              <label class="field-label">说明</label>
              <input
                class="field-input"
                v-model="rubric.description"
                placeholder="如：内容、结构、表达等维度综合评分"
              />
            </div>
          </div>

          <div style="height: 8px"></div>

          <div v-for="(item, index) in rubric.items" :key="item.uid" style="margin-bottom: 10px">
            <div class="form-grid-2">
              <div class="field">
                <label class="field-label">维度名称</label>
                <input class="field-input" v-model="item.title" placeholder="如：内容完整性" />
              </div>
              <div class="field">
                <label class="field-label">满分</label>
                <input
                  class="field-input"
                  type="number"
                  min="0"
                  v-model.number="item.maxScore"
                  placeholder="如：40"
                />
              </div>
            </div>
            <div class="field">
              <label class="field-label">评分标准说明</label>
              <input
                class="field-input"
                v-model="item.description"
                placeholder="如：覆盖核心功能点、分析充分"
              />
            </div>
            <div style="display: flex; justify-content: flex-end">
              <button class="btn-ghost btn-small btn" type="button" @click="removeRubricItem(index)">
                删除该维度
              </button>
            </div>
          </div>

          <div style="display: flex; justify-content: flex-start">
            <button class="btn-ghost btn-small btn" type="button" @click="addRubricItem">
              + 添加评分维度
            </button>
          </div>
        </div>
      </div>

      <div style="height: 10px"></div>

      <div class="field">
        <label class="field-label">上传附件（作业说明 / 模板）</label>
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
            支持格式：DOCX / PDF / ZIP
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
        <label style="font-size: 12px; color: var(--text-muted)">
          <input type="checkbox" checked /> 布置后通过系统通知学生
        </label>
        <button class="btn-primary btn-small btn" type="button" @click="publish">
          发布作业
        </button>
      </div>
      <div v-if="message" class="field-helper" style="margin-top: 8px">
        {{ message }}
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { createTeacherAssignment, fetchTeacherCourses, saveTeacherRubric, uploadTeacherAttachment } from '../../mock/api'

const courses = ref([])
const message = ref('')
const fileInput = ref(null)
const selectedFile = ref(null)
const fileName = ref('')
const attachmentUrl = ref('')
const form = ref({
  courseId: '',
  title: '',
  description: '',
  publishAt: '',
  deadline: ''
})
const rubric = ref({
  title: '评分标准',
  description: '从内容、结构、表达等维度综合评分。',
  items: [
    {
      uid: 1,
      title: '内容完整性',
      description: '是否覆盖关键知识点，论证充分。',
      maxScore: 40
    },
    {
      uid: 2,
      title: '结构与逻辑',
      description: '结构清晰，逻辑连贯。',
      maxScore: 35
    },
    {
      uid: 3,
      title: '表达与规范',
      description: '格式规范，表达清楚，引用合理。',
      maxScore: 25
    }
  ]
})
let rubricUid = 4

const selectedTerm = computed(() => {
  const current = courses.value.find((item) => String(item.id) === String(form.value.courseId))
  return current?.term || '2025-2026 第一学期'
})
const rubricMaxTotal = computed(() => {
  return rubric.value.items.reduce((sum, item) => sum + (Number(item.maxScore) || 0), 0)
})

const load = async () => {
  courses.value = await fetchTeacherCourses()
  if (!form.value.courseId && courses.value.length) {
    form.value.courseId = courses.value[0].id
  }
}

const toSqlDatetime = (value) => {
  if (!value) return ''
  return value.replace('T', ' ') + ':00'
}

const publish = async () => {
  message.value = ''
  if (!form.value.courseId || !form.value.title || !form.value.deadline) {
    message.value = '请填写课程、标题和截止时间'
    return
  }
  if (selectedFile.value && !attachmentUrl.value) {
    const upload = await uploadTeacherAttachment(selectedFile.value)
    if (upload?.success === false) {
      message.value = upload.message || '附件上传失败'
      return
    }
    attachmentUrl.value = upload.url || ''
  }
  const payload = {
    courseId: Number(form.value.courseId),
    title: form.value.title,
    description: form.value.description,
    templateUrl: attachmentUrl.value,
    deadline: toSqlDatetime(form.value.deadline)
  }
  try {
    const result = await createTeacherAssignment(payload)
    if (result?.success === false) {
      message.value = result.message || '发布失败'
      return
    }
    if (result?.assignmentId && rubric.value.items.length) {
      const rubricResult = await saveTeacherRubric({
        assignmentId: result.assignmentId,
        title: rubric.value.title || '评分标准',
        description: rubric.value.description || '',
        items: rubric.value.items.map((item, index) => ({
          title: item.title,
          description: item.description,
          maxScore: Number(item.maxScore) || 0,
          sortOrder: index + 1
        }))
      })
      if (rubricResult?.success === false) {
        message.value = `作业已发布，但评分标准保存失败：${rubricResult.message || '请重试'}`
        return
      }
    }
    message.value = result.message || '发布完成'
  } catch (error) {
    message.value = error?.message || '发布失败'
  }
}

const saveDraft = () => {
  message.value = '已保存草稿（示例）'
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

const addRubricItem = () => {
  rubric.value.items.push({
    uid: rubricUid,
    title: '',
    description: '',
    maxScore: 0
  })
  rubricUid += 1
}

const removeRubricItem = (index) => {
  rubric.value.items.splice(index, 1)
}

onMounted(load)
</script>
