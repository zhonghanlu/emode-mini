/**
 * v-hasRole 角色权限处理
 */

import useUserStore from '@/store/modules/user'

export default {
  mounted(el: HTMLElement, binding: { value: string[] }) {
    const { value } = binding
    const superAdmin = 'superAdmin'
    const { roles } = useUserStore()

    if (Array.isArray(value) && value.length) {
      const roleFlag = value

      const hasRole = roles.some(
        (role) => superAdmin === role || roleFlag.includes(role)
      )

      if (!hasRole && el.parentNode) {
        el.parentNode.removeChild(el)
      }
    } else {
      throw new Error(`请设置角色权限标签值`)
    }
  },
}
