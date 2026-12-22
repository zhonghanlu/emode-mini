<template>
  <div class="app-container">
    <SearchBox @search="handleSearch" @reset="handleReset">
      <slot name="search"></slot>
    </SearchBox>

    <div v-if="hasToolbar" class="app-tootbar">
      <div class="app-tootbar-left">
        <slot name="toobarLeft"></slot>
      </div>
      <div class="app-tootbar-right">
        <slot name="toobarRight"></slot>
      </div>
    </div>

    <div class="app-body">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, defineEmits, useSlots } from 'vue'
import SearchBox from '@/components/SearchBox/index.vue'

enum EmitEnum {
  SEARCH = 'search',
  RESET = 'reset',
}

interface EmitType {
  (e: EmitEnum.SEARCH): void
  (e: EmitEnum.RESET): void
}

const emits = defineEmits<EmitType>()

const slots = useSlots()

const hasToolbar = computed(() => !!slots.toobarLeft || !!slots.toobarRight)

const handleSearch = () => {
  emits(EmitEnum.SEARCH)
}

const handleReset = () => {
  emits(EmitEnum.RESET)
}
</script>

<style lang="css" scoped>
.app-container {
  height: 100%;
  box-sizing: border-box;

  .search-box {
    margin-bottom: 15px;
  }

  .app-tootbar {
    display: flex;
    margin-bottom: 15px;
  }

  .app-toolbar-left {
    flex: 1;
  }

  .app-toolbar-right {
    flex-shrink: 0;
  }

  .app-body {
    position: relative;
    box-sizing: border-box;
    padding-bottom: 42px;
  }
}
</style>
