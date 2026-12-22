import Cookies from 'js-cookie'
import useUserStore from '@/store/modules/user'

const TokenKey = 'Admin-Token'

export function getToken() {
  return Cookies.get(TokenKey)
}

export function setToken(token) {
  return Cookies.set(TokenKey, token)
}

export function removeToken() {
  return Cookies.remove(TokenKey)
}

function authPermission(permission) {
  const allPermission = '*:*:*'
  const { permissions } = useUserStore()
  if (permission && permission.length > 0) {
    return permissions.some((v) => allPermission === v || v === permission)
  }
  return false
}

function authRole(role) {
  const superAdmin = 'superAdmin'
  const { roles } = useUserStore()
  if (role && role.length > 0) {
    return roles.some((v) => superAdmin === v || v === role)
  }
  return false
}

// 验证用户是否具备某权限
export function hasPermi(permission) {
  return authPermission(permission)
}
// 验证用户是否含有指定权限，只需包含其中一个
export function hasPermiOr(permissions) {
  return permissions.some((item) => authPermission(item))
}
// 验证用户是否含有指定权限，必须全部拥有
export function hasPermiAnd(permissions) {
  return permissions.every((item) => authPermission(item))
}
// 验证用户是否具备某角色
export function hasRole(role) {
  return authRole(role)
}
// 验证用户是否含有指定角色，只需包含其中一个
export function hasRoleOr(roles) {
  return roles.some((item) => authRole(item))
}
// 验证用户是否含有指定角色，必须全部拥有
export function hasRoleAnd(roles) {
  return roles.every((item) => authRole(item))
}
