<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">作业列表 / 浏览作业</div>
        <div class="page-subtitle">查看各课程作业状态与截止时间。</div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">筛选</button>
        <button class="btn-primary btn-small btn" type="button">导出列表</button>
      </div>
    </div>

    <div class="card">
      <div class="filter-row">
        <div class="field">
          <label class="field-label">关键字</label>
          <input class="field-input" placeholder="作业标题 / 课程" />
        </div>
        <div class="field">
          <label class="field-label">状态</label>
          <select class="field-select">
            <option>全部</option>
            <option>进行中</option>
            <option>已逾期</option>
            <option>待评分</option>
          </select>
        </div>
      </div>

      <table class="table">
        <thead>
          <tr>
            <th>作业标题</th>
            <th>课程</th>
            <th>截止时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <template v-for="item in assignments" :key="item.id">
            <tr>
              <td>{{ item.title }}</td>
              <td>{{ item.course }}</td>
              <td>{{ item.deadline }}</td>
              <td><span class="tag" :class="item.tag">{{ item.status }}</span></td>
              <td>
                <button class="btn-small btn-ghost btn" type="button" @click="toggleDetail(item.id)">
                  {{ expandedId === item.id ? '收起' : '查看' }}
                </button>
              </td>
            </tr>
            <tr v-if="expandedId === item.id">
              <td colspan="5">
                <div class="card" style="box-shadow: none; background: #f8fafc">
                  <div class="card-title">作业说明</div>
                  <div class="card-subtitle">
                    {{ item.description || '暂无说明' }}
                  </div>
                  <div v-if="item.templateUrl" style="margin-top: 8px">
                    <a
                      class="btn-ghost btn-small btn"
                      :href="resolveTemplateUrl(item.templateUrl)"
                      target="_blank"
                      rel="noopener"
                    >
                      下载模板
                    </a>
                  </div>
                  <div style="height: 8px"></div>
                  <button class="btn-primary btn-small btn" type="button" @click="goSubmit(item)">
                    去提交作业
                  </button>
                </div>
              </td>
            </tr>
          </template>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { API_BASE_URL, fetchStudentAssignments } from '../../mock/api'

const assignments = ref([])
const expandedId = ref(null)
const router = useRouter()

const load = async () => {
  assignments.value = await fetchStudentAssignments()
}

const resolveTemplateUrl = (url) => {
  if (!url) return ''
  return url.startsWith('http') ? url : `${API_BASE_URL}${url}`
}

const toggleDetail = (id) => {
  expandedId.value = expandedId.value === id ? null : id
}

const goSubmit = (item) => {
  router.push({
    path: '/student/submit',
    query: {
      assignmentId: item.id,
      courseId: item.courseId
    }
  })
}

load()
</script>
