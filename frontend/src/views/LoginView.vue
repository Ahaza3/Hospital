<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">登录</div>
        <div class="page-subtitle">请使用账号和密码登录系统。</div>
      </div>
    </div>

    <div class="card login-mock">
      <div class="card-header">
        <div>
          <div class="card-title">🌟 欢迎使用作业管理系统</div>
          <div class="card-subtitle">登录后将根据账号权限自动进入对应端。</div>
        </div>
      </div>

      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">账号 / 学号 / 工号</label>
        <input
          v-model="loginForm.account"
          class="field-input"
          placeholder="如：20250001 或 jiaoshi001"
        />
      </div>
      <div class="field" style="margin-bottom: 4px">
        <label class="field-label">登录密码</label>
        <input
          v-model="loginForm.password"
          class="field-input"
          type="password"
          placeholder="请输入密码"
        />
        <div class="field-helper">首次登录请使用初始密码，并登录后及时修改。</div>
      </div>

      <div style="display: flex; justify-content: space-between; margin-top: 10px">
        <button class="btn-ghost btn" type="button" @click="goRegister">
          去注册
        </button>
        <button class="btn-primary btn" type="button" @click="handleLogin">
          立即登录
        </button>
      </div>

      <div v-if="loginMessage" class="field-helper" style="margin-top: 6px">
        {{ loginMessage }}
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getRoleFromAuth, isAuthed, login } from '../mock/auth'

const router = useRouter()
const loginMessage = ref('')

const loginForm = ref({
  account: '',
  password: ''
})

const handleLogin = async () => {
  loginMessage.value = ''
  try {
    const result = await login(loginForm.value)
    router.push(`/${result.role}/dashboard`)
  } catch (error) {
    loginMessage.value = error.message || '登录失败，请检查输入'
  }
}

const goRegister = () => {
  router.push('/register')
}

onMounted(() => {
  if (isAuthed()) {
    const role = getRoleFromAuth()
    router.push(`/${role}/dashboard`)
  }
})
</script>
