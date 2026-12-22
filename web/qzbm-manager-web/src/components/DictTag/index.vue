<template>
  <div>
    <template v-for="(item, index) in options">
      <template v-if="values.includes(item.value)">
        <span
          v-if="
            (item.elTagType == 'default' || item.elTagType == '') &&
            (item.elTagClass == '' || item.elTagClass == null)
          "
          :key="item.value"
          :index="index"
          :class="item.elTagClass"
        >
          {{ item.label + ' ' }}
        </span>
        <a-tag
          v-else
          :key="item.value + ''"
          :disable-transitions="true"
          :index="index"
          :type="item.elTagType"
          :class="item.elTagClass"
        >
          {{ item.label + ' ' }}
        </a-tag>
      </template>
    </template>
    <template v-if="unmatch && showValue">
      {{ unmatchArray || handleArray }}
    </template>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

// 记录未匹配的项
const unmatchArray = ref([])
const unmatch = ref(false)

const props = defineProps({
  // 数据
  options: {
    type: Array,
    default: null,
  },
  // 当前的值
  value: [Number, String, Array],
  // 当未找到匹配的数据时，显示value
  showValue: {
    type: Boolean,
    default: true,
  },
  separator: {
    type: String,
    default: ',',
  },
})

const values = computed(() => {
  if (
    props.value === null ||
    typeof props.value === 'undefined' ||
    props.value === ''
  )
    return []
  return Array.isArray(props.value)
    ? props.value.map((item) => `${item}`)
    : String(props.value).split(props.separator)
})

watch([props.value, props.options, values.value], () => {
  unmatchArray.value = []
  // 没有value不显示
  if (
    props.value === null ||
    typeof props.value === 'undefined' ||
    props.value === '' ||
    !Array.isArray(props.options) ||
    props.options.length === 0
  ) {
    unmatch.value = false
    return
  }
  // 传入值为数组
  let unmatchFlag = false // 添加一个标志来判断是否有未匹配项
  values.value.forEach((item) => {
    if (!props.options.some((v) => v.value === item)) {
      unmatchArray.value.push(item)
      unmatchFlag = true // 如果有未匹配项，将标志设置为true
    }
  })
  unmatch.value = unmatchFlag
})

function handleArray(array) {
  if (array.length === 0) return ''
  return array.reduce((pre, cur) => `${pre} ${cur}`)
}
</script>

<style scoped>
.a-tag + .a-tag {
  margin-left: 10px;
}
</style>
