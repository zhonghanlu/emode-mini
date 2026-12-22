<template>
  <li>{{ item?.stuName }}</li>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { StuInfo } from '@/api/course/handlerClass/handlerClass.d'

interface PropsType {
  item?: StuInfo
}

withDefaults(defineProps<PropsType>(), {
  item: undefined,
})
</script>

<style scoped></style>
