import { defineStore } from 'pinia'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { isHttp, isEmpty } from '@/utils/validate'
import defAva from '@/assets/images/profile.jpg'
import { loginApi, logoutApi, getUserDetailBaseApi } from '@/api/login/login'
import { AuthLoginReq, DeviceByEnum, UserTypeEnum } from '@/api/login/login.d'
import { YesOrNoEnum } from '@/api/types.d'
import { UserState } from './user.d'
import { filePrefix } from '@/utils/file'

const useUserStore = defineStore('user', {
  state: () => {
    const data: UserState = {
      token: getToken(),
      id: null,
      name: '',
      nickname: '',
      avatar: '',
      roles: [],
      permissions: [],
      mustChangePassword: false,
      user: null,
    }

    return data
  },
  actions: {
    // 登录
    async login(userInfo: AuthLoginReq) {
      const params = { ...userInfo } as AuthLoginReq
      params.userType = UserTypeEnum.MANAGER
      params.deviceBy = DeviceByEnum.PC
      const { data } = await loginApi(params)
      const { token, passwordChangeRequired } = data.data
      setToken(token)
      this.token = token
      this.mustChangePassword = passwordChangeRequired === YesOrNoEnum.YES
    },
    // 获取用户信息
    async getInfo() {
      const { data } = await getUserDetailBaseApi()
      const { data: user } = data
      const {
        id,
        username,
        nickname,
        avatarUrl,
        roleList,
        permissionList,
        passwordChangeRequired,
      } = user
      this.user = user
      this.mustChangePassword = passwordChangeRequired === YesOrNoEnum.YES
      let avatar = avatarUrl || ''
      if (!isHttp(avatar)) {
        avatar = isEmpty(avatar) ? defAva : filePrefix + avatar
      }
      if (roleList?.length) {
        // 验证返回的roles是否是一个非空数组
        this.roles = roleList
        this.permissions = permissionList
      } else {
        this.roles = ['ROLE_DEFAULT']
      }
      this.id = id
      this.name = username
      this.nickname = nickname
      this.avatar = avatar
    },
    // 退出系统
    async logOut() {
      try {
        await logoutApi()
      } catch (error: any) {
        console.log(error)
      }
      this.token = ''
      this.roles = []
      this.permissions = []
      this.mustChangePassword = false
      removeToken()
    },
  },
  // persist属性来启用持久化功能
  persist: false,
})

export default useUserStore
