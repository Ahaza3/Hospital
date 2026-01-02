const STORAGE_KEY = 'hospital.auth'
const BASE_URL = 'http://localhost:8080'

export const getAuth = () => {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export const isAuthed = () => Boolean(getAuth())

export const login = async ({ account, password }) => {
  if (!account || !password) {
    throw new Error('请输入账号和密码')
  }
  const response = await fetch(`${BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      username: account,
      password
    })
  })
  const payload = await response.json()
  if (!response.ok || !payload?.success) {
    throw new Error(payload?.message || '登录失败，请检查账号密码')
  }
  const auth = {
    ...payload.data,
    time: Date.now()
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
  return auth
}

export const register = async ({ name, account, password, confirm, role, email }) => {
  if (!name || !account || !password) {
    throw new Error('请完整填写注册信息')
  }
  if (password !== confirm) {
    throw new Error('两次密码不一致')
  }
  const response = await fetch(`${BASE_URL}/api/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      username: account,
      password,
      name,
      email,
      role: role || 'student'
    })
  })
  const payload = await response.json()
  if (!response.ok || !payload?.success) {
    throw new Error(payload?.message || '注册失败，请检查输入')
  }
  return payload.data
}

export const logout = () => {
  localStorage.removeItem(STORAGE_KEY)
}

export const getRoleFromAuth = () => {
  const auth = getAuth()
  return auth?.role || 'student'
}
