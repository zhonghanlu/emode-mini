<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="关键字">
          <a-input
            v-model:value="searchForm.paperName"
            placeholder="请输入试卷或题目名称"
            allowClear
            @blur="handleSearch"
          />
        </a-form-item>
        <a-form-item label="提交类型">
          <a-select
            v-model:value="searchForm.submitType"
            :options="submitTypeList"
            placeholder="请选择提交类型"
            @change="handleSubmitTypeChange"
          />
        </a-form-item>
        <a-form-item label="语言">
          <a-select
            v-model:value="searchForm.language"
            :options="courseTypeList"
            placeholder="请选择编程语言"
            allowClear
            @change="handleSearch"
          />
        </a-form-item>
        <a-form-item
          v-if="searchForm.submitType === SubmitTypeEnum.SIMPLE"
          label="题目类型"
        >
          <a-select
            v-model:value="searchForm.problemType"
            :options="problemTypeList"
            placeholder="请选择题目类型"
            allowClear
            @change="handleSearch"
          />
        </a-form-item>
      </a-form>
    </template>

    <div class="table-container">
      <a-table
        :columns="columns"
        :row-key="(record) => record.id"
        :data-source="tableData"
        :pagination="pagination"
        :loading="loading"
        :row-class-name="getRowClassName"
        class="submit-records-table"
        @change="handleTableChange"
      />
    </div>
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, toRaw, computed, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import {
  type TableProps,
  type TablePaginationConfig,
  type PaginationProps,
  Tooltip,
  Button,
  Tag,
} from 'ant-design-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import {
  getSubmitPageListApi,
  getSubmitPagerPageListApi,
} from '@/api/student/submit/submit'
import {
  SubmitPageListReq,
  SubmitTypeEnum,
  SubmitStatusEnum,
} from '@/api/student/submit/submit.d'
import {
  courseTypeList,
  getCourseTypeByText,
  getPaperTpTypeEnumByText,
  getProblemTypeByText,
  problemTypeList,
  submitTypeList,
} from '@/utils/typeDataText'

import PageWithSearch from '@/components/PageWithSearch/index.vue'
import { EyeOutlined } from '@ant-design/icons-vue'

type SearchFormType = Partial<Omit<SubmitPageListReq, 'pageNum' | 'pageSize'>>

const router = useRouter()

const searchFormInitData: SearchFormType = {
  problemType: undefined,
  paperName: '',
  submitType: SubmitTypeEnum.SIMPLE,
  language: undefined,
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: SubmitPageListReq) => {
  const { data: res } =
    params.submitType === SubmitTypeEnum.PAPER
      ? await getSubmitPagerPageListApi(params)
      : await getSubmitPageListApi(params)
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
} = usePagination(getPageList)

// 获取分数样式类名
const getScoreClass = (score: number) =>
  score > 0 ? 'score-correct' : 'score-incorrect'

// 获取试卷分数样式类名
const getPaperScoreClass = (score: number, totalScore: number) => {
  const percentage = (score / totalScore) * 100
  if (percentage >= 80) return 'score-excellent'
  if (percentage >= 60) return 'score-good'
  return 'score-poor'
}

// 获取行样式类名
const getRowClassName = (_record: any, index: number) =>
  index % 2 === 0 ? 'table-row-even' : 'table-row-odd'

const pagination = computed<PaginationProps>(() => ({
  total: total.value,
  current: pageNum.value,
  pageSize: pageSize.value,
  showSizeChanger: true,
  showTotal: () => `共 ${total.value} 条`,
}))

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum: number, pageSize: number): SubmitPageListReq => ({
  pageSize,
  pageNum,
  ...toRaw(searchForm),
})

