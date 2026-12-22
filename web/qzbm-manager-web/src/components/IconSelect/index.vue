<template>
  <div class="icon-body">
    <a-input
      v-model:value="iconName"
      class="icon-search"
      clearable
      placeholder="请输入图标名称"
      @clear="filterIcons"
      @input="filterIcons"
    >
      <template #suffix>
        <SearchOutlined />
      </template>
    </a-input>
    <div class="icon-list">
      <div class="list-container">
        <div
          v-for="(item, index) in iconList"
          :key="index"
          class="icon-item-wrapper"
          @click="selectedIcon(item)"
        >
          <div :class="['icon-item', { active: activeIcon === item }]">
            <svg-icon
              :icon-class="item"
              class-name="icon"
              style="width: 16px; height: 25px"
            />
            <span>{{ item }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, defineEmits, defineProps } from 'vue'
import { SearchOutlined } from '@ant-design/icons-vue'
import icons from './requireIcons'

interface PropsType {
  activeIcon?: string
}

interface EmitsType {
  (e: 'update:activeIcon', name: string): void
  (e: 'selected', name: string): void
}

defineProps<PropsType>()

const iconName = ref('')
const iconList = ref(icons)
const emits = defineEmits<EmitsType>()

function filterIcons() {
  iconList.value = icons
  if (iconName.value) {
    iconList.value = icons.filter((item) => item.indexOf(iconName.value) !== -1)
  }
}

function selectedIcon(name) {
  emits('selected', name)
  emits('update:activeIcon', name)
  document.body.click()
}

function reset() {
  iconName.value = ''
  iconList.value = icons
}

defineExpose({
  reset,
})
</script>

<style lang="scss" scoped>
.icon-body {
  padding: 10px;
  width: 100%;

  .icon-search {
    position: relative;
    margin-bottom: 5px;
  }

  .icon-list {
    height: 200px;
    overflow: auto;

    .list-container {
      display: flex;
      flex-wrap: wrap;

      .icon-item-wrapper {
        display: flex;
        width: calc(100% / 3);
        height: 25px;
        line-height: 25px;
        cursor: pointer;

        .icon-item {
          display: flex;
          padding: 0 5px;
          height: 100%;
          max-width: 100%;

          &:hover {
            border-radius: 5px;
            background: #ececec;
          }

          .icon {
            flex-shrink: 0;
          }

          span {
            display: inline-block;
            padding-left: 2px;
            text-overflow: ellipsis;
            white-space: nowrap;
            vertical-align: -0.15em;
            overflow: hidden;
            fill: currentColor;
          }
        }

        .icon-item.active {
          border-radius: 5px;
          background: #ececec;
        }
      }
    }
  }
}
</style>
