<template>
  <div class="time-table">
    <div v-if="showTools" class="time-table-tools">
      <a-flex gap="middle" justify="flex-end">
        <a-button @click="handleChangeDate(-7)">
          <DoubleLeftOutlined />
        </a-button>
        <a-button @click="handleChangeDate(-1)">
          <LeftOutlined />
        </a-button>
        <a-button @click="handleChangeDate(1)">
          <RightOutlined />
        </a-button>
        <a-button @click="handleChangeDate(7)">
          <DoubleRightOutlined />
        </a-button>
      </a-flex>
    </div>
    <div class="time-table-box" :class="{ moveing: moveing }">
      <div
        class="goto to-prev"
        @mouseenter="handleToPrevMouseenter"
        @mouseleave="handleToPreMouseleave"
      ></div>
      <div
        class="goto to-next"
        @mouseenter="handleToNextMouseenter"
        @mouseleave="handleToNextMouseleave"
      ></div>
      <table ref="tableRef" border="1" cellpadding="0" cellspacing="0">
        <thead>
          <tr>
            <th
              v-for="item in columns"
              :key="item.dataIndex"
              class="other-column"
            >
              <slot name="customHeader" :data="item">
                <div>{{ item.title }}</div>
              </slot>
            </th>
            <th
              v-for="item in computedColumns"
              :key="item.dataIndex"
              class="data-column"
              :style="{
                width: columnWidth,
              }"
            >
              <slot name="header" :data="item">
                <div>{{ item.title }}</div>
                <div class="title-second">{{ item?.titleSecond }}</div>
              </slot>
            </th>
          </tr>
        </thead>
        <tbody
          ref="tbodyRef"
          :class="{ moveing: moveing }"
          @mousemove="handleDragBoxMousemove"
        >
          <tr v-for="(row, rowIndex) in data" :key="rowIndex">
            <td
              v-for="item in columns"
              :key="item.dataIndex"
              :style="{ width: item.width }"
            >
              <slot
                name="customData"
                :data="{
                  dataIndex: item.dataIndex,
                  row: row,
                  rowIndex: rowIndex,
                  data: data,
                }"
              >
                <div class="other-item">
                  {{ row[item.dataIndex] ? row[item.dataIndex] : '无' }}
                </div>
              </slot>
            </td>
            <td
              v-for="item in computedColumns"
              :key="item.dataIndex"
              :style="{
                width: columnWidth,
              }"
            >
              <template v-if="row[item.dataIndex] instanceof Array">
                <div
                  class="time-item"
                  @click="
                    handleItemClick({
                      dataIndex: item.dataIndex,
                      row: row,
                      rowIndex: rowIndex,
                      data: data,
                    })
                  "
                >
                  <div
                    v-for="(contentItem, contentItemIndex) in row[
                      item.dataIndex
                    ]"
                    :key="`${item.dataIndex}_${rowIndex}_${contentItemIndex}`"
                    class="drag-box"
                    :class="{
                      clone:
                        fromItem?.dataIndex === item.dataIndex &&
                        fromItem?.rowIndex === rowIndex,
                    }"
                    @mousedown="
                      (event) => {
                        handleDragBoxMousedown(event, {
                          dataIndex: item.dataIndex,
                          row: row,
                          rowIndex: rowIndex,
                          itemIndex: contentItemIndex,
                          item: contentItem,
                          data: data,
                        })
                      }
                    "
                    @mouseenter="
                      handleDragBoxMouseenter({
                        dataIndex: item.dataIndex,
                        row: row,
                        rowIndex: rowIndex,
                        itemIndex: contentItemIndex,
                        item: contentItem,
                        data: data,
                      })
                    "
                  >
                    <div
                      v-if="row[item.dataIndex] && dragable"
                      class="btn-edit"
                      @click.stop="
                        handleEditClick({
                          dataIndex: item.dataIndex,
                          row: row,
                          rowIndex: rowIndex,
                          itemIndex: contentItemIndex,
                          item: contentItem,
                          data: data,
                        })
                      "
                    >
                      <a-button size="small" type="text">
                        <EditOutlined />
                      </a-button>
                    </div>
                    <div
                      v-if="row[item.dataIndex] && dragable"
                      class="btn-delete"
                      @click.stop="
                        handleDeleteClick({
                          dataIndex: item.dataIndex,
                          row: row,
                          rowIndex: rowIndex,
                          itemIndex: contentItemIndex,
                          item: contentItem,
                          data: data,
                        })
                      "
                    >
                      <a-button size="small" type="text" danger>
                        <DeleteOutlined />
                      </a-button>
                    </div>
                    <DragOutlined
                      v-if="row[item.dataIndex] && dragable"
                      class="dragable-icon"
                    />
                    <div
                      v-if="dragable"
                      class="drag-box-area"
                      @click.stop="() => {}"
                    ></div>
                    <slot
                      :data="{
                        dataIndex: item.dataIndex,
                        row: row,
                        rowIndex: rowIndex,
                        itemIndex: contentItemIndex,
                        item: contentItem,
                        data: data,
                      }"
                    >
                      <div>
                        {{ row[item.dataIndex] ? row[item.dataIndex] : '无' }}
                      </div>
                    </slot>
                  </div>
                </div>
              </template>

              <div
                v-else
                class="time-item"
                @click="
                  handleItemClick({
                    dataIndex: item.dataIndex,
                    row: row,
                    rowIndex: rowIndex,
                    itemIndex: 0,
                    item: row[rowIndex],
                    data: data,
                  })
                "
              >
                <div
                  class="drag-box"
                  :class="{
                    clone:
                      fromItem?.dataIndex === item.dataIndex &&
                      fromItem?.rowIndex === rowIndex,
                  }"
                  @mousedown="
                    (event) => {
                      handleDragBoxMousedown(event, {
                        dataIndex: item.dataIndex,
                        row: row,
                        rowIndex: rowIndex,
                        itemIndex: 0,
                        item: row[rowIndex],
                        data: data,
                      })
                    }
                  "
                  @mouseenter="
                    handleDragBoxMouseenter({
                      dataIndex: item.dataIndex,
                      row: row,
                      rowIndex: rowIndex,
                      itemIndex: 0,
                      item: row[rowIndex],
                      data: data,
                    })
                  "
                >
                  <div
                    v-if="row[item.dataIndex] && dragable"
                    class="btn-edit"
                    @click.stop="
                      handleEditClick({
                        dataIndex: item.dataIndex,
                        row: row,
                        rowIndex: rowIndex,
                        itemIndex: 0,
                        item: row[rowIndex],
                        data: data,
                      })
                    "
                  >
                    <a-button size="small" type="text">
                      <EditOutlined />
                    </a-button>
                  </div>
                  <div
                    v-if="row[item.dataIndex] && dragable"
                    class="btn-delete"
                    @click.stop="
                      handleDeleteClick({
                        dataIndex: item.dataIndex,
                        row: row,
                        rowIndex: rowIndex,
                        itemIndex: 0,
                        item: row[rowIndex],
                        data: data,
                      })
                    "
                  >
                    <a-button size="small" type="text" danger>
                      <DeleteOutlined />
                    </a-button>
                  </div>
                  <DragOutlined
                    v-if="row[item.dataIndex] && dragable"
                    class="dragable-icon"
                  />
                  <div
                    v-if="dragable"
                    class="drag-box-area"
                    @click.stop="() => {}"
                  ></div>
                  <slot
                    :data="{
                      dataIndex: item.dataIndex,
                      row: row,
                      rowIndex: rowIndex,
                      itemIndex: 0,
                      item: row[rowIndex],
                      data: data,
                    }"
                  >
                    <div>
                      {{ row[item.dataIndex] ? row[item.dataIndex] : '无' }}
                    </div>
                  </slot>
                </div>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  onBeforeUnmount,
  onMounted,
  withDefaults,
  defineProps,
  defineEmits,
  computed,
  watch,
  toRaw,
  nextTick,
} from 'vue'
import dayjs, { Dayjs } from 'dayjs'
import { throttle, deepClone } from '@/utils/index'
import {
  DoubleLeftOutlined,
  DoubleRightOutlined,
  LeftOutlined,
  RightOutlined,
  DeleteOutlined,
  DragOutlined,
  EditOutlined,
} from '@ant-design/icons-vue'

