<template>
  <div
    class="user-info-head"
    :class="[readonly ? 'readonly' : '']"
    @click="editCropper()"
  >
    <img
      :src="options.img"
      title="点击上传头像"
      class="img-circle img-lg"
      style="box-shadow: 0 0 4px #ccc"
    />
    <a-modal
      v-model:open="open"
      :title="title"
      width="800px"
      append-to-body
      @ok="uploadImg"
      @cancel="closeModal"
    >
      <a-row>
        <a-col :xs="24" :md="12" :style="{ height: '350px' }">
          <vue-cropper
            v-if="visible"
            ref="cropperRef"
            :img="options.img"
            :info="true"
            :autoCrop="options.autoCrop"
            :autoCropWidth="options.autoCropWidth"
            :autoCropHeight="options.autoCropHeight"
            :fixedBox="options.fixedBox"
            :outputType="options.outputType"
            @real-time="realTime"
          />
        </a-col>
        <a-col :xs="24" :md="12" :style="{ height: '350px' }">
          <div class="avatar-upload-preview">
            <img :src="options.previews.url" :style="options.previews.img" />
          </div>
        </a-col>
      </a-row>
      <br />
      <a-row>
        <a-col :lg="2" :md="2">
          <a-upload
            action="#"
            :http-request="requestUpload"
            :show-file-list="false"
            :before-upload="beforeUpload"
          >
            <a-button>
              选择
              <a-icon class="a-icon--right"><Upload /></a-icon>
            </a-button>
          </a-upload>
        </a-col>
        <a-col :lg="{ span: 1, offset: 2 }" :md="2">
          <a-button :icon="h(PlusOutlined)" @click="changeScale(1)"></a-button>
        </a-col>
        <a-col :lg="{ span: 1, offset: 1 }" :md="2">
          <a-button
            :icon="h(MinusOutlined)"
            @click="changeScale(-1)"
          ></a-button>
        </a-col>
        <a-col :lg="{ span: 1, offset: 1 }" :md="2">
          <a-button :icon="h(UndoOutlined)" @click="rotateLeft()"></a-button>
        </a-col>
        <a-col :lg="{ span: 1, offset: 1 }" :md="2">
          <a-button :icon="h(RedoOutlined)" @click="rotateRight()"></a-button>
        </a-col>
        <!-- <a-col :lg="{ span: 2, offset: 6 }" :md="2">
          <a-button type="primary" @click="uploadImg()">提 交</a-button>
        </a-col> -->
      </a-row>
    </a-modal>
  </div>
</template>

<script lang="ts" setup>
import {
  ref,
  reactive,
  watch,
  nextTick,
  h,
  defineProps,
  defineEmits,
} from 'vue'
// import { message } from 'ant-design-vue'
import 'vue-cropper/dist/index.css'
import { VueCropper } from 'vue-cropper'
import {
  PlusOutlined,
  MinusOutlined,
  UndoOutlined,
  RedoOutlined,
} from '@ant-design/icons-vue'
import { uploadSingleMfBusinessApi } from '@/api/system/file/file'
import useUserStore from '@/store/modules/user'
import { filePrefix } from '@/utils/file'
import { messageError } from '@/utils/message'

interface PropsType {
  okBefore?: (avatarUrl: string, id: number, name?: string) => Promise<boolean>
  defaultAvatarUrl?: string
  readonly?: boolean
}
interface EmitsType {
  (e: 'ok', avatarUrl: string, id: number, name?: string): void
}

const props = defineProps<PropsType>()

const emits = defineEmits<EmitsType>()

const cropperRef = ref()

const userStore = useUserStore()

const open = ref(false)
const visible = ref(false)
const title = ref('修改头像')
const imgUrl = ref('')

