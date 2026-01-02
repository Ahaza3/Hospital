<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">作业统计报表</div>
              <div class="page-subtitle">
                统计各课程、各次作业的成绩分布与达成情况。
              </div>
            </div>
            <div class="toolbar">
              <button class="btn-ghost btn-small btn">
                导出为 Excel
              </button>
              <button class="btn-primary btn-small btn">
                导出为 PDF 报告
              </button>
            </div>
          </div>

          <div class="card">
            <div class="filter-row">
              <div class="field">
                <label class="field-label">课程</label>
                <select class="field-select">
                  <option>软件工程</option>
                </select>
              </div>
              <div class="field">
                <label class="field-label">作业</label>
                <select class="field-select">
                  <option>需求分析文档 V1.0</option>
                  <option>用例建模练习</option>
                </select>
              </div>
              <div class="field">
                <label class="field-label">教学班</label>
                <select class="field-select">
                  <option>全部班级</option>
                  <option>01 班</option>
                  <option>02 班</option>
                </select>
              </div>
            </div>

            <div style="height: 10px"></div>

            <div class="layout-2col">
              <div class="placeholder-chart">
                成绩分布柱状图 / 饼图占位（例如：0-60、60-70、70-80、80-90、90-100）
              </div>
              <div class="placeholder-chart">
                课程目标达成度统计占位（支持导出 OBE 形成性评价数据）
              </div>
            </div>
          </div>
        </section>
</template>

