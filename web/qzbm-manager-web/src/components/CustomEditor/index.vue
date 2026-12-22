<template>
  <div class="custom-editor">
    <Toolbar
      ref="editorToolbar"
      class="custom-editor-toolbar"
      :editor="editorRef"
      :defaultConfig="{ excludeKeys: ['uploadImage', 'uploadVideo'] }"
      mode="default"
    />
    <Editor
      v-model="editorHtml"
      class="custom-editor-box"
      style="height: 200px"
      :config="{ placeholder: '请输入课程详细介绍' }"
      mode="default"
      @on-created="handleEditorCreated"
    />
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  shallowRef,
  defineProps,
  withDefaults,
  defineEmits,
  watch,
} from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

interface PropsType {
  value?: string
}

const props = withDefaults(defineProps<PropsType>(), {
  value: '',
})

enum EmitsEnum {
  UPDATE_OPEN = 'update:value',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
}

const emits = defineEmits<EmitsType>()

const editorRef = shallowRef()

const editorToolbar = ref()

const editorHtml = ref()

watch([() => editorHtml.value], () => {
  emits(EmitsEnum.UPDATE_OPEN, editorHtml.value)
})

watch([() => props.value], () => {
  editorHtml.value = props.value
})

const handleEditorCreated = (editor) => {
  editorRef.value = editor
}
</script>

<style lang="scss" scoped>
.custom-editor {
  .custom-editor-toolbar,
  .custom-editor-box {
    border: 1px solid #d8dce5;
  }
}
</style>
