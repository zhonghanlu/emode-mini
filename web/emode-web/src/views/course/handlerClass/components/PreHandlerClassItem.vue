<template>
  <li class="pre-handler-class-item">
    <a-form>
      <a-form-item class="mb-0-i" label="班级名称">
        <span>{{ item?.classGradeName }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="班级容量大小">
        <span>{{ item?.roomSize }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="意向时间">
        <span>{{ getIntentionTimeByText(item?.intentionCurTime) }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="教师信息">
        <span>{{ item?.teacherName }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="教室信息">
        <span>{{ item?.classroomName }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="">
        <a-popover title="学生信息" placement="bottom" trigger="click">
          <template #content>
            <StuList :list="item?.stuInfoList" />
          </template>
          <a-button>
            <span>学生信息，下拉展示全部</span>
            <DownOutlined />
          </a-button>
        </a-popover>
      </a-form-item>
    </a-form>
  </li>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { DownOutlined } from '@ant-design/icons-vue'
import { PreHandlerClass } from '@/api/course/handlerClass/handlerClass.d'
import { getIntentionTimeByText } from '@/utils/typeDataText'
import StuList from './StuList.vue'

interface PropsType {
  item?: PreHandlerClass
}

withDefaults(defineProps<PropsType>(), {
  item: undefined,
})
</script>

<style lang="scss" scoped>
.pre-handler-class-item {
  flex-shrink: 0;
}
</style>
