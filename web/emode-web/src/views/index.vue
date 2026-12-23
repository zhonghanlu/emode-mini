<template>
  <div class="app-container home">
    <section class="hero">
      <div class="hero-main">
        <div class="hero-label">emode-framework v2.0</div>
        <h1 class="hero-title">{{ greeting }}，{{ displayName }}</h1>
        <p class="hero-desc">
          {{
            today
          }}，欢迎回来。统一权限、代码生成与插件化能力，让业务开发更专注。
        </p>
        <div class="hero-actions">
          <a-button type="primary" @click="go('/system/user/index')">
            进入系统管理
          </a-button>
          <a-button @click="go('/system/gen/index')">代码生成器</a-button>
        </div>
      </div>
    </section>

    <a-row :gutter="[12, 12]" class="stats-row">
      <a-col v-for="item in stats" :key="item.label" :xs="12" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-main">
            <div class="stat-icon">
              <component :is="item.icon" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
          <div class="stat-desc">{{ item.desc }}</div>
        </div>
      </a-col>
    </a-row>

    <div class="section-head">
      <h2>框架能力</h2>
      <span class="section-line"></span>
    </div>

    <a-row :gutter="[12, 12]">
      <a-col
        v-for="item in features"
        :key="item.title"
        :xs="24"
        :sm="12"
        :lg="8"
      >
        <div class="feature-card" @click="go(item.path)">
          <div class="feature-head">
            <div class="feature-icon">
              <component :is="item.icon" />
            </div>
            <h3>{{ item.title }}</h3>
          </div>
          <p>{{ item.desc }}</p>
          <span class="feature-link">
            {{ item.action }}
            <ArrowRightOutlined />
          </span>
        </div>
      </a-col>
    </a-row>

    <div class="tech-bar">
      <span class="tech-label">技术栈</span>
      <span v-for="tech in techStack" :key="tech" class="tech-item">
        {{ tech }}
      </span>
    </div>
  </div>
</template>

<script setup name="Index" lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  ApiOutlined,
  AppstoreOutlined,
  ArrowRightOutlined,
  CodeOutlined,
  DatabaseOutlined,
  MessageOutlined,
  SafetyCertificateOutlined,
  TeamOutlined,
} from '@ant-design/icons-vue'
import useUserStore from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()

const displayName = computed(
  () => userStore.nickname || userStore.name || '管理员'
)

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const today = computed(() =>
  new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long',
  })
)

const stats = [
  {
    label: '系统模块',
    value: '5',
    desc: '认证 / 基础 / 文件 / 生成',
    icon: AppstoreOutlined,
  },
  {
    label: '功能插件',
    value: '5',
    desc: '微信 / 短信 / MinIO / AI / Judge',
    icon: ApiOutlined,
  },
  {
    label: '登录端',
    value: '3',
    desc: 'PC / Manager / Mini',
    icon: SafetyCertificateOutlined,
  },
  {
    label: '生成模板',
    value: '16',
    desc: '后端与前端一键生成',
    icon: CodeOutlined,
  },
]

const features = [
  {
    title: '系统管理',
    desc: '用户、角色、权限、参数配置、文件管理、日志与站内信开箱即用。',
    icon: TeamOutlined,
    path: '/system/user/index',
    action: '进入用户管理',
  },
  {
    title: '代码生成器',
    desc: '读取数据库表结构，预览并下载符合项目分层的 CRUD 代码与页面。',
    icon: CodeOutlined,
    path: '/system/gen/index',
    action: '立即生成',
  },
  {
    title: 'CRUD 模板示例',
    desc: '完整演示 Entity / Mapper / Service / Biz / Controller 与前端页面分层。',
    icon: DatabaseOutlined,
    path: '/example/demoItem/index',
    action: '查看示例',
  },
  {
    title: '权限与多端登录',
    desc: 'Sa-Token RBAC 动态权限，适配 PC / Manager / Mini 三端会话与续期。',
    icon: SafetyCertificateOutlined,
    path: '/system/role/index',
    action: '角色权限',
  },
  {
    title: '功能插件',
    desc: '微信、短信、MinIO、AI 对话与 go-judge 独立模块，按需引入启用。',
    icon: ApiOutlined,
    path: '/system/config/index',
    action: '参数配置',
  },
  {
    title: '站内消息',
    desc: '站内信发送、分页查询、详情查看与最新通知广播。',
    icon: MessageOutlined,
    path: '/system/notice/index',
    action: '查看消息',
  },
]

const techStack = [
  'Spring Boot 2.7',
  'MyBatis-Plus',
  'Sa-Token',
  'Redis',
  'Vue 3',
  'TypeScript',
  'Vite 5',
  'Ant Design Vue 4',
]

const go = (path: string) => {
  router.push(path)
}
</script>

<style scoped lang="scss">
.home {
  max-width: 1440px;
  margin: 0 auto;
}

.hero {
  margin-bottom: 12px;
  padding: 24px 28px;
  border: 1px solid var(--emode-border);
  border-radius: var(--emode-radius);
  background: #ffffff;
}

.hero-label {
  font-size: 12px;
  color: #909399;
}

.hero-title {
  margin: 8px 0 8px;
  font-size: 24px;
  font-weight: 600;
  line-height: 1.4;
  color: #303133;
}

.hero-desc {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: #606266;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.stats-row {
  margin-bottom: 12px;
}

.stat-card {
  padding: 16px;
  border: 1px solid var(--emode-border);
  border-radius: var(--emode-radius);
  background: #ffffff;
  transition: border-color 0.2s ease;

  &:hover {
    border-color: #c6d4ea;
  }
}

.stat-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 6px;
  font-size: 18px;
  color: var(--emode-primary);
  background: #f0f4fa;
}

.stat-info {
  min-width: 0;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  line-height: 1.2;
  color: #303133;
}

.stat-label {
  margin-top: 2px;
  font-size: 13px;
  color: #606266;
}

.stat-desc {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f0f2f5;
  overflow: hidden;
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 20px 0 12px;

  h2 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.section-line {
  flex: 1;
  height: 1px;
  background: #e4e7ed;
}

.feature-card {
  height: 100%;
  padding: 18px 20px 16px;
  border: 1px solid var(--emode-border);
  border-radius: var(--emode-radius);
  background: #ffffff;
  cursor: pointer;
  box-sizing: border-box;
  transition:
    border-color 0.2s ease,
    background 0.2s ease;

  &:hover {
    border-color: #c6d4ea;
    background: #fbfcfe;
  }

  p {
    margin: 10px 0 0;
    font-size: 13px;
    line-height: 1.7;
    color: #606266;
  }
}

.feature-head {
  display: flex;
  align-items: center;
  gap: 10px;

  h3 {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}

.feature-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 34px;
  height: 34px;
  border-radius: 6px;
  font-size: 17px;
  color: var(--emode-primary);
  background: #f0f4fa;
}

.feature-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  font-size: 13px;
  color: var(--emode-primary);
}

.tech-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 16px;
  padding: 12px 16px;
  border: 1px solid var(--emode-border);
  border-radius: var(--emode-radius);
  background: #ffffff;
}

.tech-label {
  margin-right: 4px;
  font-size: 13px;
  color: #606266;
}

.tech-item {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
  background: #f5f7fa;
}

@media (max-width: 768px) {
  .hero {
    padding: 20px;
  }

  .hero-title {
    font-size: 20px;
  }
}
</style>
