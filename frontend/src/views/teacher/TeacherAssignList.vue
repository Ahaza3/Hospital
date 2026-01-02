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
          <tr v-for="item in assignments" :key="item.title">
            <td>{{ item.title }}</td>
            <td>{{ item.course }}</td>
            <td>{{ item.submissions }}</td>
            <td>{{ item.status }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchTeacherAssignments } from '../../mock/api'

const assignments = ref([])

const load = async () => {
  assignments.value = await fetchTeacherAssignments()
}

load()
</script>