interface HeaderType {
  title?: string
  titleSecond?: string
  dataIndex: string
  day?: number
  date: Dayjs
}

interface Column {
  title: string
  dataIndex: string
  width?: string
  [key: string]: any
}

interface PropsType {
  columns?: Column[]
  timeColumns?: Column[]
  data: any[]
  showTools?: boolean
  dragable?: boolean
  formatterTitle?: (item: HeaderType) => string
  beginTime?: string
  endTime?: string
}

interface ItemType {
  dataIndex: string
  row?: any
  rowIndex: number
  itemIndex?: number
  item?: any
  data: any
}

const props = withDefaults(defineProps<PropsType>(), {
  columns: () => [],
  timeColumns: () => [],
  data: () => [],
  showTools: false,
  dragable: false,
  formatterTitle: undefined,
  beginTime: '',
  endTime: '',
})
console.log(props)
const emits = defineEmits<{
  (event: 'itemClick', data: ItemType): void
  (event: 'itemDelete', data: ItemType): any
  (event: 'itemEdit', data: ItemType): any
  (event: 'change', from: ItemType | null, to: ItemType | null): void
}>()

const tbodyRef = ref<HTMLElement>()

const tableRef = ref()

const inToPrev = ref(false)

const inToNext = ref(false)

const handleToPrevMouseenter = () => {
  inToPrev.value = true
}

