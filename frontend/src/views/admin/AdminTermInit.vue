<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">初始化学期与学年</div>
              <div class="page-subtitle">
                新学期开始前初始化学期、课程与班级信息。
              </div>
            </div>
          </div>

          <div class="card">
            <div class="form-grid-2">
              <div class="field">
                <label class="field-label">学年</label>
                <input class="field-input" placeholder="如：2025-2026" />
              </div>
              <div class="field">
                <label class="field-label">学期</label>
                <select class="field-select">
                  <option>第一学期</option>
                  <option>第二学期</option>
                </select>
              </div>
            </div>
            <div style="height: 8px"></div>
            <label style="font-size: 12px; color: var(--text-muted)">
              <input type="checkbox" /> 从上一学期复制课程与教学班配置
            </label>
            <div style="height: 10px"></div>
            <button class="btn-primary btn-small btn">
              初始化新学期
            </button>
          </div>
        </section>
</template>

