<template>
  <div class="app-container">
    <a-row :gutter="24">
      <a-col :md="8" :lg="6" :xs="12">
        <a-card class="box-card">
          <template #title>
            <div class="clearfix">
              <span>个人信息</span>
            </div>
          </template>
          <div>
            <div class="text-center">
              <userAvatar :okBefore="updateUserAvatar" />
            </div>
            <ul class="list-group list-group-striped">
              <li class="list-group-item">
                <div>
                  <svg-icon icon-class="user" />
                  用户名称
                </div>
                <div class="pull-right">{{ user.username }}</div>
              </li>
              <li class="list-group-item">
                <div>
                  <svg-icon icon-class="user" />
                  用户昵称
                </div>
                <div class="pull-right">{{ user.nickname }}</div>
              </li>
              <li class="list-group-item">
                <div>
                  <svg-icon icon-class="user" />
                  性别
                </div>
                <div class="pull-right">{{ user.sexText }}</div>
              </li>
              <li class="list-group-item">
                <div>
                  <svg-icon icon-class="phone" />
                  手机号码
                </div>
                <div class="pull-right">{{ user.phone }}</div>
              </li>
              <li class="list-group-item">
                <div>
                  <svg-icon icon-class="peoples" />
                  用户类型
                </div>
                <div class="pull-right">{{ user.userTypeText }}</div>
              </li>
              <li class="list-group-item">
                <div>
                  <svg-icon icon-class="peoples" />
                  用户角色
                </div>
                <div class="pull-right">{{ user.roleList?.join(', ') }}</div>
              </li>
            </ul>
          </div>
        </a-card>
      </a-col>
      <a-col :md="16" :lg="18" :xs="12">
        <a-card>
          <template #title>
            <div class="clearfix">
              <span>基本资料</span>
            </div>
          </template>
          <a-alert
            v-if="userStore.mustChangePassword"
            type="warning"
            show-icon
            message="首次登录请先修改初始密码"
            description="修改成功前仅可访问当前页面，保存后自动进入系统首页。"
            style="margin-bottom: 16px"
          />
          <a-tabs v-model:activeKey="activeTab">
            <a-tab-pane :key="TabType.USER_INFO" tab="基本资料">
              <userInfo />
            </a-tab-pane>
            <a-tab-pane :key="TabType.RESET_PWD" tab="修改密码">
              <resetPwd />
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script lang="ts" setup name="Profile">
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { UserDetail } from '@/api/login/login.d'
import userAvatar from './userAvatar.vue'
import userInfo from './userInfo.vue'
import resetPwd from './resetPwd.vue'
import { getUserTypeText, getSexText } from '@/utils/typeDataText'
import useUserStore from '~/src/store/modules/user'
import { updateUserDetailApi } from '@/api/system/user/user'

enum TabType {
  // 基本资料
  USER_INFO = 'userinfo',
  // 修改密码
  RESET_PWD = 'resetPwd',
}

type User = Partial<UserDetail> & { userTypeText?: string; sexText?: string }

const route = useRoute()
const userStore = useUserStore()
const activeTab = ref(
  route.query.forcePwd === '1' ? TabType.RESET_PWD : TabType.USER_INFO
)

const user = computed(() => {
  const currentUser = useUserStore().user
  const copyUser = JSON.parse(JSON.stringify(currentUser)) as User
  copyUser.userTypeText = getUserTypeText(currentUser?.userType)
  copyUser.sexText = getSexText(currentUser?.sex)
  return copyUser
})

const updateUserAvatar = async (avatarUrl: string, id: number) => {
  try {
    await updateUserDetailApi({
      id: useUserStore().id as number,
      avatarId: id,
    })
    message.success('修改成功')
    useUserStore().getInfo()
    return true
  } catch (error: any) {
    console.log(error)
    return false
  }
}

useUserStore().getInfo()
</script>

<style lang="scss" scoped>
.list-group-item {
  display: flex;
  justify-content: space-between;
  border-top: 1px solid #e7eaec;
  padding: 11px 0;

  &:last-child {
    border-bottom: 1px solid #e7eaec;
  }
}
</style>
