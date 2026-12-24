<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="用户名">
          <a-input
            v-model:value="searchForm.username"
            placeholder="请输入用户名"
            allowClear
            @blur="handleUsernameBlur"
          />
        </a-form-item>
        <a-form-item label="用户类型">
          <a-select
            v-model:value="searchForm.userType"
            :options="userTypeOptions"
            placeholder="请选择用户类型"
            allowClear
            @change="handleUserTypeChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarRight>
      <a-button :loading="serverLoading" @click="getServerInfo">
        <ReloadOutlined />
        <span>刷新监控</span>
      </a-button>
    </template>

    <a-card class="server-card" size="small" title="服务器监控">
      <a-spin :spinning="serverLoading">
        <a-descriptions bordered size="small" :column="4">
          <a-descriptions-item label="主机名">
            {{ server.hostName }}
          </a-descriptions-item>
          <a-descriptions-item label="主机IP">
            {{ server.hostIp }}
          </a-descriptions-item>
          <a-descriptions-item label="操作系统">
            {{ server.osName }} {{ server.osArch }}
          </a-descriptions-item>
          <a-descriptions-item label="系统版本">
            {{ server.osVersion }}
          </a-descriptions-item>
          <a-descriptions-item label="Java 版本">
            {{ server.javaVersion }}
          </a-descriptions-item>
          <a-descriptions-item label="Java 厂商">
            {{ server.javaVendor }}
          </a-descriptions-item>
          <a-descriptions-item label="JVM 名称">
            {{ server.jvmName }}
          </a-descriptions-item>
          <a-descriptions-item label="Redis 连接">
            <a-tag :color="server.redisConnected ? 'success' : 'error'">
              {{ server.redisConnected ? '正常' : '异常' }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="CPU 核心数">
            {{ server.cpuCount }}
          </a-descriptions-item>
          <a-descriptions-item label="系统 CPU 使用率">
            {{ formatPercent(server.systemCpuUsage) }}
          </a-descriptions-item>
          <a-descriptions-item label="进程 CPU 使用率">
            {{ formatPercent(server.processCpuUsage) }}
          </a-descriptions-item>
          <a-descriptions-item label="活跃线程数">
            {{ server.liveThreadCount }}
          </a-descriptions-item>
          <a-descriptions-item label="JVM 内存">
            {{ formatBytes(server.jvmUsedMemory) }} /
            {{ formatBytes(server.jvmMaxMemory) }}
          </a-descriptions-item>
          <a-descriptions-item label="JVM 运行时长">
            {{ formatDuration(server.jvmUptime) }}
          </a-descriptions-item>
          <a-descriptions-item label="磁盘可用空间">
            {{ formatBytes(server.diskUsable) }} /
            {{ formatBytes(server.diskTotal) }}
          </a-descriptions-item>
          <a-descriptions-item label="JVM 启动时间">
            {{ server.jvmStartTime }}
          </a-descriptions-item>
        </a-descriptions>
      </a-spin>
    </a-card>

    <a-table
      :columns="columns"
      :row-key="(record) => record.tokenId"
      :data-source="tableData"
      :pagination="pagination"
      :loading="loading"
      :scroll="{ x: '100%' }"
      @change="handleTableChange"
    ></a-table>
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button, Modal } from 'ant-design-vue'
import {
  ExclamationCircleOutlined,
  LogoutOutlined,
  ReloadOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi } from '@/utils/auth'
import { message } from '@/utils/message'
import { userTypeList, getUserTypeText } from '@/utils/typeDataText'
import {
  getServerMonitorApi,
  getOnlineUserPageListApi,
  kickoutOnlineUserApi,
} from '@/api/system/monitor/monitor'
import {
  OnlineUserPageListRes,
  OnlineUserItem,
  ServerMonitor,
} from '@/api/system/monitor/monitor.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'

type SearchFormType = Partial<
  Omit<OnlineUserPageListRes, 'pageNum' | 'pageSize'>
>

