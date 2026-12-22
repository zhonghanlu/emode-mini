<template>
  <a-modal
    v-model:open="isOpen"
    title="上课"
    :maskClosable="false"
    :width="1000"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-card class="small-space mb-32-i" title="补课基本信息">
        <a-row>
          <a-col :span="12">
            <a-form-item label="课程名称">
              <span>{{ courseInfo?.courseName }}</span>
            </a-form-item>
            <a-form-item label="开始时间">
              <span>{{ courseInfo?.courseStartTime }}</span>
            </a-form-item>
            <a-form-item label="周几">
              <span>{{ getWeekOneByText(courseInfo?.weekOne) }}</span>
            </a-form-item>
            <a-form-item label="教室名称">
              <span>{{ courseInfo?.classRoomName }}</span>
            </a-form-item>
            <a-form-item label="班级名称">
              <span>{{ courseInfo?.classGradeName }}</span>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="课程类型">
              <span>{{ getCourseTypeByText(courseInfo?.courseType) }}</span>
            </a-form-item>
            <a-form-item label="结束时间">
              <span>{{ courseInfo?.courseEndTime }}</span>
            </a-form-item>
            <a-form-item label="班级人数">
              <span>{{ courseInfo?.classPersonSize }}</span>
            </a-form-item>
            <a-form-item label="教师名称">
              <span>{{ courseInfo?.teaName }}</span>
            </a-form-item>
            <a-form-item label="课程状态">
              <span>{{ getCourseStatusByText(courseInfo?.courseStatus) }}</span>
            </a-form-item>
          </a-col>
        </a-row>
      </a-card>
      <a-card class="small-space mb-32-i" title="学生签到信息">
        <div class="stu-sign-container">
          <ul
            v-if="courseInfo?.bmCourseStuSignVoList.length"
            class="stu-sign-list mb-16"
          >
            <li
              v-for="item in courseInfo.bmCourseStuSignVoList"
              :key="item.stuId"
              class="stu-sign-item is-border-raduis"
              :class="{
                'is-active': signStuActive?.stuId === item.stuId,
              }"
              @click="handleStuSignItemClick(item)"
            >
              <div
                v-if="item.signStatus !== SignStatusEnum.WAIT_ARRIVED"
                class="sign-status"
              >
                <a-tag
                  v-if="item.signStatus === SignStatusEnum.ARRIVED"
                  color="success"
                  class="mr-0-i"
                >
                  <span>已到</span>
                </a-tag>
                <a-tag
                  v-if="item.signStatus === SignStatusEnum.NON_ARRIVED"
                  color="error"
                  class="mr-0-i"
                >
                  <span>未到</span>
                </a-tag>
              </div>
              <span>{{ item.stuName }}</span>
            </li>
          </ul>
          <a-flex justify="flex-end">
            <a-button
              v-if="signStuActive"
              @click="stuSign(SignStatusEnum.NON_ARRIVED)"
            >
              <span>未到</span>
            </a-button>
            <a-button
              v-if="signStuActive"
              class="ml-8"
              type="primary"
              @click="stuSign(SignStatusEnum.ARRIVED)"
            >
              <span>已到</span>
            </a-button>
            <a-button class="ml-8" type="primary" @click="stuSignIn()">
              <span>签到</span>
            </a-button>
          </a-flex>
        </div>
      </a-card>
      <a-card class="small-space mb-32-i" title="学生课中状态信息">
        <div class="stu-course-container">
          <ul
            v-if="courseInfo?.bmCourseStuPicVoList?.length"
            class="stu-course-list"
          >
            <li
              v-for="item in courseInfo.bmCourseStuPicVoList"
              :key="item.stuId"
              class="stu-course-item is-border-raduis"
            >
              <span class="pt-10 pb-10">{{ item.stuName }}</span>
              <div class="mb-8 stu-pics">
                <UploadImage
                  :urls="item.picUrlList"
                  :max="10"
                  :size="40"
                  :deletable="true"
                  @change="
                    (fileInfo, urls) =>
                      handleUploadImageChange(fileInfo, urls, item)
                  "
                  @delete="
                    (url, index, urls) =>
                      handleUploadImageDelete(url, index, urls, item)
                  "
                />
              </div>
            </li>
          </ul>
        </div>
      </a-card>
      <a-card class="small-space mb-32-i" title="讲义与作业">
        <a-row>
          <a-col :span="12">
            <a-form-item label="课堂讲义">
              <UploadFile
                :urls="handoutsUrlList"
                :max="10"
                :deletable="true"
                @change="handleHandoutsUploadFileChange"
                @delete="handleHandoutsDelete"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="课程作业">
              <div>
                <a-button type="primary" @click="showHomeworkModal">
                  分配OJ作业
                </a-button>
              </div>
              <UploadFile
                :urls="taskUrlList"
                :max="10"
                :deletable="true"
                @change="handleTaskUploadFileChange"
                @delete="handleTaskDelete"
              />
            </a-form-item>
          </a-col>
        </a-row>
      </a-card>
    </a-form>

    <template #footer>
      <span class="up-prompt">课程上完，请点击上课结束按钮</span>
      <a-button class="up-lesson" type="primary" @click="hanldeUpFinish">
        上课结束
      </a-button>
      <a-button type="primary" @click="handleOk">确认</a-button>
    </template>
  </a-modal>

  <!-- 分配OJ作业弹窗 -->
  <a-modal
    v-model:open="homeworkModalOpen"
    title="分配OJ作业"
    :maskClosable="false"
    :width="800"
    @ok="handleHomeworkModalOk"
    @cancel="handleHomeworkModalCancel"
  >
    <a-input-search
      v-model:value="homeworkSearchKeyword"
      placeholder="请输入作业名称搜索"
      enter-button="搜索"
      class="mb-16"
      @search="getHomeworkList"
    />
    <a-divider orientation="left">已分配作业</a-divider>
    <div v-if="assignedHomework" class="homework-item assigned">
      <span>{{ assignedHomework.testPaperName }}</span>
    </div>
    <div v-else class="no-data">暂无已分配作业</div>

    <a-divider orientation="left">可分配作业列表</a-divider>
    <a-radio-group v-model:value="selectedHomeworkId" class="homework-list">
      <div
        v-for="item in availableHomeworkList"
        :key="item.id"
        class="homework-item"
      >
        <a-radio :value="item.id">
          {{ item.testPaperName }}
        </a-radio>
      </div>
    </a-radio-group>
    <div v-if="!availableHomeworkList.length" class="no-data">
      暂无可分配作业
    </div>
  </a-modal>