const columns = computed(() => {
  if (searchForm.submitType === SubmitTypeEnum.PAPER) {
    return [
      {
        title: '序号',
        customRender: ({ index }) =>
          h('span', { class: 'index-badge' }, `${index + 1}`),
        customHeaderCell: () => ({ style: { width: '80px' } }),
        align: 'center',
      },
      {
        title: '试卷名称',
        dataIndex: 'testPaperName',
        customRender({ record }) {
          return h(Tooltip, { title: record.testPaperName }, [
            h('div', { class: 'name-cell' }, [
              h('span', { class: 'icon' }, '📝'),
              h('span', { class: 'name' }, record.testPaperName),
            ]),
          ])
        },
        customHeaderCell: () => ({ style: { width: '200px' } }),
      },
      {
        title: '得分/总分',
        dataIndex: 'totalScore',
        customRender: ({ record }) => {
          const percentage =
            (record.totalScore / record.totalProblemScore) * 100
          const scoreClass = getPaperScoreClass(
            record.totalScore,
            record.totalProblemScore
          )
          return h('div', { class: 'score-container' }, [
            h(
              'span',
              { class: `score-value ${scoreClass}` },
              `${record.totalScore}/${record.totalProblemScore}`
            ),
            h('div', { class: 'score-bar' }, [
              h('div', {
                class: `score-fill ${scoreClass}`,
                style: { width: `${percentage}%` },
              }),
            ]),
          ])
        },
        customHeaderCell: () => ({ style: { width: '120px' } }),
        align: 'center',
      },
      {
        title: '试卷类型',
        dataIndex: 'tpType',
        customRender: ({ record }) => {
          const typeText = getPaperTpTypeEnumByText(record.tpType)
          return h(Tag, { color: 'processing' }, typeText)
        },
        customHeaderCell: () => ({ style: { width: '100px' } }),
        align: 'center',
      },
      {
        title: '作答耗时',
        dataIndex: 'optTime',
        customRender: ({ record }) =>
          h('span', { class: 'time-text' }, record.optTime || '-'),
        customHeaderCell: () => ({ style: { width: '100px' } }),
        align: 'center',
      },
      {
        title: '提交时间',
        dataIndex: 'createTime',
        customRender: ({ record }) =>
          h('span', { class: 'time-cell' }, record.createTime),
        customHeaderCell: () => ({ style: { width: '140px' } }),
        align: 'center',
      },
      {
        title: '操作',
        dataIndex: 'opt',
        customRender: ({ record }) => {
          return h(
            Button,
            {
              type: 'primary',
              size: 'small',
              ghost: true,
              onClick: () => {
                const url = router.resolve({
                  path: `/paper/info`,
                  query: {
                    id: record.paperId,
                    recordId: record.id,
                    onlyRelationId: record.onlyRelationId,
                    createTime: encodeURIComponent(record.createTime),
                  },
                }).href
                window.open(url, '_blank')
              },
              class: 'detail-btn',
            },
            [h(EyeOutlined), '查看详情']
          )
        },
        customHeaderCell: () => ({ style: { width: '100px' } }),
        align: 'center',
      },
    ]
  }

  return [
    {
      title: '序号',
      customRender: ({ index }) =>
        h('span', { class: 'index-badge' }, `${index + 1}`),
      customHeaderCell: () => ({ style: { width: '80px' } }),
      align: 'center',
    },
    {
      title: '题目名称',
      dataIndex: 'problemName',
      customRender({ record }) {
        return h(Tooltip, { title: record.problemName }, [
          h(
            'div',
            {
              class: 'name-cell',
              style: {
                width: '100%',
                overflow: 'hidden',
                maxHeight: '40px',
              },
            },
            [
              h('span', { class: 'icon' }, ''),
              h('span', { class: 'name' }, record.problemName),
            ]
          ),
        ])
      },
      customHeaderCell: () => ({ style: { width: '200px' } }),
    },
    {
      title: '结果和分数',
      dataIndex: 'score',
      customRender: ({ record }) => {
        const isCorrect = record.status === SubmitStatusEnum.STATUS_ACCEPTED
        return h('div', { class: 'result-container' }, [
          h(
            Tag,
            {
              color: isCorrect ? 'success' : 'error',
              class: 'result-tag',
            },
            record.status
          ),
          h(
            'span',
            { class: `score-badge ${getScoreClass(record.score)}` },
            record.score
          ),
        ])
      },
      customHeaderCell: () => ({ style: { width: '150px' } }),
      align: 'center',
    },
    {
      title: '题目类型',
      dataIndex: 'problemType',
      customRender: ({ record }) => {
        const typeText = getProblemTypeByText(record.problemType)
        return h(Tag, { color: 'processing' }, typeText)
      },
      customHeaderCell: () => ({ style: { width: '100px' } }),
      align: 'center',
    },
    {
      title: '内存(kb)',
      dataIndex: 'optMemory',
      customRender: ({ record }) =>
        h('span', { class: 'memory-text' }, record.optMemory || '-'),
      customHeaderCell: () => ({ style: { width: '100px' } }),
      align: 'center',
    },
    {
      title: '时间(ms)',
      dataIndex: 'optTime',
      customRender: ({ record }) =>
        h('span', { class: 'time-text' }, record.optTime || '-'),
      customHeaderCell: () => ({ style: { width: '100px' } }),
      align: 'center',
    },
    {
      title: '语言',
      dataIndex: 'language',
      customRender: ({ record }) => {
        const langText = getCourseTypeByText(record.language)
        return h(Tag, { color: 'default' }, langText)
      },
      customHeaderCell: () => ({ style: { width: '100px' } }),
      align: 'center',
    },
    {
      title: '提交时间',
      dataIndex: 'createTime',
      customRender: ({ record }) =>
        h('span', { class: 'time-cell' }, record.createTime),
      customHeaderCell: () => ({ style: { width: '140px' } }),
      align: 'center',
    },
    {
      title: '操作',
      dataIndex: 'opt',
      customRender: ({ record }) => {
        return h(
          Button,
          {
            type: 'primary',
            size: 'small',
            ghost: true,
            onClick: () => {
              const url = router.resolve({
                path: `/question/answer`,
                query: {
                  id: record.problemId,
                  recordId: record.id,
                },
              }).href
              window.open(url, '_blank')
            },
            class: 'detail-btn',
          },
          [h(EyeOutlined), '查看详情']
        )
      },
      customHeaderCell: () => ({ style: { width: '100px' } }),
      align: 'center',
    },
  ]
})

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleSubmitTypeChange = () => {
  searchForm.problemType = undefined
  handleSearch()
}

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

