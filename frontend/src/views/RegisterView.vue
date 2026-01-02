<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">注册</div>
        <div class="page-subtitle">填写信息后提交注册申请。</div>
      </div>
    </div>

    <div class="card login-mock">
      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">姓名</label>
        <input v-model="form.name" class="field-input" placeholder="如：张三" />
      </div>

      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">学号 / 工号</label>
        <input v-model="form.account" class="field-input" placeholder="如：20250001 / T0001" />
      </div>

      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">邮箱</label>
        <input v-model="form.email" class="field-input" placeholder="用于找回密码的邮箱地址" />
      </div>

      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">注册角色</label>
        <select v-model="form.role" class="field-select">
          <option value="student">学生</option>
          <option value="teacher">教师</option>
        </select>
      </div>

      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">登录密码</label>
        <input v-model="form.password" class="field-input" type="password" placeholder="至少 8 位" />
      </div>

      <div class="field" style="margin-bottom: 8px">
        <label class="field-label">确认密码</label>
        <input v-model="form.confirm" class="field-input" type="password" placeholder="再次输入密码" />
      </div>

      <div style="display: flex; justify-content: space-between; align-items: center">
        <button class="btn-ghost btn" type="button" @click="goLogin">返回登录</button>
        <button class="btn-primary btn" type="button" @click="handleRegister">提交注册</button>
      </div>

      <div v-if="message" class="field-helper" style="margin-top: 8px">
        {{ message }}
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../mock/auth'

const router = useRouter()
const message = ref('')
const form = ref({
  name: '',
  account: '',
  email: '',
  role: 'student',
  password: '',
  confirm: ''
})

const handleRegister = async () => {
  message.value = ''
  try {
    await register(form.value)
    message.value = '注册成功，请返回登录。'
  } catch (error) {
    message.value = error.message || '注册失败，请检查输入'
  }
}

const goLogin = () => {
  router.push('/login')
}
</script>