const handleToPreMouseleave = () => {
  inToPrev.value = false
}

const handleToNextMouseenter = () => {
  inToNext.value = true
}

const handleToNextMouseleave = () => {
  inToNext.value = false
}

let gotoTimer: any = null

watch([() => inToPrev.value, () => inToNext.value], () => {
  if (gotoTimer) {
    clearInterval(gotoTimer)
    gotoTimer = null
  }
  if (inToPrev.value || inToNext.value) {
    gotoTimer = setInterval(() => {
      if (inToPrev.value) {
        handleChangeDate(-1)
      } else if (inToNext.value) {
        handleChangeDate(1)
      }
    }, 1000)
  }
})

const columnWidth = ref('auto')

const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

const weekdays = ref<HeaderType[]>([])

const computedColumns = computed<Column[] | HeaderType[]>(() => {
  return props.timeColumns?.length ? props.timeColumns : weekdays.value
})

const getWeekday = (date: Dayjs) => {
  return {
    title: weeks[date.day()],
    titleSecond: date.format('MM-DD'),
    dataIndex: date.format('YYYY-MM-DD'),
    day: date.day(),
    date: date.clone(),
  }
}

const setWeekdaysByWeek = (date: Dayjs) => {
  let result: HeaderType[] = [getWeekday(date)]
  let _date = date.clone()
  if (props.beginTime && props.endTime) {
    // 往后找，找7天，或者大于结束日期
    const endDayjs = dayjs(props.endTime)
    const beginDayjs = dayjs(props.beginTime)
    if (beginDayjs.diff(_date, 'days') > 0) {
      result = [getWeekday(beginDayjs)]
      _date = beginDayjs.clone()
    } else if (endDayjs.diff(_date, 'day') < 0) {
      result = [getWeekday(endDayjs)]
      _date = endDayjs.clone()
    }
    const current = _date.clone()
    while (result.length < 7 && endDayjs.diff(_date, 'day') > 0) {
      _date = _date.add(1, 'day')
      result.push(getWeekday(_date))
    }
    _date = current.clone()
    while (result.length < 7 && _date.diff(beginDayjs, 'day') > 0) {
      _date = _date.subtract(1, 'day')
      result.unshift(getWeekday(_date))
    }
  } else {
    const currentDay = date.day()
    // 往前找，直到星期一
    while (currentDay > 1 || currentDay === 0) {
      _date = _date.subtract(1, 'day')
      const day = _date.day()
      result.unshift(getWeekday(_date))
      if (day === 1) {
        break
      }
    }
    _date = date.clone()
    // 往后找，直到星期日
    while (currentDay !== 0) {
      _date = _date.add(1, 'day')
      const day = _date.day()
      result.push(getWeekday(_date))
      if (day === 0) {
        break
      }
    }
  }
  weekdays.value = result
}

