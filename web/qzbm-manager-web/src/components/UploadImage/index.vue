<template>
  <div class="upload-image">
    <ul class="image-list">
      <li
        v-for="(item, index) in images"
        :key="index"
        class="image-item"
        :class="{
          'show-image-mask': showImageMarkIndex === index,
        }"
      >
        <a-image
          :preview="{ visible: false }"
          :width="size"
          :height="size"
          :src="item"
          @click="handleImageClick(index)"
        />
        <div
          v-if="deletable"
          class="btn-delete"
          @click.stop="handleDelete(item, index)"
          @mouseover="handleDeleteMouseover(index)"
          @mouseout="handleDeleteMouseout"
        >
          <DeleteOutlined />
        </div>
      </li>
      <li
        v-if="images.length < max"
        class="image-item add-image"
        :style="addStyles"
        @click="handleAddImage"
      >
        <PlusOutlined />
      </li>
    </ul>
    <div style="display: none">
      <a-image-preview-group
        :list="images"
        :preview="{
          visible: previewVisible,
          current: currentIndex,
          onChange: handleImageClick,
          onVisibleChange: (vis) => (previewVisible = vis),
        }"
      >
        <a-image v-for="(item, index) in images" :key="index" :src="item" />
      </a-image-preview-group>
    </div>
    <CustomUpload
      v-model:open="uploadModalOPen"
      @ok="hanldeUploadOk"
    ></CustomUpload>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  defineProps,
  withDefaults,
  computed,
  watch,
  defineEmits,
  toRaw,
} from 'vue'
import type { UploadFile } from 'ant-design-vue'
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import CustomUpload from '@/components/CustomUpload/index.vue'

enum EmitsEnum {
  CHANGE = 'change',
  DELETE = 'delete',
}

interface FileInfo {
  id: number
  url: string
  file: UploadFile
}

interface PropsType {
  urls: string[]
  size?: string | number
  max?: number
  deletable?: boolean
}

const props = withDefaults(defineProps<PropsType>(), {
  urls: () => [
    // 'https://gw.alipayobjects.com/zos/antfincdn/LlvErxo8H9/photo-1503185912284-5271ff81b9a8.webp',
    // 'https://gw.alipayobjects.com/zos/antfincdn/cV16ZqzMjW/photo-1473091540282-9b846e7965e3.webp',
  ],
  size: 100,
  max: 3,
  deletable: true,
})

const emits = defineEmits<{
  (event: EmitsEnum.CHANGE, fileInfo: FileInfo, images: string[]): void
  (event: EmitsEnum.DELETE, url: string, index: number, images: string[]): void
}>()

console.log(props.urls)

const images = ref<string[]>([])

const currentIndex = ref(0)

const previewVisible = ref(false)

const uploadModalOPen = ref(false)

const showImageMarkIndex = ref<number | null>(null)

const addStyles = computed(() => {
  const styles = {
    height: '',
    width: '',
  }
  if (typeof props.size === 'number') {
    styles.height = `${props.size}px`
  } else {
    styles.height = props.size
  }
  styles.width = styles.height
  return styles
})

watch(
  () => props.urls,
  () => {
    images.value = [...props.urls]
  },
  {
    deep: true,
    immediate: true,
  }
)

const hanldeUploadOk = (fileInfo: FileInfo) => {
  if (fileInfo.url) {
    images.value.push(fileInfo.url)
    emits(EmitsEnum.CHANGE, fileInfo, [...toRaw(images.value)])
  }
}

const handleImageClick = (index: number) => {
  previewVisible.value = true
  currentIndex.value = index
}

const handleAddImage = () => {
  uploadModalOPen.value = true
}

const handleDelete = (deleteUrl: string, deleteIndex: number) => {
  images.value = images.value.filter((item, index) => index !== deleteIndex)
  emits(EmitsEnum.DELETE, deleteUrl, deleteIndex, [...toRaw(images.value)])
}

const handleDeleteMouseover = (index: number) => {
  console.log('--------')
  showImageMarkIndex.value = index
}

const handleDeleteMouseout = () => {
  showImageMarkIndex.value = null
}
</script>

<style scoped lang="scss">
.upload-image {
  .image-list {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;

    .image-item {
      position: relative;
      border-radius: 10px;
      overflow: hidden;

      &.show-image-mask {
        ::v-deep(.ant-image) {
          .ant-image-mask {
            opacity: 1;
          }
        }
      }

      &.add-image {
        display: flex;
        border: 1px solid #f0f0f0;
        font-size: 30px;
        cursor: pointer;
        align-items: center;
        justify-content: center;
      }

      .btn-delete {
        position: absolute;
        top: 6px;
        right: 6px;
        color: #fff;
        cursor: pointer;
      }

      ::v-deep(.ant-image) {
        .ant-image-img {
          object-fit: cover;
        }
      }
    }
  }
}
</style>
