<template>
  <div class="fail-handler-class-list-container">
    <ul class="fail-handler-class-list">
      <FailHandlerClassItem
        v-for="(item, index) in list"
        :key="index"
        :item="item"
      />
    </ul>
  </div>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { FailHandlerClass } from '@/api/course/handlerClass/handlerClass.d'
import FailHandlerClassItem from './FailHandlerClassItem.vue'

interface PropsType {
  list?: FailHandlerClass[]
}

withDefaults(defineProps<PropsType>(), {
  list: () => [],
})
</script>

<style lang="scss" scoped>
.fail-handler-class-list-container {
  box-sizing: border-box;
  overflow: auto hidden;

  .fail-handler-class-list {
    display: inline-flex;
    flex-direction: row;
    flex-wrap: nowrap;
    column-gap: 16px;
    margin-bottom: 16px;
  }
}
</style>