const setWeekdaysByDay = (date: Dayjs) => {
  let result: HeaderType[] = [getWeekday(date)]
  let _date = date.clone()
  if (props.beginTime && props.endTime) {
    if (weekdays.value.length < 7) {
      return
    }
    const beginDayjs = dayjs(props.beginTime)
    const endDayjs = dayjs(props.endTime)
    if (date.diff(beginDayjs, 'days') < 0) {
      result = [getWeekday(beginDayjs)]
      _date = beginDayjs.clone()
    } else if (date.diff(endDayjs, 'days') > 0) {
      result = [getWeekday(endDayjs)]
      _date = endDayjs.clone()
    }
    let beforeDate = _date.clone().subtract(1, 'day')
    let afterDate = _date.clone().add(1, 'day')
    while (true) {
      const ltBegin = beforeDate.diff(beginDayjs, 'day') < 0
      const gtEnd = afterDate.diff(endDayjs, 'day') > 0
      if (ltBegin && gtEnd) {
        break
      }
      if (!ltBegin) {
        result.unshift(getWeekday(beforeDate))
        beforeDate = beforeDate.subtract(1, 'day')
      }
      if (result.length >= 7) {
        break
      }
      if (!gtEnd) {
        result.push(getWeekday(afterDate))
        afterDate = afterDate.add(1, 'day')
      }
      if (result.length >= 7) {
        break
      }
    }
  } else {
    let begin = 0
    while (begin < 3) {
      _date = _date.subtract(1, 'day')
      result.unshift(getWeekday(_date))
      begin++
    }
    _date = date.clone()
    let end = 0
    while (end < 3) {
      _date = _date.add(1, 'day')
      result.push(getWeekday(_date))
      end++
    }
  }

  weekdays.value = result
}
if (!props.timeColumns?.length) {
  setWeekdaysByWeek(dayjs())
}

const handleChangeDate = (diff: number) => {
  const newDate = weekdays.value[3].date.clone().add(diff, 'day')
  setWeekdaysByDay(newDate)
}

const handleItemClick = (data: ItemType) => {
  emits('itemClick', deepClone(toRaw(data)))
}

const handleDeleteClick = (data: ItemType) => {
  emits('itemDelete', deepClone(toRaw(data)))
}

const handleEditClick = (data: ItemType) => {
  emits('itemEdit', deepClone(toRaw(data)))
}

const moveing = ref(false)
let toItem = ref<ItemType | null>(null)
const fromItem = ref<ItemType | null>(null)

const handleDragBoxMouseenter = (data: ItemType) => {
  if (moveing.value) {
    toItem.value = data
  }
}

let dragTarget: HTMLElement | null = null
let beginX = 0
let beginY = 0
let targetX = 0
let targetY = 0

const handleDragBoxMousedown = (event: MouseEvent, data: ItemType) => {
  dragTarget = null
  const targetElement = event.target as HTMLElement
  const targetClassName = targetElement?.getAttribute?.('class')
  if (targetClassName === 'drag-box-area') {
    dragTarget = targetElement?.parentElement
  }
  if (dragTarget) {
    const cloneDragTarget = dragTarget.cloneNode(true) as HTMLElement
    fromItem.value = data
    moveing.value = true
    // const cloneDragTarget = dragTarget.cloneNode(true) as HTMLElement
    // cloneDragTarget?.classList.add('clone')
    // dragTarget?.parentElement?.append(cloneDragTarget)
    const theadHeight = tableRef.value?.querySelector('thead').clientHeight
    beginX = event.clientX
    beginY = event.clientY
    targetX = dragTarget.offsetLeft
    targetY = dragTarget.offsetTop + theadHeight
    cloneDragTarget.style.setProperty('width', dragTarget.clientWidth + 'px')
    cloneDragTarget.style.setProperty('height', dragTarget.clientHeight + 'px')
    cloneDragTarget.style.setProperty('top', targetY + 'px')
    cloneDragTarget.style.setProperty('left', targetX + 'px')
    cloneDragTarget.classList.add('moveing')
    getComputedStyle(cloneDragTarget)
    tableRef.value?.parentElement?.append(cloneDragTarget)
    console.log(targetX, targetY, '---')

    dragTarget = cloneDragTarget

    document.querySelector('body')?.style.setProperty('cursor', 'move')

    document.addEventListener('mouseup', handleDragBoxMouseup, false)
  }
}

