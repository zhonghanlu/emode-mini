<template>
  <a-modal
    v-model:open="isOpen"
    title="作业详情"
    :maskClosable="false"
    :width="1100"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-table
      :columns="columns"
      :row-key="(record) => record.id"
      :data-source="tableData"
      :pagination="{ position: ['none', 'none'] }"
      :loading="loading"
      :scroll="{ x: '80%' }"
    ></a-table>
    <template #footer>
      <a-button @click="handleClose">取消</a-button>
    </template>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, h, withDefaults, defineProps, watch, defineEmits } from 'vue'
import {
  getHomeworkPerformanceListApi,
  HomeworkPerformanceReq,
  HomeworkPerformanceRes,
} from '@/api/student/homework/homework'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'ok',
}

interface PropsType {
  open: boolean
  paperId?: number
  courseId?: number
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void

  (e: EmitsEnum.OK): void
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  paperId: undefined,
  courseId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const tableData = ref<HomeworkPerformanceRes[]>([])

const loading = ref(false)

const initialColumns = [
  // {
  //   title: '序号',
  //   customRender: ({ index }) => `${index + 1}`,
  //   customHeaderCell: () => {
  //     return {
  //       style: {
  //         width: '80px',
  //         minWidth: '80px',
  //         maxWidth: '80px',
  //       },
  //     }
  //   },
  // },
  {
    title: '排名',
    dataIndex: 'ranking',
    customHeaderCell: () => {
      return {
        style: {
          width: '80px',
          minWidth: '80px',
          maxWidth: '80px',
        },
      }
    },
    customRender: ({ record }) => {
      const ranking = record.ranking || 0
      let color = '#000'
      let backgroundColor = 'transparent'
      let fontWeight = 'normal'

      if (ranking === 1) {
        color = '#fff'
        backgroundColor = '#ff4d4f'
        fontWeight = 'bold'
      } else if (ranking === 2) {
        color = '#fff'
        backgroundColor = '#faad14'
        fontWeight = 'bold'
      } else if (ranking === 3) {
        color = '#fff'
        backgroundColor = '#1890ff'
        fontWeight = 'bold'
      }

      return h(
        'div',
        {
          style: {
            padding: '0 8px',
            backgroundColor,
            color,
            fontWeight,
            borderRadius: '10px',
            textAlign: 'center',
            width: '60px',
          },
        },
        ranking
      )
    },
  },
  {
    title: '学生名称',
    dataIndex: 'studentName',
    customHeaderCell: () => {
      return {
        style: {
          width: '120px',
          minWidth: '120px',
          maxWidth: '120px',
        },
      }
    },
  },
  {
    title: '总分',
    dataIndex: 'totalScore',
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
    title: '编程题总耗时(s)',
    dataIndex: 'optTotalTime',
    customHeaderCell: () => {
      return {
        style: {
          width: '140px',
          minWidth: '140px',
          maxWidth: '140px',
        },
      }
    },
  },
  {
    title: '已解决',
    dataIndex: 'solve',
    width: 100,
    customHeaderCell: () => {
      return {
        style: {
          width: '100px',
          minWidth: '100px',
          maxWidth: '100px',
        },
      }
    },
    customRender: ({ record }) => {
      const solve = record.solve || 0
      return h(
        'div',
        {
          style: {
            padding: '0 8px',
            backgroundColor: solve === 0 ? '#fff3cd' : 'transparent',
            borderRadius: '4px',
            textAlign: 'center',
          },
        },
        solve
      )
    },
  },
]

const columns = ref(initialColumns)

const getList = async (params: HomeworkPerformanceReq) => {
  loading.value = true
  try {
    const { data: res } = await getHomeworkPerformanceListApi(params)
    const { data } = res
    let _data = data || []
    const bmOjOptFinishVoList = _data[0]?.bmOjOptFinishVoList || []
    const newColumns = bmOjOptFinishVoList.map((item) => {
      const dataIndex = `${item.problemNo}`
      _data = _data.map((row) => {
        row[dataIndex] = row.bmOjOptFinishVoList.find(
          (sitem) => sitem.problemNo === item.problemNo
        )
        return row
      })
      return {
        title: '题号：' + dataIndex,
        dataIndex,
        width: 140,
        // record，column.dataIndex
        customRender: ({ record, column: { dataIndex } }) => {
          const { singleScore, singleRanking, optTime } = record[dataIndex]

          // 处理整个格子的背景样式
          let backgroundColor = 'transparent'
          let color = '#000'

          if (singleRanking === 1) {
            backgroundColor = '#fff2f0'
            color = '#ff4d4f'
          } else if (singleRanking === 2) {
            backgroundColor = '#fffbe6'
            color = '#faad14'
          } else if (singleRanking === 3) {
            backgroundColor = '#e6f7ff'
            color = '#1890ff'
          }

          return h(
            'div',
            {
              style: {
                backgroundColor,
                color,
                padding: '8px',
                borderRadius: '4px',
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
              },
            },
            [
              h('div', {}, ['分数: ', singleScore]),
              h('div', {}, ['时间: ', optTime, '秒']),
              h(
                'div',
                {
                  style: {
                    fontWeight: 'bold',
                    marginTop: '2px',
                  },
                },
                ['排名: ', singleRanking]
              ),
            ]
          )
        },
      }
    })

    tableData.value = _data
    columns.value = [...columns.value, ...newColumns] as any
  } catch (error) {
    console.log(error)
    tableData.value = []
  } finally {
    loading.value = false
  }
}

const reloadList = async () => {
  if (props.paperId && props.courseId) {
    await getList({
      courseId: props.courseId,
      paperId: props.paperId,
    })
  }
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  if (props.open) {
    reloadList()
  }
})

const handleCancel = () => {
  columns.value = [...initialColumns]
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = () => {
  handleCancel()
}

const handleClose = () => {
  isOpen.value = false
  columns.value = [...initialColumns]
  handleCancel()
}
</script>

<style lang="css" scoped></style>
