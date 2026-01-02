<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">作业成绩与评语</div>
        <div class="page-subtitle">查看已评分作业与老师评语。</div>
      </div>
    </div>

    <div class="card">
      <table class="table">
        <thead>
          <tr>
            <th>作业标题</th>
            <th>课程</th>
            <th>得分</th>
            <th>评语</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in grades" :key="item.title">
            <td>{{ item.title }}</td>
            <td>{{ item.course }}</td>
            <td>{{ item.score }}</td>
            <td>{{ item.comment }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchStudentGrades } from '../../mock/api'

const grades = ref([])

const load = async () => {
  grades.value = await fetchStudentGrades()
}

load()
</script>
