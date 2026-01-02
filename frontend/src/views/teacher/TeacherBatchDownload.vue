<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">批量下载学生作业</div>
              <div class="page-subtitle">
                选择作业与班级，一键打包下载全部附件。
              </div>
            </div>
            <div class="toolbar">
              <button class="btn-primary btn-small btn">
                打包下载 ZIP
              </button>
            </div>
          </div>

          <div class="card">
            <div class="form-grid-2">
              <div class="field">
                <label class="field-label">课程 / 班级</label>
                <select class="field-select">
                  <option>软件工程（01 班）</option>
                </select>
              </div>
              <div class="field">
                <label class="field-label">作业</label>
                <select class="field-select">
                  <option>需求分析文档 V1.0</option>
                </select>
              </div>
            </div>
            <div style="height: 8px"></div>
            <div class="field-helper">
              系统可按“学号_姓名_作业标题”自动重命名文件，便于本地批改。
            </div>
          </div>
        </section>
</template>

