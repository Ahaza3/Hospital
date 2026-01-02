<template>
  <div class="app-shell">
    <AppHeader :role="role" :user="user" @toggle-sidebar="toggleSidebar" />
    <div class="layout">
      <AppSidebar v-if="showSidebar" :role="role" :menu="menu" :is-open="sidebarOpen" />
      <main class="main">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, RouterView } from 'vue-router'
import AppHeader from '../components/AppHeader.vue'
import AppSidebar from '../components/AppSidebar.vue'
import { menus } from '../mock/menus'
import { fetchUser } from '../mock/api'

const route = useRoute()
const sidebarOpen = ref(false)
const user = ref(null)

const role = computed(() => {
  return route.meta.role || route.path.split('/')[1] || 'student'
})

const showSidebar = computed(() => route.path !== '/login' && route.path !== '/register')

const menu = computed(() => menus[role.value] || menus.student)

const loadUser = async () => {
  user.value = await fetchUser(role.value)
}

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value
}

watch(role, () => {
  loadUser()
})

watch(
  () => route.path,
  () => {
    sidebarOpen.value = false
  }
)

onMounted(loadUser)
</script>
