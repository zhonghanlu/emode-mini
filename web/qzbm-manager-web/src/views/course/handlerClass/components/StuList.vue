<template>
  <div class="stu-list-container">
    <ul class="stu-list">
      <StuItem v-for="item in list" :key="item.stuId" :item="item" />
    </ul>
  </div>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { StuInfo } from '@/api/course/handlerClass/handlerClass.d'
import StuItem from './StuItem.vue'

interface PropsType {
  list?: StuInfo[]
}

withDefaults(defineProps<PropsType>(), {
  list: () => [
    {
      handlerId: 1,
      stuId: 1,
      stuName: '张三',
    },
    {
      handlerId: 1,
      stuId: 2,
      stuName: '李四',
    },
    {
      handlerId: 1,
      stuId: 3,
      stuName: '王五',
    },
  ],
})
</script>

<style scoped>
.stu-list-container {
  max-height: 300px;
  overflow: hidden auto;

  .stu-list {
    display: flex;
    flex-direction: column;
    row-gap: 6px;
  }
}
</style>
