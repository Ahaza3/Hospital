<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">数据备份与恢复</div>
              <div class="page-subtitle">
                管理系统数据的定期备份与异常情况下的恢复。
              </div>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <div class="card-title">备份计划</div>
            </div>
            <div class="field">
              <label class="field-label">备份周期</label>
              <select class="field-select">
                <option>每日 02:00</option>
                <option>每周一 02:00</option>
              </select>
            </div>
            <div style="height: 10px"></div>
            <button class="btn-primary btn-small btn">
              立即执行全量备份
            </button>

            <div class="divider"></div>

            <div class="card-header">
              <div class="card-title">备份记录</div>
            </div>
            <table class="table">
              <thead>
                <tr>
                  <th>备份时间</th>
                  <th>类型</th>
                  <th>大小</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>2025-12-05 02:00</td>
                  <td>全量</td>
                  <td>1.2 GB</td>
                  <td>成功</td>
                  <td>
                    <button class="btn-small btn-ghost btn">下载</button>
                    <button class="btn-small btn-danger btn">恢复</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
</template>

