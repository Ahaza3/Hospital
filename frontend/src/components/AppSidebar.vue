<template>
  <aside class="sidebar" :class="{ show: isOpen }">
    <div class="sidebar-group">
      <div class="sidebar-group-title">
        <span>{{ groupTitle }}</span>
        <span class="tag" :class="roleTagClass">{{ roleLabel }}</span>
      </div>
      <ul class="sidebar-nav">
        <li v-for="item in menu" :key="item.path" class="sidebar-nav-item">
          <button
            type="button"
            class="sidebar-nav-link"
            :class="{ active: isActive(item.path) }"
            @click="navigate(item.path)"
          >
            <span class="icon">{{ item.icon }}</span>
            <span>{{ item.label }}</span>
          </button>
        </li>
      </ul>
    </div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const props = defineProps({
  role: {
    type: String,
    default: 'student'
  },
  menu: {
    type: Array,
    default: () => []
  },
  isOpen: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const router = useRouter()

const roleLabel = computed(() => {
  if (props.role === 'teacher') return 'Teacher'
  if (props.role === 'admin') return 'Admin'
  return 'Student'
})

const groupTitle = computed(() => {
  if (props.role === 'teacher') return '教师端'
  if (props.role === 'admin') return '管理员端'
  return '学生端'
})

const roleTagClass = computed(() => {
  if (props.role === 'teacher') return 'role-teacher'
  if (props.role === 'admin') return 'role-admin'
  return 'role-student'
})

const isActive = (path) => {
  return route.path === path || route.path.startsWith(`${path}/`)
}

const navigate = (path) => {
  if (route.path === path) return
  router.push(path)
}
</script>
