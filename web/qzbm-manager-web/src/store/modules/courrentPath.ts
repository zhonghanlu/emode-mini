import { defineStore } from 'pinia'

const useCurrentPathStore = defineStore('currentPath', {
  state: () => {
    return {
      currentPath: '',
    }
  },
  actions: {
    setCurrentPath(path: string) {
      this.currentPath = path
    },
  },
  persist: true,
})

export default useCurrentPathStore
