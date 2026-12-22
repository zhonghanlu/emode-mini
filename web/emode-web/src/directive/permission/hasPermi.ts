/**
 * v-hasPermi 操作权限处理
 */

import useUserStore from '@/store/modules/user'

export default {
  mounted(el: HTMLElement, binding: { value: string[] }) {
    const { value } = binding
    const allPermission = '*:*:*'
    const { permissions } = useUserStore()

    if (Array.isArray(value) && value.length) {
      const permissionFlag = value

      const hasPermissions = permissions.some(
        (permission) =>
          allPermission === permission || permissionFlag.includes(permission)
      )

      if (!hasPermissions && el.parentNode) {
        el.parentNode.removeChild(el)
      }
    } else {
      throw new Error(`请设置操作权限标签值`)
    }
  },
}
