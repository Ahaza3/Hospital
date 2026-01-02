<template>
  <section class="view">
    <div class="page-header">
      <div>
        <div class="page-title">用户与角色管理</div>
        <div class="page-subtitle">管理学生、教师及管理员账号与角色权限。</div>
      </div>
      <div class="toolbar">
        <button class="btn-ghost btn-small btn" type="button">批量导入用户</button>
        <button class="btn-primary btn-small btn" type="button">新增单个用户</button>
      </div>
    </div>

    <div class="card">
      <div class="filter-row">
        <div class="field">
          <label class="field-label">关键字（姓名 / 学号 / 工号）</label>
          <input class="field-input" placeholder="例如：张三 / 20250001" />
        </div>
        <div class="field">
          <label class="field-label">角色</label>
          <select class="field-select">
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
            <th>所属学院/班级</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.account">
            <td>{{ user.account }}</td>
            <td>{{ user.name }}</td>
            <td>
              <span class="tag" :class="roleClass(user.role)">{{ user.role }}</span>
            </td>
            <td>{{ user.org }}</td>
            <td>{{ user.status }}</td>
            <td>
              <button class="btn-small btn-ghost btn" type="button">编辑</button>
              <button class="btn-small btn-danger btn" type="button">禁用</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { fetchAdminUsers } from '../../mock/api'

const users = ref([])

const roleClass = (role) => {
  if (role === '教师') return 'role-teacher'
  if (role === '管理员') return 'role-admin'
  return 'role-student'
}

const load = async () => {
  users.value = await fetchAdminUsers()
}

load()
</script>
