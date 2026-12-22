<template>
  <div class="app-container home">
    <a-card :bordered="false" class="welcome-card">
      <div class="welcome-header">
        <div>
          <h2 class="welcome-title">emode-framework 后台管理框架</h2>
          <p class="welcome-desc">
            基于 Spring Boot + MyBatis-Plus + Sa-Token 与 Vue3 + Ant Design Vue
            的前后端分离快速开发框架。
          </p>
        </div>
        <a-tag color="blue">v2.0.0</a-tag>
      </div>
      <a-divider />
      <a-row :gutter="16">
        <a-col :xs="24" :sm="12" :md="6">
          <a-card :bordered="true" size="small" title="系统管理">
            <p>用户、角色、权限、参数配置、文件管理、日志与站内信。</p>
            <router-link to="/system/user/index">进入用户管理</router-link>
          </a-card>
        </a-col>
        <a-col :xs="24" :sm="12" :md="6">
          <a-card :bordered="true" size="small" title="CRUD 模板示例">
            <p>
              复制后端
              <code>emode-example</code>
              与前端
              <code>views/example/demoItem</code>
              即可快速新增业务模块。
            </p>
            <router-link to="/example/demoItem/index">查看示例</router-link>
          </a-card>
        </a-col>
        <a-col :xs="24" :sm="12" :md="6">
          <a-card :bordered="true" size="small" title="功能插件">
            <p>
              微信、短信、MinIO、AI 对话、go-judge 已拆分为独立 Maven
              插件，按需引入。
            </p>
          </a-card>
        </a-col>
        <a-col :xs="24" :sm="12" :md="6">
          <a-card :bordered="true" size="small" title="多端 Token">
            <p>
              保留 PC / MANAGER / MINI 多端登录与 Sa-Token
              续期机制，支持按端区分过期时间。
            </p>
          </a-card>
        </a-col>
      </a-row>
    </a-card>
  </div>
</template>

<script setup name="Index" lang="ts"></script>

<style scoped lang="scss">
.home {
  .welcome-card {
    border-radius: 8px;
  }
  .welcome-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
  }
  .welcome-title {
    margin-bottom: 8px;
    font-size: 22px;
    font-weight: 600;
  }
  .welcome-desc {
    margin-bottom: 0;
    color: rgba(0, 0, 0, 0.65);
  }
}
</style>