</template>

<script lang="ts" setup>
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  type Ref,
} from 'vue'
import { message } from 'ant-design-vue'
import {
  getCourseDetailApi,
  stuSignInApi,
  stuClassNotesApi,
  stuClassPicApi,
  deleteStuClassPicApi,
  finishCourseApi,
} from '@/api/course/up/up'
import {
  Course,
  SignStatusEnum,
  CourseStuSign,
  CourseNotesType,
  CourseStuPic,
  StuClassPicReq,
} from '@/api/course/up/up.d'
import { getPaperPageListApi } from '@/api/student/paper/paper'
import { PagePaper } from '@/api/student/paper/paper.d'
import { distributeOjHomeworkApi } from '@/api/student/homework/homework'
import {
  getCourseTypeByText,
  getWeekOneByText,
  getCourseStatusByText,
} from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import UploadFile from '@/components/UploadFile/index.vue'
import UploadImage from '@/components/UploadImage/index.vue'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'ok',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK): void
}

interface PropsType {
  open: boolean
  courseId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  courseId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const homeworkList = ref<PagePaper[]>([])

// OJ作业弹窗相关
const homeworkModalOpen = ref(false)
const homeworkSearchKeyword = ref('')
const selectedHomeworkId = ref<number>()
const assignedHomework = ref<PagePaper | null>(null)
const availableHomeworkList = ref<PagePaper[]>([])

const courseInfo = ref<Course | null>(null)

// 讲义：URL列表和URL到ID的映射
const handoutsUrlList = ref<string[]>([])
const handoutsUrlToIdMap = ref<Map<string, number>>(new Map())

// 作业：URL列表和URL到ID的映射
const taskUrlList = ref<string[]>([])
const taskUrlToIdMap = ref<Map<string, number>>(new Map())

// 学生课中图片：URL到ID的映射（按学生ID分组）
const stuPicUrlToIdMap = ref<Map<number, Map<string, number>>>(new Map())

const getHomeworkList = async (keyword: string = '') => {
  try {
    const res = await getPaperPageListApi({
      pageNum: 1,
      pageSize: 100,
      testPaperName: keyword,
    })
    homeworkList.value = res.data?.data?.records || []
    // 更新弹窗中的作业列表
    updateHomeworkModal()
  } catch (error) {
    console.log(error)
    homeworkList.value = []
  }
}

// 显示OJ作业分配弹窗
const showHomeworkModal = () => {
  homeworkModalOpen.value = true
  homeworkSearchKeyword.value = ''
  selectedHomeworkId.value = undefined
  getHomeworkList()
}

// 更新弹窗中的作业列表
const updateHomeworkModal = async () => {
  const distributedId = courseInfo.value?.distributeTpId

  if (distributedId) {
    // 查找已分配的作业
    const res =
      (await getPaperPageListApi({
        pageNum: 1,
        pageSize: 100,
        tpId: distributedId,
      })) || []
    assignedHomework.value =
      res.data?.data?.records.find((item) => item.id === distributedId) || null
    // 可分配列表排除已分配的作业
    availableHomeworkList.value = homeworkList.value.filter(
      (item) => item.id !== distributedId
    )
  } else {
    assignedHomework.value = null
    availableHomeworkList.value = homeworkList.value
  }
}

// 确认分配OJ作业
const handleHomeworkModalOk = async () => {
  if (!selectedHomeworkId.value) {
    message.warning('请选择要分配的作业')
    return
  }

  try {
    await distributeOjHomeworkApi({
      courseId: props.courseId as number,
      paperId: selectedHomeworkId.value,
    })
    message.success('分配成功')
    homeworkModalOpen.value = false
    // 重新获取课程详情以更新已分配作业
    if (props.courseId) {
      await getDetail(props.courseId)
    }
  } catch (error) {
    console.log(error)
  }
}

// 取消分配OJ作业
const handleHomeworkModalCancel = () => {
  homeworkModalOpen.value = false
}

const getDetail = async (courseId: number) => {
  console.log(courseId)
  const { data: res } = await getCourseDetailApi({ id: courseId })
  const { data } = res
  data.bmCourseStuPicVoList = (data.bmCourseStuPicVoList || []).map((item) => {
    // 为每个学生建立图片 URL 到 ID 的映射
    const stuPicMap = new Map<string, number>()
    const picUrlList: string[] = []

    // 从 picList 中提取 URL 和 ID
    if (item.picList && item.picList.length > 0) {
      item.picList.forEach((pic) => {
        const fullUrl = `${filePrefix}${pic.fileUrl}`
        picUrlList.push(fullUrl)
        stuPicMap.set(fullUrl, pic.fileId)
      })
    }

    // 将处理后的 URL 列表赋值给 picUrlList
    item.picUrlList = picUrlList
    // 保存映射关系
    stuPicUrlToIdMap.value.set(item.stuId, stuPicMap)
    return item
  })

  // 初始化讲义数据
  const handoutsFileList = (data.bmCourseNotesVoList || []).filter(
    (item) => item.fileType === CourseNotesType.HANDOUTS
  )
  handoutsUrlList.value = []
  handoutsUrlToIdMap.value.clear()
  handoutsFileList.forEach((item) => {
    const fullUrl = `${filePrefix}${item.fileUrl}`
    handoutsUrlList.value.push(fullUrl)
    handoutsUrlToIdMap.value.set(fullUrl, item.bcnId)
  })

  // 初始化作业数据
  const taskFileList = (data.bmCourseNotesVoList || []).filter(
    (item) => item.fileType === CourseNotesType.TASK
  )
  taskUrlList.value = []
  taskUrlToIdMap.value.clear()
  taskFileList.forEach((item) => {
    const fullUrl = `${filePrefix}${item.fileUrl}`
    taskUrlList.value.push(fullUrl)
    taskUrlToIdMap.value.set(fullUrl, item.bcnId)
  })

  courseInfo.value = data
}

const init = async () => {
  signStuActive.value = null
  courseInfo.value = null
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  if (props.open) {
    init()
  }
  if (props.open && props.courseId) {
    getDetail(props.courseId)
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  isOpen.value = false
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
  emits(EmitsEnum.OK)
}

// 提交课堂讲义与作业（从Map中提取ID列表）
const submitClassNotes = async () => {
  const handoutsIds = handoutsUrlList.value
    .map((url) => handoutsUrlToIdMap.value.get(url))
    .filter((id) => id != null) as number[]
  const taskIds = taskUrlList.value
    .map((url) => taskUrlToIdMap.value.get(url))
    .filter((id) => id != null) as number[]

  try {
    await stuClassNotesApi({
      courseId: props.courseId as number,
      handoutsIdList: handoutsIds.length > 0 ? handoutsIds : undefined,
      taskIdList: taskIds.length > 0 ? taskIds : undefined,
    })
  } catch (error) {
    console.log(error)
  }
}

// 通用文件变更处理
const handleFileChange = (
  fileInfo: { id: number; url: string },
  files: string[],
  urlList: Ref<string[]>,
  urlToIdMap: Ref<Map<string, number>>
) => {
  urlList.value = files
  urlToIdMap.value.set(fileInfo.url, fileInfo.id)
  submitClassNotes()
}

// 通用文件删除处理
const handleFileDelete = (
  url: string,
  index: number,
  files: string[],
  urlList: Ref<string[]>,
  urlToIdMap: Ref<Map<string, number>>
) => {
  urlList.value = files
  urlToIdMap.value.delete(url)
  submitClassNotes()
}

// 讲义上传
const handleHandoutsUploadFileChange = (
  fileInfo: { id: number; url: string },
  files: string[]
) => {
  handleFileChange(fileInfo, files, handoutsUrlList, handoutsUrlToIdMap)
}

// 讲义删除
const handleHandoutsDelete = (url: string, index: number, files: string[]) => {
  handleFileDelete(url, index, files, handoutsUrlList, handoutsUrlToIdMap)
}

// 作业上传
const handleTaskUploadFileChange = (
  fileInfo: { id: number; url: string },
  files: string[]
) => {
  handleFileChange(fileInfo, files, taskUrlList, taskUrlToIdMap)
}

// 作业删除
const handleTaskDelete = (url: string, index: number, files: string[]) => {
  handleFileDelete(url, index, files, taskUrlList, taskUrlToIdMap)
}

const hanldeUpFinish = async () => {
  try {
    await finishCourseApi({
      courseId: props.courseId as number,
    })
    message.success('上课结束')
    isOpen.value = false
    emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
    emits(EmitsEnum.OK)
  } catch (error) {
    console.log(error)
  }
}
const signStuActive = ref<CourseStuSign | null>(null)
const handleStuSignItemClick = (courseStuSign: CourseStuSign) => {
  signStuActive.value = courseStuSign
}

const stuSign = (signStatus: SignStatusEnum) => {
  if (signStuActive.value) {
    signStuActive.value.signStatus = signStatus
  }
}

const stuSignIn = async () => {
  try {
    await stuSignInApi({
      courseId: props.courseId as number,
      stuSignStatusInfoList: (
        courseInfo.value?.bmCourseStuSignVoList || []
      ).map((item) => ({
        stuId: item.stuId,
        signStatus: item.signStatus,
      })),
    })
    message.success('操作成功')
  } catch (error) {
    console.log(error)
  }
}

const stuClassPic = async (params: StuClassPicReq) => {
  try {
    await stuClassPicApi(params)
  } catch (error) {
    console.log(error)
  }
}

const handleUploadImageChange = (
  fileInfo: { url: string; id: number },
  urls: string[],
  item: CourseStuPic
) => {
  // 更新该学生的图片 URL 到 ID 的映射
  let stuPicMap = stuPicUrlToIdMap.value.get(item.stuId)
  if (!stuPicMap) {
    stuPicMap = new Map<string, number>()
    stuPicUrlToIdMap.value.set(item.stuId, stuPicMap)
  }
  stuPicMap.set(fileInfo.url, fileInfo.id)

  stuClassPic({
    courseId: props.courseId as number,
    stuId: item.stuId,
    picId: fileInfo.id,
  })
}

const handleUploadImageDelete = (
  url: string,
  index: number,
  urls: string[],
  item: CourseStuPic
) => {
  // 从映射中获取该图片的 ID
  const stuPicMap = stuPicUrlToIdMap.value.get(item.stuId)
  const picId = stuPicMap?.get(url)

  if (picId) {
    deleteStuClassPic({
      courseId: props.courseId as number,
      stuId: item.stuId,
      picId: picId,
    })
    // 删除后从映射中移除
    stuPicMap?.delete(url)
  }
}

const deleteStuClassPic = async (params: StuClassPicReq) => {
  try {
    await deleteStuClassPicApi(params)
    message.success('删除成功')
  } catch (error) {
    console.log(error)
  }
}
</script>

<style lang="scss" scoped>
.stu-sign-list,
.stu-course-list {
  display: flex;
  flex-direction: row;
  flex-wrap: wrap;
  column-gap: 16px;
  row-gap: 8px;
}

.stu-sign-item {
  position: relative;
  display: flex;
  padding: 0 8px;
  width: 100px;
  height: 70px;
  cursor: pointer;
  justify-content: center;
  align-items: center;
  box-sizing: border-box;

  &.is-active {
    border-color: #52c41a;
  }
}

.stu-course-item {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 8px;
  box-sizing: border-box;
  width: 120px;

  .stu-pics {
    height: 45px;
    overflow: hidden auto;
  }
}

.sign-status {
  position: absolute;
  top: 0;
  right: 0;
}

.homework-list {
  width: 100%;
  max-height: 300px;
  overflow-y: auto;
}

.homework-item {
  margin-bottom: 8px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  padding: 12px;
  transition: all 0.3s;

  &:hover {
    border-color: #40a9ff;
  }

  &.assigned {
    background-color: #f0f9ff;
    border-color: #1890ff;
  }
}

.up-prompt {
  display: inline-block;
  margin-right: 16px;
  padding: 8px 0;
  font-size: 14px;
  font-weight: 500;
  vertical-align: middle;
  color: #f5222d; // 红色文字
}

.up-lesson {
  background: #52c41a;
}

.no-data {
  padding: 20px;
  text-align: center;
  color: #999;
}
</style>
