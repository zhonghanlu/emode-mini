const {
  VITE_APP_FILE_PREFIX,
  VITE_DEFAULT_AVATAR_ID,
  VITE_DEFAULT_AVATAR_URL,
} = import.meta.env

// 头像默认ID数组
const avatarIdArray = VITE_DEFAULT_AVATAR_ID.split(',')
// 头像默认URL数组
const avatarUrlArray = VITE_DEFAULT_AVATAR_URL.split(',')

// 验证数组长度是否一致
if (avatarIdArray.length !== avatarUrlArray.length) {
  console.warn('头像ID和URL数组长度不一致')
}

// 随机获取一个头像ID和URL的配对
function getRandomAvatarPair() {
  const randomIndex = Math.floor(Math.random() * avatarIdArray.length)
  return {
    id: avatarIdArray[randomIndex].trim(),
    url: `${VITE_APP_FILE_PREFIX}${avatarUrlArray[randomIndex].trim()}`,
  }
}

// 随机头像ID
export const defaultAvatarId = getRandomAvatarPair().id

// 随机头像地址
export const defaultAvatarUrl = getRandomAvatarPair().url

// 导出随机获取头像对的方法，以便在需要时调用
export const getRandomAvatar = () => getRandomAvatarPair()
