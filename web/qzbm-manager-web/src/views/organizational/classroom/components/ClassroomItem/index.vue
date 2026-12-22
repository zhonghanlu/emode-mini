<template>
  <div class="classroom-item">
    <a-card>
      <a-form>
        <a-form-item label="教室名称">{{ dataSource.roomName }}</a-form-item>
        <a-form-item label="教室状态">{{ roomStatusText }}</a-form-item>
        <a-form-item label="教室容量">{{ dataSource.roomSize }}</a-form-item>
        <a-form-item
          v-for="item in dataSource.bmCourseForClassroomVoList"
          :key="item.id"
          label=""
        >
          <a-card>
            <a-form-item label="当前教室课程信息"></a-form-item>
            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item label="课程类型">
                  <span>{{ getCourseTypeByText(item.courseType) }}</span>
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item label="课程名称">
                  <span>{{ item.courseName }}</span>
                </a-form-item>
              </a-col>
            </a-row>
            <a-form-item label="课程开始结束时间">
              <span>{{ item.courseStartTime }} - {{ item.courseEndTime }}</span>
            </a-form-item>
            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item label="教师姓名">
                  <span>{{ item.teaName }}</span>
                </a-form-item>
                <a-form-item label="课程状态">
                  <span>{{ getCourseStatusByText(item.courseStatus) }}</span>
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item label="班级名称">
                  <span>{{ item.classGradeName }}</span>
                </a-form-item>
              </a-col>
            </a-row>
          </a-card>
        </a-form-item>
        <slot name="bottom"></slot>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { defineProps, computed } from 'vue'
import { Classroom } from '@/api/organizational/classroom/classroom.d'
import {
  getEnableOrDisableByText,
  getCourseTypeByText,
  getCourseStatusByText,
} from '@/utils/typeDataText'

interface PropsType {
  dataSource: Classroom
}

const props = defineProps<PropsType>()

const roomStatusText = computed(() => {
  return getEnableOrDisableByText(props.dataSource.roomStatus)
})
</script>

<style scoped lang="scss">
.classroom-item {
  width: 400px;

  :deep {
    .ant-card {
      .ant-card-body {
        padding: 15px;
      }
    }

    .ant-form-item {
      margin-bottom: 0;
    }
  }
}
</style>
