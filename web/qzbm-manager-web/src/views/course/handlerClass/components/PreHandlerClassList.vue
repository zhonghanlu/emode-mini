<template>
  <div class="pre-handler-class-list-container">
    <ul class="pre-handler-class-list">
      <PreHandlerClassItem
        v-for="(item, index) in list"
        :key="index"
        :item="item"
      />
    </ul>
  </div>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { PreHandlerClass } from '@/api/course/handlerClass/handlerClass.d'
import PreHandlerClassItem from './PreHandlerClassItem.vue'

interface PropsType {
  list?: PreHandlerClass[]
}

withDefaults(defineProps<PropsType>(), {
  list: () => [],
})
</script>

<style lang="scss" scoped>
.pre-handler-class-list-container {
  box-sizing: border-box;
  overflow: auto hidden;

  .pre-handler-class-list {
    display: inline-flex;
    flex-direction: row;
    flex-wrap: nowrap;
    column-gap: 16px;
    margin-bottom: 16px;
  }
}
</style>
