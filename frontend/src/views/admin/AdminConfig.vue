<template>
<section class="view" >
          <div class="page-header">
            <div>
              <div class="page-title">系统参数配置</div>
              <div class="page-subtitle">
                配置作业提交限制、密码策略、附件大小等系统级参数。
              </div>
            </div>
          </div>

          <div class="card">
            <div class="form-grid-2">
              <div class="field">
                <label class="field-label">默认最大提交次数</label>
                <input class="field-input" placeholder="如：3" />
              </div>
              <div class="field">
                <label class="field-label">单个附件最大大小（MB）</label>
                <input class="field-input" placeholder="如：50" />
              </div>
            </div>
            <div style="height: 8px"></div>
            <div class="form-grid-2">
              <div class="field">
                <label class="field-label">密码最小长度</label>
                <input class="field-input" placeholder="如：8" />
              </div>
              <div class="field">
                <label class="field-label">密码复杂度要求</label>
                <select class="field-select">
                  <option>需要数字与字母</option>
                  <option>需要数字、大小写字母</option>
                  <option>需要数字、字母与特殊字符</option>
                </select>
              </div>
            </div>
            <div style="height: 10px"></div>
            <button class="btn-primary btn-small btn">
              保存配置
            </button>
          </div>
        </section>
</template>