const searchFormInitData: SearchFormType = {
  username: '',
  userType: undefined,
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const userTypeOptions = ref(userTypeList)

const serverLoading = ref(false)

const server = ref<Partial<ServerMonitor>>({})

const getServerInfo = async () => {
  serverLoading.value = true
  try {
    const { data: res } = await getServerMonitorApi()
    server.value = res.data || {}
  } catch (error: any) {
    console.log(error)
  } finally {
    serverLoading.value = false
  }
}

const getOnlineUserPageList = async (params: OnlineUserPageListRes) => {
  const { data: res } = await getOnlineUserPageListApi(params)
  const { data } = res
  return Promise.resolve(data)
}

const {
  data: dataSource,
  run: getTableData,
  loading,
  current: pageNum,
  pageSize,
  total,
} = usePagination(getOnlineUserPageList)

const pagination = computed<PaginationProps>(() => {
  const result: PaginationProps = {
    total: total.value,
    current: pageNum.value,
    pageSize: pageSize.value,
    showSizeChanger: true,
    showTotal: () => `共 ${total.value} 条`,
  }
  return result
})

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum, pageSize): OnlineUserPageListRes => {
  const params: OnlineUserPageListRes = {
    pageSize,
    pageNum,
    ...toRaw(searchForm),
  }
  return params
}

const formatPercent = (value?: number) =>
  typeof value === 'number' ? `${value.toFixed(1)}%` : '-'

const formatBytes = (bytes?: number) => {
  if (typeof bytes !== 'number' || bytes < 0) {
    return '-'
  }
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let value = bytes
  let index = 0
  while (value >= 1024 && index < units.length - 1) {
    value /= 1024
    index += 1
  }
  return `${value.toFixed(index === 0 ? 0 : 2)} ${units[index]}`
}

const formatDuration = (millis?: number) => {
  if (typeof millis !== 'number' || millis < 0) {
    return '-'
  }
  const totalSeconds = Math.floor(millis / 1000)
  const days = Math.floor(totalSeconds / 86400)
  const hours = Math.floor((totalSeconds % 86400) / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60
  const parts: string[] = []
  if (days > 0) {
    parts.push(`${days} 天`)
  }
  parts.push(`${hours} 小时`, `${minutes} 分`, `${seconds} 秒`)
  return parts.join(' ')
}

const formatTimeout = (seconds: number) => {
  if (typeof seconds !== 'number' || seconds < 0) {
    return '-'
  }
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const remainSeconds = seconds % 60
  return [hours, minutes, remainSeconds]
    .map((item) => String(item).padStart(2, '0'))
    .join(':')
}

const handleKickout = async (record: OnlineUserItem) => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: `确认强制下线用户「${record.username}」吗？`,
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await kickoutOnlineUserApi({ tokenId: record.tokenId })
    message.success('强制下线成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const columns = ref(
  [
    {
      title: '序号',
      customRender: ({ index }) => `${index + 1}`,
      customHeaderCell: () => {
        return {
          style: {
            width: '80px',
            minWidth: '80px',
            maxWidth: '80px',
          },
        }
      },
    },
    {
      title: '用户名',
      dataIndex: 'username',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
          },
        }
      },
    },
    {
      title: '用户类型',
      dataIndex: 'userType',
      customRender: ({ text }) => getUserTypeText(text),
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
    },
    {
      title: '登录时间',
      dataIndex: 'loginTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '160px',
            width: '160px',
            maxWidth: '160px',
          },
        }
      },
    },
    {
      title: '剩余有效期',
      dataIndex: 'timeoutSeconds',
      customRender: ({ text }) => formatTimeout(text),
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    hasPermi(PermissionKeysEnum.SYSTEM_MONITOR_KICKOUT)
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '110px',
                minWidth: '110px',
                maxWidth: '110px',
              },
            }
          },
          customRender: ({ record }: { record: OnlineUserItem }) => {
            return h(
              Button,
              {
                type: 'text',
                danger: true,
                onClick: () => handleKickout(record),
              },
              [h(LogoutOutlined), '强制下线']
            )
          },
        }
      : undefined,
  ].filter((item) => Boolean(item))
)

const handleRefresh = () => {
  getTableData(
    getParams(
      pagination.value.current || 1,
      pagination.value.pageSize || PAGE_SIZE_DEFAULT
    )
  )
}

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleUsernameBlur = () => handleSearch()

const handleUserTypeChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

onMounted(() => {
  getServerInfo()
  handleReset()
})
</script>

<style lang="scss" scoped>
.server-card {
  margin-bottom: 16px;
}
</style>
