import { UserDetail } from '@/api/login/login.d'

export declare interface UserState {
  /** token */
  token: string | undefined
  /** 用户表主键 */
  id: number | undefined | null
  /** 用户名 */
  name: string
  /** 昵称 */
  nickname: string
  /** 头像 */
  avatar: string
  /** 角色权限 */
  roles: string[]
  /** 菜单权限 */
  permissions: string[]
  /** 是否需要修改初始密码 */
  mustChangePassword: boolean
  user?: UserDetail | undefined | null
}
