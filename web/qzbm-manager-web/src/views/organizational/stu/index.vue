<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="学生姓名">
          <a-input
            v-model:value="searchForm.stuName"
            placeholder="请输入学生姓名"
            allowClear
            @blur="handleStuNameBlur"
          />
        </a-form-item>
        <a-form-item label="学生性别">
          <a-select
            v-model:value="searchForm.stuSex"
            placeholder="请选择学生手机"
            allowClear
            :options="sexList"
            @blur="handleStuSexChange"
          />
        </a-form-item>
        <a-form-item label="所在学校">
          <a-select
            v-model:value="searchForm.stuCurSchoolId"
            placeholder="请选择所在学校"
            allowClear
            :options="schoolList"
            :fieldNames="{ label: 'constantKey', value: 'id' }"
            @change="handleStuCurSchoolChange"
          />
        </a-form-item>
        <a-form-item label="所在年级">
          <a-select
            v-model:value="searchForm.stuCurGradeId"
            placeholder="请选择所在年级"
            allowClear
            :options="gradeList"
            :fieldNames="{ label: 'constantKey', value: 'id' }"
            @change="handleStuCurGradeChange"
          />
        </a-form-item>
        <a-form-item label="是否开通OJ">
          <a-select
            v-model:value="searchForm.ojFlag"
            placeholder="请选择是否开通OJ"
            allowClear
            :options="yesOrNoList"
            @change="handleOjFlagChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_STU_ADD]"
        type="primary"
        @click="handleAdd"
      >
        <PlusOutlined />
        <span>新增</span>
      </a-button>
    </template>

    <a-table
      :columns="columns"
      :row-key="(record) => record.id"
      :data-source="tableData"
      :pagination="pagination"
      :loading="loading"
      :scroll="{ x: '100%' }"
      @change="handleTableChange"
    ></a-table>

    <AddOrUpdateModal
      v-model:open="addOrUpdateModalOpen"
      :stuId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
    <PatriarchInfoModal
      v-model:open="patriarcInfoModalOpen"
      :stuId="curentRow?.id"
    />
    <HourConvertModal
      v-model:open="hourConvertModalOpen"
      :stuId="curentRow?.id"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button, Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
  InfoCircleOutlined,
  SwapOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import { filePrefix } from '@/utils/file'
import {
  sexList,
  getSexText,
  getCourseTypeByText,
  yesOrNoList,
} from '@/utils/typeDataText'
import {
  getStuPageListApi,
  deleteStuApi,
  getSchoolOrGradeApi,
} from '@/api/organizational/stu/stu'
import {
  StuPageListReq,
  Stu,
  SchoolOrGrade,
} from '@/api/organizational/stu/stu.d'
import { SchoolOrGradeEnum } from '@/api/types.d'
import { formatPrice } from '@/utils/util'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/organizational/stu/AddOrUpdate.vue'
import PatriarchInfoModal from '@/views/organizational/stu/PatriarchInfo.vue'
import HourConvertModal from '@/views/organizational/stu/HourConvert.vue'

type SearchFormType = Partial<Omit<StuPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  stuName: '',
  stuCurSchoolId: undefined,
  stuCurGradeId: undefined,
  stuSex: undefined,
  ojFlag: undefined,
}

const addOrUpdateModalOpen = ref(false)

const patriarcInfoModalOpen = ref(false)

const hourConvertModalOpen = ref(false)

const curentRow = ref<Stu | undefined>(undefined)

const schoolList = ref<SchoolOrGrade[]>([])

const gradeList = ref<SchoolOrGrade[]>([])

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: StuPageListReq) => {
  const { data: res } = await getStuPageListApi(params)
  const { data } = res
  return Promise.resolve(data)
}

const getSchoolOrGrade = async (type: SchoolOrGradeEnum) => {
  const { data: res } = await getSchoolOrGradeApi({ type })
  const { data } = res
  return data || []
}

const getSchoolList = async () => {
  schoolList.value = await getSchoolOrGrade(SchoolOrGradeEnum.SCHOOL)
}

const getGradeList = async () => {
  gradeList.value = await getSchoolOrGrade(SchoolOrGradeEnum.GRADE)
}

const {
  data: dataSource,
  run: getTableData,
  loading,
  current: pageNum,
  pageSize,
  total,
} = usePagination(getPageList)

