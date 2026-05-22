const USER_KEY = 'yxtyg_user'

/**
 * 获取当前登录用户信息（从 localStorage）
 * @returns {{realName: string, role: string}|null}
 */
export function getCurrentUser() {
  try {
    const json = localStorage.getItem(USER_KEY)
    if (!json) return null
    return JSON.parse(json)
  } catch (e) {
    console.error('解析用户信息失败', e)
    return null
  }
}

/**
 * 判断是否拥有指定角色
 * @param {string} role
 * @returns {boolean}
 */
export function hasRole(role) {
  const user = getCurrentUser()
  return user != null && user.role === role
}

/**
 * 判断是否拥有任意指定角色
 * @param {string[]} roles
 * @returns {boolean}
 */
export function hasAnyRole(roles) {
  if (!Array.isArray(roles) || roles.length === 0) return true
  const user = getCurrentUser()
  return user != null && roles.includes(user.role)
}
