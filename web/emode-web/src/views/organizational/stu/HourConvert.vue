<template>
  <a-modal
    v-model:open="isOpen"
    title="学生课时转换"
    :footer="null"
    width="80%"
  >
    <div class="hour-convert">
      <a-card class="small-space mb-32-i" title="学生基本信息">
        <a-form layout="inline">
          <a-form-item label="学生姓名">{{ info?.stuName }}</a-form-item>
        </a-form>
      </a-card>
      <a-card class="small-space mb-32-i" title="学生课时信息">
        <ul>
          <li v-for="item in info?.bmStuClassHourVoList || []" :key="item.id">
            <span>{{ getCourseTypeByText(item.classHourType) }}</span>
            <span>：</span>
            <span>{{ formatPrice(item.classHour) }}</span>
            <span>课时</span>
          </li>
        </ul>
      </a-card>
      <a-card class="small-space mb-32-i" title="学生课时全量转换">
        <a-form ref="formRef" :model="formState" :rules="rules">
          <div class="convert-box">
            <div class="convert-course">
              <a-form-item>
                <a-select
                  v-model:value="formState.fromCourseType"
                  placeholder="请选择待转课程"
                  :options="courseTypeList"
                ></a-select>
              </a-form-item>
            </div>
            <div><RightOutlined /></div>
            <div class="convert-course">
              <a-form-item>
                <a-select
                  v-model:value="formState.toCourseType"
                  placeholder="请选择转成课程"
                  :options="courseTypeList"
                ></a-select>
              </a-form-item>
            </div>
            <div>
              <a-button
                v-loading="converting"
                type="primary"
                @click="handleConvert"
              >
                转换
              </a-button>
            </div>
          </div>
        </a-form>
      </a-card>
      <a-card class="small-space mb-32-i" title="学生课时转换记录">
        <a-list bordered>
          <a-list-item
            v-for="item in info?.bmClassHourConvertVoList || []"
            :key="item.id"
          >
            <span>{{ getCourseTypeByText(item.fromCurType) }}</span>
            <span>-></span>
            <span>{{ getCourseTypeByText(item.toCurType) }}，</span>
            <span>{{ item.modifyTime }}，</span>
            <span>{{ item.modifyName }}，</span>
            <span>{{ formatPrice(item.fromClassHour) }}</span>
          </a-list-item>
        </a-list>
      </a-card>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, defineProps, withDefaults, defineEmits, watch, toRaw } from 'vue'
import {
  getStuClassTypeHourApi,
  stuHourConvertApi,
} from '@/api/organizational/stu/stu'
import {
  StuClassTypeHourRes,
  StuHourConvertReq,
} from '@/api/organizational/stu/stu.d'
import { getCourseTypeByText, courseTypeList } from '@/utils/typeDataText'
import { message } from 'ant-design-vue'
import { RightOutlined } from '@ant-design/icons-vue'
import { formatPrice } from '@/utils/util'

interface PropsType {
  open: boolean
  stuId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  stuId: undefined,
})

const emits = defineEmits<{
  (event: 'update:open', value: boolean)
}>()

const formDefault: Partial<StuHourConvertReq> = {
  stuId: 0,
  fromCourseType: undefined,
  toCourseType: undefined,
}

const formState = ref<Partial<StuHourConvertReq>>(formDefault)

const rules = ref({
  fromCourseType: [
    { required: true, trigger: 'change', message: '请选择待转课程' },
  ],
  toCourseType: [
    { required: true, trigger: 'change', message: '请选择转成课程' },
  ],
})

const isOpen = ref(false)

const converting = ref(false)

const formRef = ref()

const info = ref<StuClassTypeHourRes | null>(null)

const getPatriarchChildrenDetail = async (id: number) => {
  try {
    const res = await getStuClassTypeHourApi({ id })
    info.value = res.data?.data
  } catch (error) {
    console.log(error)
    info.value = null
  }
}

const handleConvert = async () => {
  if (converting.value) {
    return
  }
  converting.value = true
  try {
    const params = {
      ...toRaw(formState.value),
      stuId: props.stuId || 0,
    } as StuHourConvertReq
    const res = await stuHourConvertApi(params)
    const { code } = res.data
    if (code === 200) {
      message.success('转换成功')
    }
    getPatriarchChildrenDetail(props.stuId as number)
  } catch (error) {
    console.log(error)
  } finally {
    converting.value = false
  }
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  formState.value = { ...formDefault }
  formRef.value?.clearValidate()
  if (isOpen.value && props.stuId) {
    getPatriarchChildrenDetail(props.stuId)
  }
})

watch([() => isOpen.value], () => {
  emits('update:open', isOpen.value)
})
</script>

<style lang="scss" scoped>
.hour-convert {
  .convert-box {
    display: flex;
    width: 100%;
    column-gap: 32px;
    align-items: center;

    .convert-course {
      flex: 1;

      .ant-form-item {
        margin-bottom: 0;
      }
    }
  }
}
</style>
