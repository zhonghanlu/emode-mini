<template>
  <div ref="searchBoxRef" class="search-box">
    <div class="search-box-left">
      <div ref="searchBoxLeftRef"><slot></slot></div>
    </div>
    <div class="search-box-right">
      <a-button type="primary" :icon="h(SearchOutlined)" @click="handleSearch">
        <span>查询</span>
      </a-button>
      <a-button class="ml-15" :icon="h(ReloadOutlined)" @click="handleReset">
        <span>重置</span>
      </a-button>
      <a-button
        v-if="isMore"
        class="ml-15"
        :icon="h(MoreOutlined)"
        @click="handleMore"
      >
        <span>{{ isExpend ? '收起' : '更多' }}</span>
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  watch,
  h,
  nextTick,
  defineEmits,
  defineProps,
  withDefaults,
  onMounted,
  onBeforeUnmount,
} from 'vue'
import {
  SearchOutlined,
  ReloadOutlined,
  MoreOutlined,
} from '@ant-design/icons-vue'

enum EmitEnum {
  SEARCH = 'search',
  RESET = 'reset',
}

interface EmitType {
  (e: EmitEnum.SEARCH): void
  (e: EmitEnum.RESET): void
}

interface PropType {
  showMore: boolean
}

const props = withDefaults(defineProps<PropType>(), {
  showMore: true,
})

const emits = defineEmits<EmitType>()

const isMore = ref(true)

const isExpend = ref(false)

const searchBoxRef = ref()

const searchBoxLeftRef = ref()

const searchBoxHeight = ref('64px')

watch(
  [props.showMore],
  ([newValue]) => {
    if (!props.showMore) {
      isMore.value = newValue
    }
  },
  {
    immediate: true,
  }
)

watch(
  [isMore],
  ([newValue]) => {
    if (!newValue) {
      isExpend.value = true
    }
  },
  {
    immediate: true,
  }
)

watch(
  [isExpend],
  () => {
    searchBoxHeight.value = isExpend.value ? 'auto' : '64px'
  },
  {
    immediate: true,
  }
)

const handleSearch = () => {
  emits(EmitEnum.SEARCH)
}

const handleReset = () => {
  emits(EmitEnum.RESET)
}

const handleMore = () => {
  isExpend.value = !isExpend.value
}

const handleMoreByElement = () => {
  if (!props.showMore) {
    return
  }
  const {
    height: searchBoxHeightStr,
    paddingTop: searchBoxPaddingTopStr,
    paddingBottom: searchBoxPaddingBottomStr,
  } = getComputedStyle(searchBoxRef.value)
  const searchBoxHeight = parseFloat(searchBoxHeightStr)
  const searchBoxPaddingTop = parseFloat(searchBoxPaddingTopStr)
  const searchBoxPaddingBottom = parseFloat(searchBoxPaddingBottomStr)
  const searchBoxInnerHeight =
    searchBoxHeight - searchBoxPaddingTop - searchBoxPaddingBottom

  const { height: searchBoxLefHeightStr } = getComputedStyle(
    searchBoxLeftRef.value
  )
  const searchBoxLefHeight = parseFloat(searchBoxLefHeightStr)

  isMore.value = searchBoxLefHeight > searchBoxInnerHeight
}

const handleWindowResize = () => {
  isExpend.value = false
  handleMoreByElement()
}

onMounted(async () => {
  await nextTick()
  handleMoreByElement()
  window.addEventListener('resize', handleWindowResize, false)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleWindowResize)
})
</script>

<style lang="scss" scoped>
.search-box {
  display: flex;
  border: 1px solid var(--emode-border, #e4e7ed);
  border-radius: 6px;
  padding: 14px 16px 0;
  height: v-bind(searchBoxHeight);
  overflow: hidden;
  flex-direction: row;
  justify-content: space-between;
  background: #ffffff;
  box-sizing: border-box;

  .search-box-left {
    flex: 1;
    min-width: 0;

    ::v-deep {
      .ant-form-item {
        margin-bottom: 15px;
      }

      .ant-select {
        width: 200px;
      }
    }
  }

  .search-box-right {
    display: flex;
    flex-shrink: 0;
    align-items: flex-start;
    gap: 10px;

    .ml-15 {
      margin-left: 0;
    }
  }
}
</style>
