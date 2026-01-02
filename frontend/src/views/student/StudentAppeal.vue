<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">发起作业申诉</div>
              <div class="page-subtitle">
                针对成绩或评语存在疑问时，在线提交申诉说明。
              </div>
            </div>
            <div class="toolbar">
              <button class="btn-ghost btn-small btn">
                查看历史申诉记录
              </button>
            </div>
          </div>

          <div class="card">
            <div class="form-grid-2">
              <div class="field">
                <label class="field-label">选择课程</label>
                <select class="field-select">
                  <option>数据库系统</option>
                  <option>软件工程</option>
                </select>
              </div>
              <div class="field">
                <label class="field-label">选择作业</label>
                <select class="field-select">
                  <option>综合 SQL 练习</option>
                </select>
              </div>
            </div>

            <div style="height: 10px"></div>

            <div class="field">
              <label class="field-label">当前成绩与教师评语</label>
              <div
                style="
                  border-radius: var(--radius-md);
                  border: 1px solid var(--border);
                  background: #f9fafb;
                  padding: 8px 10px;
                  font-size: 13px;
                  line-height: 1.5;
                "
              >
                <strong>得分：</strong> 75 / 100<br />
                <strong>评语：</strong> 部分查询结果不正确，请对照数据表自查。建议复习多表连接与聚合函数相关内容。
              </div>
            </div>

            <div style="height: 10px"></div>

            <div class="field">
              <label class="field-label">申诉原因说明</label>
              <textarea
                class="field-textarea"
                placeholder="请具体说明你认为成绩有误的原因，可附上对比截图或说明你对题目的理解…"
              ></textarea>
              <div class="field-helper">
                申诉提交后，教师将在系统中处理，并将结果反馈到“申诉记录”中。
              </div>
            </div>

            <div style="height: 10px"></div>

            <div class="field">
              <label class="field-label">补充附件（选填）</label>
              <div
                style="
                  border-radius: var(--radius-md);
                  border: 1px dashed var(--border);
                  padding: 12px;
                  font-size: 12px;
                  text-align: center;
                  background: #f9fafb;
                "
              >
                上传补充说明文件 / 截图（如对照结果、调试截图等）
              </div>
            </div>

            <div style="height: 10px"></div>

            <div
              style="
                display: flex;
                justify-content: flex-end;
                gap: 8px;
                align-items: center;
              "
            >
              <button class="btn-ghost btn-small btn">
                暂存申诉草稿
              </button>
              <button class="btn-primary btn-small btn">
                提交申诉
              </button>
            </div>
          </div>
        </section>
</template>

