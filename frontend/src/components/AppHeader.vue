<template>
  <header class="app-header">
    <div class="app-logo">
      <button class="mobile-toggle" type="button" title="展开/收起菜单" @click="emit('toggle-sidebar')">
        ☰
      </button>
      <div class="app-logo-mark">HW</div>
      <div>
        <div class="app-logo-text-main">作业管理系统</div>
        <div class="app-logo-text-sub">Assignment Management Prototype</div>
      </div>
    </div>
    <div class="header-right">
      <div v-if="showUser" class="user-avatar user-menu" @click.stop="toggleMenu">
        <div class="user-avatar-name">
          <div>{{ displayName }}</div>
          <div style="font-size: 11px; color: var(--text-muted)">
            {{ termLabel }}
          </div>
        </div>
        <div class="user-avatar-circle" id="userAvatarCircle">{{ avatarLabel }}</div>
        <div v-if="showMenu" class="user-menu-dropdown" @click.stop>
          <button class="user-menu-item" type="button" @click="handleLogout">
            退出登录
          </button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { logout } from '../mock/auth'

const props = defineProps({
  role: {
    type: String,
    default: 'student'
  },
  user: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['toggle-sidebar'])
const route = useRoute()
const router = useRouter()
const activeRole = computed(() => props.role || route.meta.role || 'student')

const displayName = computed(() => {
  const roleLabel = props.user?.roleLabel || '学生'
  const name = props.user?.name || '张三'
  return `${roleLabel} · ${name}`
})

const termLabel = computed(() => props.user?.term || '2025-学年秋季学期')
const avatarLabel = computed(() => props.user?.avatar || '张')
const showUser = computed(() => route.path !== '/login')
const showMenu = ref(false)

const toggleMenu = () => {
  showMenu.value = !showMenu.value
}

const closeMenu = () => {
  showMenu.value = false
}

const handleLogout = () => {
  logout()
  showMenu.value = false
  router.push('/login')
}

onMounted(() => {
  window.addEventListener('click', closeMenu)
})

onBeforeUnmount(() => {
  window.removeEventListener('click', closeMenu)
})
</script>

<style scoped>
.user-menu {
  position: relative;
  cursor: pointer;
}

.user-menu-dropdown {
  position: absolute;
  right: 0;
  top: 44px;
  min-width: 120px;
  background: var(--bg-alt);
  border: 1px solid var(--border);
  border-radius: 12px;
  box-shadow: var(--shadow-soft);
  padding: 6px;
  z-index: 20;
}

.user-menu-item {
  width: 100%;
  border: none;
  background: transparent;
  padding: 6px 10px;
  text-align: left;
  font-size: 12px;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text);
}

.user-menu-item:hover {
  background: var(--primary-soft);
  color: var(--primary);
}
</style>
