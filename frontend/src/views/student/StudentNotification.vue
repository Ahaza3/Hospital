<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">系统通知中心</div>
        <div class="page-subtitle">统一查看与作业相关的系统公告、课程通知及异常预警。</div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">标记全部为已读</button>
      </div>
    </div>

    <div class="card">
      <ul class="timeline">
        <li v-for="item in notifications" :key="item.title" class="timeline-item">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-title">{{ item.title }}</div>
            <div class="timeline-meta">{{ item.detail }}</div>
            <div class="timeline-meta">{{ item.time }}</div>
          </div>
        </li>
      </ul>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchStudentNotifications } from '../../mock/api'

const notifications = ref([])

const load = async () => {
  notifications.value = await fetchStudentNotifications()
}

load()
</script>
