<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">日志审计与问题追踪</div>
              <div class="page-subtitle">
                记录关键操作与异常情况，支持按条件检索和导出。
              </div>
            </div>
            <div class="toolbar">
              <button class="btn-ghost btn-small btn">导出日志</button>
            </div>
          </div>

          <div class="card">
            <div class="filter-row">
              <div class="field">
                <label class="field-label">操作类型</label>
                <select class="field-select">
                  <option>全部</option>
                  <option>登录/退出</option>
                  <option>作业提交</option>
                  <option>批改与评分</option>
                  <option>系统配置</option>
                </select>
              </div>
              <div class="field">
                <label class="field-label">日期范围</label>
                <input class="field-input" placeholder="例如：2025-12-01 ~ 2025-12-06" />
              </div>
            </div>

            <div style="height: 6px"></div>

            <table class="table">
              <thead>
                <tr>
                  <th>时间</th>
                  <th>用户</th>
                  <th>角色</th>
                  <th>操作描述</th>
                  <th>IP</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>2025-12-06 10:23:11</td>
                  <td>20250001</td>
                  <td>学生</td>
                  <td>提交作业《需求分析文档 V1.0》</td>
                  <td>10.10.1.23</td>
                </tr>
                <tr>
                  <td>2025-12-06 10:35:42</td>
                  <td>t_jiaoshi01</td>
                  <td>教师</td>
                  <td>批改作业并给分：学生 20250001，得分 92</td>
                  <td>10.10.2.17</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
</template>

