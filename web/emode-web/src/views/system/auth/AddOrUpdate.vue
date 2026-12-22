<template>
  <a-modal
    v-model:open="isOpen"
    :title="permissiondId ? '修改权限' : '新增权限'"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="{ span: 5 }"
      :wrapperCol="{ span: 19 }"
    >
      <a-row gutter="25">
        <a-col :span="12">
          <a-form-item label="父节点" name="parentId">
            <a-tree-select
              v-model:value="formState.parentId"
              :tree-data="permissionList"
              tree-default-expand-all
              placeholder="请选择父节点"
              expand-trigger="hover"
            ></a-tree-select>
          </a-form-item>
          <a-form-item label="菜单名" name="menuName">
            <a-input
              v-model:value="formState.menuName"
              placeholder="请输入菜单名"
              allowClear
            />
          </a-form-item>
          <a-form-item label="授权" name="permissions">
            <a-input
              v-model:value="formState.permissions"
              placeholder="请输入授权"
              allowClear
            />
          </a-form-item>
          <a-form-item label="图标" name="icon">
            <a-popover
              v-model:open="iconPopoverVisible"
              title="选择图标"
              trigger="click"
              :overlayStyle="{ width: '50%' }"
            >
              <template #content>
                <IconSelect
                  v-model:activeIcon="formState.icon"
                  @selected="handleIconSelected"
                />
              </template>
              <a-input
                v-model:value="formState.icon"
                placeholder="请选择图标"
                readonly
              >
                <template #prefix>
                  <svg-icon
                    v-if="formState.icon"
                    :icon-class="formState.icon"
                    class-name="icon"
                  />
                  <SearchOutlined v-else />
                </template>
              </a-input>
            </a-popover>
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="权限类型" name="userType">
            <a-select
              v-model:value="formState.menuType"
              :options="menuTypeList"
              placeholder="请选择权限类型"
            ></a-select>
          </a-form-item>
          <a-form-item label="菜单Path" name="menuPath">
            <a-input v-model:value="formState.menuPath" allowClear />
          </a-form-item>
          <a-form-item label="菜单URL" name="menuUrl">
            <a-input v-model:value="formState.menuUrl" allowClear />
          </a-form-item>
          <a-form-item label="排序" name="sort">
            <a-input-number
              v-model:value="formState.sort"
              placeholder="请输入排序"
              :min="0"
              :max="1000"
            />
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  reactive,
  onMounted,
  toRaw,
} from 'vue'
import { message, CascaderProps } from 'ant-design-vue'
import { SearchOutlined } from '@ant-design/icons-vue'
import { Rule } from 'ant-design-vue/es/form'
import { menuTypeList } from '@/utils/typeDataText'
import {
  addPermissionApi,
  updatePermissionApi,
  getPermissionAllApi,
  getPermissionDetailApi,
} from '@/api/system/permission/permission'
import {
  AddPermissionRes,
  MenuTypeEnum,
  Permission,
  UpdatePermissionRes,
} from '@/api/system/permission/permission.d'
import IconSelect from '@/components/IconSelect/index.vue'

type FormType = Partial<UpdatePermissionRes> & {
  parentId?: number[]
}

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'ok',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK): void
}

interface PropsType {
  open: boolean
  permissiondId?: number
}

const isOpen = ref(false)

const formRef = ref()

const iconPopoverVisible = ref(false)

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  permissiondId: undefined,
})

const emits = defineEmits<EmitsType>()

const formInitData: FormType = {
  id: 0,
  parentId: undefined,
  menuName: '',
  menuType: MenuTypeEnum.Button,
  menuPath: '',
  menuUrl: '',
  permissions: '',
  icon: '',
  sort: 0,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const permissionList = ref<CascaderProps['options']>([])

const translatePermissionOptions = (permissions: Permission[]) => {
  if (permissions?.length) {
    return permissions
      .filter((item) => item.menuType !== MenuTypeEnum.Button)
      .map((item) => {
        let children: CascaderProps['options'] = []
        if (item.children?.length) {
          children = translatePermissionOptions(item.children)
        }
        return {
          label: item.menuName,
          value: item.id,
          children,
        }
      })
  }

  return []
}

const getPermissionAll = async () => {
  const { data: res } = await getPermissionAllApi()
  const { data } = res
  permissionList.value = translatePermissionOptions(data || [])
}

watch([() => formState.sort], ([newValue]) => {
  if (!newValue && newValue !== 0) {
    formState.sort = 0
  }
})

// const getParentIds = (id: number, permissions: CascaderProps['options']) => {
//   const permission = permissions?.find((item) => item.value === id)
//   if (permission) {
//     return [id]
//   }
//   let result: number[] = []
//   if (permissions?.length) {
//     for (let i = 0; i < permissions.length; i++) {
//       const item = permissions[i]
//       const ids = getParentIds(id, item.children || [])
//       if (ids.length) {
//         result = [item.value as number, ...ids]
//         break
//       }
//     }
//   }
//   return result
// }

const getDetail = async (permissiondId: number) => {
  const { data: res } = await getPermissionDetailApi({ id: permissiondId })
  const { data } = res
  Object.assign(formState, data || {})
}
watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  await getPermissionAll()

  if (props.permissiondId) {
    getDetail(props.permissiondId)
  }
})

const rules = ref({
  parentIds: [
    {
      required: true,
      validator: (rule: Rule, value: number) => {
        if (props.permissiondId || value) {
          return Promise.resolve()
        }
        return Promise.reject('false')
      },
      message: '父节点不能为空',
      trigger: 'change',
    },
  ],
  menuName: [{ required: true, message: '菜单名不能为空', trigger: 'blur' }],
  // menuUrl: [{ required: true, message: '菜单URL不能为空', trigger: 'blur' }],
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  const valid = await formRef.value.validate()
  if (!valid) {
    return
  }
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))
    if (props.permissiondId) {
      tips = '修改成功'
      await updatePermissionApi(params as UpdatePermissionRes)
    } else {
      await addPermissionApi(params as AddPermissionRes)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleIconSelected = () => {
  iconPopoverVisible.value = false
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped>
.ant-input-number {
  width: 100%;
}
</style>
