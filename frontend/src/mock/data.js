export const users = {
  student: {
    name: '张三',
    roleLabel: '学生',
    avatar: '张',
    term: '2025-学年秋季学期'
  },
  teacher: {
    name: '李老师',
    roleLabel: '教师',
    avatar: '李',
    term: '2025-学年秋季学期'
  },
  admin: {
    name: 'Admin',
    roleLabel: '管理员',
    avatar: '管',
    term: '系统运维期'
  }
}

export const studentDashboard = {
  metrics: [
    { label: '进行中的作业', value: '4', trend: '+1 本周新增' },
    { label: '待评分作业', value: '2', trend: '最近 7 天' },
    { label: '平均分', value: '88', trend: '+3 分较上周' }
  ],
  timeline: [
    { title: '数据库系统作业 03 截止', meta: '今天 23:59 · CS3002' },
    { title: '需求分析文档 V1.0 待评分', meta: '老师：李老师 · 2 天内' },
    { title: '补交窗口开放', meta: '软件工程 · 截止 3 天' }
  ],
  courses: [
    { name: '软件工程', tasks: '3/6', progress: '50%' },
    { name: '数据库系统', tasks: '2/4', progress: '40%' },
    { name: '计算机网络', tasks: '1/3', progress: '33%' }
  ]
}

export const studentAssignments = [
  {
    id: 1,
    title: '需求分析文档 V1.0',
    course: '软件工程',
    deadline: '2025-10-12 23:59',
    status: '进行中',
    tag: 'status-open'
  },
  {
    id: 2,
    title: '数据库索引实验',
    course: '数据库系统',
    deadline: '2025-10-08 20:00',
    status: '已逾期',
    tag: 'status-late'
  },
  {
    id: 3,
    title: '网络拓扑设计',
    course: '计算机网络',
    deadline: '2025-10-18 18:00',
    status: '待评分',
    tag: 'status-graded'
  }
]

export const studentGrades = [
  { title: '需求分析文档 V1.0', course: '软件工程', score: 92, comment: '结构清晰，需求覆盖完整。' },
  { title: '数据库索引实验', course: '数据库系统', score: 85, comment: '缺少性能对比截图。' }
]

export const studentNotifications = [
  { title: '系统公告', detail: '国庆假期作业截止时间顺延 2 天。', time: '2025-10-01' },
  { title: '课程通知', detail: '软件工程课程新增项目说明会。', time: '2025-10-02' },
  { title: '预警提醒', detail: '数据库索引实验已逾期，请尽快补交。', time: '2025-10-03' }
]

export const teacherDashboard = {
  metrics: [
    { label: '待批改作业', value: '18', trend: '+4 本周' },
    { label: '进行中作业', value: '6', trend: '3 门课程' },
    { label: '平均得分', value: '86', trend: '-2 分较上周' }
  ],
  recentSubmissions: [
    { student: '张三', title: '需求分析文档 V1.0', time: '10:23' },
    { student: '李四', title: '数据库索引实验', time: '09:12' },
    { student: '王五', title: '网络拓扑设计', time: '昨天 21:30' }
  ]
}

export const teacherAssignments = [
  { title: '需求分析文档 V1.0', course: '软件工程', submissions: '32/45', status: '进行中' },
  { title: '数据库索引实验', course: '数据库系统', submissions: '41/45', status: '已截止' }
]

export const adminDashboard = {
  metrics: [
    { label: '注册用户数', value: '1,260' },
    { label: '今日访问量', value: '423' },
    { label: '系统健康', value: '正常' }
  ],
  logs: [
    { time: '2025-12-06 10:23:11', user: '20250001', role: '学生', action: '提交作业《需求分析文档 V1.0》', ip: '10.10.1.23' },
    { time: '2025-12-06 10:35:42', user: 't_jiaoshi01', role: '教师', action: '批改作业并给分：学生 20250001，得分 92', ip: '10.10.2.17' }
  ]
}

export const adminUsers = [
  { account: '20250001', name: '张三', role: '学生', org: '软件工程 01 班', status: '启用' },
  { account: 't_jiaoshi01', name: '李老师', role: '教师', org: '计算机学院', status: '启用' }
]

export const adminCourses = [
  { code: 'CS3001', name: '软件工程', classes: '01 班 / 02 班', teacher: '李老师', term: '2025-2026-1' }
]
