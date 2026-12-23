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

<style lang="scss" scoped>
.app-container {
  height: 100%;
  box-sizing: border-box;

  .search-box {
    margin-bottom: 12px;
  }

  .app-tootbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    margin-bottom: 12px;
  }

  .app-tootbar-left {
    display: flex;
    flex: 1;
    align-items: center;
    gap: 8px;
  }

  .app-tootbar-right {
    display: flex;
    flex-shrink: 0;
    align-items: center;
    gap: 8px;
  }

  .app-body {
    position: relative;
    box-sizing: border-box;
    padding-bottom: 48px;
  }
}
</style>
