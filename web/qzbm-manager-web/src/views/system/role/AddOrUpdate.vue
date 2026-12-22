<template>
  <a-modal
    v-model:open="isOpen"
    :title="roleId ? '修改权限' : '新增权限'"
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
          <a-form-item label="角色名" name="roleName">
            <a-input
              v-model:value="formState.roleName"
              placeholder="请输入角色名"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="角色码值" name="roleCode">
            <a-input
              v-model:value="formState.roleCode"
              placeholder="请输入角色码值"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-form-item label="菜单权限树" name="permissionIdList">
        <div class="mb-15">
          <a-checkbox
            v-model:checked="isExpandAll"
            class="mr-15-i"
            @change="handleExpandAllChange"
          >
            <span>展开 / 折叠</span>
          </a-checkbox>
          <a-checkbox
            v-model:checked="isSelectedAll"
            class="mr-15-i"
            @change="handlSelectedAllChange"
          >
            <span>全选 / 全不选</span>
          </a-checkbox>
          <a-checkbox v-model:checked="isParentChildren" class="mr-15-i">
            <span>父子联动</span>
          </a-checkbox>
        </div>
        <a-tree
          v-model:expandedKeys="expandedKeys"
          v-model:selectedKeys="selectedKeys"
          v-model:checkedKeys="formState.permissionIdList"
          :checkable="true"
          :checkStrictly="!isParentChildren"
          :height="392"
          :tree-data="permissionTreeData"
        ></a-tree>
      </a-form-item>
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
} from 'vue'
import { message } from 'ant-design-vue'
import type { TreeProps } from 'ant-design-vue'
import {
  addRoleApi,
  updateRoleApi,
  getRoleDetailApi,
} from '@/api/system/role/role'
import { AddRoleRes, UpdateRoleRes } from '@/api/system/role/role.d'
import { getPermissionAllApi } from '@/api/system/permission/permission'
import { Permission } from '@/api/system/permission/permission.d'

type FormType = Partial<UpdateRoleRes> & {
  permissionIdList?:
    | number[]
    | {
        checked: number[]
      }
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
  roleId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  roleId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const expandedKeys = ref<number[]>([])
const selectedKeys = ref<number[]>([])
const isExpandAll = ref(false)
const isSelectedAll = ref(false)
const isParentChildren = ref(true)

const formInitData: FormType = {
  id: 0,
  roleName: '',
  roleCode: '',
  authPermissionIdList: [],
  permissionIdList: {
    checked: [],
  },
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getAuthPermissionIdList = (permissions: Permission[]) => {
  const ids: number[] = permissions.map((item) => item.id) || []
  let childrenIds: number[] = []
  permissions.forEach((item) => {
    childrenIds = [
      ...childrenIds,
      ...getAuthPermissionIdList(item.children || []),
    ]
  })
  return [...ids, ...childrenIds]
}

const getDetail = async (roleId: number) => {
  const { data: res } = await getRoleDetailApi({ id: roleId })
  const { data } = res
  formState.roleName = data.roleName
  formState.roleCode = data.roleCode
  formState.authPermissionIdList = getAuthPermissionIdList(
    data.authPermissionVoList || []
  )
  // 根据父子联动状态设置数据格式
  if (isParentChildren.value) {
    formState.permissionIdList = formState.authPermissionIdList
  } else {
    formState.permissionIdList = {
      checked: formState.authPermissionIdList,
    }
  }
}
const permissionIds = ref<number[]>([])
const permissionTreeData = ref<TreeProps['treeData']>([])

const translatePermissionOptions = (permissions: Permission[]) => {
  if (permissions?.length) {
    return permissions.map((item) => {
      let children: TreeProps['treeData'] = []
      if (item.children?.length) {
        children = translatePermissionOptions(item.children)
      }
      permissionIds.value.push(item.id)
      return {
        title: item.menuName,
        key: item.id,
        children,
      }
    })
  }

  return []
}

const getPermissionAll = async () => {
  const { data: res } = await getPermissionAllApi()
  const { data } = res
  permissionTreeData.value = translatePermissionOptions(data || [])
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    permissionIds.value = []
    getPermissionAll()
    if (props.roleId) {
      getDetail(props.roleId)
    }
  }
})

const rules = ref({
  roleName: [{ required: true, message: '权限名不能为空', trigger: 'blur' }],
  roleCode: [{ required: true, message: '权限码值不能为空', trigger: 'blur' }],
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  console.log(formState, selectedKeys.value)
  const valid = await formRef.value.validate()
  if (!valid) {
    return
  }
  try {
    let tips = '新增成功'
    // 根据父子联动状态获取选中的权限ID
    let authPermissionIdList: number[] = []
    if (isParentChildren.value) {
      // 父子联动模式：permissionIdList 是数组
      authPermissionIdList = Array.isArray(formState.permissionIdList)
        ? formState.permissionIdList
        : []
    } else {
      // 非联动模式：permissionIdList 是对象 { checked: [] }
      authPermissionIdList =
        !Array.isArray(formState.permissionIdList) &&
        formState.permissionIdList?.checked
          ? formState.permissionIdList.checked
          : []
    }

    const params = {
      roleName: formState.roleName,
      roleCode: formState.roleCode,
      authPermissionIdList,
    }

    if (props.roleId) {
      tips = '修改成功'
      await updateRoleApi({ ...params, id: props.roleId })
    } else {
      await addRoleApi(params as AddRoleRes)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleExpandAllChange = () => {
  expandedKeys.value = isExpandAll.value ? [...permissionIds.value] : []
}

const handlSelectedAllChange = () => {
  if (isParentChildren.value) {
    // 父子联动模式：直接赋值数组
    formState.permissionIdList = isSelectedAll.value
      ? [...permissionIds.value]
      : []
  } else {
    // 非联动模式：赋值对象格式
    formState.permissionIdList = isSelectedAll.value
      ? { checked: [...permissionIds.value] }
      : { checked: [] }
  }
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped>
.ant-input-number {
  width: 100%;
}

::v-deep .ant-tree {
  border: 1px solid var(--tags-item-border, #d8dce5);
  border-radius: 8px;
  padding: 15px 15px 15px 5px;
}
</style>