onMounted(() => {
  handleReset()
})
</script>

<style lang="scss" scoped>
.table-container {
  background: #ffffff;
  margin-top: 16px;
  //padding: 0 16px;
  box-sizing: border-box;
  overflow: hidden;

  .submit-records-table {
    width: 100%;
    overflow-x: hidden;

    :deep(.ant-table-thead) {
      background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);

      .ant-table-cell {
        font-weight: 700;
        color: #1e293b;
        font-size: 14px;
        padding: 16px 12px;
        border-bottom: 2px solid #e2e8f0;
        text-align: center;

        &::before {
          display: none;
        }
      }
    }

    :deep(.ant-table-tbody) {
      .ant-table-row {
        transition: all 0.3s ease;

        &:hover {
          background-color: #f8fafc !important;
          transform: translateY(-1px);
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
        }

        &.table-row-even {
          background-color: #ffffff;
        }

        &.table-row-odd {
          background-color: #f8fafc;
        }

        .ant-table-cell {
          padding: 16px 12px;
          border-bottom: 1px solid #f1f5f9;
          font-size: 14px;
          color: #475569;
          max-height: 60px;
          overflow: hidden;
          line-height: 1.4;
          vertical-align: middle;
        }
      }
    }

    :deep(.ant-pagination) {
      margin: 16px 24px;

      .ant-pagination-item {
        border-radius: 8px;
        border: 1px solid #e2e8f0;

        &:hover {
          border-color: #4096ff;
        }

        &.ant-pagination-item-active {
          border-color: #4096ff;
        }
      }
    }

    :deep(.ant-table-container) {
      overflow-x: hidden;
    }
  }
}

// 序号徽章样式
.index-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #4096ff 0%, #69b1ff 100%);
  color: white;
  border-radius: 50%;
  font-weight: 700;
  font-size: 12px;
  box-shadow: 0 2px 4px rgba(64, 150, 255, 0.3);
}

// 名称单元格通用样式
.name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  max-width: 200px;
  height: 40px;

  .icon {
    font-size: 16px;
    flex-shrink: 0;
  }

  .name {
    font-weight: 600;
    color: #1e293b;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    flex: 1;
    min-width: 0;
    line-height: 1.4;
    max-height: 2.8em;
  }
}

// 分数容器
.score-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  .score-value {
    font-weight: 700;
    font-size: 14px;

    &.score-excellent {
      color: #10b981;
    }

    &.score-good {
      color: #f59e0b;
    }

    &.score-poor {
      color: #ef4444;
    }
  }

  .score-bar {
    width: 60px;
    height: 4px;
    background-color: #e2e8f0;
    border-radius: 2px;
    overflow: hidden;

    .score-fill {
      height: 100%;
      border-radius: 2px;
      transition: width 0.3s ease;

      &.score-excellent {
        background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
      }

      &.score-good {
        background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
      }

      &.score-poor {
        background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
      }
    }
  }
}

// 结果容器
.result-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  .result-tag {
    font-weight: 600;
    font-size: 12px;
  }

  .score-badge {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 24px;
    height: 24px;
    padding: 0 8px;
    border-radius: 12px;
    font-weight: 700;
    font-size: 12px;

    &.score-correct {
      background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
      color: white;
    }

    &.score-incorrect {
      background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
      color: white;
    }
  }
}

// 时间文本样式
.time-text,
.memory-text,
.time-cell {
  font-family: 'Courier New', monospace;
  font-size: 13px;
}

.time-text,
.memory-text {
  color: #64748b;
}

.time-cell {
  color: #475569;
}

// 详情按钮
.detail-btn {
  border-radius: 20px !important;
  font-weight: 600;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(64, 150, 255, 0.3);
  }
}
</style>
