<template>
  <RouterView />
</template>

<script setup>
import { RouterView } from 'vue-router'
</script>

<style>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;500;600;700&family=Noto+Serif+SC:wght@600;700&display=swap');

* {
      box-sizing: border-box;
      margin: 0;
      padding: 0;
    }

    :root {
      --bg: #f5f7fb;
      --bg-alt: #ffffff;
      --primary: #2563eb;
      --primary-soft: #dbeafe;
      --border: #e5e7eb;
      --text: #111827;
      --text-muted: #6b7280;
      --danger: #ef4444;
      --success: #16a34a;
      --warning: #f59e0b;
      --radius-lg: 16px;
      --radius-md: 10px;
      --shadow-soft: 0 10px 30px rgba(15, 23, 42, 0.07);
    }

    body {
      font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI",
        sans-serif;
      background: var(--bg);
      color: var(--text);
    }

    .app-shell {
      height: 100vh;
      display: flex;
      flex-direction: column;
    }

    .app-header {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 24px;
      background: #ffffff;
      border-bottom: 1px solid var(--border);
      box-shadow: 0 2px 6px rgba(15, 23, 42, 0.04);
      z-index: 10;
    }

    .app-logo {
      display: flex;
      align-items: center;
      gap: 10px;
    }

    .app-logo-mark {
      width: 32px;
      height: 32px;
      border-radius: 12px;
      background: radial-gradient(circle at 30% 30%, #60a5fa, #2563eb);
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-weight: 700;
      font-size: 18px;
    }

    .app-logo-text-main {
      font-weight: 700;
      letter-spacing: 0.04em;
      font-size: 18px;
    }

    .app-logo-text-sub {
      font-size: 12px;
      color: var(--text-muted);
    }

    .header-right {
      display: flex;
      align-items: center;
      gap: 16px;
    }

    .role-pill {
      display: inline-flex;
      border-radius: 999px;
      background: var(--bg);
      padding: 3px;
      gap: 4px;
    }

    .role-pill button {
      border-radius: 999px;
      border: none;
      background: transparent;
      padding: 4px 12px;
      font-size: 12px;
      cursor: pointer;
      color: var(--text-muted);
      transition: all 0.2s;
    }

    .role-pill button.active {
      background: var(--primary);
      color: #fff;
    }

    .user-avatar {
      display: flex;
      align-items: center;
      gap: 10px;
    }

    .user-avatar-circle {
      width: 34px;
      height: 34px;
      border-radius: 999px;
      background: #e5e7eb;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
      font-weight: 600;
      color: #4b5563;
    }

    .user-avatar-name {
      font-size: 13px;
      color: var(--text-muted);
      text-align: right;
    }

    .layout {
      flex: 1;
      display: flex;
      min-height: 0;
    }

    .sidebar {
      width: 260px;
      background: #ffffff;
      border-right: 1px solid var(--border);
      padding: 14px 10px 16px;
      overflow-y: auto;
    }

    .sidebar-group {
      margin-bottom: 16px;
    }

    .sidebar-group-title {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 6px;
      padding: 0 8px;
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.08em;
      color: var(--text-muted);
    }

    .sidebar-nav {
      list-style: none;
    }

    .sidebar-nav-item {
      margin-bottom: 4px;
    }

    .sidebar-nav-link {
      width: 100%;
      text-align: left;
      border: none;
      background: transparent;
      cursor: pointer;
      font-size: 13px;
      padding: 7px 10px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      gap: 8px;
      color: var(--text-muted);
      transition: all 0.16s;
    }

    .sidebar-nav-link span.icon {
      font-size: 15px;
      width: 18px;
      text-align: center;
    }

    .sidebar-nav-link:hover {
      background: var(--primary-soft);
      color: var(--primary);
    }

    .sidebar-nav-link.active {
      background: var(--primary);
      color: #ffffff;
    }

    .main {
      flex: 1;
      padding: 16px 18px 20px;
      overflow-y: auto;
    }

    .view {
      display: block;
      animation: fadeIn 0.18s ease-out;
    }

    

    @keyframes fadeIn {
      from {
        opacity: 0;
        transform: translateY(4px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    .page-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 16px;
      gap: 12px;
    }

    .page-title {
      font-size: 18px;
      font-weight: 600;
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .page-subtitle {
      font-size: 13px;
      color: var(--text-muted);
      margin-top: 2px;
    }

    .badge-soft {
      font-size: 11px;
      padding: 2px 8px;
      border-radius: 999px;
      background: var(--primary-soft);
      color: var(--primary);
    }

    .toolbar {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      justify-content: flex-end;
    }

    .btn {
      border-radius: 999px;
      border: 1px solid transparent;
      padding: 6px 13px;
      font-size: 13px;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      cursor: pointer;
      background: #edf2ff;
      color: #4338ca;
      transition: all 0.16s;
      white-space: nowrap;
    }

    .btn-primary {
      background: var(--primary);
      color: #ffffff;
      border-color: var(--primary);
    }

    .btn-ghost {
      background: transparent;
      border-color: var(--border);
      color: var(--text-muted);
    }

    .btn-danger {
      background: #fee2e2;
      color: var(--danger);
      border-color: #fecaca;
    }

    .btn-small {
      padding: 3px 10px;
      font-size: 12px;
    }

    .btn:hover {
      box-shadow: var(--shadow-soft);
      transform: translateY(-1px);
    }

    .btn:active {
      transform: translateY(0);
      box-shadow: none;
    }

    .layout-2col {
      display: grid;
      grid-template-columns: minmax(0, 2.2fr) minmax(0, 1.3fr);
      gap: 14px;
    }

    .layout-3col {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 12px;
    }

    @media (max-width: 1024px) {
      .layout-2col,
      .layout-3col {
        grid-template-columns: minmax(0, 1fr);
      }
    }

    .card {
      border-radius: var(--radius-lg);
      background: var(--bg-alt);
      box-shadow: var(--shadow-soft);
      padding: 14px 16px;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      gap: 8px;
    }

    .card-title {
      font-size: 14px;
      font-weight: 600;
      display: flex;
      align-items: center;
      gap: 6px;
    }

    .card-subtitle {
      font-size: 12px;
      color: var(--text-muted);
    }

    .metric {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    .metric-value {
      font-size: 22px;
      font-weight: 600;
    }

    .metric-label {
      font-size: 12px;
      color: var(--text-muted);
    }

    .metric-trend {
      font-size: 11px;
      color: var(--success);
    }

    .metric-trend.down {
      color: var(--danger);
    }

    .filter-row {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 10px;
    }

    .field {
      display: flex;
      flex-direction: column;
      gap: 4px;
      min-width: 120px;
    }

    .field-label {
      font-size: 12px;
      color: var(--text-muted);
    }

    .field-input,
    .field-select,
    .field-textarea {
      border-radius: var(--radius-md);
      border: 1px solid var(--border);
      padding: 7px 10px;
      font-size: 13px;
      outline: none;
      background: #f9fafb;
      transition: border-color 0.16s, box-shadow 0.16s, background 0.16s;
    }

    .field-textarea {
      resize: vertical;
      min-height: 70px;
    }

    .field-input:focus,
    .field-select:focus,
    .field-textarea:focus {
      border-color: var(--primary);
      box-shadow: 0 0 0 1px rgba(37, 99, 235, 0.18);
      background: #ffffff;
    }

    .field-helper {
      font-size: 11px;
      color: var(--text-muted);
    }

    .tag {
      display: inline-flex;
      align-items: center;
      border-radius: 999px;
      font-size: 11px;
      padding: 2px 8px;
      gap: 4px;
      background: #e5e7eb;
      color: #374151;
      white-space: nowrap;
    }

    .tag.status-open {
      background: #dcfce7;
      color: #166534;
    }

    .tag.status-late {
      background: #fee2e2;
      color: #991b1b;
    }

    .tag.status-graded {
      background: #e0f2fe;
      color: #075985;
    }

    .tag.role-teacher {
      background: #e0e7ff;
      color: #4338ca;
    }

    .tag.role-student {
      background: #dcfce7;
      color: #166534;
    }

    .tag.role-admin {
      background: #fef3c7;
      color: #92400e;
    }

    .tag-chip {
      font-size: 11px;
      padding: 2px 8px;
      background: var(--primary-soft);
      color: var(--primary);
      border-radius: 999px;
    }

    .table {
      width: 100%;
      border-collapse: collapse;
      font-size: 13px;
      margin-top: 6px;
    }

    .table thead {
      background: #f3f4f6;
    }

    .table th,
    .table td {
      padding: 7px 8px;
      border-bottom: 1px solid var(--border);
      text-align: left;
      vertical-align: middle;
    }

    .table th {
      font-weight: 500;
      color: #4b5563;
      font-size: 12px;
    }

    .table tr:hover td {
      background: #f9fafb;
    }

    .placeholder-chart {
      border-radius: var(--radius-md);
      border: 1px dashed #d1d5db;
      padding: 10px;
      font-size: 12px;
      color: var(--text-muted);
      text-align: center;
      min-height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: repeating-linear-gradient(
        -45deg,
        #f9fafb,
        #f9fafb 8px,
        #f3f4f6 8px,
        #f3f4f6 16px
      );
    }

    .pill-list {
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
      margin-top: 4px;
    }

    .timeline {
      list-style: none;
      margin-top: 6px;
    }

    .timeline-item {
      display: flex;
      gap: 8px;
      padding: 6px 0;
    }

    .timeline-dot {
      width: 8px;
      height: 8px;
      border-radius: 999px;
      background: var(--primary);
      margin-top: 6px;
    }

    .timeline-content {
      flex: 1;
    }

    .timeline-title {
      font-size: 13px;
      font-weight: 500;
    }

    .timeline-meta {
      font-size: 11px;
      color: var(--text-muted);
      margin-top: 2px;
    }

    .pill-tabs {
      display: inline-flex;
      padding: 3px;
      border-radius: 999px;
      background: #f3f4f6;
      gap: 4px;
    }

    .pill-tabs button {
      border-radius: 999px;
      border: none;
      background: transparent;
      padding: 4px 10px;
      font-size: 12px;
      cursor: pointer;
      color: var(--text-muted);
      transition: all 0.16s;
    }

    .pill-tabs button.active {
      background: #ffffff;
      color: var(--primary);
      box-shadow: 0 1px 4px rgba(15, 23, 42, 0.12);
    }

    .form-grid-2 {
      display: grid;
      grid-template-columns: repeat(2, minmax(0, 1fr));
      gap: 10px;
    }

    @media (max-width: 768px) {
      .app-header {
        padding: 0 14px;
      }

      .sidebar {
        display: none;
      }

      .sidebar.show {
        display: block;
        position: absolute;
        z-index: 30;
        top: 60px;
        left: 0;
        bottom: 0;
      }

      .layout {
        position: relative;
      }

      .main {
        padding: 12px 12px 18px;
      }
    }

    .mobile-toggle {
      display: none;
      border: none;
      background: transparent;
      font-size: 18px;
      padding: 4px;
      cursor: pointer;
    }

    @media (max-width: 768px) {
      .mobile-toggle {
        display: inline-flex;
      }
    }

    .login-mock {
      max-width: 480px;
      margin: 0 auto;
    }

    .divider {
      height: 1px;
      background: var(--border);
      margin: 10px 0;
      opacity: 0.7;
    }

:root {
  --bg: #eef7f6;
  --bg-alt: rgba(255, 255, 255, 0.9);
  --primary: #0ea5a4;
  --primary-soft: #ccfbf1;
  --border: #e2e8f0;
  --text: #0f172a;
  --text-muted: #64748b;
  --danger: #ef4444;
  --success: #22c55e;
  --warning: #f59e0b;
  --radius-lg: 18px;
  --radius-md: 12px;
  --shadow-soft: 0 18px 40px rgba(2, 132, 199, 0.12);
  --accent: #f97316;
  --glass: rgba(255, 255, 255, 0.78);
}

body {
  font-family: "Noto Sans SC", "Microsoft YaHei", sans-serif;
  background: radial-gradient(1200px circle at 10% -10%, #ccfbf1 0%, #e0f2fe 35%, #fff7ed 70%, #ffffff 100%);
}

.app-shell {
  position: relative;
  overflow: hidden;
  animation: appEnter 0.6s ease-out;
}

.app-shell::before,
.app-shell::after {
  content: "";
  position: absolute;
  border-radius: 50%;
  opacity: 0.6;
  z-index: 0;
}

.app-shell::before {
  width: 420px;
  height: 420px;
  top: -140px;
  right: -120px;
  background: radial-gradient(circle, rgba(14, 165, 164, 0.28), rgba(14, 165, 164, 0));
}

.app-shell::after {
  width: 520px;
  height: 520px;
  bottom: -220px;
  left: -180px;
  background: radial-gradient(circle, rgba(249, 115, 22, 0.24), rgba(249, 115, 22, 0));
}

.app-header {
  position: relative;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(14, 165, 164, 0.14);
}

.app-logo-text-main {
  font-family: "Noto Serif SC", "Noto Sans SC", sans-serif;
  letter-spacing: 0.08em;
}

.app-logo-mark {
  background: radial-gradient(circle at 20% 20%, #5eead4, #0ea5a4 60%, #0f766e 100%);
  box-shadow: 0 10px 20px rgba(14, 165, 164, 0.35);
}

.layout {
  position: relative;
  z-index: 1;
}

.sidebar {
  background: var(--glass);
  backdrop-filter: blur(16px);
  border-right: 1px solid rgba(15, 118, 110, 0.12);
  box-shadow: 0 12px 30px rgba(15, 118, 110, 0.08);
}

.sidebar-group-title {
  color: #0f766e;
}

.sidebar-nav-link:hover {
  background: rgba(14, 165, 164, 0.12);
  color: #0f766e;
}

.sidebar-nav-link.active {
  background: linear-gradient(120deg, #0ea5a4, #38bdf8);
  color: #ffffff;
  box-shadow: 0 12px 24px rgba(14, 165, 164, 0.35);
}

.main {
  padding: 18px 22px 28px;
}

.card {
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(14, 165, 164, 0.12);
  box-shadow: 0 18px 36px rgba(15, 118, 110, 0.12);
}

.card-title {
  font-family: "Noto Serif SC", "Noto Sans SC", sans-serif;
}

.page-title {
  font-family: "Noto Serif SC", "Noto Sans SC", sans-serif;
  font-size: 20px;
}

.badge-soft,
.tag-chip {
  background: rgba(14, 165, 164, 0.16);
  color: #0f766e;
}

.tag {
  background: rgba(15, 118, 110, 0.12);
}

.btn {
  background: rgba(14, 165, 164, 0.12);
  color: #0f766e;
  border-color: transparent;
}

.btn-primary {
  background: linear-gradient(120deg, #0ea5a4, #06b6d4);
  border-color: transparent;
  box-shadow: 0 12px 24px rgba(14, 165, 164, 0.3);
}

.btn-danger {
  background: rgba(239, 68, 68, 0.12);
  border-color: rgba(239, 68, 68, 0.18);
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.6);
}

.btn:hover {
  transform: translateY(-2px);
}

.table thead {
  background: linear-gradient(90deg, rgba(226, 232, 240, 0.8), rgba(241, 245, 249, 0.9));
}

.placeholder-chart {
  background: repeating-linear-gradient(-45deg, rgba(14, 165, 164, 0.08), rgba(14, 165, 164, 0.08) 10px, rgba(56, 189, 248, 0.08) 10px, rgba(56, 189, 248, 0.08) 20px);
}

.user-avatar-circle {
  background: rgba(14, 165, 164, 0.15);
  color: #0f766e;
}

.role-pill {
  background: rgba(15, 118, 110, 0.08);
}

.role-pill button.active {
  background: linear-gradient(120deg, #0ea5a4, #38bdf8);
}

.view .card {
  animation: riseIn 0.55s ease both;
}

.view .card:nth-child(2) {
  animation-delay: 0.06s;
}

.view .card:nth-child(3) {
  animation-delay: 0.12s;
}

.view .card:nth-child(4) {
  animation-delay: 0.18s;
}

.view .card:nth-child(5) {
  animation-delay: 0.24s;
}

.view .card:nth-child(6) {
  animation-delay: 0.3s;
}

@keyframes appEnter {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes riseIn {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@media (max-width: 768px) {
  .sidebar {
    background: rgba(255, 255, 255, 0.96);
  }

  .app-header {
    backdrop-filter: blur(6px);
  }
}
</style>