// 图片裁剪数据
const options = reactive({
  img: userStore.avatar, // 裁剪图片的地址
  autoCrop: true, // 是否默认生成截图框
  autoCropWidth: 200, // 默认生成截图框宽度
  autoCropHeight: 200, // 默认生成截图框高度
  fixedBox: true, // 固定截图框大小 不允许改变
  outputType: 'png', // 默认生成截图为PNG格式
  filename: 'avatar', // 文件名称
  previews: {
    url: '',
    img: '',
  }, // 预览数据
})

/** 打开弹出层结束时的回调 */
const modalOpened = () => {
  visible.value = true
  imgUrl.value = ''
}

watch([open], async () => {
  if (open.value) {
    if (props.defaultAvatarUrl || props.defaultAvatarUrl === '') {
      options.img = props.defaultAvatarUrl
      options.previews.url = props.defaultAvatarUrl
      options.previews.img = props.defaultAvatarUrl
      imgUrl.value = props.defaultAvatarUrl
    }
    options.filename = `${Date.now()}.png`
    await nextTick()
    modalOpened()
  }
})

watch(
  [() => props.defaultAvatarUrl],
  ([newValue]) => {
    if (newValue || newValue === '') {
      options.img = newValue
      options.previews.url = newValue
      options.previews.img = newValue
      imgUrl.value = newValue
    }
  },
  {
    immediate: true,
  }
)

/** 编辑头像 */
function editCropper() {
  if (props.readonly) {
    return
  }
  open.value = true
}

/** 覆盖默认上传行为 */
function requestUpload() {}

/** 向左旋转 */
function rotateLeft() {
  cropperRef.value.rotateLeft()
}

/** 向右旋转 */
function rotateRight() {
  cropperRef.value.rotateRight()
}

/** 图片缩放 */
function changeScale(num) {
  cropperRef.value.changeScale(num || 1)
}

/** 上传预处理 */
function beforeUpload(file) {
  if (file.type.indexOf('image/') === -1) {
    // proxy.$modal.msgError("文件格式错误，请上传图片类型,如：JPG，PNG后缀的文件。");
  } else {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => {
      options.img = reader.result as string
      options.filename = file.name
    }
  }
}

const getCropBlob = async (): Promise<Blob> =>
  new Promise((resolve) => {
    cropperRef.value.getCropBlob((data) => resolve(data))
  })

/** 上传图片 */
const uploadImg = async () => {
  try {
    console.log('userAvatar filename', options.filename)
    const fileBlob = await getCropBlob()
    const file = new window.File([fileBlob], options.filename, {
      type: `image/${options.outputType}`,
    })
    const { data: res } = await uploadSingleMfBusinessApi(file)
    imgUrl.value = `${filePrefix}${options.filename}`
    if (
      !imgUrl.value ||
      (props.okBefore &&
        !(await props.okBefore(imgUrl.value, res.data, options.filename)))
    ) {
      return
    }
    options.img = imgUrl.value
    open.value = false
    emits('ok', imgUrl.value, res.data, options.filename)
  } catch (error: any) {
    messageError(error.message)
  }
}

/** 实时预览 */
function realTime(data) {
  options.previews = data
}

/** 关闭窗口 */
function closeModal() {
  visible.value = false
}
</script>

<style lang="scss" scoped>
.user-info-head {
  position: relative;
  display: inline-block;
  margin-bottom: 24px;
  height: 120px;
}

.user-info-head:hover:after {
  position: absolute;
  content: '+';
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  border-radius: 50%;
  font-size: 24px;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  font-style: normal;
  line-height: 110px;
  text-align: center;
  background: rgba(0, 0, 0, 0.5);
  color: #eee;
  cursor: pointer;
}

.user-info-head.readonly:hover:after {
  display: none;
}

.img-circle {
  border-radius: 50%;
  width: 120px;
  height: 120px;
}

.avatar-upload-preview {
  position: absolute;
  top: 50%;
  border-radius: 50%;
  width: 200px;
  height: 200px;
  transform: translate(50%, -50%);
  overflow: hidden;
  box-shadow: 0 0 4px #ccc;
}
</style>