const pagination = computed<PaginationProps>(() => {
  console.log(pageSize.value, 'pageSize.value')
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

const getParams = (pageNum, pageSize): StuPageListReq => {
  const params: StuPageListReq = {
    pageSize,
    pageNum,
    ...toRaw(searchForm),
  }
  return params
}

const handleRefresh = () => {
  getTableData(
    getParams(
      pagination.value.current || 1,
      pagination.value.pageSize || PAGE_SIZE_DEFAULT
    )
  )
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
    await deleteStuApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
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
      title: '学生头像',
      dataIndex: 'stuAvatarUrl',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ text }) =>
        text
          ? h(
              'img',
              { src: `${filePrefix}${text}`, style: { height: '35px' } },
              ''
            )
          : undefined,
    },
    {
      title: '学生姓名',
      dataIndex: 'stuName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
          },
        }
      },
    },
    {
      title: '学生性别',
      dataIndex: 'stuPhone',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getSexText(record?.stuSex),
    },
    {
      title: '学生生日',
      dataIndex: 'stuBirth',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
          },
        }
      },
      customRender: ({ record }) =>
        record.stuBirth ? record.stuBirth.split(' ')[0] : undefined,
    },
    {
      title: '当前学校',
      dataIndex: 'stuCurSchool',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '150px',
            width: '150px',
            maxWidth: '150px',
          },
        }
      },
    },
    {
      title: '当前年级',
      dataIndex: 'stuCurGrade',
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
      title: '课时内容',
      dataIndex: 'bmStuClassHourDataVoList',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '150px',
            width: '150px',
            maxWidth: '150px',
          },
        }
      },
      customRender: ({ record }) =>
        // `<div>${getCourseTypeByText(item.classHourType)}：${item.classHour}课时</div>`
        h(
          'div',
          {},
          record?.bmStuClassHourDataVoList.map((item) => {
            const classHour = formatPrice(item.classHour)
            return item.classHourType
              ? h(
                  'div',
                  {
                    class: classHour < 6 ? 'class-hour-error' : '',
                  },
                  `${getCourseTypeByText(item.classHourType)}：${classHour}课时`
                )
              : ''
          })
        ),
    },
    {
      title: '出勤率',
      dataIndex: 'attendRate',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '150px',
            width: '150px',
            maxWidth: '150px',
          },
        }
      },
      customRender: ({ record }) => {
        const attendRate = record.attendRate || 0
        let className = ''
        if (attendRate < 60) {
          className = 'sign-error' // 标红
        } else if (attendRate < 90) {
          className = 'sign-warning' // 标黄
        } else {
          className = 'sign-success' // 标绿
        }
        return h(
          'div',
          {
            class: className,
          },
          `${attendRate}%`
        )
      },
    },
    {
      title: 'OJ账户',
      dataIndex: 'ojAccount',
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
    hasPermiOr([
      PermissionKeysEnum.ORG_STU_EDIT,
      PermissionKeysEnum.ORG_STU_REMOVE,
      PermissionKeysEnum.ORG_STU_PATRIARCH,
      PermissionKeysEnum.ORG_STU_CONVERT,
    ])
      ? {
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
              hasPermi(PermissionKeysEnum.ORG_STU_EDIT)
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
              hasPermi(PermissionKeysEnum.ORG_STU_REMOVE)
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
              hasPermi(PermissionKeysEnum.ORG_STU_CONVERT)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        hourConvertModalOpen.value = true
                      },
                    },
                    [h(SwapOutlined), '课时转换']
                  )
                : '',
              hasPermi(PermissionKeysEnum.ORG_STU_PATRIARCH)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        patriarcInfoModalOpen.value = true
                      },
                    },
                    [h(InfoCircleOutlined), '家长详情']
                  )
                : '',
            ])
          },
        }
      : undefined,
  ].filter((item) => Boolean(item))
)

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleStuNameBlur = () => handleSearch()

const handleStuSexChange = () => handleSearch()

const handleStuCurSchoolChange = () => handleSearch()

const handleStuCurGradeChange = () => handleSearch()

const handleOjFlagChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleAdd = () => {
  curentRow.value = undefined
  addOrUpdateModalOpen.value = true
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

const init = async () => {
  handleReset()
  getSchoolList()
  getGradeList()
}

onMounted(() => {
  init()
})
</script>

<style lang="css" scoped>
::v-deep(.class-hour-error) {
  color: #ff4d4f;
}

::v-deep(.sign-error) {
  color: #ff4d4f; /* 红色 */
}

::v-deep(.sign-warning) {
  color: #faad14; /* 黄色 */
}

::v-deep(.sign-success) {
  color: #52c41a; /* 黄色 */
}
</style>