const handleDragBoxMouseup = () => {
  moveing.value = false
  if (dragTarget) {
    // dragTarget.parentElement?.querySelector('.clone')?.remove()

    // dragTarget.classList.remove('moveing')
    // dragTarget.style.removeProperty('width')
    // dragTarget.style.removeProperty('height')
    // dragTarget.style.removeProperty('left')
    // dragTarget.style.removeProperty('top')

    // tbodyRef.value?.classList.remove('moveing')
    dragTarget.remove()
    document.querySelector('body')?.style.removeProperty('cursor')
  }
  dragTarget = null
  document.removeEventListener('mouseup', handleDragBoxMouseup)
  if (
    fromItem.value &&
    toItem.value &&
    (toItem.value?.dataIndex !== fromItem.value?.dataIndex ||
      toItem.value?.rowIndex !== fromItem.value?.rowIndex)
  ) {
    emits(
      'change',
      deepClone(toRaw(fromItem.value)),
      deepClone(toRaw(toItem.value))
    )
  }
  fromItem.value = null
  toItem.value = null
}

let handleTargetPosition = throttle(
  (event: MouseEvent) => {
    const endX = event.clientX
    const endY = event.clientY
    const diffX = endX - beginX
    const diffY = endY - beginY
    const x = targetX + diffX
    const y = targetY + diffY

    dragTarget?.style.setProperty('left', x + 'px')
    dragTarget?.style.setProperty('top', y + 'px')
  },
  10,
  true
)

const handleDragBoxMousemove = (event: MouseEvent) => {
  if (dragTarget) {
    handleTargetPosition(event)
  }
}

onBeforeUnmount(() => {
  handleTargetPosition = null
})

onMounted(() => {
  nextTick().then(() => {
    console.log('nexttick')
    const otherWidth = [
      ...tableRef.value.querySelectorAll('.other-column'),
    ].reduce((sum, next: HTMLElement) => (sum = sum + next.clientWidth), 0)

    columnWidth.value = `${(tableRef.value.clientWidth - otherWidth - 7) / weekdays.value.length}px`
  })
})
</script>

<style lang="scss" scoped>
.time-table {
  .time-table-tools {
    margin-bottom: 16px;
  }

  .time-table-box {
    position: relative;

    &.moveing {
      .goto {
        display: block;
      }

      .drag-box {
        &:hover {
          border-color: blue;
          opacity: 0.5;
        }

        &.moveing {
          border-color: yellow;
        }
      }
    }

    .drag-box {
      position: relative;
      display: flex;
      border: 1px solid transparent;
      width: 100%;
      min-height: 160px;
      box-sizing: border-box;
      flex-direction: column;
      align-items: center;
      justify-content: center;

      &:hover {
        .btn-delete,
        .btn-edit {
          display: block;
        }
      }

      &.moveing {
        position: absolute;
        pointer-events: none;
        cursor: move;
        z-index: 100;
      }

      &.clone {
        border-color: green;
        opacity: 0.5;
      }

      ::v-deep(> div) {
        white-space: nowrap;
      }
    }

    .drag-box-area {
      position: absolute;
      top: 4px;
      right: 0;
      width: 16px;
      height: 16px;
      z-index: 10;

      &:hover {
        cursor: move;
      }
    }

    .dragable-icon {
      position: absolute;
      top: 4px;
      right: 0;
      pointer-events: unset;
      z-index: 1;
    }

    .btn-delete,
    .btn-edit {
      position: absolute;
      top: 0;
      right: 18px;
      display: none;
    }

    .btn-edit {
      right: 48px;
    }
  }

  .goto {
    position: absolute;
    top: 0;
    display: none;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.03);
    z-index: 100;

    &.to-prev {
      left: 0;
      width: 100px;
    }

    &.to-next {
      right: 0;
      width: 16px;
    }
  }

  table {
    width: 100%;
    border-color: #f0f0f0;
    table-layout: fixed;

    thead {
      th {
        padding: 6px;
      }
    }

    tbody {
      position: relative;

      &.moveing {
        user-select: none;
      }
    }

    td {
      padding: 6px;
      text-align: center;
      overflow: hidden;
      box-sizing: border-box;

      .time-item {
        display: inline-flex;
        padding: 5px;
        width: 100%;
        overflow: auto hidden;
        column-gap: 6px;
      }

      .other-item {
        padding: 5px;
        white-space: nowrap;
        overflow: hidden;
      }
    }
  }
}
</style>
