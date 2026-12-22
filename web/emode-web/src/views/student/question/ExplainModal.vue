<template>
  <a-modal
    v-model:open="isOpen"
    :title="questionId ? '修改问题' : '新增问题'"
    :maskClosable="false"
    :width="1000"
  >
    <div>
      <div class="mb-16">
        <a-button
          v-hasPermi="[PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN_ADD]"
          type="primary"
          @click="handleAdd"
        >
          <PlusOutlined />
          <span>新增</span>
        </a-button>
      </div>
      <a-table
        :columns="columns"
        :row-key="(record) => record.id"
        :data-source="tableData"
        :loading="loading"
        :scroll="{ x: '100%' }"
      ></a-table>
    </div>
    <template #footer>
      <a-button @click="handleCancel">取消</a-button>
    </template>

    <AddOrUpdateExplainModal
      v-model:open="addOrUpdateModalOpen"
      :question-id="questionId"
      :explain-id="curentRow?.id"
      :explain="curentRow"
      @custom-ok="handleOk"
    />
  </a-modal>
</template>
<script setup lang="ts">
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  onMounted,
  h,
} from 'vue'
import { message, Modal, Button } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import {
  getExplainApi,
  deleteExplainApi,
} from '@/api/student/question/question'
import { ExplainItem } from '@/api/student/question/question.d'
import { PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import AddOrUpdateExplainModal from '@/views/student/question/AddOrUpdateExplain.vue'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
}

interface PropsType {
  open: boolean
  questionId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  questionId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<ExplainItem | null | undefined>(null)

const tableData = ref<ExplainItem[]>([])

const loading = ref(true)

const getDetail = async (questionId: number) => {
  loading.value = true
  try {
    const { data: res } = await getExplainApi({ id: questionId })
    const { data } = res
    tableData.value = data || []
  } catch (error) {
    console.log(error)
    tableData.value = []
  } finally {
    loading.value = false
  }
}

const reload = async () => {
  await getDetail(props.questionId as number)
}

const handleDelete = async () => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认删除当前数据吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await deleteExplainApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    reload()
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
      title: '解题人',
      dataIndex: 'explainUsername',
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
      title: '题解',
      dataIndex: 'explainContent',
      // customHeaderCell: () => {
      //   return {
      //     style: {
      //       width: '400px',
      //       minWidth: '400px',
      //       maxWidth: '400px',
      //     },
      //   }
      // },
    },
    hasPermiOr([
      PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN_EDIT,
      PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN_REMOVE,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '200px',
                minWidth: '200px',
                maxWidth: '200px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN_EDIT)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        addOrUpdateModalOpen.value = true
                      },
                    },
                    [h(EditOutlined), '修改']
                  )
                : '',
              hasPermi(PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN_REMOVE)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        handleDelete()
                      },
                    },
                    [h(DeleteOutlined), '删除']
                  )
                : '',
            ])
          },
        }
      : undefined,
  ].filter((item) => Boolean(item))
)

watch([() => props.open], async () => {
  isOpen.value = props.open
  if (props.open) {
    if (props.questionId) {
      await getDetail(props.questionId)
    }
  }
})

watch([() => isOpen.value], () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
})

const handleAdd = () => {
  addOrUpdateModalOpen.value = true
  curentRow.value = null
}

const handleCancel = () => {
  isOpen.value = false
}

const handleOk = () => {
  reload()
}

onMounted(() => {})
</script>

<style lang="scss" scoped></style>
