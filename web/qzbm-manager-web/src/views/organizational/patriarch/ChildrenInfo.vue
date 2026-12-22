<template>
  <a-modal v-model:open="isOpen" title="孩子信息" :footer="null" width="80%">
    <div class="children-info">
      <a-card class="small-space mb-32-i" title="家长信息">
        <a-form layout="inline">
          <a-form-item label="家长姓名">{{ info?.patName }}</a-form-item>
        </a-form>
      </a-card>
      <a-card class="small-space mb-32-i" title="孩子信息">
        <ul v-if="info?.stuInfoList?.length" class="children-list">
          <li
            v-for="item in info.stuInfoList"
            :key="item.stuId"
            class="children-item"
          >
            <a-button
              :type="currentStu?.stuId === item.stuId ? 'primary' : ''"
              @click="handleStuClick(item)"
            >
              <span>{{ item.stuName }}</span>
            </a-button>
          </li>
        </ul>

        <template v-if="currentStu">
          <a-card class="small-space mb-32-i" title="班级信息">
            <ul
              v-if="currentStu.bmClassGradeVoList?.length"
              class="class-grade-list"
            >
              <li
                v-for="classGradeItem in currentStu.bmClassGradeVoList"
                :key="classGradeItem.id"
                class="class-grade-item"
              >
                <div>班级名称：{{ classGradeItem.classGradeName }}</div>
                <div>
                  班级类型：{{
                    getClassGradeTypeByText(classGradeItem.classGradeType)
                  }}
                </div>
              </li>
            </ul>
          </a-card>

          <a-card class="small-space mb-32-i" title="课时信息">
            <ul
              v-if="currentStu.bmStuClassHourVoList?.length"
              class="class-hour-list"
            >
              <li
                v-for="classHourItem in currentStu.bmStuClassHourVoList"
                :key="classHourItem.id"
                class="class-hour-item"
              >
                <span>
                  {{ getCourseTypeByText(classHourItem.classHourType) }}:
                  {{ formatPrice(classHourItem.classHour) }}课时
                </span>
              </li>
            </ul>
          </a-card>
        </template>
      </a-card>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import {
  ref,
  defineProps,
  withDefaults,
  defineEmits,
  watch,
  // computed,
} from 'vue'
import { getPatriarchChildrenDetailApi } from '@/api/organizational/patriarch/patriarch'
import {
  PatriarchChildrenDetailRes,
  StuInfo,
} from '@/api/organizational/patriarch/patriarch.d'
import {
  getCourseTypeByText,
  getClassGradeTypeByText,
} from '@/utils/typeDataText'
import { formatPrice } from '@/utils/util'

interface PropsType {
  open: boolean
  patriarchId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  patriarchId: undefined,
})

const emits = defineEmits<{
  (event: 'update:open', value: boolean)
}>()

const isOpen = ref(false)

const currentStu = ref<StuInfo | null>(null)

const info = ref<PatriarchChildrenDetailRes | null>(null)

const getPatriarchChildrenDetail = async (id: number) => {
  try {
    const res = await getPatriarchChildrenDetailApi({ id })
    info.value = res.data?.data
  } catch (error) {
    console.log(error)
    info.value = null
  }
}

watch([() => props.open], async () => {
  isOpen.value = props.open

  if (isOpen.value && props.patriarchId) {
    await getPatriarchChildrenDetail(props.patriarchId)

    if (info.value?.stuInfoList?.length) {
      currentStu.value = info.value.stuInfoList[0]
    }
  }
})

watch([() => isOpen.value], () => {
  emits('update:open', isOpen.value)
})

const handleStuClick = (stu: StuInfo) => {
  currentStu.value = stu
}
</script>

<style lang="scss" scoped>
.children-info {
  // ::v-deep(.ant-card) {
  //   margin-bottom: 32px;

  //   .ant-card-head {
  //     padding: 12px 16px;
  //     min-height: auto;
  //   }

  //   .ant-card-body {
  //     padding: 12px 16px;
  //   }
  // }

  .children-list,
  .class-grade-list,
  .class-hour-list {
    display: flex;
    flex-direction: row;
    flex-wrap: wrap;
    row-gap: 16px;
    column-gap: 32px;
  }

  .children-list {
    margin-bottom: 32px;
  }
}
</style>
