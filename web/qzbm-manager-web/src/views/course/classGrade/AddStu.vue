<template>
  <a-modal
    v-model:open="isOpen"
    title="班级新增人员数据"
    :footer="null"
    width="80%"
  >
    <div class="patriarch-info">
      <a-card class="small-space mb-32-i" title="班级基本信息">
        <a-form layout="inline">
          <a-form-item label="班级名称">{{ info?.classGradeName }}</a-form-item>
        </a-form>
      </a-card>
      <a-card class="small-space mb-32-i" title="学生数据">
        <a-form>
          <a-select
            v-model:value="stuType"
            class="select-w200-i"
            :options="classGradeStuTypeList"
            placeholder="请选择学生类型"
            @change="handleStuTypeChange"
          ></a-select>
        </a-form>
        <a-table :data-source="tableData" :columns="columns"></a-table>
      </a-card>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import {
  ref,
  defineProps,
  withDefaults,
  defineEmits,
  watch,
  computed,
  h,
} from 'vue'
import { Button, message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { classGradeStuTypeList } from '@/utils/typeDataText'
import {
  getClassGradeAlreadyOutApi,
  classGradeAddStuApi,
} from '@/api/course/classGrade/classGrade'
import {
  ClassGrade,
  ClassGradeAlreadyOutStuInfo,
  StuTypeEnum,
} from '@/api/course/classGrade/classGrade.d'
import { getHandlerClassPageListApi } from '@/api/course/handlerClass/handlerClass'
import {
  HandlerClass,
  HandlerClassStatusEnum,
} from '@/api/course/handlerClass/handlerClass.d'

interface PropsType {
  open: boolean
  classGradeId?: number
  classGrade?: ClassGrade
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  classGradeId: undefined,
  classGrade: undefined,
})

const emits = defineEmits<{
  (event: 'update:open', value: boolean)
}>()

const isOpen = ref(false)

const stuType = ref<StuTypeEnum>(StuTypeEnum.HANDLE_CLASS)

const info = ref<ClassGrade | null | undefined>(null)

const classGradeAlreadyOutStus = ref<ClassGradeAlreadyOutStuInfo[]>([])

const handelClassStus = ref<HandlerClass[]>([])

const classGradeAddStu = async (
  stu: HandlerClass | ClassGradeAlreadyOutStuInfo
) => {
  try {
    await classGradeAddStuApi({
      classGradeId: props.classGradeId as number,
      stuId: stu.stuId,
      stuType: stuType.value,
    })
    message.success('添加成功')
    if (stuType.value === StuTypeEnum.HANDLE_CLASS) {
      // handelClassStus.value = handelClassStus.value.filter(
      //   (item) => item.stuId !== stu.stuId
      // )
      getHandlerClassList()
    } else {
      // classGradeAlreadyOutStus.value = classGradeAlreadyOutStus.value.filter(
      //   (item) => item.stuId !== stu.stuId
      // )
      getClassGradeAlreadyOut()
    }
  } catch (error) {
    console.log(error)
  }
}

const tableData = computed(() => {
  return stuType.value === StuTypeEnum.HANDLE_CLASS
    ? handelClassStus.value
    : classGradeAlreadyOutStus.value
})

const columns = ref([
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
    title: '学生姓名',
    dataIndex: 'stuName',
  },
  {
    title: '操作',
    dataIndex: 'operation',
    fixed: 'right',
    customHeaderCell: () => {
      return {
        style: {
          width: '170px',
          minWidth: '170px',
          maxWidth: '170px',
        },
      }
    },
    customRender: ({ record }) => {
      return h('div', { style: { textAlign: 'center' } }, [
        h(
          Button,
          {
            type: 'text',
            onClick: () => {
              classGradeAddStu(record)
            },
          },
          [h(PlusOutlined), '添加']
        ),
      ])
    },
  },
])

const getClassGradeDetail = async (classGradeId: number) => {
  try {
    console.log(classGradeId)
    // const res = await getStuPatriarchInfoApi({ id })
    const res = { data: { data: props.classGrade } }
    info.value = res.data?.data
  } catch (error) {
    console.log(error)
    info.value = null
  }
}

const getClassGradeAlreadyOut = async () => {
  try {
    const res = await getClassGradeAlreadyOutApi()
    classGradeAlreadyOutStus.value = res.data?.data || []
  } catch (error) {
    console.log(error)
    classGradeAlreadyOutStus.value = []
  }
}

const getHandlerClassList = async () => {
  try {
    const res = await getHandlerClassPageListApi({
      handlerClassStatus: HandlerClassStatusEnum.TO_HANDLER_CLASS,
      pageNum: 1,
      pageSize: 1000,
    })
    handelClassStus.value = res.data?.data?.records || []
  } catch (error) {
    console.log(error)
    handelClassStus.value = []
  }
}

const handleStuTypeChange = () => {
  if (stuType.value === StuTypeEnum.HANDLE_CLASS) {
    getHandlerClassList()
  } else {
    getClassGradeAlreadyOut()
  }
}

const init = () => {
  getClassGradeAlreadyOut()
  getHandlerClassList()
}

watch([() => props.open], async () => {
  isOpen.value = props.open

  if (isOpen.value) {
    init()
  }

  if (isOpen.value && props.classGradeId) {
    getClassGradeDetail(props.classGradeId)
  }
})

watch([() => isOpen.value], () => {
  emits('update:open', isOpen.value)
})
</script>

<style lang="scss" scoped></style>
