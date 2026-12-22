<template>
  <div class="chapter-section-container">
    <a-collapse collapsible="header">
      <a-collapse-panel
        v-for="(chapter, chapterIndex) in data"
        :key="chapterIndex"
      >
        <template #header>
          <div class="setting-box">
            <div class="input-box">
              <a-input
                v-model:value="chapter.chapter"
                placeholder="请输入章节名称"
              ></a-input>
            </div>
            <div class="opt-box">
              <a-button
                danger
                type="text"
                @click.stop="handleDeleteChapter(chapterIndex)"
              >
                <DeleteOutlined />
              </a-button>
            </div>
          </div>
        </template>
        <ul>
          <li
            v-for="(section, sectionIndex) in chapter.title"
            :key="`${chapterIndex}-${sectionIndex}`"
            class="setting-box mb-16"
          >
            <div class="input-box">
              <a-input
                v-model:value="chapter.title[sectionIndex]"
                placeholder="请输入小节名称"
              ></a-input>
            </div>
            <div class="opt-box">
              <a-button
                danger
                type="text"
                @click="handleDeleteSection(chapterIndex, sectionIndex)"
              >
                <DeleteOutlined />
              </a-button>
            </div>
          </li>
          <li>
            <div class="add-btn">
              <a-button type="primary" @click="handleAddSection(chapterIndex)">
                <PlusOutlined />
                <span>添加小节</span>
              </a-button>
            </div>
          </li>
        </ul>
      </a-collapse-panel>
    </a-collapse>

    <div class="add-btn mt-16">
      <a-button type="primary" @click="handleAddChapter">
        <PlusOutlined />
        <span>添加章节</span>
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  h,
  ref,
  defineProps,
  defineEmits,
  withDefaults,
  watch,
  toRaw,
} from 'vue'
import { Modal } from 'ant-design-vue'
import {
  DeleteOutlined,
  ExclamationCircleOutlined,
  PlusOutlined,
} from '@ant-design/icons-vue'
import { messageError } from '@/utils/message'

interface ChapterSection {
  chapter: string
  title: string[]
}

enum EmitsEnum {
  UPDATE_VALUE = 'update:value',
  OK = 'ok',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_VALUE, value: ChapterSection[]): void
}

interface PropsType {
  value: ChapterSection[]
}

const props = withDefaults(defineProps<PropsType>(), {
  value: () => [],
})

const emits = defineEmits<EmitsType>()

const data = ref<ChapterSection[]>([])

watch(
  [() => props.value],
  () => {
    data.value = props.value
  },
  {
    immediate: true,
    deep: true,
  }
)

watch([() => data.value], () => {
  emits(EmitsEnum.UPDATE_VALUE, toRaw(data.value))
})

const handleAddChapter = () => {
  data.value.push({
    chapter: '',
    title: [],
  })
}

const handleDeleteChapter = async (chapterIndex: number) => {
  const chapter = data.value[chapterIndex]
  if (chapter.title.length) {
    messageError('请先删除章节下的所有小节')
    return
  }

  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认删除当前章节吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })

  data.value.splice(chapterIndex, 1)
}

const handleAddSection = (chapterIndex: number) => {
  data.value[chapterIndex].title.push('')
}

const handleDeleteSection = async (
  chapterIndex: number,
  sectionIndex: number
) => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认删除当前小节吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  data.value[chapterIndex].title.splice(sectionIndex, 1)
}
</script>

<style lang="scss" scoped>
.chapter-section-container {
  ::v-deep(.ant-collapse > .ant-collapse-item > .ant-collapse-header) {
    align-items: center;
  }

  ::v-deep(
    .ant-collapse
      > .ant-collapse-item
      > .ant-collapse-header
      .ant-collapse-header-text
  ) {
    flex: 1;
  }

  .setting-box {
    display: flex;
    align-items: center;
    column-gap: 16px;
  }

  .input-box {
    flex: 1;
  }

  .opt-box {
    flex-shrink: 0;
  }

  .add-btn {
    text-align: center;
  }
}
</style>
