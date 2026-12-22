<template>
  <div class="app-container home">
    <div class="count-box mb-16">
      <div class="count-item class-hour">
        <div class="count-name">课时总量</div>
        <div class="count-botom">
          <div class="count-icon">
            <BarChartOutlined />
          </div>
          <div class="count-number">
            <span>{{ counts.classHourConsume }}</span>
            <span class="pl-4 pr-4">/</span>
            <span>{{ counts.classHour }}</span>
          </div>
        </div>
      </div>
      <div class="count-item deal-amount">
        <div class="count-name">成交额</div>
        <div class="count-botom">
          <div class="count-icon">
            <PayCircleOutlined />
          </div>
          <div class="count-number">
            <span>{{ counts.dealAmount }}</span>
          </div>
        </div>
      </div>
      <div class="count-item student-count">
        <div class="count-name">学生总量</div>
        <div class="count-botom">
          <div class="count-icon">
            <BarChartOutlined />
          </div>
          <div class="count-number">
            <span>{{ counts.studentCount }}</span>
          </div>
        </div>
      </div>
      <div class="count-item work-count">
        <div class="count-name">作业总量</div>
        <div class="count-botom">
          <div class="count-icon">
            <BarChartOutlined />
          </div>
          <div class="count-number">
            <span>{{ counts.workCount }}</span>
          </div>
        </div>
      </div>
    </div>
    <div class="report-box">
      <div>
        <HomeBuy></HomeBuy>
      </div>
      <div>
        <HomeProportion></HomeProportion>
      </div>
    </div>
    <div class="course-work-box">
      <div class="course-work-item p-16">
        <div class="course-work-item-title mb-16">
          <span>最近课程</span>
        </div>
        <div class="course-list">
          <div
            v-for="item in courseList"
            :key="item.id"
            class="course-item mb-16"
          >
            <div class="course-item-top mb-10">
              <span class="course-name">{{ item.courseName }}</span>
              <span class="pl-4 pr-5">|</span>
              <span>{{ getCourseTypeByText(item.courseType) }}</span>
              <span class="pl-4 pr-5">|</span>
              <span class="course-name">{{ item.classGradeName }}</span>
              <span class="pl-4 pr-5">|</span>
              <span>{{ item.classRoomName }}</span>
            </div>
            <div class="course-item-bottom">
              <span>{{ getWeekOneByText(item.weekOne) }}</span>
              <span class="pl-4 pr-5">|</span>
              <span>
                {{ item.courseStartTime }}
                <span class="pl-4 pr-5">-</span>
                {{ item.courseEndTime }}
              </span>
            </div>
          </div>
        </div>
      </div>
      <div class="course-work-item p-16">
        <div class="course-work-item-title mb-16">
          <span>最近作业</span>
        </div>
        <div class="work-list">
          <div
            v-for="(item, index) in workList"
            :key="`${item.courseId}_${index}`"
            class="work-item mb-16"
            @click.stop="openPaperDetailModal(item.paperId)"
          >
            <div class="work-img">
              <img :src="item.picUrlFull" alt="" />
            </div>
            <div class="work-content">
              <div class="work-name">
                <span>{{ item.testPaperName }}</span>
              </div>
              <div class="work-time">
                <span>{{ item.createTime }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <PaperDetailModal v-model:open="paperDetailModalOpen" :paper-id="paperId" />
  </div>
</template>

<script setup name="Index" lang="ts">
import { ref } from 'vue'
import { BarChartOutlined, PayCircleOutlined } from '@ant-design/icons-vue'
import { getHomeCountApi, getHomeCourseWorkApi } from '@/api/home/home'
import { HomeCount, HomeCourse, HomeWork } from '@/api/home/home.d'
import { formatPrice } from '@/utils/util'
import { getCourseTypeByText, getWeekOneByText } from '@/utils/typeDataText'
import { fillPath } from '@/utils/file'
// import { CourseTypeEnum } from '../api/course/up/up.d'

import HomeBuy from '@/components/Home/HomeBuy/index.vue'
import HomeProportion from '@/components/Home/HomeProportion/index.vue'
import PaperDetailModal from '@/views/student/paper/Detail.vue'

const counts = ref<HomeCount>({
  /** 课时总量 */
  classHour: 0,
  /** 课时消耗 */
  classHourConsume: 0,
  /** 成交额 */
  dealAmount: 0,
  /** 学生数量 */
  studentCount: 0,
  /** 作业数量 */
  workCount: 0,
})

const paperDetailModalOpen = ref(false)
const paperId = ref(0)

const openPaperDetailModal = (id: number) => {
  paperDetailModalOpen.value = true
  paperId.value = id
}

const courseList = ref<HomeCourse[]>([])
// const courseList = ref<HomeCourse[]>([
//   {
//     id: 1,
//     courseName: '测试课程',
//     weekOne: 1,
//     courseEndTime: '2025-09-23 15:00:00',
//     classGradeName: '五年级二班',
//     courseStartTime: '2025-09-23 14:00:00',
//     courseType: CourseTypeEnum.PYTHON,
//     classRoomName: '新教室1',
//   },
//   {
//     id: 2,
//     courseName: '测试课程',
//     weekOne: 1,
//     courseEndTime: '2025-09-23 15:00:00',
//     classGradeName: '五年级二班',
//     courseStartTime: '2025-09-23 14:00:00',
//     courseType: CourseTypeEnum.PYTHON,
//     classRoomName: '新教室1',
//   },
// ])
const workList = ref<HomeWork[]>([])
// const workList = ref<HomeWork[]>([
//   {
//     courseId: 1,
//     createTime: '2025-09-23 14:00:00',
//     picUrl:
//       'https://www.qzbm-online.com:9000/e-mode-bucket/微信图片_20250828154654_34.png',
//     testPaperName: '测试作业',
//   },
//   {
//     courseId: 2,
//     createTime: '2025-09-23 14:00:00',
//     picUrl:
//       'https://www.qzbm-online.com:9000/e-mode-bucket/微信图片_20250828154654_34.png',
//     testPaperName: '测试作业',
//   },
// ])

const getHomeCount = async () => {
  const res = await getHomeCountApi()
  const { classHour, classHourConsume, dealAmount, studentCount, workCount } =
    res.data.data
  counts.value = {
    classHour: formatPrice(classHour),
    classHourConsume: formatPrice(classHourConsume),
    dealAmount: formatPrice(dealAmount),
    studentCount,
    workCount,
  }
}

const getHomeCourseWork = async () => {
  const res = await getHomeCourseWorkApi()
  courseList.value = res.data?.data?.courseVoList || []
  workList.value = (res.data?.data?.ojHomeworkVoList || []).map((item) => {
    item.picUrlFull = fillPath(item.picUrl)
    return item
  })
}

const init = async () => {
  getHomeCount()
  getHomeCourseWork()
}

init()
</script>

<style scoped lang="scss">
.home {
  background-color: #f6f6f6;
}

.count-box {
  display: flex;
  column-gap: 16px;

  .count-item {
    flex: 1;
    flex-shrink: 0;
    border-radius: 16px;
    padding: 16px;
    box-sizing: border-box;
    color: #fff;
  }

  .count-name {
    margin-bottom: 16px;
    font-size: 20px;
  }

  .count-botom {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 20px;
  }

  .class-hour {
    background: linear-gradient(to bottom right, #eb4787, #ba55a3);
  }

  .deal-amount {
    background: linear-gradient(to bottom right, #835dbf, #5245b4);
  }

  .student-count {
    background: linear-gradient(to bottom right, #57ccf3, #709fe3);
  }

  .work-count {
    background: linear-gradient(to bottom right, #fcba27, #f68255);
  }
}

.course-work-item {
  border-radius: 16px;
  background-color: #fff;
  overflow: hidden;
  box-sizing: border-box;
}

.course-item,
.work-item {
  padding-top: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #999;

  &:hover {
    background-color: #f6f6f6;
  }
}

.course-work-box {
  display: flex;
  column-gap: 16px;

  > div {
    flex: 1;
  }
}

.work-item {
  display: flex;

  .work-img {
    margin-right: 16px;
    width: 100px;
    flex-shrink: 0;

    > img {
      width: 100%;
      height: 47px;
      object-fit: contain;
    }
  }

  .work-content {
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }
}

.report-box {
  margin-bottom: 16px;

  > div {
    display: inline-block;
    border-radius: 16px;
    background-color: #fff;
    overflow: hidden;

    &:first-child {
      margin-right: 16px;
      width: 70%;
    }

    &:last-child {
      width: calc(30% - 16px);
    }
  }
}
</style>
