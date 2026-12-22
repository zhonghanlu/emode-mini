<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="班级名称">
          <a-input
            v-model:value="searchForm.classGradeName"
            placeholder="请输入班级名称"
            allowClear
            @blur="handleClassGradeNameBlur"
          />
        </a-form-item>
        <a-form-item label="意向时间">
          <a-select
            v-model:value="searchForm.intentionCurTime"
            placeholder="请选择意向时间"
            allowClear
            :options="intentionTimeList"
            @blur="handleIntentionCurTimeChange"
          />
        </a-form-item>
        <a-form-item label="教室名称">
          <a-input
            v-model:value="searchForm.classroomName"
            placeholder="请输入教室名称"
            allowClear
            @blur="handlClassroomNameBlur"
          />
        </a-form-item>
        <a-form-item label="教师名称">
          <a-input
            v-model:value="searchForm.teaName"
            placeholder="请输入教师名称"
            allowClear
            @blur="handleTeaNameBlur"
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
    <div class="class-grade-stu-container">
      <div v-loading="loading" class="class-grade-container is-border-raduis">
        <div class="class-grade-header">
          <div class="column class-grade-name">班级名称</div>
          <div class="column teacher-name">教师名称</div>
          <div class="column classroom-name">教室名称</div>
          <div class="column cur-type">课程类型</div>
          <div class="column class-grade-type">时效类型</div>
          <div class="column intention-cur-time">意向时间</div>
          <div class="column class-grade-status">班级状态</div>
        </div>
        <VueDraggable
          v-if="tableData.length"
          v-model="tableData"
          :sort="false"
          :group="{ name: 'draggroup', pull: false, put: true }"
        >
          <template #item="{ element }">
            <div
              class="class-grade-item"
              :class="[toClassGrade?.id === element.id ? 'to-active' : '']"
              @mouseup="(event) => handleMouseup(event, element.id)"
              @contextmenu.prevent="handleContextmenu"
              @click="handleClassGradeClick(element)"
            >
              <a-popover trigger="click">
                <template #content>
                  <div class="class-grade-menu-container">
                    <div>
                      <a-button type="text" @click="hanldeAddStu(element)">
                        <PlusOutlined />
                        <span class="ml-10">新增人员数据</span>
                      </a-button>
                    </div>
                    <div>
                      <a-button type="text" @click="hanldeEdit(element)">
                        <EditOutlined />
                        <span class="ml-10">修改班级数据</span>
                      </a-button>
                    </div>
                    <div>
                      <a-button type="text" @click="handleDelete(element)">
                        <DeleteOutlined />
                        <span class="ml-10">删除班级信息</span>
                      </a-button>
                    </div>
                  </div>
                </template>
                <div
                  :ref="(ele) => setRefs(ele as HTMLDivElement, element.id)"
                  style="
                    position: absolute;
                    width: 100%;
                    height: 100%;
                    z-index: -1;
                  "
                ></div>
              </a-popover>
              <div class="column class-grade-name">
                <span>{{ element.classGradeName }}</span>
              </div>
              <div class="column teacher-name">
                <span>{{ element.teaName }}</span>
              </div>
              <div class="column classroom-name">
                <span>{{ element.classroomName }}</span>
              </div>
              <div class="column cur-type">
                <span>{{ getCourseTypeByText(element.curType) }}</span>
              </div>
              <div class="column class-grade-type">
                <span>
                  {{ getClassGradeTypeByText(element.classGradeType) }}
                </span>
              </div>
              <div class="column intention-cur-time">
                <span v-html="element.intentionCurTimeText"></span>
              </div>
              <div class="column class-grade-status">
                <span>
                  {{ getClassGradeStatusByText(element.classGradeStatus) }}
                </span>
              </div>
            </div>
          </template>
        </VueDraggable>
        <a-empty v-else />

        <a-pagination
          v-if="total"
          v-model:current="pageNum"
          v-model:pageSize="pageSize"
          :total="total"
          :showTotal="showTotal"
          @change="handlePaginationChange"
        />
      </div>
      <div class="class-grade-stu is-border-raduis">
        <div class="class-grade-stu-header">
          <div class="column student-name">学生姓名</div>
          <div class="column class-hour-type">课时类型</div>
          <div class="column class-hour">课时</div>
        </div>
        <VueDraggable
          v-if="classGradeStus.length"
          v-model="classGradeStus"
          :sort="false"
          :group="{ name: 'draggroup', pull: true, put: false }"
          :move="handleMove"
          @end="handleEnd"
        >
          <template #item="{ element }">
            <div
              class="class-grade-stu-item"
              :class="[toClassGradeStu?.id === element.id ? 'to-active' : '']"
              @mouseup="(event) => handleStuMouseup(event, element.id)"
              @contextmenu.prevent="handleContextmenu"
              @click="handleClassGradeStuClick(element)"
            >
              <a-popover trigger="click">
                <template #content>
                  <div class="class-grade-stu-menu-container">
                    <div>
                      <a-button type="text" @click="handleStuDelete(element)">
                        <DeleteOutlined />
                        <span class="ml-10">移出班级</span>
                      </a-button>
                    </div>
                  </div>
                </template>
                <div
                  :ref="(ele) => setStuRefs(ele as HTMLDivElement, element.id)"
                  style="
                    position: absolute;
                    width: 100%;
                    height: 100%;
                    z-index: -1;
                  "
                ></div>
              </a-popover>
              <div class="column student-name">
                <span>{{ element.stuName }}</span>
              </div>
              <div class="column class-hour-type">
                <span>{{ getCourseTypeByText(element.classHourType) }}</span>
              </div>
              <div class="column class-hour">
                <span>{{ formatPrice(element.classHour) }}</span>
              </div>
            </div>
          </template>
        </VueDraggable>
        <a-empty v-else />
      </div>
    </div>

    <AddOrUpdateModal
      v-model:open="addOrUpdateModalOpen"
      :classGradeId="curentRow?.id"
      :classGrade="curentRow"
      @ok="hanldeAddOrUpdateOk"
    />
    <AddStuModal
      v-model:open="addStuModalOpen"
      :classGradeId="curentRow?.id"
      :classGrade="curentRow"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import { Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  ExclamationCircleOutlined,
  EditOutlined,
  DeleteOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import {
  PAGE_SIZE_DEFAULT,
  PermissionKeysEnum,
  IntentionTimeEnum,
} from '@/utils/constants'
// import { hasPermi, hasPermiOr } from '@/utils/auth'
import { intentionTimeList } from '@/utils/typeDataText'
import { formatPrice } from '@/utils/util'
import { messageError } from '@/utils/message'
import {
  getCourseTypeByText,
  getClassGradeTypeByText,
  getIntentionTimeByTextArray,
  getClassGradeStatusByText,
} from '@/utils/typeDataText'
import {
  getClassGradePageListApi,
  getClassGradeDetailStuApi,
  deleteClassGradeApi,
  classGradeMoveStuApi,
  classGradeMoveOutStuApi,
} from '@/api/course/classGrade/classGrade'
import {
  ClassGradePageListReq,
  ClassGrade,
  ClassGradeDetailStuInfo,
} from '@/api/course/classGrade/classGrade.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/course/classGrade/AddOrUpdate.vue'
import AddStuModal from '@/views/course/classGrade/AddStu.vue'
import VueDraggable from 'vuedraggable'

type SearchFormType = Partial<
  Omit<ClassGradePageListReq, 'pageNum' | 'pageSize'>
>

const searchFormInitData: SearchFormType = {
  classGradeName: '',
  teaName: '',
  classroomName: '',
  intentionCurTime: undefined,
}

const addOrUpdateModalOpen = ref(false)

const addStuModalOpen = ref(false)

const curentRow = ref<ClassGrade | undefined>(undefined)

const toClassGrade = ref<ClassGrade | undefined>(undefined)
const toClassGradeStu = ref<ClassGradeDetailStuInfo | undefined>(undefined)
const fromClassGradeStu = ref<ClassGradeDetailStuInfo | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const itemRefs = ref<{ [key: string]: HTMLDivElement }>({})
const itemStuRefs = ref<{ [key: string]: HTMLDivElement }>({})

const setRefs = (ele: HTMLDivElement, id: number) => {
  itemRefs.value[String(id)] = ele
}
const setStuRefs = (ele: HTMLDivElement, id: number) => {
  itemStuRefs.value[String(id)] = ele
}

const classGradeStus = ref<ClassGradeDetailStuInfo[]>([])

const getPageList = async (params: ClassGradePageListReq) => {
  const { data: res } = await getClassGradePageListApi(params)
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

const showTotal = () => {
  return `共 ${total.value} 条`
}

const getIntentionTimeText = (item: IntentionTimeEnum) => {
  const [weekText, productionTypeText, timeTypeText, timesText] =
    getIntentionTimeByTextArray(item)
  return `${weekText}${productionTypeText}<br />${timeTypeText}${timesText}`
}

const tableData = computed(() =>
  (dataSource.value?.records || []).map((item) => {
    const newItem = {
      ...item,
      intentionCurTimeText: getIntentionTimeText(item.intentionCurTime),
    }
    return newItem
  })
)

const getParams = (pageNum, pageSize): ClassGradePageListReq => {
  const params: ClassGradePageListReq = {
    pageSize,
    pageNum,
    ...toRaw(searchForm),
  }
  return params
}

const handleRefresh = () => {
  getTableData(
    getParams(pageNum.value || 1, pageSize.value || PAGE_SIZE_DEFAULT)
  )
}

const closeCurrentMenu = (id: number) => {
  itemRefs.value[String(id)]?.click()
}

const closeCurrentStuMenu = (id: number) => {
  itemStuRefs.value[String(id)]?.click()
}

const handleDelete = async (item: ClassGrade) => {
  closeCurrentMenu(item.id)
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: h('div', {
        innerHTML:
          '<span style="color: red">会将班级相关数据全部清除，高危操作！！！</span>' +
          '<p style="color: green">非必要，请结束班级</p>',
        style: { color: 'red' },
      }),
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await deleteClassGradeApi({ id: item.id })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const handleStuDelete = async (item: ClassGradeDetailStuInfo) => {
  closeCurrentStuMenu(item.id)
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
    await classGradeMoveOutStuApi({
      stuId: item.id,
      classGradeId: curentRow.value?.id as number,
    })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleClassGradeNameBlur = () => handleSearch()

const handleIntentionCurTimeChange = () => handleSearch()

const handlClassroomNameBlur = () => handleSearch()

const handleTeaNameBlur = () => handleSearch()

const handlePaginationChange = (page: number, size: number) => {
  const newPageNum = page || 1
  const newPageSize = size || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleAdd = () => {
  curentRow.value = undefined
  addOrUpdateModalOpen.value = true
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

const handleMouseup = (event: MouseEvent, id: number) => {
  if (event.which === 3) {
    itemRefs.value[String(id)]?.click()
  }
  event.preventDefault()
  return false
}

const handleStuMouseup = (event: MouseEvent, id: number) => {
  if (event.which === 3) {
    itemStuRefs.value[String(id)]?.click()
  }
  event.preventDefault()
  return false
}

const handleContextmenu = () => {
  // do-nothing
}

const hanldeAddStu = (item: ClassGrade) => {
  closeCurrentMenu(item.id)
  curentRow.value = item
  addStuModalOpen.value = true
}

const hanldeEdit = (item: ClassGrade) => {
  closeCurrentMenu(item.id)
  curentRow.value = item
  addOrUpdateModalOpen.value = true
}

const getClassGradeDetailStu = async (item: ClassGrade) => {
  try {
    const res = await getClassGradeDetailStuApi({
      gradeId: item.id,
    })
    classGradeStus.value = res.data?.data || []
  } catch (error) {
    console.log(error)
    classGradeStus.value = []
  }
}

const handleClassGradeClick = (item: ClassGrade) => {
  toClassGrade.value = item
  toClassGradeStu.value = undefined
  curentRow.value = item
  getClassGradeDetailStu(item)
}

const handleClassGradeStuClick = (item: ClassGradeDetailStuInfo) => {
  toClassGradeStu.value = item
}

const handleMove = (e: any) => {
  toClassGrade.value = e.relatedContext.element
  fromClassGradeStu.value = e.draggedContext.element
  return false
}

const classGradeMoveStu = async (
  toClassGrade: ClassGrade,
  fromClassGrade: ClassGrade,
  fromStu: ClassGradeDetailStuInfo
) => {
  if (toClassGrade.curType !== fromClassGrade.curType) {
    messageError('请选择相同的课程类型的班级')
    return
  }
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: `确认将【${fromStu.stuName}】从【${fromClassGrade.classGradeName}】移入到【${toClassGrade.classGradeName}】吗？`,
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await classGradeMoveStuApi({
      toClassGradeId: toClassGrade.id,
      fromClassGradeId: fromClassGrade.id,
      stuId: fromStu.id,
    })
    getClassGradeDetailStu(fromClassGrade)
    message.success('学生移动成功')
  } catch (error) {
    console.log(error)
  }
}

const handleEnd = () => {
  if (toClassGrade.value && fromClassGradeStu.value && curentRow.value) {
    classGradeMoveStu(
      { ...toRaw(toClassGrade.value) },
      curentRow.value,
      fromClassGradeStu.value
    )
  }
  toClassGrade.value = undefined
}

const init = async () => {
  handleReset()
}

onMounted(() => {
  init()
})
</script>

<style lang="scss" scoped>
.class-grade-stu-container {
  display: flex;
  flex-direction: row;
  align-items: stretch;
  column-gap: 16px;

  > div {
    flex: 1;
    padding: 16px;
    box-sizing: border-box;
  }

  .class-grade-header,
  .class-grade-stu-header,
  .class-grade-item,
  .class-grade-stu-item {
    display: flex;
    flex-direction: row;
  }

  .class-grade-item,
  .class-grade-stu-item {
    border-top: 1px solid var(--tags-item-border, #d8dce5);
    position: relative;
    &.to-active {
      border: 1px solid gainsboro !important;
      background: #d8dcd8 !important;
    }
  }

  .class-grade-item {
    &.to-active {
      border: 1px solid gainsboro !important;
      background: #d8dcd8 !important;
    }
  }

  .column {
    display: flex;
    padding: 4px 10px;
    min-height: 32px;
    align-items: center;
  }

  .class-grade-name,
  .teacher-name,
  .classroom-name,
  .student-name {
    flex: 1;
  }

  .cur-type,
  .class-grade-type,
  .class-grade-status,
  .class-hour-type,
  .class-hour {
    width: 90px;
  }

  .intention-cur-time {
    width: 100px;
  }
}

.class-grade-menu-container,
.class-grade-stu-menu-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;

  > div {
    border-bottom: 1px solid var(--tags-item-border, #d8dce5);

    &:last-child {
      border-bottom: none;
    }
  }
}
</style>
