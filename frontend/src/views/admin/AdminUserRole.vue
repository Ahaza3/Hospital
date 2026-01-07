<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">用户与角色管理</div>
        <div class="page-subtitle">管理学生、教师及管理员账号与角色权限。</div>
      </div>
      <div class="toolbar">
        <button class="btn-primary btn-small btn" type="button" @click="openForm">
          新增单个用户
        </button>
      </div>
    </div>

    <div class="card">
      <div v-if="showForm" class="form-card">
        <div class="filter-row">
          <div class="field">
            <label class="field-label">角色</label>
            <select v-model="newUser.role" class="field-select">
              <option>学生</option>
              <option>教师</option>
            </select>
          </div>
          <div class="field">
            <label class="field-label">用户名</label>
            <input v-model="newUser.username" class="field-input" placeholder="例如：t_zhangsan" />
          </div>
          <div class="field">
            <label class="field-label">姓名</label>
            <input v-model="newUser.displayName" class="field-input" placeholder="例如：张老师" />
          </div>
          <div class="field">
            <label class="field-label">密码</label>
            <input
              v-model="newUser.password"
              class="field-input"
              type="password"
              placeholder="请输入初始密码"
            />
          </div>
        </div>
        <div class="filter-row">
          <div class="field">
            <label class="field-label">
              绑定课程<span v-if="newUser.role === '教师'">（可选）</span>
            </label>
            <select v-model="newUser.courseCodes" class="field-select" multiple>
              <option v-for="course in courses" :key="course.code" :value="course.code">
                {{ course.name }}（{{ course.code }}）
              </option>
            </select>
          </div>
        </div>
        <div class="toolbar">
          <button class="btn-primary btn-small btn" type="button" @click="submitUser">
            保存用户
          </button>
          <button class="btn-ghost btn-small btn" type="button" @click="cancelForm">
            取消
          </button>
        </div>
      </div>

      <div class="filter-row">
        <div class="field">
          <label class="field-label">关键字（姓名 / 学号 / 工号）</label>
          <input
            v-model="keyword"
            class="field-input"
            placeholder="例如：张三 / 20250001"
          />
        </div>
        <div class="field">
          <label class="field-label">角色</label>
          <select v-model="roleFilter" class="field-select">
            <option>全部</option>
            <option>学生</option>
            <option>教师</option>
            <option>管理员</option>
          </select>
        </div>
      </div>
      <div style="height: 6px"></div>

      <table class="table">
        <thead>
          <tr>
            <th>账号</th>
            <th>姓名</th>
            <th>角色</th>
            <th>所属课程</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in filteredUsers" :key="user.account">
            <td>{{ user.account }}</td>
            <td>{{ user.name }}</td>
            <td>
              <span class="tag" :class="roleClass(user.role)">{{ user.role }}</span>
            </td>
            <td>{{ user.course }}</td>
            <td>{{ user.status }}</td>
            <td>
              <button class="btn-small btn-ghost btn" type="button">编辑</button>
              <button class="btn-small btn-danger btn" type="button" @click="removeUser(user)">
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue'
import { createAdminUser, deleteAdminUser, fetchAdminCourses, fetchAdminUsers } from '../../mock/api'

const users = ref([])
const keyword = ref('')
const roleFilter = ref('全部')
const courses = ref([])
const showForm = ref(false)
const newUser = ref({
  role: '学生',
  username: '',
  displayName: '',
  password: '',
  courseCodes: []
})

const roleClass = (role) => {
  if (role === '教师') return 'role-teacher'
  if (role === '管理员') return 'role-admin'
  return 'role-student'
}

const load = async () => {
  users.value = await fetchAdminUsers()
  courses.value = await fetchAdminCourses()
}

const openForm = () => {
  showForm.value = true
}

const resetForm = () => {
  newUser.value = {
    role: '学生',
    username: '',
    displayName: '',
    password: '',
    courseCodes: []
  }
}

const cancelForm = () => {
  showForm.value = false
  resetForm()
}

const submitUser = async () => {
  if (!newUser.value.username || !newUser.value.displayName || !newUser.value.password) {
    window.alert('请填写用户名、姓名与密码')
    return
  }
  const payload = {
    username: newUser.value.username,
    displayName: newUser.value.displayName,
    password: newUser.value.password,
    role: newUser.value.role === '教师' ? 'teacher' : 'student',
    courseCodes: newUser.value.courseCodes
  }
  try {
    const result = await createAdminUser(payload)
    if (result?.success === false) {
      window.alert(result?.message || '创建失败')
      return
    }
    await load()
    cancelForm()
  } catch (error) {
    window.alert(error?.message || '创建失败')
  }
}

const filteredUsers = computed(() => {
  const keywordValue = keyword.value.trim().toLowerCase()
  return users.value.filter((user) => {
    const roleMatch = roleFilter.value === '全部' || user.role === roleFilter.value
    if (!roleMatch) return false
    if (!keywordValue) return true
    const account = (user.account || '').toLowerCase()
    const name = (user.name || '').toLowerCase()
    return account.includes(keywordValue) || name.includes(keywordValue)
  })
})

const removeUser = async (user) => {
  const confirmText = `确认删除用户 ${user.account} 吗？`
  if (!window.confirm(confirmText)) return
  try {
    const result = await deleteAdminUser(user.account)
    if (result?.success === false) {
      window.alert(result?.message || '删除失败')
      return
    }
    users.value = users.value.filter((item) => item.account !== user.account)
  } catch (error) {
    window.alert(error?.message || '删除失败')
  }
}

load()
</script>
